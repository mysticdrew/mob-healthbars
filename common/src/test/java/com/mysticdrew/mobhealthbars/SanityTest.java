package com.mysticdrew.mobhealthbars;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SanityTest
{
    @Test
    void modIdIsSet()
    {
        assertEquals("mobhealthbars", Constants.MOD_ID);
    }
}
