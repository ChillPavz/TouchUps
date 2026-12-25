package com.chillpavz.touchups.tweak;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.InstantaneousMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/**
 * The milk potion's one effect: clears every effect, as drinking a milk bucket does. Being an
 * instant effect, vanilla applies it from a drink, a splash, a lingering cloud and a tipped arrow.
 */
public final class CleanseMobEffect extends InstantaneousMobEffect {
    public CleanseMobEffect(int color) {
        super(MobEffectCategory.NEUTRAL, color);
    }

    @Override
    public void applyInstantaneousEffect(ServerLevel level, @Nullable Entity source, @Nullable Entity indirect,
                                         LivingEntity target, int amplifier, double scale) {
        target.removeAllEffects();
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity target, int amplifier) {
        target.removeAllEffects();
        return false;
    }
}
