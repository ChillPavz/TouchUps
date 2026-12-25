package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.TouchUpsConfig;
import com.chillpavz.touchups.config.Tweak;
import net.minecraft.world.entity.Mob;

/**
 * Milk Cooldown: how much milk an animal has left. Counted in bottles; a bucket is three of them,
 * so both containers draw on one supply. The supply is full again once the cooldown has passed
 * since the last milking, by game time, so it also passes while the animal is unloaded.
 * Every ageable mob carries the two numbers (see AgeableMobMixin); only milked ones save them.
 */
public interface MilkSupply {
    int BOTTLES_PER_BUCKET = 3;
    int TICKS_PER_MINUTE = 1200;

    int touchups$milkTaken();

    long touchups$milkFullAt();

    void touchups$setMilk(int taken, long fullAt);

    /** The supply of an animal, or null when the tweak is off or it has none. */
    static MilkSupply of(Mob animal) {
        return Tweak.MILK_COOLDOWN.on() && animal instanceof MilkSupply supply ? supply : null;
    }

    static int capacity() {
        return TouchUpsConfig.get().milkBuckets() * BOTTLES_PER_BUCKET;
    }

    /** Ticks until the supply is full, 0 when it is. A shortened setting also shortens a running wait. */
    default int touchups$ticksLeft(long now) {
        long left = touchups$milkTaken() <= 0 ? 0 : touchups$milkFullAt() - now;
        return (int) Math.clamp(left, 0L, (long) TouchUpsConfig.get().milkCooldownMinutes() * TICKS_PER_MINUTE);
    }

    default int touchups$bottlesLeft(long now) {
        return touchups$ticksLeft(now) == 0 ? capacity() : Math.max(0, capacity() - touchups$milkTaken());
    }

    /** Takes that many bottles and restarts the wait. False, with nothing taken, if there is not enough. */
    default boolean touchups$take(int bottles, long now) {
        int left = touchups$bottlesLeft(now);
        if (left < bottles) {
            return false;
        }
        touchups$setMilk(capacity() - left + bottles, now + (long) TouchUpsConfig.get().milkCooldownMinutes() * TICKS_PER_MINUTE);
        return true;
    }
}
