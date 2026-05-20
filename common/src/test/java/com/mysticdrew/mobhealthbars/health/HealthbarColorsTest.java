package com.mysticdrew.mobhealthbars.health;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HealthbarColorsTest
{
    @Test
    void fullHealthIsGreen()
    {
        assertEquals(0xFF00FF00, HealthbarColors.tintFor(1.0F));
    }

    @Test
    void emptyHealthIsRed()
    {
        assertEquals(0xFFFF0000, HealthbarColors.tintFor(0.0F));
    }

    @Test
    void halfHealthIsYellow()
    {
        assertEquals(0xFFFFFF00, HealthbarColors.tintFor(0.5F));
    }

    @Test
    void quarterHealthIsOrange()
    {
        assertEquals(0xFFFF8000, HealthbarColors.tintFor(0.25F));
    }

    @Test
    void valuesAboveOneClampToGreen()
    {
        assertEquals(0xFF00FF00, HealthbarColors.tintFor(5.0F));
    }

    @Test
    void valuesBelowZeroClampToRed()
    {
        assertEquals(0xFFFF0000, HealthbarColors.tintFor(-3.0F));
    }
}
