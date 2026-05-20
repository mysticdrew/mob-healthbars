package com.mysticdrew.mobhealthbars.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mysticdrew.mobhealthbars.health.HealthbarColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * Submits the billboarded health bar above a living entity. All sizes below are
 * in the 0.025-scaled name-tag space; in that space positive Y points down and,
 * matching vanilla Font effect depth, positive Z points toward the camera.
 *
 * The border, fill, and numbers are coplanar, so each is pushed a layer toward
 * the camera (border at 0, fill at LAYER_Z, numbers at 2 * LAYER_Z). Without
 * that separation the border and fill z-fight and the numbers render behind
 * the bar.
 */
public final class HealthbarRenderer
{
    private static final float SCALE = 0.025F;
    private static final float BAR_WIDTH = 50.0F;
    private static final float BAR_HEIGHT = 13.0F;
    private static final float INSET = 1.0F;
    private static final float BAR_TOP = -BAR_HEIGHT / 2.0F;
    private static final float EXTRA_LIFT = 0.0F;
    // Visible ink height of MC digit/capital glyphs inside the 9px lineHeight.
    private static final float GLYPH_INK_HEIGHT = 7.0F;
    // Depth step between stacked layers, toward the camera. Tiny in world units
    // (1.0 * SCALE = 0.025 blocks) but enough to settle the depth test.
    private static final float LAYER_Z = 1.0F;

    private HealthbarRenderer()
    {
    }

    public static void submit(LivingEntityRenderState state, PoseStack poseStack,
                              SubmitNodeCollector collector, CameraRenderState camera)
    {
        HealthbarData data = (HealthbarData) state;
        if (!data.mobhealthbars$visible())
        {
            return;
        }

        Font font = Minecraft.getInstance().font;
        int light = state.lightCoords;

        // Anchor above the head. boundingBoxHeight is populated for every entity;
        // nameTagAttachment is not - vanilla only sets it for entities currently
        // showing a name tag, so it is null for ordinary mobs.
        double anchorY = state.boundingBoxHeight + 0.5 + EXTRA_LIFT;

        poseStack.pushPose();
        poseStack.translate(0.0, anchorY, 0.0);
        poseStack.mulPose(camera.orientation);
        poseStack.scale(SCALE, -SCALE, SCALE);

        // Mob name above the bar. Players keep the vanilla name (Task 15).
        if (!data.mobhealthbars$playerEntity() && data.mobhealthbars$name() != null)
        {
            FormattedCharSequence name = data.mobhealthbars$name().getVisualOrderText();
            float nameX = -font.width(name) / 2.0F;
            float nameY = BAR_TOP - font.lineHeight - 1.0F;
            collector.submitText(poseStack, nameX, nameY, name, false,
                    Font.DisplayMode.NORMAL, light, 0xFFFFFFFF, 0, 0);
        }

        // Border at the back.
        submitQuad(collector, poseStack, HealthbarSprites.barRenderType(HealthbarSprites.BORDER),
                -BAR_WIDTH / 2.0F, BAR_TOP, BAR_WIDTH, BAR_HEIGHT, 0xFFFFFFFF, 1.0F, light, 0.0F);

        // Fill one layer toward the camera, inset, clipped to the health fraction,
        // tinted by health.
        float fraction = data.mobhealthbars$fraction();
        float innerWidth = (BAR_WIDTH - INSET * 2.0F) * fraction;
        if (innerWidth > 0.0F)
        {
            int tint = HealthbarColors.tintFor(fraction);
            submitQuad(collector, poseStack, HealthbarSprites.barRenderType(HealthbarSprites.FILL),
                    -BAR_WIDTH / 2.0F + INSET, BAR_TOP + INSET, innerWidth, BAR_HEIGHT - INSET * 2.0F,
                    tint, fraction, light, LAYER_Z);
        }

        // Numbers in front of the fill, centered inside the bar.
        FormattedCharSequence label = Component.literal(data.mobhealthbars$label()).getVisualOrderText();
        float labelX = -font.width(label) / 2.0F;
        // MC digit and capital glyphs are about 7px of ink, top-weighted inside
        // the 9px lineHeight. Center on that visible height so the text looks
        // centered, not the full lineHeight.
        float labelY = BAR_TOP + (BAR_HEIGHT - GLYPH_INK_HEIGHT) / 2.0F;
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, LAYER_Z * 2.0F);
        collector.submitText(poseStack, labelX, labelY, label, false,
                Font.DisplayMode.NORMAL, light, 0xFFFFFFFF, 0, 0);
        poseStack.popPose();

        poseStack.popPose();
    }

    /**
     * Submits one textured quad at depth {@code z}. The UV always starts at 0;
     * uMax and the quad width both scale with the health fraction so the fill
     * clips left-to-right.
     */
    private static void submitQuad(SubmitNodeCollector collector, PoseStack poseStack,
                                   RenderType renderType, float x, float y, float w, float h,
                                   int argb, float uMax, int light, float z)
    {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        collector.submitCustomGeometry(poseStack, renderType, (pose, buffer) ->
        {
            buffer.addVertex(pose, x, y + h, z).setColor(r, g, b, a).setUv(0.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
            buffer.addVertex(pose, x + w, y + h, z).setColor(r, g, b, a).setUv(uMax, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
            buffer.addVertex(pose, x + w, y, z).setColor(r, g, b, a).setUv(uMax, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
            buffer.addVertex(pose, x, y, z).setColor(r, g, b, a).setUv(0.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
        });
    }
}
