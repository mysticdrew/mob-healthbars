# MC 26.1.2 API verification notes

Verified against decompiled Minecraft 26.1.2 sources produced by
`.\gradlew.bat :fabric:genSources` (Loom 1.15.5, Vineflower). Sources jar:
`.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-merged-a26c9a9f3c/26.1.2/minecraft-merged-a26c9a9f3c-26.1.2-sources.jar`.

26.1.2 is deobfuscated: the names below are the real names in the jar.

## GATE OUTCOME (Step 4)

**Entities do NOT support readable custom data components. An NBT fallback is required (with a major caveat - see below).**

`net.minecraft.world.entity.Entity` implements `net.minecraft.core.component.DataComponentGetter`
and exposes `<T> T get(DataComponentType<? extends T> type)`, but its implementation only
recognizes a fixed set of components:

```java
@Nullable
@Override
public <T> T get(final DataComponentType<? extends T> type) {
    if (type == DataComponents.CUSTOM_NAME) {
        return castComponentValue((DataComponentType<T>)type, this.getCustomName());
    } else {
        return type == DataComponents.CUSTOM_DATA
            ? castComponentValue((DataComponentType<T>)type, this.customData)
            : this.typeHolder().components().get(type);
    }
}
```

- A modder-registered custom `DataComponentType` is NOT handled. `get(...)` falls through to
  `this.typeHolder().components().get(type)`, which is the **entity-TYPE-level** static component
  map (`Holder<EntityType<?>>.components()`), shared by all entities of that type and not
  per-instance writable by a mod.
- `setComponent(type, value)` delegates to `applyImplicitComponent(type, value)`, which returns
  `false` (does nothing) for any type other than `CUSTOM_NAME` / `CUSTOM_DATA`. So you cannot
  stamp a per-entity custom component value at all.
- There is no `Entity.getComponents()` returning a mutable per-instance `DataComponentMap`.

### Consequence for the hide-marker (`mobhealthbars:hidden`)

The original plan (entity carries a custom `mobhealthbars:hidden` data component readable on the
client) is **not possible** with the vanilla `Entity` component API.

Available fallbacks, with a hard constraint:

1. **`DataComponents.CUSTOM_DATA` (entity NBT, the `data` tag).** `Entity.get(DataComponents.CUSTOM_DATA)`
   returns a `net.minecraft.world.item.component.CustomData` wrapping a `CompoundTag`. It is
   persisted server-side (`Entity.saveWithoutId` stores it under key `"data"` via `CustomData.CODEC`;
   `Entity.load` reads it back). **CRITICAL: `customData` is server-side persistence only - it is
   NOT synchronized to the client.** A client-side renderer mixing into `LivingEntityRenderer`
   runs on the client and will see `CustomData.EMPTY` for entities on a remote server. It only
   works in singleplayer/integrated-server contexts where the client can reach the server entity.
2. **`SynchedEntityData` (tracked entity data).** This IS replicated to clients, but vanilla does
   not expose a generic string-keyed bag - `EntityDataAccessor` slots must be defined at class-init
   time. A mod cannot add a synced accessor to vanilla entity classes without per-class injection.

**Recommendation for Task 9 re-planning:** the hide-marker cannot rely on a client-readable
custom data component or on generic entity NBT in multiplayer. Treat the hide decision as a
**client-side concern**: drive it from a client config (per-entity-type allow/deny list, or a
predicate in `HealthbarTarget`) rather than from data attached to the entity. If a server-driven
per-entity opt-out is genuinely required, it needs a custom network packet or a server-side
companion mod, which is out of scope for a client-only mod. This is a real plan change and Task 9
should be re-scoped accordingly.

Relevant helper types:
- `net.minecraft.world.item.component.CustomData` - `copyTag()`, `isEmpty()`, `CustomData.of(CompoundTag)`.
- `net.minecraft.core.component.DataComponentGetter` - `get`, `getOrDefault`, `getTyped`.

## Step 2: Entity renderer signatures

### Rendering pipeline change - IMPORTANT

26.1.2 uses a **deferred / submit-based** render pipeline. `EntityRenderer` and
`LivingEntityRenderer` no longer have a `render(...)` method taking a `MultiBufferSource`.
Instead they have:

```java
// EntityRenderer<T extends Entity, S extends EntityRenderState>
public void submit(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera)

// LivingEntityRenderer<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>>
public void submit(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera)
```

`LivingEntityRenderer.submit` builds the entity model, runs render layers, then calls
`super.submit(...)` which renders leashes and the name display. The health bar should be
submitted inside (or wrapped around) `LivingEntityRenderer.submit`, NOT a non-existent `render`.

There is no `MultiBufferSource` parameter on `submit`. Geometry is contributed via the
`SubmitNodeCollector` (see Step 5). A `VertexConsumer` is only obtained inside the
`SubmitNodeCollector.CustomGeometryRenderer` callback passed to `submitCustomGeometry`.

### extractRenderState

```java
// EntityRenderer
public void extractRenderState(T entity, S state, float partialTicks)

// LivingEntityRenderer (override, calls super first)
public void extractRenderState(T entity, S state, float partialTicks)
```

Also note the lifecycle wrapper on `EntityRenderer`:
`public final S createRenderState(T entity, float partialTicks)` -> calls `createRenderState()`,
then `extractRenderState(entity, state, partialTicks)`, then `finalizeRenderState(entity, state)`.

The extraction mixin (Task 10) should `@Inject` at the tail of
`LivingEntityRenderer.extractRenderState` to stash health onto the render state.

### Name-tag method

The name-tag method is now `submitNameDisplay` (not `renderNameTag`), on `EntityRenderer`:

```java
protected void submitNameDisplay(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera)

protected final <S extends EntityRenderState> void submitNameDisplay(
    S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, int offset)
```

It pushes the pose, and for `state.scoreText` and `state.nameTag` calls
`submitNodeCollector.submitNameTag(poseStack, state.nameTagAttachment, offset, <component>, !state.isDiscrete, state.lightCoords, state.distanceToCameraSq, camera)`.
When score text is present it translates up by `9.0F * 1.15F * 0.025F` before the name tag.

### Billboarding / camera orientation source

`submitNameTag` does not billboard itself; the actual billboarding happens in
`NameTagFeatureRenderer.Storage.add(...)` (`net.minecraft.client.renderer.feature.NameTagFeatureRenderer`):

```java
poseStack.translate(nameTagAttachment.x, nameTagAttachment.y + 0.5, nameTagAttachment.z);
poseStack.mulPose(camera.orientation);          // billboard: camera quaternion
poseStack.scale(0.025F, -0.025F, 0.025F);       // text scale, Y flipped
Matrix4f pose = new Matrix4f(poseStack.last().pose());
float x = -minecraft.font.width(name) / 2.0F;   // horizontal centering
```

**Billboard source: `CameraRenderState.orientation` (an `org.joml.Quaternionf`), applied via
`poseStack.mulPose(camera.orientation)`.** Same constant `EntityRenderer.NAMETAG_SCALE = 0.025F`.

Text is drawn later in `NameTagFeatureRenderer.renderTranslucent(...)` via
`Font.drawInBatch(Component, x, y, color, false, pose, bufferSource, Font.DisplayMode, backgroundColor, lightCoords)`.

### Collector type

`submit` and `submitNameDisplay` receive a `net.minecraft.client.renderer.SubmitNodeCollector`
(extends `OrderedSubmitNodeCollector`), **not** a `MultiBufferSource`. A `MultiBufferSource` only
appears downstream when the deferred submits are flushed (e.g. `NameTagFeatureRenderer.renderTranslucent`
takes a `MultiBufferSource.BufferSource`).

## Step 3: Render states

Package: `net.minecraft.client.renderer.entity.state`.

### EntityRenderState (`EntityRenderState.java`)

Position fields the renderer uses:
```java
public double x;
public double y;
public double z;
```
(set in `EntityRenderer.extractRenderState` via `Mth.lerp(partialTicks, xOld, getX())` etc.)

Name-tag attachment / height field:
```java
@Nullable public Vec3 nameTagAttachment;
```
Set from `entity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, entity.getYRot(partialTicks))`.
It is a `net.minecraft.world.phys.Vec3` giving the name-tag anchor point relative to the entity.
The health bar should anchor near this same point (the name-tag renderer adds `+0.5` to its Y).

Name-tag `Component` fields:
```java
@Nullable public Component nameTag;
@Nullable public Component scoreText;
```

Other useful fields: `entityType`, `ageInTicks`, `boundingBoxWidth`, `boundingBoxHeight`,
`eyeHeight`, `distanceToCameraSq`, `isInvisible`, `isDiscrete`, `lightCoords` (default
`15728880`), `outlineColor`.

### LivingEntityRenderState (`LivingEntityRenderState.java`)

`extends EntityRenderState`. Fields: `bodyRot`, `yRot`, `xRot`, `deathTime`,
`walkAnimationPos`, `walkAnimationSpeed`, `scale` (default 1.0), `ageScale`,
`ticksSinceKineticHitFeedback`, `isUpsideDown`, `isFullyFrozen`, `isBaby`, `isInWater`,
`isAutoSpinAttack`, `hasRedOverlay`, `isInvisibleToPlayer`, `bedOrientation`, `pose`,
`headItem`, `wornHeadAnimationPos`, `wornHeadType`, `wornHeadProfile`.

**Confirmed: `LivingEntityRenderState` does NOT carry health or max-health.** There is no
`health`, `maxHealth`, or absorption field. Task 10 must add a carrier (mod-side render-state
extension or a duck-interface mixin) and populate it from `LivingEntity.getHealth()` /
`getMaxHealth()` inside `extractRenderState`.

`LivingEntity` health getters confirmed: `public float getHealth()` and `getMaxHealth()` exist
in `net.minecraft.world.entity.LivingEntity`.

## Step 5: Helper APIs

### Identifier construction

`net.minecraft.resources.Identifier` (the renamed `ResourceLocation`).

- `Identifier.of(...)` does **NOT** exist.
- `Identifier.fromNamespaceAndPath(String namespace, String path)` - exists, use this.
- `Identifier.parse(String)` - exists (`"namespace:path"`).
- `Identifier.withDefaultNamespace(String path)` - exists (namespace `minecraft`).
- `Identifier.tryParse`, `Identifier.tryBuild(ns, path)` - exist (nullable).

Constructors are private. Use `Identifier.fromNamespaceAndPath("mobhealthbars", "textures/...")`.

### Font.drawInBatch

`net.minecraft.client.gui.Font` has three `drawInBatch` overloads (all return `void`):

```java
void drawInBatch(String str, float x, float y, int color, boolean dropShadow,
    Matrix4fc pose, MultiBufferSource bufferSource, Font.DisplayMode displayMode,
    int backgroundColor, int packedLightCoords)

void drawInBatch(Component str, float x, float y, int color, boolean dropShadow,
    Matrix4fc pose, MultiBufferSource bufferSource, Font.DisplayMode displayMode,
    int backgroundColor, int packedLightCoords)

void drawInBatch(FormattedCharSequence str, float x, float y, int color, boolean dropShadow,
    Matrix4fc pose, MultiBufferSource bufferSource, Font.DisplayMode displayMode,
    int backgroundColor, int packedLightCoords)
```

Note the `pose` parameter is `org.joml.Matrix4fc` (not a `PoseStack`), and it needs a
`MultiBufferSource`. Inside the submit pipeline there is no `MultiBufferSource`; for in-world
text prefer `SubmitNodeCollector.submitText(...)` (see below) or `submitNameTag(...)`.
`Font.DisplayMode` enum: `NORMAL`, `SEE_THROUGH`, `POLYGON_OFFSET`.

Also useful: `drawInBatch8xOutline(FormattedCharSequence, float x, float y, int color,
int outlineColor, Matrix4fc pose, MultiBufferSource, int packedLightCoords)`.

### VertexConsumer (`com.mojang.blaze3d.vertex.VertexConsumer`)

Builder methods (the 26.1.x names - `addVertex` / `setColor` / `setUv`, NOT `vertex`/`color`/`uv`):

```java
VertexConsumer addVertex(float x, float y, float z)
VertexConsumer setColor(int r, int g, int b, int a)
VertexConsumer setColor(int color)                  // packed ARGB
VertexConsumer setUv(float u, float v)
VertexConsumer setUv1(int u, int v)                 // overlay raw
VertexConsumer setUv2(int u, int v)                 // light raw
VertexConsumer setNormal(float x, float y, float z)
VertexConsumer setLineWidth(float width)
```

Convenience defaults:
```java
VertexConsumer setColor(float r, float g, float b, float a)
VertexConsumer setLight(int packedLightCoords)      // wraps setUv2
VertexConsumer setOverlay(int packedOverlayCoords)  // wraps setUv1
VertexConsumer addVertex(PoseStack.Pose pose, float x, float y, float z)   // transforms by pose
VertexConsumer addVertex(Matrix4fc pose, float x, float y, float z)
VertexConsumer setNormal(PoseStack.Pose pose, float x, float y, float z)
void addVertex(float x,float y,float z,int color,float u,float v,int overlay,int light,float nx,float ny,float nz)
```

Canonical in-world billboarded textured quad (from `ExperienceOrbRenderer`):
```java
buffer.addVertex(pose, x, y, 0.0F)
    .setColor(r, g, b, a)
    .setUv(u, v)
    .setOverlay(OverlayTexture.NO_OVERLAY)
    .setLight(lightCoords)
    .setNormal(pose, 0.0F, 1.0F, 0.0F);
```
where `pose` is a `PoseStack.Pose` and the four vertices are emitted CCW.

### RenderType factory for an in-world textured depth-tested quad

`RenderType` itself is `net.minecraft.client.renderer.rendertype.RenderType`; its only public
static factory is `RenderType.create(String name, RenderSetup state)`. The ready-made,
named factories live on `net.minecraft.client.renderer.rendertype.RenderTypes`.

For an in-world textured, depth-tested quad use one of:
- `RenderTypes.entityCutout(Identifier texture)` - opaque/cutout, depth-tested, depth-written.
- `RenderTypes.entityTranslucent(Identifier texture)` - alpha-blended, depth-tested.
- `RenderTypes.entityTranslucentCullItemTarget(Identifier texture)` - what `ExperienceOrbRenderer`
  and the translucent body path use; translucent, depth-tested.

`RenderType.text(Identifier)` does **NOT** exist; the text factories are on `RenderTypes`:
`RenderTypes.text(Identifier)`, `RenderTypes.textBackground()`, `RenderTypes.textSeeThrough(Identifier)`,
`RenderTypes.textBackgroundSeeThrough()`, `RenderTypes.textIntensity(Identifier)`,
`RenderTypes.textPolygonOffset(Identifier)`. The name-tag background uses `RenderTypes.textBackground()`.

For a sprite-based health bar texture, `RenderTypes.entityTranslucentCullItemTarget(Identifier)`
(translucent, depth-tested, billboard-friendly) is the recommended choice.

### SubmitNodeCollector geometry methods

`net.minecraft.client.renderer.SubmitNodeCollector extends OrderedSubmitNodeCollector`.
Methods relevant to the health bar (on `OrderedSubmitNodeCollector`):

```java
void submitCustomGeometry(PoseStack poseStack, RenderType renderType,
    SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer);

void submitNameTag(PoseStack poseStack, @Nullable Vec3 nameTagAttachment, int offset,
    Component name, boolean seeThrough, int lightCoords, double distanceToCameraSq,
    CameraRenderState camera);

void submitText(PoseStack poseStack, float x, float y, FormattedCharSequence string,
    boolean dropShadow, Font.DisplayMode displayMode, int lightCoords, int color,
    int backgroundColor, int outlineColor);
```

`SubmitNodeCollector.CustomGeometryRenderer` is a functional interface:
```java
interface CustomGeometryRenderer { void render(PoseStack.Pose pose, VertexConsumer buffer); }
```

**This is the path for the health bar quad:** call
`submitNodeCollector.submitCustomGeometry(poseStack, healthBarRenderType, (pose, buffer) -> { ...emit 4 vertices... })`.
The lambda receives the `VertexConsumer`. Billboard the `poseStack` with `camera.orientation`
before the call, exactly as `ExperienceOrbRenderer` does.

### DataComponentType builder + boolean codecs

`net.minecraft.core.component.DataComponentType`:
```java
static <T> DataComponentType.Builder<T> builder();

// Builder<T>:
Builder<T> persistent(Codec<T> codec)
Builder<T> networkSynchronized(StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec)
Builder<T> cacheEncoding()
Builder<T> ignoreSwapAnimation()
DataComponentType<T> build()
```

Boolean codecs - both exist and are the right choice for a boolean component:
- `com.mojang.serialization.Codec.BOOL` - exists (DataFixerUpper).
- `net.minecraft.network.codec.ByteBufCodecs.BOOL` - exists
  (`StreamCodec<ByteBuf, Boolean> BOOL`).

Vanilla precedent (`DataComponents.ENCHANTMENT_GLINT_OVERRIDE`):
```java
b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL)
```

NOTE: per the gate outcome above, even a correctly built boolean `DataComponentType` cannot be
attached to a per-entity instance and read back on the client. The builder API is only directly
usable for item-stack components, not for the entity hide-marker. Task 9 should be re-planned.

## Summary of surprises that affect later tasks

1. **No `render(...)`/`MultiBufferSource` on entity renderers.** The pipeline is submit-based:
   `submit(S state, PoseStack, SubmitNodeCollector, CameraRenderState camera)`. Tasks 12-13 must
   target `LivingEntityRenderer.submit` and use `SubmitNodeCollector.submitCustomGeometry`.
2. **Name-tag method is `submitNameDisplay`, not `renderNameTag`.** Task 14 must mix into
   `submitNameDisplay` / the name-tag offset logic.
3. **Billboard source is `CameraRenderState.orientation` (`Quaternionf`)** applied with
   `poseStack.mulPose(camera.orientation)`.
4. **Hide-marker data component is not viable** (gate outcome). Task 9 needs re-planning toward
   a client-side config-driven opt-out.
5. `Identifier.of(...)` does not exist - use `Identifier.fromNamespaceAndPath` /
   `Identifier.withDefaultNamespace`.
6. `RenderType.text(...)` does not exist - text/quad factories live on `RenderTypes`.
7. `LivingEntityRenderState` has no health field - Task 10 must add a carrier.
</content>
</invoke>
