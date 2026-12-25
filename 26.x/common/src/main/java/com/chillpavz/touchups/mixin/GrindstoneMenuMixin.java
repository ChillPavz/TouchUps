package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.config.Tweak;
import com.chillpavz.touchups.tweak.Grinding;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrindstoneMenu.class)
abstract class GrindstoneMenuMixin {
    @Inject(method = "computeResult", at = @At("HEAD"), cancellable = true)
    private void touchups$grind(ItemStack a, ItemStack b, CallbackInfoReturnable<ItemStack> cir) {
        try {
            ItemStack result = Grinding.result(a, b);
            if (result != null) {
                cir.setReturnValue(result);
            }
        } catch (Throwable t) {
            Tweak.CRAFTABLE_GUNPOWDER.fail(t);
        }
    }
}
