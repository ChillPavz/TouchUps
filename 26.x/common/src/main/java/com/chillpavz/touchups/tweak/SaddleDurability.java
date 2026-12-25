package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Saddles get 400 durability (set as the item's default components at startup, so a change
 * needs a restart) and lose one point for every 50 blocks a player rides a saddled mount. At zero
 * the saddle breaks with the usual sound. Leather repairs it in an anvil.
 */
public final class SaddleDurability {
    public static final int DURABILITY = 400;
    public static final double BLOCKS_PER_POINT = 50.0;
    /** A jump larger than this in one tick is a teleport, not riding. */
    private static final double TELEPORT = 10.0;
    private static final Map<Entity, Ride> RIDDEN = new WeakHashMap<>();

    /**
     * Where the mount was on the last ridden tick, and the distance not yet turned into wear. Kept
     * here because the mount's own previous position is useless: a player moves it by packet, which
     * sets the old and the new position together, so the difference is always zero.
     */
    private static final class Ride {
        private Vec3 last;
        private long tick;
        private double total;
    }

    private SaddleDurability() {
    }

    /** True when saddles get durability this session (read once, by the component hook). */
    public static boolean active() {
        return Tweak.SADDLE_DURABILITY.on();
    }

    public static void tick(ServerPlayer player) {
        Entity vehicle = player.getVehicle();
        if (!(vehicle instanceof LivingEntity mount) || player.hasInfiniteMaterials() || !Tweak.SADDLE_DURABILITY.on()) {
            return;
        }
        try {
            ItemStack saddle = mount.getItemBySlot(EquipmentSlot.SADDLE);
            if (!saddle.is(Items.SADDLE) || !saddle.isDamageableItem()) {
                return;
            }
            Ride ride = RIDDEN.computeIfAbsent(mount, m -> new Ride());
            Vec3 now = mount.position();
            long tick = mount.level().getGameTime();
            // A gap means the mount was not ridden in between: what it walked by itself is not wear.
            double moved = ride.last == null || tick - ride.tick > 1 ? 0 : now.distanceTo(ride.last);
            ride.last = now;
            ride.tick = tick;
            if (moved <= 0 || moved > TELEPORT) {
                return;
            }
            ride.total += moved;
            if (ride.total >= BLOCKS_PER_POINT) {
                ride.total -= BLOCKS_PER_POINT;
                saddle.hurtAndBreak(1, mount, EquipmentSlot.SADDLE);
            }
        } catch (Throwable t) {
            Tweak.SADDLE_DURABILITY.fail(t);
        }
    }
}
