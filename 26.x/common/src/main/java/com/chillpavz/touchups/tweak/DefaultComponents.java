package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Repairable;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Every change this mod makes to vanilla items' default components, handed to the loader's
 * component event once at startup: Stackables' sizes and Saddle Durability.
 */
public final class DefaultComponents {
    private DefaultComponents() {
    }

    public static void forEach(BiConsumer<Item, Consumer<DataComponentMap.Builder>> sink) {
        Stackables.forEach((Item item, int size) -> sink.accept(item, b -> b.set(DataComponents.MAX_STACK_SIZE, size)));
        if (!SaddleDurability.active()) {
            return;
        }
        try {
            Repairable leather = new Repairable(HolderSet.direct(Items.LEATHER.builtInRegistryHolder()));
            sink.accept(Items.SADDLE, b -> {
                b.set(DataComponents.MAX_STACK_SIZE, 1);
                b.set(DataComponents.MAX_DAMAGE, SaddleDurability.DURABILITY);
                b.set(DataComponents.DAMAGE, 0);
                b.set(DataComponents.REPAIRABLE, leather);
            });
        } catch (Throwable t) {
            Tweak.SADDLE_DURABILITY.fail(t);
        }
    }
}
