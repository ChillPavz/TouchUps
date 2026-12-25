package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import com.chillpavz.touchups.mixin.FenceGateBlockAccessor;
import com.chillpavz.touchups.mixin.TrapDoorBlockAccessor;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * Opening a door, trapdoor or fence gate by hand also opens its mirrored partner: the same block,
 * beside it, hinged on the other side. Sneaking opens just the one. Redstone is left alone.
 */
public final class DoubleDoors {
    private DoubleDoors() {
    }

    /** Called after the player's use toggled the block at pos. */
    public static void afterUse(Level level, BlockPos pos, Player player) {
        if (level.isClientSide() || player.isSecondaryUseActive() || !Tweak.DOUBLE_DOORS.on()) {
            return;
        }
        try {
            BlockState state = level.getBlockState(pos);
            Block block = state.getBlock();
            if (block instanceof DoorBlock door) {
                Direction facing = state.getValue(DoorBlock.FACING);
                DoorHingeSide hinge = state.getValue(DoorBlock.HINGE);
                BlockPos other = pos.relative(hinge == DoorHingeSide.LEFT ? facing.getClockWise() : facing.getCounterClockWise());
                BlockState partner = level.getBlockState(other);
                if (partner.is(block) && partner.getValue(DoorBlock.FACING) == facing && partner.getValue(DoorBlock.HINGE) != hinge
                        && partner.getValue(DoorBlock.HALF) == state.getValue(DoorBlock.HALF)) {
                    door.setOpen(player, level, partner, other, state.getValue(DoorBlock.OPEN));
                }
            } else if (block instanceof TrapDoorBlock) {
                Direction facing = state.getValue(TrapDoorBlock.FACING);
                BlockPos other = pos.relative(facing);
                BlockState partner = level.getBlockState(other);
                if (partner.is(block) && partner.getValue(TrapDoorBlock.FACING) == facing.getOpposite()
                        && partner.getValue(TrapDoorBlock.HALF) == state.getValue(TrapDoorBlock.HALF)) {
                    boolean to = state.getValue(TrapDoorBlock.OPEN);
                    BlockSetType type = ((TrapDoorBlockAccessor) block).touchups$type();
                    toggle(level, other, partner, TrapDoorBlock.OPEN, to, player, to ? type.trapdoorOpen() : type.trapdoorClose());
                }
            } else if (block instanceof FenceGateBlock) {
                Direction facing = state.getValue(FenceGateBlock.FACING);
                for (Direction side : new Direction[]{facing.getClockWise(), facing.getCounterClockWise()}) {
                    BlockPos other = pos.relative(side);
                    BlockState partner = level.getBlockState(other);
                    if (partner.is(block) && partner.getValue(FenceGateBlock.FACING).getAxis() == facing.getAxis()) {
                        boolean to = state.getValue(FenceGateBlock.OPEN);
                        WoodType type = ((FenceGateBlockAccessor) block).touchups$type();
                        toggle(level, other, partner.setValue(FenceGateBlock.FACING, facing), FenceGateBlock.OPEN, to, player,
                                to ? type.fenceGateOpen() : type.fenceGateClose());
                    }
                }
            }
        } catch (Throwable t) {
            Tweak.DOUBLE_DOORS.fail(t);
        }
    }

    private static void toggle(Level level, BlockPos pos, BlockState state, BooleanProperty open, boolean to,
                               Player player, SoundEvent sound) {
        if (state.getValue(open) == to) {
            return;
        }
        level.setBlock(pos, state.setValue(open, to), Block.UPDATE_CLIENTS | Block.UPDATE_NEIGHBORS);
        level.gameEvent(player, to ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
    }
}
