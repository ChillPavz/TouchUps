package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.TouchUps;
import com.chillpavz.touchups.config.Tweak;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** A crop in the block tag that rain falls on gets one extra random tick, so it grows about twice as fast. */
public final class RainFedCrops {
    public static final TagKey<Block> TAG = TagKey.create(Registries.BLOCK, TouchUps.id("rain_fed_crops"));
    private static boolean busy;

    private RainFedCrops() {
    }

    public static void afterRandomTick(BlockState ticked, ServerLevel level, BlockPos pos, RandomSource random) {
        if (busy || !ticked.is(TAG) || !Tweak.RAIN_FED_CROPS.on()) {
            return;
        }
        try {
            if (!level.isRainingAt(pos)) {
                return;
            }
            BlockState now = level.getBlockState(pos);
            if (now.is(TAG)) {
                busy = true;
                try {
                    now.randomTick(level, pos, random);
                } finally {
                    busy = false;
                }
            }
        } catch (Throwable t) {
            Tweak.RAIN_FED_CROPS.fail(t);
        }
    }
}
