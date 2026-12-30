package com.example.offhandpositioner.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

/** Full-screen draggable preview of the temporary offhand position over the unobstructed world. */
public final class OffhandPreviewScreen extends Screen {

    private final Screen parent;
    private final PositionConfig draft;

    private boolean draggingSlot;
    private double grabOffsetX;
    private double grabOffsetY;

    public OffhandPreviewScreen(Screen parent, PositionConfig draft) {
        super(Component.literal("Offhand Positioner Preview"));
        this.parent = parent;
        this.draft = draft;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.literal("Back"), button -> onClose())
                .bounds((this.width - 100) / 2, this.height - 32, 100, 20)
                .build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // Dim the world so the Edit GUI screen reads clearly as a menu while keeping it visible.
        graphics.fill(RenderPipelines.GUI, 0, 0, this.width, this.height, 0x60000000);
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        OffhandEditorScreen.renderPreview(graphics, draft);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        String xText = draft.x != null ? draft.x + "%" : "Vanilla";
        String yText = draft.y != null ? draft.y + "%" : "Vanilla";
        graphics.centeredText(this.font, "X: " + xText + "   Y: " + yText, this.width / 2, 10, 0xFFFFFFFF);
        graphics.centeredText(this.font, "Drag the offhand slot to reposition", this.width / 2, 24, 0xFFBBBBBB);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubledClick) {
        if (super.mouseClicked(event, doubledClick)) return true;
        if (event.button() != 0 || !draft.enabled || !draft.showOffhandHud) return false;

        boolean leftHand = OffhandEditorScreen.isLeftHand();
        int[] origin = OffhandEditorScreen.previewOrigin(draft, this.width, this.height, leftHand);
        int bgX = origin[0] - (leftHand ? 3 : 10);
        int bgY = origin[1] - 4;

        if (event.x() >= bgX && event.x() <= bgX + 29 && event.y() >= bgY && event.y() <= bgY + 24) {
            draggingSlot = true;
            grabOffsetX = event.x() - origin[0];
            grabOffsetY = event.y() - origin[1];
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggingSlot) {
            int x = (int) Math.round(event.x() - grabOffsetX);
            int y = (int) Math.round(event.y() - grabOffsetY);
            draft.x = Math.clamp((int) Math.round(x / (double) this.width * 100.0), 0, 100);
            draft.y = Math.clamp((int) Math.round(y / (double) this.height * 100.0), 0, 100);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingSlot) {
            draggingSlot = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
