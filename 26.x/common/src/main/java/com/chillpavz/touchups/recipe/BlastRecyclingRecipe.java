package com.chillpavz.touchups.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;

/**
 * A blasting recipe whose result shrinks with the durability the input has left:
 * floor(full count x remaining / max), and never less than one. The JSON's count is the full
 * count. Its type stays minecraft:blasting, so only the blast furnace takes it.
 */
public class BlastRecyclingRecipe extends BlastingRecipe {
    public static final RecipeSerializer<BlastRecyclingRecipe> SERIALIZER = new RecipeSerializer<>(
            AbstractCookingRecipe.cookingMapCodec(BlastRecyclingRecipe::new),
            AbstractCookingRecipe.cookingStreamCodec(BlastRecyclingRecipe::new));

    public BlastRecyclingRecipe(CommonInfo info, CookingBookInfo book, Ingredient input, ItemStackTemplate result,
                                float experience, int cookingTime) {
        super(info, book, input, result, experience, cookingTime);
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        ItemStack out = super.assemble(input);
        out.setCount(scaled(out.getCount(), input.item()));
        return out;
    }

    public static int scaled(int full, ItemStack used) {
        if (!used.isDamageableItem() || used.getMaxDamage() <= 0) {
            return full;
        }
        double left = (double) (used.getMaxDamage() - used.getDamageValue()) / used.getMaxDamage();
        return Math.max(1, (int) Math.floor(full * left));
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public RecipeSerializer<BlastingRecipe> getSerializer() {
        return (RecipeSerializer) SERIALIZER;
    }
}
