package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.config.Tweak;
import com.chillpavz.touchups.tweak.Grinding;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LevelEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Taking ground powder uses ONE input item. Vanilla clears both input slots on take, which would
 * eat a whole stack of bones for three powder.
 */
@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
abstract class GrindstoneResultSlotMixin {
    @Shadow
    @Final
    GrindstoneMenu this$0;

    @Shadow
    @Final
    ContainerLevelAccess val$access;

    @Inject(method = "onTake", at = @At("HEAD"), cancellable = true)
    private void touchups$takePowder(Player player, ItemStack taken, CallbackInfo ci) {
        try {
            Container in = ((GrindstoneMenuAccessor) this$0).touchups$repairSlots();
            int slot = Grinding.grindingSlot(in.getItem(0), in.getItem(1));
            if (slot < 0) {
                return;
            }
            val$access.execute((level, pos) -> level.levelEvent(LevelEvent.SOUND_GRINDSTONE_USED, pos, 0));
            ItemStack rest = in.getItem(slot).copy();
            rest.shrink(1);
            in.setItem(slot, rest);
            ci.cancel();
        } catch (Throwable t) {
            Tweak.CRAFTABLE_GUNPOWDER.fail(t);
        }
    }
}
