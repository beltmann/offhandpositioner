
package com.example.offhandpositioner.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class OffhandEditorScreen extends Screen {

    private static final Identifier HOTBAR_OFFHAND_LEFT_SPRITE =
            Identifier.withDefaultNamespace("hud/hotbar_offhand_left");
    private static final Identifier HOTBAR_OFFHAND_RIGHT_SPRITE =
            Identifier.withDefaultNamespace("hud/hotbar_offhand_right");
    private static final ItemStack PREVIEW_ITEM = createPreviewItem();

    private final Screen parent;
    private final PositionConfig draft = new PositionConfig();

    private PositionSlider xSlider;
    private PositionSlider ySlider;
    private Button xResetButton;
    private Button yResetButton;
    private Button hudButton;
    private String status = "";

    public OffhandEditorScreen(Screen parent) {
        super(Component.literal("Offhand Positioner"));
        this.parent = parent;
        PositionConfig saved = OffhandPositionerClient.CONFIG;
        if (saved != null) {
            draft.x = saved.x;
            draft.y = saved.y;
            draft.enabled = saved.enabled;
            draft.showOffhandHud = saved.showOffhandHud;
        }
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    @Override
    protected void init() {
        super.init();

        int panelWidth = Math.min(this.width - 20, 360);
        int left = (this.width - panelWidth) / 2;
        int right = left + panelWidth;
        int resetWidth = 48;
        int controlWidth = Math.min(120, panelWidth / 2);
        int controlX = right - resetWidth - 4 - controlWidth;
        int resetX = right - resetWidth;

        int rowHeight = 20;
        int xRow = 56;
        int yRow = 84;
        int enableRow = 112;
        int hudRow = 140;

        xSlider = addRenderableWidget(new PositionSlider(controlX, xRow, controlWidth, true));
        xResetButton = addRenderableWidget(Button.builder(Component.literal("Reset"), button -> {
            xSlider.resetToVanilla();
        }).bounds(resetX, xRow, resetWidth, rowHeight).build());

        ySlider = addRenderableWidget(new PositionSlider(controlX, yRow, controlWidth, false));
        yResetButton = addRenderableWidget(Button.builder(Component.literal("Reset"), button -> {
            ySlider.resetToVanilla();
        }).bounds(resetX, yRow, resetWidth, rowHeight).build());

        addRenderableWidget(yesNoButton(() -> draft.enabled, value -> draft.enabled = value,
                controlX, enableRow, controlWidth));

        hudButton = yesNoButton(() -> draft.showOffhandHud, value -> draft.showOffhandHud = value,
                controlX, hudRow, controlWidth);
        addRenderableWidget(hudButton);

        int bottomY = this.height - 32;
        addRenderableWidget(Button.builder(Component.literal("Edit GUI"),
                        button -> this.minecraft.gui.setScreen(new OffhandPreviewScreen(this, draft)))
                .bounds((this.width - 120) / 2, bottomY - 32, 120, rowHeight)
                .build());

        addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> onClose())
                .bounds(left, bottomY, 100, rowHeight)
                .build());

        addRenderableWidget(Button.builder(Component.literal("Save Changes"), button -> saveDraft())
                .bounds(right - 100, bottomY, 100, rowHeight)
                .build());

        updateEnabledState();
    }

    private Button yesNoButton(BooleanSupplier getter, Consumer<Boolean> setter, int x, int y, int width) {
        return Button.builder(yesNo(getter.getAsBoolean()), button -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            button.setMessage(yesNo(next));
            updateEnabledState();
        }).bounds(x, y, width, 20).build();
    }

    private static Component yesNo(boolean value) {
        return Component.literal(value ? "Yes" : "No")
                .withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    private void updateEnabledState() {
        boolean enabled = draft.enabled;
        xSlider.active = enabled;
        ySlider.active = enabled;
        xResetButton.active = enabled;
        yResetButton.active = enabled;
        hudButton.active = enabled;
    }

    private void saveDraft() {
        try {
            draft.save();
            OffhandPositionerClient.CONFIG = draft;
            onClose();
        } catch (IOException exception) {
            status = "Could not save: " + exception.getMessage();
        }
    }

    private final class PositionSlider extends AbstractSliderButton {
        private final boolean xAxis;

        PositionSlider(int x, int y, int width, boolean xAxis) {
            super(x, y, width, DEFAULT_HEIGHT, Component.empty(), 0.0);
            this.xAxis = xAxis;
            Integer value = xAxis ? draft.x : draft.y;
            this.value = value != null ? value / 100.0 : 0.0;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            Integer value = xAxis ? draft.x : draft.y;
            this.setMessage(Component.literal(value != null ? value + "%" : "Vanilla"));
        }

        @Override
        protected void applyValue() {
            int percent = (int) Math.round(this.value * 100.0);
            if (xAxis) draft.x = percent;
            else draft.y = percent;
        }

        void resetToVanilla() {
            if (xAxis) draft.x = null;
            else draft.y = null;
            this.value = 0.0;
            updateMessage();
        }
    }

    private static ItemStack createPreviewItem() {
        ItemStack stack = new ItemStack(Items.DIAMOND_SWORD);
        stack.set(DataComponents.DAMAGE, 40);
        return stack;
    }

    static boolean isLeftHand() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.player == null) return true;
        return minecraft.player.getMainArm().getOpposite() == HumanoidArm.LEFT;
    }

    /** Item origin for the temporary settings, using the same percentage and clamping math as gameplay. */
    static int[] previewOrigin(PositionConfig draft, int width, int height, boolean leftHand) {
        Integer xPercent = draft.enabled ? draft.x : null;
        Integer yPercent = draft.enabled ? draft.y : null;

        int x = xPercent != null
                ? OffhandPositionerClient.slotX(xPercent, width)
                : width / 2 + (leftHand ? -117 : 101);
        int y = yPercent != null
                ? OffhandPositionerClient.slotY(yPercent, height)
                : height - 19;
        return new int[] { x, y };
    }

    /** Renders the offhand slot over the full GUI from temporary settings, using gameplay math. */
    static void renderPreview(GuiGraphicsExtractor graphics, PositionConfig draft) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || draft == null) return;
        if (draft.enabled && !draft.showOffhandHud) return;

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        boolean leftHand = isLeftHand();
        int[] origin = previewOrigin(draft, width, height, leftHand);
        int x = origin[0];
        int y = origin[1];

        graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                leftHand ? HOTBAR_OFFHAND_LEFT_SPRITE : HOTBAR_OFFHAND_RIGHT_SPRITE,
                x - (leftHand ? 3 : 10), y - 4, 29, 24
        );

        ItemStack previewStack = minecraft.player != null
                ? minecraft.player.getOffhandItem()
                : ItemStack.EMPTY;
        if (previewStack.isEmpty()) previewStack = PREVIEW_ITEM;

        if (minecraft.player != null) {
            graphics.item(minecraft.player, previewStack, x, y, 1);
        } else {
            graphics.fakeItem(previewStack, x, y, 1);
        }
        graphics.itemDecorations(minecraft.font, previewStack, x, y);
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        // Draw the preview behind widgets so it never covers buttons or labels.
        renderPreview(graphics, draft);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int center = this.width / 2;
        int left = (this.width - Math.min(this.width - 20, 360)) / 2;
        int top = 56;

        graphics.centeredText(this.font, this.title, center, 15, 0xFFFFFFFF);
        graphics.fill(RenderPipelines.GUI, 0, 40, this.width, 41, 0x55FFFFFF);

        graphics.text(this.font, "X Position", left, top + 5, 0xFFFFFFFF);
        graphics.text(this.font, "Y Position", left, top + 33, 0xFFFFFFFF);
        graphics.text(this.font, "Enable Mod", left, top + 61, 0xFFFFFFFF);
        graphics.text(this.font, "Show Offhand HUD", left, top + 89, 0xFFFFFFFF);

        if (!status.isEmpty()) {
            graphics.centeredText(this.font, status, center, this.height - 84, 0xFFFF5555);
        }
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
