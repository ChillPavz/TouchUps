package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.EntityUse;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cycle Paintings and Dismount Mobs, server side, before the entity's own interaction. */
@Mixin(Player.class)
abstract class PlayerMixin {
    @Inject(method = "interactOn", at = @At("HEAD"), cancellable = true)
    private void touchups$entityUse(Entity target, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
        if ((Object) this instanceof ServerPlayer player) {
            InteractionResult r = EntityUse.interact(player, target, hand);
            if (r != null) {
                cir.setReturnValue(r);
            }
        }
    }
}
