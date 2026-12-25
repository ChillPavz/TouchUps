package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.TouchUpsConfig;
import com.chillpavz.touchups.config.Tweak;
import com.chillpavz.touchups.network.FrameBreakablePayload;
import com.chillpavz.touchups.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * End Portal Frames break with a netherite pickaxe, about as slowly as obsidian. Stronghold
 * frames stay unbreakable unless the config allows them. Breaking a frame switches its portal off.
 *
 * <p>Only the server knows where strongholds are, so the client starts no breaking progress on a
 * frame until the server, answering the player's first hit, sends {@link FrameBreakablePayload}.
 * A protected frame therefore never shows cracks and never "breaks" on the client.
 */
public final class PortalFrames {
    private static final float HARDNESS = 50.0F;
    private static final int PORTAL_SIZE = 9;
    private static final int CLIENT_CACHE_MAX = 64;
    /** Client side: frames the server said this player may mine. */
    private static final Set<BlockPos> CLIENT_BREAKABLE = ConcurrentHashMap.newKeySet();

    private PortalFrames() {
    }

    /** null: vanilla (unbreakable). Runs on both sides with the same answer once the server has spoken. */
    public static Float destroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (!state.is(Blocks.END_PORTAL_FRAME) || !Tweak.SILK_TOUCH_END_PORTAL_FRAME.on()) {
            return null;
        }
        try {
            if (!player.getMainHandItem().is(Items.NETHERITE_PICKAXE)) {
                return null;
            }
            boolean allowed = level instanceof ServerLevel server ? mayBreak(server, pos) : CLIENT_BREAKABLE.contains(pos);
            if (!allowed) {
                return null;
            }
            // The same sum vanilla does for a block the tool is right for, at obsidian's hardness.
            return player.getDestroySpeed(Blocks.OBSIDIAN.defaultBlockState()) / HARDNESS / 30.0F;
        } catch (Throwable t) {
            Tweak.SILK_TOUCH_END_PORTAL_FRAME.fail(t);
            return null;
        }
    }

    private static boolean mayBreak(ServerLevel level, BlockPos pos) {
        return TouchUpsConfig.get().stronghold_frames_mineable
                || level.structureManager().getStructureWithPieceAt(pos, h -> h.is(BuiltinStructures.STRONGHOLD)) == null;
    }

    /** Server: a player started hitting a block. Tells their client whether a frame may be mined. */
    public static void startedHitting(ServerPlayer player, ServerLevel level, BlockPos pos) {
        if (!Tweak.SILK_TOUCH_END_PORTAL_FRAME.on() || player.hasInfiniteMaterials()
                || !player.getMainHandItem().is(Items.NETHERITE_PICKAXE)) {
            return;
        }
        try {
            if (!level.getBlockState(pos).is(Blocks.END_PORTAL_FRAME)) {
                return;
            }
            if (mayBreak(level, pos)) {
                Services.PLATFORM.sendToPlayer(player, new FrameBreakablePayload(pos.immutable()));
            } else {
                player.sendOverlayMessage(Component.translatable("message.touchups.stronghold_frame"));
            }
        } catch (Throwable t) {
            Tweak.SILK_TOUCH_END_PORTAL_FRAME.fail(t);
        }
    }

    /**
     * End Portal Frame Facing: a frame faces whoever placed it, and a portal lights only when all
     * twelve face inward, so frames placed from outside never light. Whenever a frame is placed or
     * gets an eye, if it completes a ring of twelve around a 3x3 space, every frame of that ring is
     * turned to face the middle (eyes kept).
     */
    public static void orientRing(Level level, BlockPos pos) {
        if (level.isClientSide() || !Tweak.END_PORTAL_FRAME_FACING.on()) {
            return;
        }
        try {
            for (Direction inward : Direction.Plane.HORIZONTAL) {
                Direction along = inward.getClockWise();
                for (int k = -1; k <= 1; k++) {
                    // pos sits on the side whose frames face `inward`, k places along that side.
                    BlockPos centre = pos.relative(inward, 2).relative(along, -k);
                    if (orientIfRing(level, centre)) {
                        return;
                    }
                }
            }
        } catch (Throwable t) {
            Tweak.END_PORTAL_FRAME_FACING.fail(t);
        }
    }

    private static boolean orientIfRing(Level level, BlockPos centre) {
        for (Direction inward : Direction.Plane.HORIZONTAL) {
            for (int i = -1; i <= 1; i++) {
                BlockPos p = centre.relative(inward.getOpposite(), 2).relative(inward.getClockWise(), i);
                if (!level.getBlockState(p).is(Blocks.END_PORTAL_FRAME)) {
                    return false;
                }
            }
        }
        for (Direction inward : Direction.Plane.HORIZONTAL) {
            for (int i = -1; i <= 1; i++) {
                BlockPos p = centre.relative(inward.getOpposite(), 2).relative(inward.getClockWise(), i);
                BlockState state = level.getBlockState(p);
                if (state.getValue(EndPortalFrameBlock.FACING) != inward) {
                    level.setBlock(p, state.setValue(EndPortalFrameBlock.FACING, inward), Block.UPDATE_CLIENTS);
                }
            }
        }
        return true;
    }

    /** Client: the server's answer arrived. */
    public static void clientMayBreak(BlockPos pos) {
        if (CLIENT_BREAKABLE.size() >= CLIENT_CACHE_MAX) {
            CLIENT_BREAKABLE.clear();
        }
        CLIENT_BREAKABLE.add(pos);
    }

    /**
     * Called after a player broke a frame: removes every portal block of the portal it framed, as a
     * broken Nether portal does. Walks only through portal blocks, starting from those touching the frame.
     */
    public static void frameBroken(ServerLevel level, BlockPos pos) {
        CLIENT_BREAKABLE.remove(pos);
        if (!Tweak.SILK_TOUCH_END_PORTAL_FRAME.on()) {
            return;
        }
        try {
            Deque<BlockPos> todo = new ArrayDeque<>();
            Set<BlockPos> removed = new HashSet<>();
            for (BlockPos p : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))) {
                todo.add(p.immutable());
            }
            while (!todo.isEmpty() && removed.size() < PORTAL_SIZE) {
                BlockPos p = todo.poll();
                if (removed.contains(p) || !level.getBlockState(p).is(Blocks.END_PORTAL)) {
                    continue;
                }
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                removed.add(p);
                todo.add(p.north());
                todo.add(p.south());
                todo.add(p.east());
                todo.add(p.west());
            }
        } catch (Throwable t) {
            Tweak.SILK_TOUCH_END_PORTAL_FRAME.fail(t);
        }
    }
}
