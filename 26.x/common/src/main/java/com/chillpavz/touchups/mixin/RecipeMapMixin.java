package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.DataToggles;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

/** Leaves a switched-off tweak's recipes out of the recipe map built at every (re)load. */
@Mixin(RecipeMap.class)
abstract class RecipeMapMixin {
    @WrapOperation(method = "create", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/HolderLookup;listElements()Ljava/util/stream/Stream;"))
    private static Stream<Holder.Reference<Recipe<?>>> touchups$switchedRecipes(HolderLookup<Recipe<?>> lookup,
                                                                               Operation<Stream<Holder.Reference<Recipe<?>>>> original) {
        return original.call(lookup).filter(h -> DataToggles.recipeAllowed(h.key().identifier()));
    }
}
