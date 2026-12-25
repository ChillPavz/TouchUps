package com.chillpavz.touchups.tweak;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * XP Orb Merging, the movement: orbs near each other glide to the point that makes their combined
 * way shortest, and merge once they have met. Runs on the server and, for smooth motion between
 * position updates, on the client; only the server merges.
 */
public final class OrbGathering {
    /** An orb is saved with its value as a short: a larger sum would come back wrong after a reload. */
    public static final int MAX_VALUE = Short.MAX_VALUE;
    /** Ticks between two searches for neighbours. */
    public static final int SEARCH_INTERVAL = 5;
    /** Ticks two orbs stay together before they merge, so a client a few ticks behind also sees them meet. */
    public static final int REST_TICKS = 5;
    /** With this many neighbours nobody can follow a single orb, and a heap should shrink fast: no rest. */
    public static final int CROWD = 9;

    private static final double REACH = 2.0;
    private static final double REACH_UP = 1.0;
    private static final int MAX_NEIGHBOURS = 16;
    /** The width an orb is drawn at, so two orbs merge when their pictures meet. */
    private static final double TOUCH = 0.3;
    /** Two orbs resting at different heights, one on a slab beside the other, cannot get closer. */
    private static final double TOUCH_STEP = 0.55;
    private static final double MIN_SPEED = 0.05;
    private static final double MAX_SPEED = 0.1;
    private static final double MAX_PULL = 0.05;
    private static final int MEDIAN_STEPS = 4;

    private OrbGathering() {
    }

    /** Orbs in reach that no block separates from this one. In a crowd, only those it overlaps: they come first. */
    public static List<ExperienceOrb> neighbours(ExperienceOrb orb) {
        AABB box = orb.getBoundingBox();
        List<ExperienceOrb> found = search(orb, box);
        if (found.size() < CROWD) {
            found = search(orb, box.inflate(REACH, REACH_UP, REACH));
            found.removeIf(o -> !box.intersects(o.getBoundingBox()) && !clear(orb, o));
        }
        return found;
    }

    private static List<ExperienceOrb> search(ExperienceOrb orb, AABB box) {
        List<ExperienceOrb> found = new ArrayList<>();
        orb.level().getEntities(EntityTypeTest.forClass(ExperienceOrb.class), box,
                o -> o != orb && o.isAlive() && orb.position().distanceToSqr(o.position()) <= REACH * REACH, found, MAX_NEIGHBOURS);
        return found;
    }

    private static boolean clear(Entity a, Entity b) {
        Vec3 from = a.getBoundingBox().getCenter(), to = b.getBoundingBox().getCenter();
        return a.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, a))
                .getType() == HitResult.Type.MISS;
    }

    public static boolean touching(Entity a, Entity b) {
        double dx = a.getX() - b.getX(), dy = Math.abs(a.getY() - b.getY()), dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz <= TOUCH * TOUCH && dy <= (a.onGround() && b.onGround() ? TOUCH_STEP : TOUCH);
    }

    /**
     * The change of velocity that brings an orb towards the meeting point. Measured against the
     * group's own motion, so orbs drifting in water or flying to a player gather on the way.
     * Sideways only: height is left to gravity and water.
     */
    public static Vec3 pull(Entity orb, List<? extends Entity> neighbours) {
        int n = neighbours.size() + 1;
        double[] xs = new double[n], zs = new double[n];
        double vx = 0, vz = 0, mx = 0, mz = 0;
        for (int i = 0; i < n; i++) {
            Entity e = i == 0 ? orb : neighbours.get(i - 1);
            mx += (xs[i] = e.getX()) / n;
            mz += (zs[i] = e.getZ()) / n;
            vx += e.getDeltaMovement().x / n;
            vz += e.getDeltaMovement().z / n;
        }
        // The point with the smallest sum of distances (geometric median), from the average inwards.
        for (int step = 0; step < MEDIAN_STEPS && n > 2; step++) {
            double sum = 0, sx = 0, sz = 0;
            for (int i = 0; i < n; i++) {
                double w = 1 / Math.max(length(xs[i] - mx, zs[i] - mz), 1.0E-3);
                sum += w;
                sx += xs[i] * w;
                sz += zs[i] * w;
            }
            mx = sx / sum;
            mz = sz / sum;
        }
        double dx = mx - orb.getX(), dz = mz - orb.getZ(), distance = length(dx, dz);
        if (distance > 1.0E-3) {
            double speed = Math.min(distance, Math.clamp(distance * 0.25, MIN_SPEED, MAX_SPEED)); // never past the point
            vx += dx / distance * speed;
            vz += dz / distance * speed;
        }
        double ax = vx - orb.getDeltaMovement().x, az = vz - orb.getDeltaMovement().z, pull = length(ax, az);
        double scale = pull > MAX_PULL ? MAX_PULL / pull : 1;
        return new Vec3(ax * scale, 0, az * scale);
    }

    private static double length(double x, double z) {
        return Math.sqrt(x * x + z * z);
    }
}
