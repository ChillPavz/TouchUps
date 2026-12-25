package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Jungle leaves drop saplings at the rate every other tree's leaves use. Vanilla's loot table is
 * left alone; when it drops no sapling, one more roll makes up the difference, so the combined
 * chance is exactly the other trees' chance at each Fortune level.
 */
public final class JungleSaplings {
    private static final float[] JUNGLE = {0.025F, 0.027777778F, 0.03125F, 0.041666668F, 0.1F};
    private static final float[] OTHER_TREES = {0.05F, 0.0625F, 0.083333336F, 0.1F};

    private JungleSaplings() {
    }

    public static List<ItemStack> adjust(BlockState state, ServerLevel level, ItemInstance tool, boolean exploded,
                                         List<ItemStack> drops) {
        if (!state.is(Blocks.JUNGLE_LEAVES) || exploded || !Tweak.JUNGLE_SAPLINGS.on()) {
            return drops;
        }
        try {
            for (ItemStack d : drops) {
                if (d.is(Items.JUNGLE_SAPLING) || d.is(Items.JUNGLE_LEAVES)) {
                    return drops; // already dropped one, or sheared / silk-touched
                }
            }
            int fortune = 0;
            if (tool != null) {
                fortune = EnchantmentHelper.getItemEnchantmentLevel(
                        level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE), tool);
            }
            float vanilla = JUNGLE[Math.min(fortune, JUNGLE.length - 1)];
            float wanted = OTHER_TREES[Math.min(fortune, OTHER_TREES.length - 1)];
            if (wanted <= vanilla) {
                return drops;
            }
            if (level.getRandom().nextFloat() < (wanted - vanilla) / (1.0F - vanilla)) {
                List<ItemStack> out = new ArrayList<>(drops);
                out.add(new ItemStack(Items.JUNGLE_SAPLING));
                return out;
            }
            return drops;
        } catch (Throwable t) {
            Tweak.JUNGLE_SAPLINGS.fail(t);
            return drops;
        }
    }
}
