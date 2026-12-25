package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.PortalFrames;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.EnderEyeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Before an eye goes into a frame, faces its ring inward, so vanilla's portal check can match. */
@Mixin(EnderEyeItem.class)
abstract class EnderEyeItemMixin {
    @Inject(method = "useOn", at = @At("HEAD"))
    private void touchups$orientRing(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (context.getLevel().getBlockState(context.getClickedPos()).is(Blocks.END_PORTAL_FRAME)) {
            PortalFrames.orientRing(context.getLevel(), context.getClickedPos());
        }
    }
}
