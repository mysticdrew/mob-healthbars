package com.mysticdrew.mobhealthbars.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mysticdrew.mobhealthbars.render.HealthbarData;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin
{
    // Lift applied to the vanilla player name, in world units. Tune later in-game.
    private static final float MOBHEALTHBARS_NAME_LIFT = 0.35F;

    @Inject(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
    private void mobhealthbars$adjustName(EntityRenderState state, PoseStack poseStack,
                                          SubmitNodeCollector collector, CameraRenderState camera,
                                          CallbackInfo ci)
    {
        if (!(state instanceof HealthbarData data) || !data.mobhealthbars$visible())
        {
            return;
        }
        if (data.mobhealthbars$playerEntity())
        {
            poseStack.pushPose();
            poseStack.translate(0.0F, MOBHEALTHBARS_NAME_LIFT, 0.0F);
        }
        else if (state.nameTag != null)
        {
            // Suppress the vanilla name only when the mob actually has one, so
            // it does not duplicate the name the health bar renderer draws.
            ci.cancel();
        }
    }

    @Inject(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("TAIL"))
    private void mobhealthbars$restoreName(EntityRenderState state, PoseStack poseStack,
                                           SubmitNodeCollector collector, CameraRenderState camera,
                                           CallbackInfo ci)
    {
        if (state instanceof HealthbarData data && data.mobhealthbars$visible()
                && data.mobhealthbars$playerEntity())
        {
            poseStack.popPose();
        }
    }
}
