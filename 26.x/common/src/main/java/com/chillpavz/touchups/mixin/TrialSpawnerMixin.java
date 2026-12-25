package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.TrialSpawnerTimer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TrialSpawner.class)
abstract class TrialSpawnerMixin {
    @Inject(method = "tickServer", at = @At("HEAD"))
    private void touchups$timer(ServerLevel level, BlockPos pos, boolean ominous, CallbackInfo ci) {
        TrialSpawnerTimer.tick((TrialSpawner) (Object) this, level, pos);
    }
}
