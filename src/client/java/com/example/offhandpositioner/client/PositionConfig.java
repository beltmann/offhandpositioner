package com.example.offhandpositioner.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Stores the last explicitly saved position as screen percentages. Null coordinates mean vanilla. */
public final class PositionConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("offhand-positioner.json");

    public int version = 1;
    /** Whether the mod's positioning is active; older configs default to true. */
    public boolean enabled = true;
    /** Whether the relocated offhand HUD slot is drawn; older configs default to true. */
    public boolean showOffhandHud = true;
    /** Percentage (0-100) of GUI-scaled screen width. */
    public Integer x;
    /** Percentage (0-100) of GUI-scaled screen height. */
    public Integer y;

    public boolean hasCustomX() {
        return x != null;
    }

    public boolean hasCustomY() {
        return y != null;
    }

    public boolean hasCustomPosition() {
        return hasCustomX() || hasCustomY();
    }

    public static PositionConfig load() {
        Window window = Minecraft.getInstance().getWindow();
        return window != null
                ? load(FILE, window.getGuiScaledWidth(), window.getGuiScaledHeight())
                : load(FILE, 0, 0);
    }

    public static PositionConfig load(Path file) {
        return load(file, 0, 0);
    }

    /** Migrates legacy pixel configs (version 0) once using the current GUI-scaled screen size. */
    public static PositionConfig load(Path file, int screenWidth, int screenHeight) {
        if (Files.exists(file)) {
            try {
                PositionConfig loaded = GSON.fromJson(Files.readString(file), PositionConfig.class);
                if (loaded != null) {
                    if ((loaded.x != null && loaded.x < 0) || (loaded.y != null && loaded.y < 0)) {
                        return new PositionConfig();
                    }
                    if (loaded.version < 1 && loaded.hasCustomPosition()
                            && screenWidth > 0 && screenHeight > 0) {
                        if (loaded.hasCustomX()) {
                            loaded.x = Math.clamp((int) Math.round(loaded.x * 100.0 / screenWidth), 0, 100);
                        }
                        if (loaded.hasCustomY()) {
                            loaded.y = Math.clamp((int) Math.round(loaded.y * 100.0 / screenHeight), 0, 100);
                        }
                        loaded.version = 1;
                        try {
                            loaded.save(file);
                        } catch (IOException ignored) {
                            // In-memory conversion still applies; saving can be retried later.
                        }
                    }
                    if ((loaded.x != null && loaded.x > 100) || (loaded.y != null && loaded.y > 100)) {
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
