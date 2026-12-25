package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TorchflowerCropBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Torchflowers give light: 4 and 7 for the two crop stages, 10 for the grown flower and in a pot.
 * Only the light level lives here; the glowing look of the flower head is the built-in resource
 * pack of the same name. Read once per startup so the light engine's hot path stays one compare.
 */
public final class GlowingTorchflower {
    private static volatile Boolean on;

    private GlowingTorchflower() {
    }

    /** -1: leave the block's own light alone. */
    public static int light(BlockState state) {
        Block b = state.getBlock();
        if (b != Blocks.TORCHFLOWER && b != Blocks.POTTED_TORCHFLOWER && b != Blocks.TORCHFLOWER_CROP) {
            return -1;
        }
        Boolean active = on;
        if (active == null) {
            active = on = Tweak.GLOWING_TORCHFLOWER.on();
        }
        if (!active) {
            return -1;
        }
        if (b == Blocks.TORCHFLOWER_CROP) {
            return state.getValue(TorchflowerCropBlock.AGE) == 0 ? 4 : 7;
        }
        return 10;
    }
}
