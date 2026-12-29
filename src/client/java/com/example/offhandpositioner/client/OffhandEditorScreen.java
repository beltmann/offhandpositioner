
package com.example.offhandpositioner.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;

public final class OffhandEditorScreen extends Screen {

    private final Screen parent;

    private EditBox xInput;
    private EditBox yInput;
    private Checkbox enableCheckbox;
    private Checkbox visibilityCheckbox;
    private Button resetButton;

    private String status = "Changes are not saved until you click Save Changes.";

    public OffhandEditorScreen(Screen parent) {
        super(Component.literal("Offhand Positioner"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        PositionConfig config = OffhandPositionerClient.CONFIG;

        int center = this.width / 2;

        xInput = new EditBox(
                this.font, center - 45, 85, 90, 20,
                Component.literal("X coordinate")
        );

        yInput = new EditBox(
                this.font, center - 45, 130, 90, 20,
                Component.literal("Y coordinate")
        );

        xInput.setMaxLength(3);
        yInput.setMaxLength(3);
        xInput.setHint(Component.literal("Vanilla"));
        yInput.setHint(Component.literal("Vanilla"));

        if (config != null) {
            if (config.hasCustomX()) xInput.setValue(Integer.toString(config.x));
            if (config.hasCustomY()) yInput.setValue(Integer.toString(config.y));
        }

        addRenderableWidget(xInput);
        addRenderableWidget(yInput);

        enableCheckbox = Checkbox.builder(Component.literal("Enable Mod"), this.font)
                .pos(center - 75, 160)
                .selected(config == null || config.enabled)
                .onValueChange((checkbox, value) -> {
                    status = value ? "Mod enabled. Save to keep it." : "Mod disabled. Save to keep it.";
                    updateEnabledState();
                })
                .build();
        addRenderableWidget(enableCheckbox);

        visibilityCheckbox = Checkbox.builder(Component.literal("Show offhand HUD"), this.font)
                .pos(center - 75, 182)
                .selected(config == null || config.showOffhandHud)
                .build();
        addRenderableWidget(visibilityCheckbox);

        int buttonY = this.height - 45;

        addRenderableWidget(
                Button.builder(Component.literal("Save Changes"), button -> saveDraft())
                        .bounds(center - 105, buttonY, 100, 20)
                        .build()
        );

        resetButton = addRenderableWidget(
                Button.builder(Component.literal("Reset"), button -> {
                    xInput.setValue("");
                    yInput.setValue("");
                    status = "Reset to vanilla position. Save to keep it.";
                }).bounds(center + 5, buttonY, 100, 20)
                        .build()
        );
        updateEnabledState();
    }

    private void updateEnabledState() {
        boolean enabled = enableCheckbox.selected();
        if (!enabled) {
            xInput.setFocused(false);
            yInput.setFocused(false);
        }
        xInput.active = enabled;
        yInput.active = enabled;
        xInput.setEditable(enabled);
        yInput.setEditable(enabled);
        visibilityCheckbox.active = enabled;
        visibilityCheckbox.setAlpha(enabled ? 1.0F : 0.5F);
        resetButton.active = enabled;
    }

    private void saveDraft() {
        PositionConfig next = new PositionConfig();
        next.enabled = enableCheckbox.selected();
        next.showOffhandHud = visibilityCheckbox.selected();

        if (!next.enabled) {
            // Keep saved coordinates untouched while the mod is disabled.
            PositionConfig current = OffhandPositionerClient.CONFIG;
            if (current != null) {
                next.x = current.x;
                next.y = current.y;
            }
        } else {
            try {
                String xText = xInput.getValue().trim();
                if (!xText.isEmpty()) {
                    int x = Integer.parseInt(xText);
                    if (x < 0) {
                        status = "Coordinates cannot be negative.";
                        return;
                    }
                    if (x > 100) {
                        status = "Percentages cannot exceed 100.";
                        return;
                    }
                    next.x = x;
                }

                String yText = yInput.getValue().trim();
                if (!yText.isEmpty()) {
                    int y = Integer.parseInt(yText);
                    if (y < 0) {
                        status = "Coordinates cannot be negative.";
                        return;
                    }
                    if (y > 100) {
                        status = "Percentages cannot exceed 100.";
                        return;
                    }
                    next.y = y;
                }
            } catch (NumberFormatException exception) {
                status = "Enter valid whole numbers for X and Y.";
                return;
            }
        }

        try {
            next.save();
            OffhandPositionerClient.CONFIG = next;
            status = next.hasCustomPosition() ? "Settings saved successfully." : "Saved: vanilla position.";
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

        int center = this.width / 2;

        graphics.centeredText(
                this.font, this.title, center, 25, 0xFFFFFFFF
        );

        graphics.centeredText(
                this.font,
                "Blank = vanilla on that axis. Otherwise % of screen.",
                center, 50, 0xFFBBBBBB
        );

        graphics.centeredText(
                this.font, "X coordinate", center, 72, 0xFFFFFFFF
        );

        graphics.centeredText(
                this.font, "Y coordinate", center, 117, 0xFFFFFFFF
        );

        graphics.centeredText(
                this.font, status, center, this.height - 75, 0xFFFFFFFF
        );
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
