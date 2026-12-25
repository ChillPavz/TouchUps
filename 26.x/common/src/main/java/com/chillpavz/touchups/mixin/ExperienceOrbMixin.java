package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.config.Tweak;
import com.chillpavz.touchups.tweak.OrbGathering;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * XP Orb Merging: orbs of any value glide together, rest against each other for a moment and
 * merge into one that carries the sum. Vanilla merges only equal values, and removes one of them from up to a
 * block away. A player then collects the whole sum at once, and Mending repairs from it as from
 * any orb. The movement is in {@link OrbGathering}.
 */
@Mixin(ExperienceOrb.class)
abstract class ExperienceOrbMixin {
    /** Closer than this to the player it flies to, an orb is left alone so it is picked up as usual. */
    @Unique
    private static final double TOUCHUPS$PICKUP_SQR = 2.25;

    @Shadow
    private int count;
    @Shadow
    private int age;
    @Shadow
    private Player followingPlayer;

    @Unique
    private List<ExperienceOrb> touchups$near;
    /** Orbs this one touches, by id, with the tick they met. */
    @Unique
    private Map<Integer, Integer> touchups$met;

    @Shadow
    public abstract int getValue();

    @Shadow
    private void setValue(int value) {
    }

    @Inject(method = "scanForMerges", at = @At("HEAD"), cancellable = true)
    private void touchups$noVanillaMerge(CallbackInfo ci) {
        if (Tweak.XP_ORB_MERGING.on()) {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/world/entity/ExperienceOrb;followNearbyPlayer()V"))
    private void touchups$gather(CallbackInfo ci) {
        if (!Tweak.XP_ORB_MERGING.on()) {
            touchups$near = null;
            return;
        }
        try {
            ExperienceOrb self = (ExperienceOrb) (Object) this;
            if ((self.tickCount + self.getId()) % OrbGathering.SEARCH_INTERVAL == 0) {
                touchups$near = OrbGathering.neighbours(self);
            }
            if (touchups$near == null || touchups$near.isEmpty()) {
                return;
            }
            boolean server = !self.level().isClientSide(), crowd = touchups$near.size() >= OrbGathering.CROWD;
            for (Iterator<ExperienceOrb> it = touchups$near.iterator(); it.hasNext(); ) {
                ExperienceOrb other = it.next();
                if (!other.isAlive() || !touchups$fits(other)) {
                    it.remove();
                } else if (server && OrbGathering.touching(self, other) && (crowd || touchups$rested(self, other))) {
                    touchups$absorb(other);
                    it.remove();
                }
            }
            if (!touchups$near.isEmpty() && (followingPlayer == null || followingPlayer.distanceToSqr(self) > TOUCHUPS$PICKUP_SQR)) {
                self.addDeltaMovement(OrbGathering.pull(self, touchups$near));
            }
        } catch (Throwable t) {
            Tweak.XP_ORB_MERGING.fail(t);
        }
    }

    @Unique
    private boolean touchups$rested(ExperienceOrb self, ExperienceOrb other) {
        if (touchups$met == null) {
            touchups$met = new HashMap<>();
        }
        Integer since = touchups$met.putIfAbsent(other.getId(), self.tickCount);
        return since != null && self.tickCount - since >= OrbGathering.REST_TICKS;
    }

    @Unique
    private long touchups$total() {
        return (long) getValue() * count;
    }

    @Unique
    private boolean touchups$fits(ExperienceOrb other) {
        return touchups$total() + ((ExperienceOrbMixin) (Object) other).touchups$total() <= OrbGathering.MAX_VALUE;
    }

    @Unique
    private void touchups$absorb(ExperienceOrb other) {
        ExperienceOrb self = (ExperienceOrb) (Object) this;
        setValue((int) (touchups$total() + ((ExperienceOrbMixin) (Object) other).touchups$total()));
        count = 1;
        age = Math.min(age, ((ExperienceOrbMixin) (Object) other).age);
        other.discard();
        if (touchups$met != null) {
            touchups$met.remove(other.getId());
        }
        self.needsSync = true;
    }
}
