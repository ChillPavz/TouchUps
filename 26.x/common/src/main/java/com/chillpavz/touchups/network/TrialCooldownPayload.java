package com.chillpavz.touchups.network;

import com.chillpavz.touchups.TouchUps;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: the trial spawner at pos has this many ticks of cooldown left. */
public record TrialCooldownPayload(BlockPos pos, int ticksLeft) implements CustomPacketPayload {
    public static final Type<TrialCooldownPayload> TYPE = new Type<>(TouchUps.id("trial_cooldown"));
    public static final StreamCodec<ByteBuf, TrialCooldownPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, TrialCooldownPayload::pos,
            ByteBufCodecs.VAR_INT, TrialCooldownPayload::ticksLeft,
            TrialCooldownPayload::new);

    @Override
    public Type<TrialCooldownPayload> type() {
        return TYPE;
    }
}
