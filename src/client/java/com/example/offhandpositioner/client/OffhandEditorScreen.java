
package com.example.offhandpositioner.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;

public final class OffhandEditorScreen extends Screen {

    private final Screen parent;

    private EditBox xInput;
    private EditBox yInput;

    private String status = "Changes are not saved until you click Save Changes.";

    public OffhandEditorScreen(Screen parent) {
        super(Component.literal("Offhand Positioner"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        PositionConfig config = OffhandPositionerClient.CONFIG;

        int x = config.x < 0 ? 8 : config.x;
        int y = config.y < 0 ? 8 : config.y;

        int center = this.width / 2;

        xInput = new EditBox(
                this.font, center - 45, 85, 90, 20,
                Component.literal("X coordinate")
        );

        yInput = new EditBox(
                this.font, center - 45, 130, 90, 20,
                Component.literal("Y coordinate")
        );

        xInput.setMaxLength(7);
        yInput.setMaxLength(7);

        xInput.setValue(Integer.toString(x));
        yInput.setValue(Integer.toString(y));

        addRenderableWidget(xInput);
        addRenderableWidget(yInput);

        int buttonY = this.height - 45;

        addRenderableWidget(
                Button.builder(Component.literal("Save Changes"), button -> saveDraft())
                        .bounds(center - 105, buttonY, 100, 20)
                        .build()
        );

        addRenderableWidget(
                Button.builder(Component.literal("Reset"), button -> {
                    xInput.setValue("8");
                    yInput.setValue("8");
                    status = "Reset to defaults. Save to keep them.";
                }).bounds(center + 5, buttonY, 100, 20)
                        .build()
        );
    }

    private void saveDraft() {
        try {
            int x = Integer.parseInt(xInput.getValue());
            int y = Integer.parseInt(yInput.getValue());

            if (x < 0 || y < 0) {
                status = "Coordinates cannot be negative.";
                return;
            }

            PositionConfig next = new PositionConfig();
            next.x = x;
            next.y = y;

            next.save();

            OffhandPositionerClient.CONFIG = next;
            status = "Settings saved successfully.";

        } catch (NumberFormatException exception) {
            status = "Enter valid whole numbers for X and Y.";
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
                "Position is measured from the top-left corner.",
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
