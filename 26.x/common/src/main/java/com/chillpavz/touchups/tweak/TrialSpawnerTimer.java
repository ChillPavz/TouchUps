package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import com.chillpavz.touchups.mixin.TrialSpawnerStateDataAccessor;
import com.chillpavz.touchups.network.TrialCooldownPayload;
import com.chillpavz.touchups.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;

/**
 * Server half of the trial spawner timer: once a second, a spawner in cooldown tells players
 * within 32 blocks how long is left. The client draws it above the block (client.TrialTimerClient).
 */
public final class TrialSpawnerTimer {
    private static final double RANGE = 32.0;

    private TrialSpawnerTimer() {
    }

    public static void tick(TrialSpawner spawner, ServerLevel level, BlockPos pos) {
        if (Math.floorMod(level.getGameTime() + pos.asLong(), 20) != 0 || spawner.getState() != TrialSpawnerState.COOLDOWN
                || !Tweak.TRIAL_SPAWNER_TIMER.on()) {
            return;
        }
        try {
            long left = ((TrialSpawnerStateDataAccessor) spawner.getStateData()).touchups$cooldownEndsAt() - level.getGameTime();
            if (left <= 0) {
                return;
            }
            TrialCooldownPayload payload = new TrialCooldownPayload(pos, (int) Math.min(Integer.MAX_VALUE, left));
            for (ServerPlayer p : level.players()) {
                if (p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= RANGE * RANGE) {
                    Services.PLATFORM.sendToPlayer(p, payload);
                }
            }
        } catch (Throwable t) {
            Tweak.TRIAL_SPAWNER_TIMER.fail(t);
        }
    }
}
