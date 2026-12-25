package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * When a stack size is lowered (a Stackables setting, or Saddle Durability making saddles single),
 * stacks saved under the old size stay oversized, and vanilla's container setItem later cuts them
 * down and deletes the rest. Every time a menu opens (the player's own inventory included, at
 * join), oversized slots are split: the excess goes to free slots of the same container, then to
 * the player's inventory, and whatever is left drops at the player's feet. Nothing is deleted.
 */
public final class OversizedStacks {
    private OversizedStacks() {
    }

    public static void split(ServerPlayer player, AbstractContainerMenu menu) {
        if (!Tweak.SPLIT_OVERSIZED_STACKS.on()) {
            return;
        }
        try {
            for (Slot slot : menu.slots) {
                ItemStack stack = slot.getItem();
                if (stack.isEmpty()) {
                    continue;
                }
                int max = Math.max(1, Math.min(stack.getMaxStackSize(), slot.getMaxStackSize(stack)));
                if (stack.getCount() <= max) {
                    continue;
                }
                ItemStack excess = stack.copyWithCount(stack.getCount() - max);
                stack.setCount(max);
                slot.setChanged();
                spread(menu, slot.container, excess);
                if (!excess.isEmpty()) {
                    player.getInventory().add(excess);
                }
                if (!excess.isEmpty()) {
                    player.drop(excess, false, Prediction.SERVER_ONLY);
                }
            }
        } catch (Throwable t) {
            Tweak.SPLIT_OVERSIZED_STACKS.fail(t);
        }
    }

    private static void spread(AbstractContainerMenu menu, Container container, ItemStack excess) {
        for (Slot target : menu.slots) {
            if (excess.isEmpty()) {
                return;
            }
            if (target.container != container || target.hasItem() || !target.mayPlace(excess)) {
                continue;
            }
            int max = Math.max(1, Math.min(excess.getMaxStackSize(), target.getMaxStackSize(excess)));
            target.set(excess.split(max));
        }
    }
}
