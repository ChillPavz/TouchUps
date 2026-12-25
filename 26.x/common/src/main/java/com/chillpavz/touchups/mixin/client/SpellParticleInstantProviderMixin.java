package com.chillpavz.touchups.mixin.client;

import com.chillpavz.touchups.client.MilkParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Milk's splash particles each take a random shade of the milk range. */
@Mixin(SpellParticle.InstantProvider.class)
abstract class SpellParticleInstantProviderMixin {
    @Inject(method = "createParticle(Lnet/minecraft/core/particles/SpellParticleOption;Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/util/RandomSource;)Lnet/minecraft/client/particle/Particle;",
            at = @At("RETURN"))
    private void touchups$milkShade(SpellParticleOption option, ClientLevel level, double x, double y, double z,
                                    double dx, double dy, double dz, RandomSource random, CallbackInfoReturnable<Particle> cir) {
        MilkParticles.shade(cir.getReturnValue(), option.getRed(), option.getGreen(), option.getBlue(), random);
    }
}
