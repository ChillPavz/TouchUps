package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import com.chillpavz.touchups.tweak.HealingCampfire;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A soul campfire turns rotten flesh into leather twice as fast (300 ticks). Vanilla meat keeps its times. */
@Mixin(CampfireBlockEntity.class)
abstract class CampfireBlockEntityMixin {
    @Inject(method = "cookTick", at = @At("HEAD"))
    private static void touchups$healing(ServerLevel level, BlockPos pos, BlockState state, CampfireBlockEntity campfire,
                                         RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> check, CallbackInfo ci) {
        HealingCampfire.tick(level, pos, state);
    }

    @Inject(method = "cookTick", at = @At("HEAD"))
    private static void touchups$soulLeather(ServerLevel level, BlockPos pos, BlockState state, CampfireBlockEntity campfire,
                                             RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> check, CallbackInfo ci) {
        if (!state.is(Blocks.SOUL_CAMPFIRE) || !Tweak.CAMPFIRE_LEATHER.on()) {
            return;
        }
        try {
            CampfireBlockEntityAccessor access = (CampfireBlockEntityAccessor) campfire;
            NonNullList<ItemStack> items = access.touchups$items();
            int[] progress = access.touchups$cookingProgress();
            for (int i = 0; i < items.size() && i < progress.length; i++) {
                if (items.get(i).is(Items.ROTTEN_FLESH)) {
                    progress[i]++;
                }
            }
        } catch (Throwable t) {
            Tweak.CAMPFIRE_LEATHER.fail(t);
        }
    }
}
