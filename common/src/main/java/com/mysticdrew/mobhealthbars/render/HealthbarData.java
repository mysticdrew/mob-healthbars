package com.mysticdrew.mobhealthbars.render;

import net.minecraft.network.chat.Component;

/**
 * Extra data carried on a LivingEntityRenderState so the renderer can draw the
 * bar without touching the entity. A mixin implements this on the render state.
 */
public interface HealthbarData
{
    void mobhealthbars$set(boolean visible, float fraction, String label, Component name, boolean playerEntity);

    boolean mobhealthbars$visible();

    float mobhealthbars$fraction();

    String mobhealthbars$label();

    Component mobhealthbars$name();

    boolean mobhealthbars$playerEntity();
}
