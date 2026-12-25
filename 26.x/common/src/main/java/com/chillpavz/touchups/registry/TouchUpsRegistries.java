package com.chillpavz.touchups.registry;

import com.chillpavz.touchups.TouchUps;
import com.chillpavz.touchups.recipe.BlastRecyclingRecipe;
import com.chillpavz.touchups.recipe.LeatherRecyclingRecipe;
import com.chillpavz.touchups.tweak.CleanseMobEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.function.BiConsumer;

/**
 * Everything besides items that the mod registers. Like the items, these stay registered whatever
 * the switches say; a switched-off tweak only stops making or using them.
 */
public final class TouchUpsRegistries {
    /** Milk's colour, and the marker the particle hook looks for. One of the milk bucket's own colours. */
    public static final int MILK_COLOR = 0xDDF3F5;

    public static final MobEffect CLEANSE = new CleanseMobEffect(MILK_COLOR);
    public static Potion MILK;

    public static final RecipeSerializer<BlastRecyclingRecipe> BLAST_RECYCLING = BlastRecyclingRecipe.SERIALIZER;
    public static final RecipeSerializer<LeatherRecyclingRecipe> LEATHER_RECYCLING = LeatherRecyclingRecipe.SERIALIZER;

    private TouchUpsRegistries() {
    }

    public static void registerEffects(BiConsumer<Identifier, MobEffect> registrar) {
        registrar.accept(TouchUps.id("cleanse"), CLEANSE);
    }

    /** After the effects: the milk potion holds one instant Cleanse. */
    public static void registerPotions(BiConsumer<Identifier, Potion> registrar) {
        MILK = new Potion("milk", new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(CLEANSE)));
        registrar.accept(TouchUps.id("milk"), MILK);
    }

    public static void registerRecipeSerializers(BiConsumer<Identifier, RecipeSerializer<?>> registrar) {
        registrar.accept(TouchUps.id("blast_recycling"), BLAST_RECYCLING);
        registrar.accept(TouchUps.id("leather_recycling"), LEATHER_RECYCLING);
    }

    public static Holder<Potion> milk() {
        return BuiltInRegistries.POTION.wrapAsHolder(MILK);
    }
}
