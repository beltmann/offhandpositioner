
package com.example.offhandpositioner.client.mixin;
import com.example.offhandpositioner.client.OffhandEditorScreen;
import com.example.offhandpositioner.client.OffhandPositionerClient;
import com.example.offhandpositioner.client.OffhandPreviewScreen;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.screens.Screen;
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

    private static boolean isEditing() {
        Screen screen = Minecraft.getInstance().gui.screen();
        return screen instanceof OffhandEditorScreen || screen instanceof OffhandPreviewScreen;
    }

    private static boolean isModEnabled() {
        return OffhandPositionerClient.CONFIG == null
                || OffhandPositionerClient.CONFIG.enabled;
    }

    private static boolean isOffhandHidden() {
        return OffhandPositionerClient.CONFIG == null
                || !OffhandPositionerClient.CONFIG.showOffhandHud;
    }

    // Resolve percentage coordinates against the current GUI-scaled screen with shared clamping.
    private static int slotX() {
        return OffhandPositionerClient.slotX(
                OffhandPositionerClient.CONFIG.x,
                Minecraft.getInstance().getWindow().getGuiScaledWidth()
        );
    }

    private static int slotY() {
        return OffhandPositionerClient.slotY(
                OffhandPositionerClient.CONFIG.y,
                Minecraft.getInstance().getWindow().getGuiScaledHeight()
        );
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
        if (isEditing()) return;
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
        if (isEditing()) return;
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
        if (isEditing()) {
            args.set(5, ItemStack.EMPTY);
            return;
        }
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
        if (isEditing()) {
            args.set(5, ItemStack.EMPTY);
            return;
        }
        if (!isModEnabled()) return;
        if (isOffhandHidden()) {
            args.set(5, ItemStack.EMPTY);
            return;
        }
        if (hasCustomX()) args.set(1, slotX());
        if (hasCustomY()) args.set(2, slotY());
    }
}
