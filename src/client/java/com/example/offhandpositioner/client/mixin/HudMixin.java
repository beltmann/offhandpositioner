
package com.example.offhandpositioner.client.mixin;
import com.example.offhandpositioner.client.OffhandPositionerClient;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Hud.class)
public abstract class HudMixin {

    private static boolean hasCustomX() {
        return OffhandPositionerClient.CONFIG != null
                && OffhandPositionerClient.CONFIG.hasCustomX();
    }

    private static boolean hasCustomY() {
        return OffhandPositionerClient.CONFIG != null
                && OffhandPositionerClient.CONFIG.hasCustomY();
    }

    private static boolean isModEnabled() {
        return OffhandPositionerClient.CONFIG == null
                || OffhandPositionerClient.CONFIG.enabled;
    }

    private static boolean isOffhandHidden() {
        return OffhandPositionerClient.CONFIG == null
                || !OffhandPositionerClient.CONFIG.showOffhandHud;
    }

    // Background extends 10 px left, 26 px right, 4 px above, and 20 px below the item origin.
    private static final int MARGIN_LEFT = 10;
    private static final int MARGIN_RIGHT = 26;
    private static final int MARGIN_TOP = 4;
    // Vanilla item Y is guiHeight - 19, leaving the background's bottom pixel clipped as in vanilla.
    private static final int MARGIN_BOTTOM = 19;

    // Resolve percentage coordinates against the current GUI-scaled screen, then clamp the
    // shared origin so both the item and the background fit on screen for either main arm.
    private static int slotX() {
        int width = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int x = (int) Math.round(OffhandPositionerClient.CONFIG.x / 100.0 * width);
        return Math.clamp(x, MARGIN_LEFT, Math.max(MARGIN_LEFT, width - MARGIN_RIGHT));
    }

    private static int slotY() {
        int height = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        int y = (int) Math.round(OffhandPositionerClient.CONFIG.y / 100.0 * height);
        return Math.clamp(y, MARGIN_TOP, Math.max(MARGIN_TOP, height - MARGIN_BOTTOM));
    }

    // Hide, move, or restore vanilla position for the left offhand background.
    @Redirect(
            method = "extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
                    ordinal = 2
            )
    )
    private void drawLeftBackground(
            GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
            int x, int y, int width, int height
    ) {
        if (isModEnabled()) {
            if (isOffhandHidden()) return;
            if (hasCustomX()) x = slotX() - 3;
            if (hasCustomY()) y = slotY() - 4;
        }
        graphics.blitSprite(pipeline, sprite, x, y, width, height);
    }

    // Hide, move, or restore vanilla position for the right offhand background.
    @Redirect(
            method = "extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
                    ordinal = 3
            )
    )
    private void drawRightBackground(
            GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
            int x, int y, int width, int height
    ) {
        if (isModEnabled()) {
            if (isOffhandHidden()) return;
            if (hasCustomX()) x = slotX() - 10;
            if (hasCustomY()) y = slotY() - 4;
        }
        graphics.blitSprite(pipeline, sprite, x, y, width, height);
    }

    // Hide, move, or restore vanilla position for the left offhand item.
    @ModifyArgs(
            method = "extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
                    ordinal = 1
            )
    )
    private void moveLeftItem(Args args) {
        if (!isModEnabled()) return;
        if (isOffhandHidden()) {
            args.set(5, ItemStack.EMPTY);
            return;
        }
        if (hasCustomX()) args.set(1, slotX());
        if (hasCustomY()) args.set(2, slotY());
    }

    // Hide, move, or restore vanilla position for the right offhand item.
    @ModifyArgs(
            method = "extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
                    ordinal = 2
            )
    )
    private void moveRightItem(Args args) {
        if (!isModEnabled()) return;
        if (isOffhandHidden()) {
            args.set(5, ItemStack.EMPTY);
            return;
        }
        if (hasCustomX()) args.set(1, slotX());
        if (hasCustomY()) args.set(2, slotY());
    }
}
