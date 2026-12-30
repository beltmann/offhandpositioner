
package com.example.offhandpositioner.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;

public final class OffhandEditorScreen extends Screen {

    private static final Identifier HOTBAR_OFFHAND_LEFT_SPRITE =
            Identifier.withDefaultNamespace("hud/hotbar_offhand_left");
    private static final Identifier HOTBAR_OFFHAND_RIGHT_SPRITE =
            Identifier.withDefaultNamespace("hud/hotbar_offhand_right");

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

    private static Integer parsePercentage(String text) {
        try {
            int value = Integer.parseInt(text.trim());
            return value >= 0 && value <= 100 ? value : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private void renderPreview(GuiGraphicsExtractor graphics) {
        if (this.minecraft == null) return;

        boolean enabled = enableCheckbox.selected();
        if (enabled && !visibilityCheckbox.selected()) return;

        Integer xPercent = enabled ? parsePercentage(xInput.getValue()) : null;
        Integer yPercent = enabled ? parsePercentage(yInput.getValue()) : null;

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        HumanoidArm offhandArm = this.minecraft.player == null
                ? HumanoidArm.LEFT
                : this.minecraft.player.getMainArm().getOpposite();
        boolean leftHand = offhandArm == HumanoidArm.LEFT;

        int x = xPercent != null
                ? OffhandPositionerClient.slotX(xPercent, width)
                : width / 2 + (leftHand ? -117 : 101);
        int y = yPercent != null
                ? OffhandPositionerClient.slotY(yPercent, height)
                : height - 19;

        graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                leftHand ? HOTBAR_OFFHAND_LEFT_SPRITE : HOTBAR_OFFHAND_RIGHT_SPRITE,
                x - (leftHand ? 3 : 10), y - 4, 29, 24
        );

        ItemStack previewStack = this.minecraft.player != null
                ? this.minecraft.player.getOffhandItem()
                : ItemStack.EMPTY;
        if (previewStack.isEmpty()) {
            previewStack = new ItemStack(Items.DIAMOND_SWORD);
            previewStack.set(DataComponents.DAMAGE, 40);
        }

        if (this.minecraft.player != null) {
            graphics.item(this.minecraft.player, previewStack, x, y, 1);
        } else {
            graphics.fakeItem(previewStack, x, y, 1);
        }
        graphics.itemDecorations(this.font, previewStack, x, y);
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

        renderPreview(graphics);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
