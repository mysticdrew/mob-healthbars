package com.mysticdrew.mobhealthbars.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mysticdrew.mobhealthbars.Constants;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Mod configuration: independent display options for mobs and players,
 * persisted as JSON. One in-memory instance, read by the renderer each frame.
 */
public final class HealthbarConfig
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "mobhealthbars.json";

    private static HealthbarConfig instance = new HealthbarConfig();
    private static Path file;

    public EntityHealthbarConfig mobs = new EntityHealthbarConfig();
    public EntityHealthbarConfig players = new EntityHealthbarConfig();

    public static HealthbarConfig get()
    {
        return instance;
    }

    /**
     * Loads the config from configDir/mobhealthbars.json, falling back to
     * defaults if the file is absent or unreadable, and always writes the
     * file back so it exists with the current values.
     */
    public static void load(Path configDir)
    {
        file = configDir.resolve(FILE_NAME);
        HealthbarConfig loaded = null;
        if (Files.isReadable(file))
        {
            try
            {
                loaded = GSON.fromJson(Files.readString(file), HealthbarConfig.class);
            }
            catch (Exception e)
            {
                Constants.LOG.warn("Could not read {}, using defaults", file, e);
            }
        }
        instance = loaded != null ? loaded.withDefaults() : new HealthbarConfig();
        save();
    }

    /**
     * Writes the current config to disk. Does nothing if load() was never
     * called (no path known).
     */
    public static void save()
    {
        if (file == null)
        {
            return;
        }
        try
        {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(instance));
        }
        catch (IOException e)
        {
            Constants.LOG.warn("Could not write {}", file, e);
        }
    }

    /**
     * Replaces any null group or null enum left by a partial or malformed
     * JSON file with a default, so the rest of the mod never sees a null.
     */
    private HealthbarConfig withDefaults()
    {
        if (this.mobs == null)
        {
            this.mobs = new EntityHealthbarConfig();
        }
        if (this.players == null)
        {
            this.players = new EntityHealthbarConfig();
        }
        if (this.mobs.barPosition == null)
        {
            this.mobs.barPosition = BarPosition.BELOW_NAME;
        }
        if (this.players.barPosition == null)
        {
            this.players.barPosition = BarPosition.BELOW_NAME;
        }
        return this;
    }
}
