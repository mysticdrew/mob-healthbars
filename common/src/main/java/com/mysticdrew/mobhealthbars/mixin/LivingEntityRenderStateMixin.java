package com.mysticdrew.mobhealthbars.mixin;

import com.mysticdrew.mobhealthbars.render.HealthbarData;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class LivingEntityRenderStateMixin implements HealthbarData
{
    @Unique
    private boolean mobhealthbars$visible;

    @Unique
    private float mobhealthbars$fraction;

    @Unique
    private String mobhealthbars$label = "";

    @Unique
    private Component mobhealthbars$name;

    @Unique
    private boolean mobhealthbars$playerEntity;

    @Override
    public void mobhealthbars$set(boolean visible, float fraction, String label, Component name, boolean playerEntity)
    {
        this.mobhealthbars$visible = visible;
        this.mobhealthbars$fraction = fraction;
        this.mobhealthbars$label = label;
        this.mobhealthbars$name = name;
        this.mobhealthbars$playerEntity = playerEntity;
    }

    @Override
    public boolean mobhealthbars$visible()
    {
        return this.mobhealthbars$visible;
    }

    @Override
    public float mobhealthbars$fraction()
    {
        return this.mobhealthbars$fraction;
    }

    @Override
    public String mobhealthbars$label()
    {
        return this.mobhealthbars$label;
    }

    @Override
    public Component mobhealthbars$name()
    {
        return this.mobhealthbars$name;
    }

    @Override
    public boolean mobhealthbars$playerEntity()
    {
        return this.mobhealthbars$playerEntity;
    }
}
