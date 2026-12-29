package com.example.offhandpositioner.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Stores the last explicitly saved position. Null coordinates mean the vanilla position. */
public final class PositionConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("offhand-positioner.json");

    public Integer x;
    public Integer y;

    public boolean hasCustomPosition() {
        return x != null && y != null;
    }

    public static PositionConfig load() {
        if (Files.exists(FILE)) {
            try {
                PositionConfig loaded = GSON.fromJson(Files.readString(FILE), PositionConfig.class);
                if (loaded != null) {
                    if ((loaded.x != null && loaded.x < 0) || (loaded.y != null && loaded.y < 0)) {
                        return new PositionConfig();
                    }
                    if (loaded.hasCustomPosition()) return loaded;
                }
            } catch (Exception ignored) {
                // A malformed config falls back to vanilla; saving replaces it safely.
            }
        }
        return new PositionConfig();
    }

    public void save() throws IOException {
        Files.createDirectories(FILE.getParent());
        Files.writeString(FILE, GSON.toJson(this));
    }
}
