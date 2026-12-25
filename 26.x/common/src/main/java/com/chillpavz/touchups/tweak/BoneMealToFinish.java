package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import com.chillpavz.touchups.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Sneak + use bone meal on a plant that grows in stages (crops, saplings, stems, berries, cane):
 * bone meal is applied again and again until the plant is grown or the stack runs out, so it
 * costs exactly what clicking would. Plants with no stages (grass, flowers) get one use as usual.
 */
public final class BoneMealToFinish {
    private static final int MAX_USES = 64;

    private BoneMealToFinish() {
    }

    /** Called after vanilla's first successful use. */
    public static void finish(ItemStack stack, Level level, BlockPos pos, Player player) {
        if (level.isClientSide() || player == null || !player.isSecondaryUseActive() || !Tweak.BONE_MEAL_TO_FINISH.on()) {
            return;
        }
        try {
            for (int i = 0; i < MAX_USES && !stack.isEmpty(); i++) {
                BlockState state = level.getBlockState(pos);
                if (!(state.getBlock() instanceof BonemealableBlock plant) || !staged(state)
                        || !plant.isValidBonemealTarget(level, pos, state, BonemealSource.INTERACTION)) {
                    return;
                }
                if (!Services.PLATFORM.applyBonemeal(stack, level, pos, player)) {
                    return;
                }
            }
        } catch (Throwable t) {
            Tweak.BONE_MEAL_TO_FINISH.fail(t);
        }
    }

    private static boolean staged(BlockState state) {
        for (Property<?> p : state.getProperties()) {
            if (p.getName().equals("age") || p.getName().equals("stage")) {
                return true;
            }
        }
        return false;
    }
}
