package com.chillpavz.touchups.registry;

import com.chillpavz.touchups.TouchUps;
import com.chillpavz.touchups.tweak.BottledAirItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemLore;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * The items. They stay registered whatever the switches say: a
 * config cannot unregister an item, and nothing in survival makes them while their tweak is off.
 * Each loader calls {@link #register} from its own registration hook, after the blocks.
 */
public final class TouchUpsItems {
    public static Item BONE_POWDER;
    public static Item CHARCOAL_POWDER;
    public static Item SULFUR_POWDER;
    public static Item MAGMA_POWDER;
    public static Item DRAGON_EYE;
    public static Item BOTTLED_AIR;
    /** Not in {@link #all}: it sits beside the other torches in the creative inventory. */
    public static Item AQUATIC_TORCH;

    private TouchUpsItems() {
    }

    public static void register(BiConsumer<ResourceKey<Item>, Item> registrar) {
        BONE_POWDER = make(registrar, "bone_powder", Rarity.COMMON);
        CHARCOAL_POWDER = make(registrar, "charcoal_powder", Rarity.COMMON);
        SULFUR_POWDER = make(registrar, "sulfur_powder", Rarity.COMMON);
        MAGMA_POWDER = make(registrar, "magma_powder", Rarity.COMMON);
        DRAGON_EYE = make(registrar, "dragon_eye", Rarity.EPIC);
        ResourceKey<Item> air = ResourceKey.create(Registries.ITEM, TouchUps.id("bottled_air"));
        BOTTLED_AIR = new BottledAirItem(new Item.Properties().setId(air)
                .stacksTo(BottledAirItem.stackSize())
                .component(DataComponents.CONSUMABLE, Consumables.defaultDrink().consumeSeconds(0.8F).build())
                .usingConvertsTo(Items.GLASS_BOTTLE));
        registrar.accept(air, BOTTLED_AIR);
        ResourceKey<Item> torch = ResourceKey.create(Registries.ITEM, TouchUps.id("aquatic_torch"));
        AQUATIC_TORCH = new StandingAndWallBlockItem(TouchUpsBlocks.AQUATIC_TORCH, TouchUpsBlocks.AQUATIC_WALL_TORCH,
                Direction.DOWN, new Item.Properties().setId(torch).useBlockDescriptionPrefix());
        registrar.accept(torch, AQUATIC_TORCH);
    }

    /** In creative-tab order. */
    public static List<Item> all() {
        return List.of(BONE_POWDER, CHARCOAL_POWDER, SULFUR_POWDER, MAGMA_POWDER, DRAGON_EYE, BOTTLED_AIR);
    }

    private static Item make(BiConsumer<ResourceKey<Item>, Item> registrar, String name, Rarity rarity) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, TouchUps.id(name));
        // One grey line saying where the item comes from, since no recipe viewer shows grinding.
        ItemLore lore = new ItemLore(List.of(Component.translatable("item.touchups." + name + ".source")
                .withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false))));
        Item item = new Item(new Item.Properties().setId(key).rarity(rarity).component(DataComponents.LORE, lore));
        registrar.accept(key, item);
        return item;
    }
}
