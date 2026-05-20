package com.mysticdrew.mobhealthbars.health;

/**
 * Maps a health fraction to a packed ARGB tint color. Green at full health,
 * yellow at half, red at empty.
 */
public final class HealthbarColors
{
    private HealthbarColors()
    {
    }

    /**
     * @param fraction health fraction, clamped to the range 0.0 to 1.0
     * @return packed ARGB color, fully opaque
     */
    public static int tintFor(float fraction)
    {
        float clamped = Math.max(0.0F, Math.min(1.0F, fraction));
        int red;
        int green;
        if (clamped < 0.5F)
        {
            red = 255;
            green = Math.round(clamped * 2.0F * 255.0F);
        }
        else
        {
            red = Math.round((1.0F - clamped) * 2.0F * 255.0F);
            green = 255;
        }
        return 0xFF000000 | (red << 16) | (green << 8);
    }
}
