
package com.example.offhandpositioner.client.mixin;
import com.example.offhandpositioner.client.OffhandPositionerClient;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Hud.class)
public abstract class HudMixin {

    private static int getX() {
        if (OffhandPositionerClient.CONFIG == null ||
                OffhandPositionerClient.CONFIG.x < 0) {
            return 8;
        }
        return OffhandPositionerClient.CONFIG.x;
    }

    private static int getY() {
        if (OffhandPositionerClient.CONFIG == null ||
                OffhandPositionerClient.CONFIG.y < 0) {
            return 8;
        }
        return OffhandPositionerClient.CONFIG.y;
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
        args.set(2, getX() - 3);
        args.set(3, getY() - 4);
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
        args.set(2, getX() - 10);
        args.set(3, getY() - 4);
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
        args.set(1, getX());
        args.set(2, getY());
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
        args.set(1, getX());
        args.set(2, getY());
    }
}
