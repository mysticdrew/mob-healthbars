package com.mysticdrew.mobhealthbars.health;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HealthbarTextTest
{
    @Test
    void fullHealthFormatsExactly()
    {
        assertEquals("20 / 20", HealthbarText.format(20.0F, 20.0F));
    }

    @Test
    void fractionalHealthRoundsUp()
    {
        assertEquals("14 / 20", HealthbarText.format(13.5F, 20.0F));
    }

    @Test
    void tinyHealthShowsAtLeastOne()
    {
        assertEquals("1 / 20", HealthbarText.format(0.1F, 20.0F));
    }

    @Test
    void zeroHealthShowsZero()
    {
        assertEquals("0 / 20", HealthbarText.format(0.0F, 20.0F));
    }

    @Test
    void negativeHealthClampsToZero()
    {
        assertEquals("0 / 20", HealthbarText.format(-5.0F, 20.0F));
    }
}
