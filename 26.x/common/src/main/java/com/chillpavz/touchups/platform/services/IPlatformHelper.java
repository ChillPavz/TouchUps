package com.chillpavz.touchups.platform.services;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.nio.file.Path;

public interface IPlatformHelper {
    Path configDir();

    boolean isModLoaded(String modId);

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    /** One application of bone meal the way this loader applies a player's (NeoForge fires its event). */
    boolean applyBonemeal(ItemStack stack, Level level, BlockPos pos, Player player);
}
