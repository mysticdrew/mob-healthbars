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
 * in the 0.025-scaled name-tag space; in that space positive Y points down.
 */
public final class HealthbarRenderer
{
    private static final float SCALE = 0.025F;
    private static final float BAR_WIDTH = 40.0F;
    private static final float BAR_HEIGHT = 6.0F;
    private static final float INSET = 1.0F;
    private static final float BAR_TOP = -BAR_HEIGHT / 2.0F;
    private static final float EXTRA_LIFT = 0.0F;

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

        if (!data.mobhealthbars$playerEntity() && data.mobhealthbars$name() != null)
        {
            FormattedCharSequence name = data.mobhealthbars$name().getVisualOrderText();
            float nameX = -font.width(name) / 2.0F;
            float nameY = BAR_TOP - font.lineHeight - 1.0F;
            collector.submitText(poseStack, nameX, nameY, name, false,
                    Font.DisplayMode.NORMAL, light, 0xFFFFFFFF, 0, 0);
        }

        submitQuad(collector, poseStack, HealthbarSprites.barRenderType(HealthbarSprites.BORDER),
                -BAR_WIDTH / 2.0F, BAR_TOP, BAR_WIDTH, BAR_HEIGHT, 0xFFFFFFFF, 1.0F, light);

        float fraction = data.mobhealthbars$fraction();
        float innerWidth = (BAR_WIDTH - INSET * 2.0F) * fraction;
        if (innerWidth > 0.0F)
        {
            int tint = HealthbarColors.tintFor(fraction);
            submitQuad(collector, poseStack, HealthbarSprites.barRenderType(HealthbarSprites.FILL),
                    -BAR_WIDTH / 2.0F + INSET, BAR_TOP + INSET, innerWidth, BAR_HEIGHT - INSET * 2.0F,
                    tint, fraction, light);
        }

        FormattedCharSequence label = Component.literal(data.mobhealthbars$label()).getVisualOrderText();
        float labelX = -font.width(label) / 2.0F;
        float labelY = BAR_TOP + (BAR_HEIGHT - font.lineHeight) / 2.0F;
        collector.submitText(poseStack, labelX, labelY, label, false,
                Font.DisplayMode.NORMAL, light, 0xFFFFFFFF, 0, 0);

        poseStack.popPose();
    }

    /**
     * Submits one textured quad. The UV always starts at 0; uMax and the quad
     * width both scale with the health fraction so the fill clips left-to-right.
     */
    private static void submitQuad(SubmitNodeCollector collector, PoseStack poseStack,
                                   RenderType renderType, float x, float y, float w, float h,
                                   int argb, float uMax, int light)
    {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        collector.submitCustomGeometry(poseStack, renderType, (pose, buffer) ->
        {
            buffer.addVertex(pose, x, y + h, 0.0F).setColor(r, g, b, a).setUv(0.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
            buffer.addVertex(pose, x + w, y + h, 0.0F).setColor(r, g, b, a).setUv(uMax, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
            buffer.addVertex(pose, x + w, y, 0.0F).setColor(r, g, b, a).setUv(uMax, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
            buffer.addVertex(pose, x, y, 0.0F).setColor(r, g, b, a).setUv(0.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
        });
    }
}
