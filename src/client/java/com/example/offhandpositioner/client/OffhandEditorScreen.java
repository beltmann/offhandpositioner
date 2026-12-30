
package com.example.offhandpositioner.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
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
    private static ItemStack previewItem;

    private final Screen parent;
    private final PositionConfig draft = new PositionConfig();

    private Button hudButton;
    private int panelLeft;
    private int panelRight;
    private int xTextY;
    private int yTextY;
    private int enableTextY;
    private int hudTextY;
    private boolean hideMenu;
    private boolean draggingSlot;
    private double grabOffsetX;
    private double grabOffsetY;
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

    /** Returns [startX, width0, width1, ..., gap] for centred buttons that shrink on narrow screens. */
    static int[] layoutButtons(int screenWidth, int margin, int maxGap, int... preferred) {
        int available = Math.max(preferred.length * 20, screenWidth - 2 * margin);
        int gap = Math.max(2, Math.min(maxGap, available / (preferred.length * 5)));
        int usable = available - gap * (preferred.length - 1);
        int totalPref = 0;
        for (int w : preferred) totalPref += w;

        int[] widths = new int[preferred.length];
        int assigned = 0;
        for (int i = 0; i < preferred.length; i++) {
            widths[i] = i == preferred.length - 1
                    ? Math.max(16, usable - assigned)
                    : Math.max(20, Math.round(preferred[i] * (float) usable / totalPref));
            assigned += widths[i];
        }

        int total = assigned + gap * (preferred.length - 1);
        int[] result = new int[preferred.length + 2];
        result[0] = (screenWidth - total) / 2;
        System.arraycopy(widths, 0, result, 1, widths.length);
        result[result.length - 1] = gap;
        return result;
    }

    @Override
    protected void init() {
        super.init();
        if (hideMenu) return;

        int margin = 6;
        int rowHeight = 20;
        int panelWidth = Math.min(this.width - 2 * margin, 360);
        panelLeft = (this.width - panelWidth) / 2;
        panelRight = panelLeft + panelWidth;
        int controlWidth = Math.min(120, Math.max(60, panelWidth / 2));
        int controlX = panelRight - controlWidth;

        int dividerY = Math.max(20, Math.min(34, this.height / 5));
        int top = dividerY + 10;
        int bottomY = this.height - rowHeight - 6;
        int rowStep = Math.clamp((bottomY - top - 8) / 4, rowHeight, 28);

        xTextY = top + 3;
        yTextY = top + rowStep + 3;
        enableTextY = top + rowStep * 2 + 3;
        hudTextY = top + rowStep * 3 + 3;

        addRenderableWidget(yesNoButton(() -> draft.enabled, value -> draft.enabled = value,
                controlX, top + rowStep * 2, controlWidth));

        hudButton = yesNoButton(() -> draft.showOffhandHud, value -> draft.showOffhandHud = value,
                controlX, top + rowStep * 3, controlWidth);
        addRenderableWidget(hudButton);

        int[] row = layoutButtons(this.width, margin, 8, 100, 80, 100, 100);
        int x = row[0];
        int gap = row[row.length - 1];
        addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> onClose())
                .bounds(x, bottomY, row[1], rowHeight)
                .build());
        x += row[1] + gap;

        addRenderableWidget(Button.builder(Component.literal("Revert"), button -> resetDraft())
                .bounds(x, bottomY, row[2], rowHeight)
                .build());
        x += row[2] + gap;

        addRenderableWidget(Button.builder(Component.literal("Hide Menu"),
                        button -> setHideMenu(true))
                .bounds(x, bottomY, row[3], rowHeight)
                .build());
        x += row[3] + gap;

        addRenderableWidget(Button.builder(Component.literal("Save Changes"), button -> saveDraft())
                .bounds(x, bottomY, row[4], rowHeight)
                .build());

        updateEnabledState();
    }

    private void resetDraft() {
        PositionConfig saved = OffhandPositionerClient.CONFIG;
        draft.x = saved != null ? saved.x : null;
        draft.y = saved != null ? saved.y : null;
        draft.enabled = saved == null || saved.enabled;
        draft.showOffhandHud = saved == null || saved.showOffhandHud;
        status = "";
        rebuildWidgets();
    }

    private void setHideMenu(boolean hidden) {
        hideMenu = hidden;
        draggingSlot = false;
        rebuildWidgets();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubledClick) {
        if (!hideMenu) return super.mouseClicked(event, doubledClick);

        if (event.button() != 0 || !draft.enabled || !draft.showOffhandHud) {
            setHideMenu(false);
            return true;
        }

        boolean leftHand = isLeftHand();
        int[] origin = previewOrigin(draft, this.width, this.height, leftHand);
        int bgX = origin[0] - (leftHand ? 3 : 10);
        int bgY = origin[1] - 4;

        if (event.x() >= bgX && event.x() <= bgX + 29 && event.y() >= bgY && event.y() <= bgY + 24) {
            draggingSlot = true;
            grabOffsetX = event.x() - origin[0];
            grabOffsetY = event.y() - origin[1];
            return true;
        }
        setHideMenu(false);
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (hideMenu && draggingSlot) {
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
        if (hideMenu && draggingSlot) {
            draggingSlot = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (hideMenu && event.key() == InputConstants.KEY_ESCAPE) {
            setHideMenu(false);
            return true;
        }
        return super.keyPressed(event);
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
        hudButton.active = draft.enabled;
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

    private static ItemStack getPreviewItem() {
        if (previewItem == null) previewItem = createPreviewItem();
        return previewItem;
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
        if (previewStack.isEmpty()) previewStack = getPreviewItem();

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
        if (hideMenu) {
            graphics.centeredText(this.font, "Click anywhere or press Esc to return",
                    this.width / 2, 8, 0xFFFFFFFF);
            String xText = draft.x != null ? draft.x + "%" : "Vanilla";
            String yText = draft.y != null ? draft.y + "%" : "Vanilla";
            graphics.centeredText(this.font, "X: " + xText + "   Y: " + yText,
                    this.width / 2, 24, 0xFFBBBBBB);
            return;
        }

        int center = this.width / 2;
        int dividerY = Math.max(20, Math.min(34, this.height / 5));

        graphics.centeredText(this.font, this.title, center, Math.max(4, dividerY - 19), 0xFFFFFFFF);
        graphics.fill(RenderPipelines.GUI, 0, dividerY, this.width, dividerY + 1, 0x55FFFFFF);

        String xText = draft.x != null ? draft.x + "%" : "Vanilla";
        String yText = draft.y != null ? draft.y + "%" : "Vanilla";
        graphics.text(this.font, "X Position", panelLeft, xTextY, 0xFFFFFFFF);
        graphics.text(this.font, xText, panelRight - this.font.width(xText), xTextY, 0xFFBBBBBB);
        graphics.text(this.font, "Y Position", panelLeft, yTextY, 0xFFFFFFFF);
        graphics.text(this.font, yText, panelRight - this.font.width(yText), yTextY, 0xFFBBBBBB);
        graphics.text(this.font, "Enable Mod", panelLeft, enableTextY, 0xFFFFFFFF);
        graphics.text(this.font, "Show Offhand HUD", panelLeft, hudTextY, 0xFFFFFFFF);

        if (!status.isEmpty()) {
            graphics.centeredText(this.font, status, center, this.height - 50, 0xFFFF5555);
        }
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
