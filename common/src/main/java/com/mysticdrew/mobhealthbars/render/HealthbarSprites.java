package com.mysticdrew.mobhealthbars.render;

import com.mysticdrew.mobhealthbars.Constants;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/**
 * Texture locations and render type for the health bar. The textures live in
 * the mod namespace, so resource packs can override them.
 */
public final class HealthbarSprites
{
    public static final Identifier BORDER = Identifier.fromNamespaceAndPath(
            Constants.MOD_ID, "textures/healthbar/border.png");

    public static final Identifier FILL = Identifier.fromNamespaceAndPath(
            Constants.MOD_ID, "textures/healthbar/fill.png");

    private HealthbarSprites()
    {
    }

    /**
     * Render type for an in-world, billboard-friendly, depth-tested textured quad.
     */
    public static RenderType barRenderType(Identifier texture)
    {
        return RenderTypes.entityTranslucentCullItemTarget(texture);
    }
}
