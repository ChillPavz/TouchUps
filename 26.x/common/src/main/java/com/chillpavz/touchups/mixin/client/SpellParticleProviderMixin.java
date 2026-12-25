package com.chillpavz.touchups.mixin.client;

import com.chillpavz.touchups.client.MilkParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Milk's particles (cloud, arrow trail) each take a random shade of the milk range. */
@Mixin(SpellParticle.MobEffectProvider.class)
abstract class SpellParticleProviderMixin {
    @Inject(method = "createParticle(Lnet/minecraft/core/particles/ColorParticleOption;Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/util/RandomSource;)Lnet/minecraft/client/particle/Particle;",
            at = @At("RETURN"))
    private void touchups$milkShade(ColorParticleOption option, ClientLevel level, double x, double y, double z,
                                    double dx, double dy, double dz, RandomSource random, CallbackInfoReturnable<Particle> cir) {
        MilkParticles.shade(cir.getReturnValue(), option.getRed(), option.getGreen(), option.getBlue(), random);
    }
}
