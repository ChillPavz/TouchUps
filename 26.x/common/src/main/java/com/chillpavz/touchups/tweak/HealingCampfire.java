package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * A lit campfire gives Regeneration I to players and passive mobs within 6 blocks; a lit soul
 * campfire gives Fire Resistance instead. Refreshed every 2 seconds, so it ends soon after leaving.
 */
public final class HealingCampfire {
    public static final double RADIUS = 6.0;
    private static final int PERIOD = 40;
    private static final int DURATION = 100;

    private HealingCampfire() {
    }

    public static void tick(ServerLevel level, BlockPos pos, BlockState state) {
        if (Math.floorMod(level.getGameTime() + pos.asLong(), PERIOD) != 0 || !Tweak.HEALING_CAMPFIRE.on()) {
            return;
        }
        try {
            boolean soul = state.is(Blocks.SOUL_CAMPFIRE);
            var effect = soul ? MobEffects.FIRE_RESISTANCE : MobEffects.REGENERATION;
            double cx = pos.getX() + 0.5, cy = pos.getY() + 0.5, cz = pos.getZ() + 0.5;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(RADIUS))) {
                if (!e.isAlive() || e.distanceToSqr(cx, cy, cz) > RADIUS * RADIUS) {
                    continue;
                }
                if (e instanceof Player || e.getType().getCategory().isFriendly()) {
                    e.addEffect(new MobEffectInstance(effect, DURATION, 0, true, true));
                }
            }
        } catch (Throwable t) {
            Tweak.HEALING_CAMPFIRE.fail(t);
        }
    }
}
