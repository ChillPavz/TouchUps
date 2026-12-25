package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * With Spawn Egg Drops on, survival players can get spawn eggs, and vanilla lets a spawn egg change
 * a trial spawner's mob. Trial spawners keep their own mob instead; creative is unchanged.
 */
@Mixin(SpawnEggItem.class)
abstract class SpawnEggItemMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void touchups$keepTrialMob(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        Player player = context.getPlayer();
        if (player == null || player.hasInfiniteMaterials() || !Tweak.SPAWN_EGG_DROPS.on()
                || !(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof TrialSpawnerBlockEntity)) {
            return;
        }
        if (!context.getLevel().isClientSide()) {
            player.sendOverlayMessage(Component.translatable("message.touchups.trial_spawner_egg"));
        }
        cir.setReturnValue(InteractionResult.FAIL);
    }
}
