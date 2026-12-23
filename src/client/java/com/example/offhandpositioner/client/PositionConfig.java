package com.example.offhandpositioner.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Stores the last explicitly saved position. Dragging only changes the editor's draft. */
public final class PositionConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("offhand-positioner.json");

    public int x = -1;
    public int y = -1;

    public static PositionConfig load() {
        if (Files.exists(FILE)) {
            try {
                PositionConfig loaded = GSON.fromJson(Files.readString(FILE), PositionConfig.class);
                if (loaded != null) return loaded;
            } catch (Exception ignored) {
                // A malformed config falls back to defaults; saving replaces it safely.
            }
        }
        return new PositionConfig();
    }

    public void save() throws IOException {
        Files.createDirectories(FILE.getParent());
        Files.writeString(FILE, GSON.toJson(this));
    }
}
