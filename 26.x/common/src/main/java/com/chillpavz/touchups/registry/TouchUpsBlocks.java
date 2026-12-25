package com.chillpavz.touchups.registry;

import com.chillpavz.touchups.TouchUps;
import com.chillpavz.touchups.tweak.AquaticTorchBlock;
import com.chillpavz.touchups.tweak.AquaticWallTorchBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.BiConsumer;

/** The blocks. Like the items they stay registered whatever the switches say, so placed ones survive. */
public final class TouchUpsBlocks {
    /** One more than a torch. */
    private static final int AQUATIC_LIGHT = 15;

    public static Block AQUATIC_TORCH;
    public static Block AQUATIC_WALL_TORCH;

    private TouchUpsBlocks() {
    }

    public static void register(BiConsumer<ResourceKey<Block>, Block> registrar) {
        ResourceKey<Block> floor = ResourceKey.create(Registries.BLOCK, TouchUps.id("aquatic_torch"));
        AQUATIC_TORCH = new AquaticTorchBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TORCH)
                .lightLevel(state -> AQUATIC_LIGHT).setId(floor));
        registrar.accept(floor, AQUATIC_TORCH);
        // The wall form drops and is named after the floor form, as vanilla's are.
        ResourceKey<Block> wall = ResourceKey.create(Registries.BLOCK, TouchUps.id("aquatic_wall_torch"));
        AQUATIC_WALL_TORCH = new AquaticWallTorchBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TORCH)
                .lightLevel(state -> AQUATIC_LIGHT).overrideLootTable(AQUATIC_TORCH.getLootTable())
                .overrideDescription(AQUATIC_TORCH.getDescriptionId()).setId(wall));
        registrar.accept(wall, AQUATIC_WALL_TORCH);
    }
}
