package com.chillpavz.touchups.mixin;

import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerStateData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TrialSpawnerStateData.class)
public interface TrialSpawnerStateDataAccessor {
    @Accessor("cooldownEndsAt")
    long touchups$cooldownEndsAt();
}
