package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.RainFedCrops;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import com.chillpavz.touchups.tweak.GlowingTorchflower;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class BlockStateBaseMixin {
    @Inject(method = "randomTick", at = @At("TAIL"))
    private void touchups$rainFed(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        RainFedCrops.afterRandomTick((BlockState) (Object) this, level, pos, random);
    }

    @Inject(method = "getLightEmission", at = @At("RETURN"), cancellable = true)
    private void touchups$torchflowerLight(CallbackInfoReturnable<Integer> cir) {
        int light = GlowingTorchflower.light((BlockState) (Object) this);
        if (light >= 0) {
            cir.setReturnValue(light);
        }
    }
}
