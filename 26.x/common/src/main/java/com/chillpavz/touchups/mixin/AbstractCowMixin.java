package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.Bottles;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Bottled Milk from cows and mooshrooms. */
@Mixin(AbstractCow.class)
abstract class AbstractCowMixin {
    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void touchups$milkBottle(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        InteractionResult r = Bottles.milk((AbstractCow) (Object) this, player, hand, Bottles.cowSound());
        if (r != null) {
            cir.setReturnValue(r);
        }
    }
}
