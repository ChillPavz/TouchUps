package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.SilkTouch;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Runs right after any block item is placed; restores a mined trial spawner's configuration. */
@Mixin(BlockItem.class)
abstract class BlockItemMixin {
    @Inject(method = "updateCustomBlockEntityTag(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At("HEAD"))
    private static void touchups$trialSpawner(Level level, @Nullable Player player, BlockPos pos, ItemStack stack,
                                              CallbackInfoReturnable<Boolean> cir) {
        if (level instanceof ServerLevel server) {
            SilkTouch.placedTrialSpawner(server, pos, stack);
        }
    }
}
