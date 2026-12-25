package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** A Totem of Undying anywhere in the inventory saves the player when neither hand holds one. One is used. */
public final class InventoryTotem {
    private InventoryTotem() {
    }

    /** The inventory stack to use (vanilla shrinks it), or null. */
    public static ItemStack find(Player player) {
        if (!Tweak.INVENTORY_TOTEM.on()) {
            return null;
        }
        try {
            for (ItemStack s : player.getInventory().getNonEquipmentItems()) {
                if (!s.isEmpty() && s.has(DataComponents.DEATH_PROTECTION)) {
                    return s;
                }
            }
        } catch (Throwable t) {
            Tweak.INVENTORY_TOTEM.fail(t);
        }
        return null;
    }
}
