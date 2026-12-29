
package com.example.offhandpositioner.client.mixin;
import com.example.offhandpositioner.client.OffhandPositionerClient;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Hud.class)
public abstract class HudMixin {

    private static boolean hasCustomPosition() {
        return OffhandPositionerClient.CONFIG != null
                && OffhandPositionerClient.CONFIG.hasCustomPosition();
    }

    // Keep the 16x16 item inside the GUI-scaled screen; background offsets use the same clamped origin.
    private static int clampedX() {
        int max = Math.max(0, Minecraft.getInstance().getWindow().getGuiScaledWidth() - 16);
        return Math.clamp(OffhandPositionerClient.CONFIG.x, 0, max);
    }

    private static int clampedY() {
        int max = Math.max(0, Minecraft.getInstance().getWindow().getGuiScaledHeight() - 16);
        return Math.clamp(OffhandPositionerClient.CONFIG.y, 0, max);
    }

    // Move the left offhand background.
    @ModifyArgs(
            method = "extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
                    ordinal = 2
            )
    )
    private void moveLeftBackground(Args args) {
        if (!hasCustomPosition()) return;
        args.set(2, clampedX() - 3);
        args.set(3, clampedY() - 4);
    }

    // Move the right offhand background.
    @ModifyArgs(
            method = "extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
                    ordinal = 3
            )
    )
    private void moveRightBackground(Args args) {
        if (!hasCustomPosition()) return;
        args.set(2, clampedX() - 10);
        args.set(3, clampedY() - 4);
    }

    // Move the left offhand item.
    @ModifyArgs(
            method = "extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
                    ordinal = 1
            )
    )
    private void moveLeftItem(Args args) {
        if (!hasCustomPosition()) return;
        args.set(1, clampedX());
        args.set(2, clampedY());
    }

    // Move the right offhand item.
    @ModifyArgs(
            method = "extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
                    ordinal = 2
            )
    )
    private void moveRightItem(Args args) {
        if (!hasCustomPosition()) return;
        args.set(1, clampedX());
        args.set(2, clampedY());
    }
}
