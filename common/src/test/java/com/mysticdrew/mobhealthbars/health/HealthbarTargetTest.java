package com.mysticdrew.mobhealthbars.health;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HealthbarTargetTest
{
    @Test
    void ordinaryMobGetsABar()
    {
        assertTrue(HealthbarTarget.shouldRender(true, false, false, false, false, false));
    }

    @Test
    void otherPlayerGetsABar()
    {
        assertTrue(HealthbarTarget.shouldRender(false, true, false, false, false, false));
    }

    @Test
    void localPlayerGetsNoBar()
    {
        assertFalse(HealthbarTarget.shouldRender(false, true, true, false, false, false));
    }

    @Test
    void spectatorGetsNoBar()
    {
        assertFalse(HealthbarTarget.shouldRender(false, true, false, true, false, false));
    }

    @Test
    void invisibleEntityGetsNoBar()
    {
        assertFalse(HealthbarTarget.shouldRender(true, false, false, false, true, false));
    }

    @Test
    void hiddenEntityGetsNoBar()
    {
        assertFalse(HealthbarTarget.shouldRender(true, false, false, false, false, true));
    }

    @Test
    void nonMobNonPlayerGetsNoBar()
    {
        assertFalse(HealthbarTarget.shouldRender(false, false, false, false, false, false));
    }
}
