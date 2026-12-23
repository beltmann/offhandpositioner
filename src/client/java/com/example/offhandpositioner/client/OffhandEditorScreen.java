
package com.example.offhandpositioner.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;

/** Mod Menu's sole configuration screen. The rectangle is a draggable slot preview. */
public final class OffhandEditorScreen extends Screen {
    private static final int SLOT = 22;

    private final Screen parent;

    private int draftX;
    private int draftY;

    private boolean dragging;
    private int grabX;
    private int grabY;

    private String status = "Drag the slot preview, then click Save Changes.";

    public OffhandEditorScreen(Screen parent) {
        super(Component.literal("Offhand Positioner"));

        this.parent = parent;

        PositionConfig config = OffhandPositionerClient.CONFIG;

        this.draftX = config.x < 0 ? 8 : config.x;
        this.draftY = config.y < 0 ? 8 : config.y;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int y = this.height - 52;

        addRenderableWidget(
                Button.builder(Component.literal("Save Changes"), button -> saveDraft())
                        .bounds(center - 105, y, 100, 20)
                        .build()
        );

        addRenderableWidget(
                Button.builder(Component.literal("Reset"), button -> {
                    draftX = 8;
                    draftY = 8;
                    status = "Preview reset. Click Save Changes to keep it.";
                })
                        .bounds(center + 5, y, 100, 20)
                        .build()
        );
    }

    private void saveDraft() {
        PositionConfig next = new PositionConfig();

        next.x = draftX;
        next.y = draftY;

        try {
            next.save();
            OffhandPositionerClient.CONFIG = next;
            status = "Saved.";
        } catch (IOException exception) {
            status = "Could not save: " + exception.getMessage();
        }
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.centeredText(
                this.font, this.title,
                this.width / 2, 24, 0xFFFFFFFF
        );

        graphics.centeredText(
                this.font,
                "Drag the preview to choose its screen position",
                this.width / 2, 48, 0xFFBBBBBB
        );

        graphics.fill(
                draftX, draftY,
                draftX + SLOT, draftY + SLOT,
                0xFF555555
        );

        graphics.fill(
                draftX + 1, draftY + 1,
                draftX + SLOT - 1, draftY + SLOT - 1,
                0xFF242424
        );

        graphics.fill(
                draftX + 2, draftY + 2,
                draftX + SLOT - 2, draftY + SLOT - 2,
                0xFF777777
        );

        graphics.centeredText(
                this.font, "OFF",
                draftX + SLOT / 2, draftY + 7,
                0xFFFFFFFF
        );

        graphics.centeredText(
                this.font, status,
                this.width / 2, this.height - 72,
                0xFFFFFFFF
        );

        graphics.centeredText(
                this.font,
                "Preview only — live HUD relocation is not wired yet",
                this.width / 2, this.height - 88,
                0xFFFFCC55
        );
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();

        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT
                && insideSlot(mouseX, mouseY)) {

            dragging = true;

            grabX = (int) mouseX - draftX;
            grabY = (int) mouseY - draftY;

            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent event,
            double dragX,
            double dragY
    ) {
        if (dragging && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            draftX = clamp(
                    (int) event.x() - grabX,
                    0,
                    this.width - SLOT
            );

            draftY = clamp(
                    (int) event.y() - grabY,
                    0,
                    this.height - SLOT
            );

            return true;
        }

        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && dragging) {
            dragging = false;
            return true;
        }

        return super.mouseReleased(event);
    }

    private boolean insideSlot(double x, double y) {
        return x >= draftX
                && x <= draftX + SLOT
                && y >= draftY
                && y <= draftY + SLOT;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
