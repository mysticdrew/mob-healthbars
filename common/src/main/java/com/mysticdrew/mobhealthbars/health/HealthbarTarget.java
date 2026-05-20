package com.mysticdrew.mobhealthbars.health;

/**
 * Decides whether an entity should receive a health bar. Pure logic: callers
 * supply already-computed booleans so this class never touches Minecraft types.
 */
public final class HealthbarTarget
{
    private HealthbarTarget()
    {
    }

    /**
     * @param isMob         the entity is a Mob
     * @param isPlayer      the entity is a Player
     * @param isLocalPlayer the entity is the client's own player
     * @param isSpectator   the entity is a player in spectator mode
     * @param isInvisible   the entity is invisible to the local player
     * @param isHidden      the entity carries the hide marker
     * @return true when a health bar should be drawn
     */
    public static boolean shouldRender(boolean isMob, boolean isPlayer, boolean isLocalPlayer,
                                       boolean isSpectator, boolean isInvisible, boolean isHidden)
    {
        if (isHidden || isInvisible)
        {
            return false;
        }
        if (isLocalPlayer || isSpectator)
        {
            return false;
        }
        return isMob || isPlayer;
    }
}
