package com.example.offhandpositioner.client;

import net.fabricmc.api.ClientModInitializer;

public final class OffhandPositionerClient implements ClientModInitializer {
    public static PositionConfig CONFIG;

    // Background extends 10 px left, 26 px right, 4 px above, and 20 px below the item origin.
    public static final int MARGIN_LEFT = 10;
    public static final int MARGIN_RIGHT = 26;
    public static final int MARGIN_TOP = 4;
    // Vanilla item Y is guiHeight - 19, leaving the background's bottom pixel clipped as in vanilla.
    public static final int MARGIN_BOTTOM = 19;

    @Override
    public void onInitializeClient() {
        CONFIG = PositionConfig.load();
    }

    /** Resolves a screen percentage to GUI-scaled pixels, clamped so the full slot stays visible. */
    public static int slotX(int xPercent, int width) {
        int x = (int) Math.round(xPercent / 100.0 * width);
        return Math.clamp(x, MARGIN_LEFT, Math.max(MARGIN_LEFT, width - MARGIN_RIGHT));
    }

    public static int slotY(int yPercent, int height) {
        int y = (int) Math.round(yPercent / 100.0 * height);
        return Math.clamp(y, MARGIN_TOP, Math.max(MARGIN_TOP, height - MARGIN_BOTTOM));
    }
}
