package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.TouchUps;
import com.chillpavz.touchups.config.TouchUpsConfig;
import com.chillpavz.touchups.config.Tweak;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * A mob a player kills has a small chance to drop its own spawn egg, which is how a player fills
 * an empty spawner. Mobs from a spawner or trial spawner never drop one, so spawner farms cannot
 * print eggs; neither do the types in touchups:no_spawn_egg_drop (bosses and the like).
 */
public final class SpawnEggDrops {
    public static final String FROM_SPAWNER = TouchUps.MOD_ID + ".from_spawner";
    public static final TagKey<EntityType<?>> EXCLUDED = TagKey.create(Registries.ENTITY_TYPE, TouchUps.id("no_spawn_egg_drop"));

    private SpawnEggDrops() {
    }

    public static void onSpawn(Mob mob, EntitySpawnReason reason) {
        if (reason == EntitySpawnReason.SPAWNER || reason == EntitySpawnReason.TRIAL_SPAWNER) {
            mob.addTag(FROM_SPAWNER);
        }
    }

    public static void onLoot(LivingEntity entity, ServerLevel level, DamageSource source) {
        if (!(entity instanceof Mob) || !Tweak.SPAWN_EGG_DROPS.on()) {
            return;
        }
        try {
            if (!(source.getEntity() instanceof Player player) || entity.entityTags().contains(FROM_SPAWNER)
                    || entity.getType().builtInRegistryHolder().is(EXCLUDED)) {
                return;
            }
            var looting = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
            TouchUpsConfig cfg = TouchUpsConfig.get();
            double chance = cfg.spawn_egg_chance_percent
                    + cfg.spawn_egg_looting_bonus_percent * EnchantmentHelper.getEnchantmentLevel(looting, player);
            if (level.getRandom().nextDouble() * 100.0 >= chance) {
                return;
            }
            SpawnEggItem.byId(entity.getType()).ifPresent(egg -> entity.spawnAtLocation(level, new ItemStack(egg)));
        } catch (Throwable t) {
            Tweak.SPAWN_EGG_DROPS.fail(t);
        }
    }
}
