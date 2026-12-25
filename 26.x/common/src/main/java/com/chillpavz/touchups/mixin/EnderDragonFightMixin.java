package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.DragonEyes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(EnderDragonFight.class)
abstract class EnderDragonFightMixin {
    @Shadow
    private ServerLevel level;
    @Shadow
    private BlockPos origin;
    @Shadow
    private UUID dragonUUID;
    @Unique
    private boolean touchups$isTheFightsDragon;

    @Shadow
    private static BlockPos getPodiumLocation(BlockPos origin) {
        throw new AssertionError();
    }

    @Inject(method = "setDragonKilled", at = @At("HEAD"))
    private void touchups$whichDragon(EnderDragon dragon, CallbackInfo ci) {
        touchups$isTheFightsDragon = dragon.getUUID().equals(dragonUUID);
    }

    @Inject(method = "setDragonKilled", at = @At("TAIL"))
    private void touchups$dragonEyes(EnderDragon dragon, CallbackInfo ci) {
        if (touchups$isTheFightsDragon) {
            touchups$isTheFightsDragon = false;
            DragonEyes.dragonKilled(level, level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, getPodiumLocation(origin)));
        }
    }
}
