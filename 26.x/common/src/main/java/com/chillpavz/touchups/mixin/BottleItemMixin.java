package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.Bottles;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BottleItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Bottled Air: only when vanilla found nothing to fill the bottle from. */
@Mixin(BottleItem.class)
abstract class BottleItemMixin {
    @Inject(method = "use", at = @At("RETURN"), cancellable = true)
    private void touchups$air(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue() == InteractionResult.PASS) {
            InteractionResult r = Bottles.fillWithAir(level, player, hand);
            if (r != null) {
                cir.setReturnValue(r);
            }
        }
    }
}
