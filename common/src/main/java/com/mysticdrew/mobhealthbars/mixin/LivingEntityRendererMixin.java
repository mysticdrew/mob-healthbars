package com.mysticdrew.mobhealthbars.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mysticdrew.mobhealthbars.render.HealthbarExtractor;
import com.mysticdrew.mobhealthbars.render.HealthbarRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin
{
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void mobhealthbars$extract(LivingEntity entity, LivingEntityRenderState state,
                                       float partialTicks, CallbackInfo ci)
    {
        HealthbarExtractor.extract(entity, state);
    }

    @Inject(method = "submit", at = @At("TAIL"))
    private void mobhealthbars$submitBar(LivingEntityRenderState state, PoseStack poseStack,
                                         SubmitNodeCollector collector, CameraRenderState camera,
                                         CallbackInfo ci)
    {
        HealthbarRenderer.submit(state, poseStack, collector, camera);
    }
}
