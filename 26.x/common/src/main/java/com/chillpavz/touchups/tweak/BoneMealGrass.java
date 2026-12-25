package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Bone meal on plain dirt turns it into a grass block when the block above lets light through.
 * Runs where bone meal is applied, so hands and dispensers both get it, with vanilla's own effects.
 */
public final class BoneMealGrass {
    private BoneMealGrass() {
    }

    /** null: not ours, carry on. TRUE: the dirt is grass now. */
    public static Boolean tryGrow(ItemStack stack, Level level, BlockPos pos) {
        if (!Tweak.BONE_MEAL_GRASS.on()) {
            return null;
        }
        try {
            if (!level.getBlockState(pos).is(Blocks.DIRT)) {
                return null;
            }
            BlockState above = level.getBlockState(pos.above());
            if (!above.getFluidState().isEmpty() || above.getLightDampening() >= 15) {
                return null;
            }
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, Blocks.GRASS_BLOCK.defaultBlockState());
                stack.shrink(1);
            }
            return true;
        } catch (Throwable t) {
            Tweak.BONE_MEAL_GRASS.fail(t);
            return null;
        }
    }
}
