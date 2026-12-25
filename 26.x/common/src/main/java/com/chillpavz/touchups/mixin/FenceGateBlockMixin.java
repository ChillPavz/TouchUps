package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.DoubleDoors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Double Doors: after a player's hand toggled this block, its partner follows. */
@Mixin(FenceGateBlock.class)
abstract class FenceGateBlockMixin {
    @Inject(method = "useWithoutItem", at = @At("RETURN"))
    private void touchups$partner(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit,
                                  CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue().consumesAction()) {
            DoubleDoors.afterUse(level, pos, player);
        }
    }
}
