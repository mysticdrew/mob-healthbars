package com.mysticdrew.mobhealthbars.net;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class HiddenEntityCacheTest
{
    @AfterEach
    void reset()
    {
        HiddenEntityCache.clear();
    }

    @Test
    void unknownEntityIsNotHidden()
    {
        assertFalse(HiddenEntityCache.isHidden(7));
    }

    @Test
    void setHiddenTrueIsReported()
    {
        HiddenEntityCache.set(7, true);
        assertTrue(HiddenEntityCache.isHidden(7));
    }

    @Test
    void setHiddenFalseIsReported()
    {
        HiddenEntityCache.set(7, false);
        assertFalse(HiddenEntityCache.isHidden(7));
    }

    @Test
    void setOverwritesPreviousValue()
    {
        HiddenEntityCache.set(7, true);
        HiddenEntityCache.set(7, false);
        assertFalse(HiddenEntityCache.isHidden(7));
    }

    @Test
    void clearRemovesAllEntries()
    {
        HiddenEntityCache.set(7, true);
        HiddenEntityCache.clear();
        assertFalse(HiddenEntityCache.isHidden(7));
    }
}
