package com.mysticdrew.mobhealthbars.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HealthbarConfigTest
{
    @Test
    void defaultsAreAllOnAndBelowName()
    {
        EntityHealthbarConfig cfg = new EntityHealthbarConfig();
        assertTrue(cfg.showName);
        assertTrue(cfg.showHealthBar);
        assertTrue(cfg.showHealthNumbers);
        assertEquals(BarPosition.BELOW_NAME, cfg.barPosition);
    }

    @Test
    void missingFileLoadsDefaultsAndWritesOne(@TempDir Path dir)
    {
        HealthbarConfig.load(dir);
        assertTrue(Files.isReadable(dir.resolve("mobhealthbars.json")));
        assertTrue(HealthbarConfig.get().mobs.showName);
    }

    @Test
    void valuesSurviveASaveLoadRoundTrip(@TempDir Path dir)
    {
        HealthbarConfig.load(dir);
        HealthbarConfig.get().mobs.showHealthNumbers = false;
        HealthbarConfig.get().players.barPosition = BarPosition.ABOVE_NAME;
        HealthbarConfig.save();

        HealthbarConfig.load(dir);
        assertFalse(HealthbarConfig.get().mobs.showHealthNumbers);
        assertEquals(BarPosition.ABOVE_NAME, HealthbarConfig.get().players.barPosition);
        assertTrue(HealthbarConfig.get().mobs.showName);
    }

    @Test
    void partialJsonKeepsDefaultsForMissingFields(@TempDir Path dir) throws IOException
    {
        Files.writeString(dir.resolve("mobhealthbars.json"),
                "{ \"mobs\": { \"showHealthBar\": false } }");
        HealthbarConfig.load(dir);
        assertFalse(HealthbarConfig.get().mobs.showHealthBar);
        assertTrue(HealthbarConfig.get().mobs.showName);
        assertEquals(BarPosition.BELOW_NAME, HealthbarConfig.get().mobs.barPosition);
        assertTrue(HealthbarConfig.get().players.showName);
    }
}
