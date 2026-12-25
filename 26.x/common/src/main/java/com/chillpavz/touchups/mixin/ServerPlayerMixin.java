package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.OversizedStacks;
import com.chillpavz.touchups.tweak.SaddleDurability;
import com.chillpavz.touchups.tweak.StackRefill;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
    @Unique
    private Item touchups$brokenMain;
    @Unique
    private Item touchups$brokenOff;

    /** Every menu the player opens, their own inventory included, passes here before it is synced. */
    @Inject(method = "initMenu", at = @At("HEAD"))
    private void touchups$splitOversized(AbstractContainerMenu menu, CallbackInfo ci) {
        OversizedStacks.split((ServerPlayer) (Object) this, menu);
    }

    @Inject(method = "onEquippedItemBroken", at = @At("TAIL"))
    private void touchups$toolBroke(ItemStack stack, EquipmentSlot slot, CallbackInfo ci) {
        if (slot == EquipmentSlot.MAINHAND) {
            touchups$brokenMain = stack.getItem();
        } else if (slot == EquipmentSlot.OFFHAND) {
            touchups$brokenOff = stack.getItem();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void touchups$tick(CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        SaddleDurability.tick(self);
        if (touchups$brokenMain != null) {
            StackRefill.afterBreak(self, InteractionHand.MAIN_HAND, touchups$brokenMain);
            touchups$brokenMain = null;
        }
        if (touchups$brokenOff != null) {
            StackRefill.afterBreak(self, InteractionHand.OFF_HAND, touchups$brokenOff);
            touchups$brokenOff = null;
        }
    }
}
