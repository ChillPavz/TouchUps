package com.chillpavz.touchups.neoforge.mixin;

import com.chillpavz.touchups.tweak.BoneMealGrass;
import com.chillpavz.touchups.tweak.UniversalBoneMeal;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * NeoForge routes a player's bone meal through its own applyBonemeal (which fires BonemealEvent)
 * instead of vanilla growCrop, so the common hook on growCrop never sees a right-click there.
 */
@Mixin(BoneMealItem.class)
abstract class BoneMealItemNeoForgeMixin {
    @Inject(method = "applyBonemeal", at = @At("HEAD"), cancellable = true)
    private static void touchups$universal(ItemStack stack, Level level, BlockPos pos, @Nullable Player player,
                                           CallbackInfoReturnable<Boolean> cir) {
        Boolean grew = UniversalBoneMeal.tryGrow(stack, level, pos);
        if (grew == null) {
            grew = BoneMealGrass.tryGrow(stack, level, pos);
        }
        if (grew != null) {
            cir.setReturnValue(grew);
        }
    }
}
