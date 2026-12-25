package com.chillpavz.touchups.client;

import com.chillpavz.touchups.registry.TouchUpsRegistries;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.util.RandomSource;

/**
 * A particle coloured exactly milk's colour is a milk particle: it is given a random shade between
 * the milk bucket's darkest milk colour (#acccd5) and white, so a splash or cloud reads as milk.
 */
public final class MilkParticles {
    private static final int R = TouchUpsRegistries.MILK_COLOR >> 16 & 0xFF;
    private static final int G = TouchUpsRegistries.MILK_COLOR >> 8 & 0xFF;
    private static final int B = TouchUpsRegistries.MILK_COLOR & 0xFF;

    private MilkParticles() {
    }

    public static void shade(Particle particle, float r, float g, float b, RandomSource random) {
        if (!(particle instanceof SingleQuadParticle quad) || Math.round(r * 255) != R || Math.round(g * 255) != G
                || Math.round(b * 255) != B) {
            return;
        }
        float t = random.nextFloat();
        quad.setColor(lerp(0xAC, t), lerp(0xCC, t), lerp(0xD5, t));
    }

    private static float lerp(int from, float t) {
        return (from + (255 - from) * t) / 255.0F;
    }
}
