package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Bone meal on the three 26.4 plants that ignore it: sugar cane and cactus grow one block, up to
 * their natural height of 3; nether wart grows one stage. Runs inside BoneMealItem.growCrop, so
 * hands and dispensers both get it, and the item is used only when something grows.
 */
public final class UniversalBoneMeal {
    private static final int MAX_HEIGHT = 3;

    private UniversalBoneMeal() {
    }

    /** null: not ours, let vanilla decide. Otherwise whether anything grew. */
    public static Boolean tryGrow(ItemStack stack, Level level, BlockPos pos) {
        if (!Tweak.UNIVERSAL_BONE_MEAL.on()) {
            return null;
        }
        try {
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.SUGAR_CANE) || state.is(Blocks.CACTUS)) {
                return growColumn(stack, level, pos, state.getBlock());
            }
            if (state.is(Blocks.NETHER_WART)) {
                int age = state.getValue(NetherWartBlock.AGE);
                if (age >= NetherWartBlock.MAX_AGE) {
                    return false;
                }
                if (!level.isClientSide()) {
                    level.setBlock(pos, state.setValue(NetherWartBlock.AGE, age + 1), Block.UPDATE_CLIENTS);
                    stack.shrink(1);
                }
                return true;
            }
            return null;
        } catch (Throwable t) {
            Tweak.UNIVERSAL_BONE_MEAL.fail(t);
            return null;
        }
    }

    private static boolean growColumn(ItemStack stack, Level level, BlockPos pos, Block block) {
        BlockPos bottom = pos;
        while (level.getBlockState(bottom.below()).is(block)) {
            bottom = bottom.below();
        }
        BlockPos top = pos;
        while (level.getBlockState(top.above()).is(block)) {
            top = top.above();
        }
        if (top.getY() - bottom.getY() + 1 >= MAX_HEIGHT) {
            return false;
        }
        BlockPos grow = top.above();
        BlockState placed = block.defaultBlockState();
        if (!level.isEmptyBlock(grow) || !placed.canSurvive(level, grow)) {
            return false;
        }
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(grow, placed);
            stack.shrink(1);
        }
        return true;
    }
}
