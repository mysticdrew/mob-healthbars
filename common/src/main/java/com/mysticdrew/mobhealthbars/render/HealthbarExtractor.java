package com.mysticdrew.mobhealthbars.render;

import com.mysticdrew.mobhealthbars.health.HealthbarTarget;
import com.mysticdrew.mobhealthbars.health.HealthbarText;
import com.mysticdrew.mobhealthbars.net.HiddenEntityCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/**
 * Reads a live entity and writes the health-bar data onto its render state.
 */
public final class HealthbarExtractor
{
    private HealthbarExtractor()
    {
    }

    public static void extract(LivingEntity entity, LivingEntityRenderState state)
    {
        HealthbarData data = (HealthbarData) state;

        boolean isMob = entity instanceof Mob;
        boolean isPlayer = entity instanceof Player;
        boolean isLocalPlayer = entity == Minecraft.getInstance().player;
        boolean isSpectator = entity instanceof Player player && player.isSpectator();
        boolean isInvisible = state.isInvisibleToPlayer;
        boolean isHidden = HiddenEntityCache.isHidden(entity.getId());

        boolean visible = HealthbarTarget.shouldRender(isMob, isPlayer, isLocalPlayer,
                isSpectator, isInvisible, isHidden);

        if (!visible)
        {
            data.mobhealthbars$set(false, 0.0F, "", null, isPlayer);
            return;
        }

        float maxHealth = Math.max(1.0F, entity.getMaxHealth());
        float fraction = Math.max(0.0F, Math.min(1.0F, entity.getHealth() / maxHealth));
        String label = HealthbarText.format(entity.getHealth(), entity.getMaxHealth());
        data.mobhealthbars$set(true, fraction, label, entity.getDisplayName(), isPlayer);
    }
}
