package com.mysticdrew.mobhealthbars.health;

/**
 * Formats the numeric health label shown on the bar.
 */
public final class HealthbarText
{
    private HealthbarText()
    {
    }

    /**
     * @param health    current health, may be fractional
     * @param maxHealth maximum health, may be fractional
     * @return a label such as "14 / 20"
     */
    public static String format(float health, float maxHealth)
    {
        int current = Math.max(0, (int) Math.ceil(health));
        int max = Math.max(0, (int) Math.ceil(maxHealth));
        return current + " / " + max;
    }
}
