package com.example.offhandpositioner.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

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
        return load(FILE);
    }

    public static PositionConfig load(Path file) {
        if (Files.exists(file)) {
            try {
                PositionConfig loaded = GSON.fromJson(Files.readString(file), PositionConfig.class);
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
        save(FILE);
    }

    public void save(Path file) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, "offhand-positioner-", ".tmp");
        try {
            Files.writeString(temp, GSON.toJson(this));
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
