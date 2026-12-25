package com.chillpavz.touchups.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.Map;

/**
 * Leather gear alone in a crafting grid gives its leather back, scaled by the durability left
 * (never less than one). An unused saddle also hands back its iron ingot, left in the grid where
 * the saddle was, since the result slot holds one kind of item. Dye is lost.
 */
public final class LeatherRecyclingRecipe extends CustomRecipe {
    public static final LeatherRecyclingRecipe INSTANCE = new LeatherRecyclingRecipe();
    public static final RecipeSerializer<LeatherRecyclingRecipe> SERIALIZER = new RecipeSerializer<>(
            MapCodec.unit(INSTANCE), StreamCodec.<RegistryFriendlyByteBuf, LeatherRecyclingRecipe>unit(INSTANCE));

    /** Leather in each item's vanilla recipe. */
    private static final Map<Item, Integer> LEATHER = Map.of(
            Items.LEATHER_HELMET, 5, Items.LEATHER_CHESTPLATE, 8, Items.LEATHER_LEGGINGS, 7, Items.LEATHER_BOOTS, 4,
            Items.LEATHER_HORSE_ARMOR, 7, Items.SADDLE, 3);

    private LeatherRecyclingRecipe() {
    }

    private static int only(CraftingInput input) {
        int found = -1;
        for (int i = 0; i < input.size(); i++) {
            if (!input.getItem(i).isEmpty()) {
                if (found >= 0) {
                    return -1;
                }
                found = i;
            }
        }
        return found;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        int i = only(input);
        return i >= 0 && LEATHER.containsKey(input.getItem(i).getItem());
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        int i = only(input);
        if (i < 0) {
            return ItemStack.EMPTY;
        }
        ItemStack used = input.getItem(i);
        Integer full = LEATHER.get(used.getItem());
        return full == null ? ItemStack.EMPTY : new ItemStack(Items.LEATHER, BlastRecyclingRecipe.scaled(full, used));
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> left = super.getRemainingItems(input);
        int i = only(input);
        if (i >= 0) {
            ItemStack used = input.getItem(i);
            if (used.is(Items.SADDLE) && used.getDamageValue() == 0) {
                left.set(i, new ItemStack(Items.IRON_INGOT));
            }
        }
        return left;
    }

    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.EQUIPMENT;
    }

    @Override
    public RecipeSerializer<LeatherRecyclingRecipe> getSerializer() {
        return SERIALIZER;
    }
}
