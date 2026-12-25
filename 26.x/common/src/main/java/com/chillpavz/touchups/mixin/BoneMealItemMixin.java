package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.BoneMealGrass;
import com.chillpavz.touchups.tweak.UniversalBoneMeal;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.chillpavz.touchups.tweak.BoneMealToFinish;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoneMealItem.class)
abstract class BoneMealItemMixin {
    @Inject(method = "growCrop", at = @At("HEAD"), cancellable = true)
    private static void touchups$universal(ItemStack stack, Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        Boolean grew = UniversalBoneMeal.tryGrow(stack, level, pos);
        if (grew == null) {
            grew = BoneMealGrass.tryGrow(stack, level, pos);
        }
        if (grew != null) {
            cir.setReturnValue(grew);
        }
    }

    @Inject(method = "useOn", at = @At("RETURN"))
    private void touchups$toFinish(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue().consumesAction()) {
            BoneMealToFinish.finish(context.getItemInHand(), context.getLevel(), context.getClickedPos(), context.getPlayer());
        }
    }
}
