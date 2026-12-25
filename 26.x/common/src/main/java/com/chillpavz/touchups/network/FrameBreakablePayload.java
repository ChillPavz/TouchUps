package com.chillpavz.touchups.network;

import com.chillpavz.touchups.TouchUps;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: the End Portal Frame at pos may be mined by this player. Only the server can
 * tell a stronghold frame from a placed one, so the client shows no breaking progress on a frame
 * until the server has said this.
 */
public record FrameBreakablePayload(BlockPos pos) implements CustomPacketPayload {
    public static final Type<FrameBreakablePayload> TYPE = new Type<>(TouchUps.id("frame_breakable"));
    public static final StreamCodec<ByteBuf, FrameBreakablePayload> STREAM_CODEC =
            BlockPos.STREAM_CODEC.map(FrameBreakablePayload::new, FrameBreakablePayload::pos);

    @Override
    public Type<FrameBreakablePayload> type() {
        return TYPE;
    }
}
