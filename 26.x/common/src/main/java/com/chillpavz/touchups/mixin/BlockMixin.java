package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.PortalFrames;
import com.chillpavz.touchups.tweak.SilkTouch;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(Block.class)
abstract class BlockMixin {
    @Inject(method = "getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemInstance;)Ljava/util/List;",
            at = @At("RETURN"), cancellable = true)
    private static void touchups$silkTouch(BlockState state, ServerLevel level, BlockPos pos, @Nullable BlockEntity be,
                                           @Nullable Entity entity, ItemInstance tool, CallbackInfoReturnable<List<ItemStack>> cir) {
        List<ItemStack> extra = SilkTouch.extraDrops(state, level, pos, be, tool);
        if (!extra.isEmpty()) {
            List<ItemStack> drops = new ArrayList<>(cir.getReturnValue());
            drops.addAll(extra);
            cir.setReturnValue(drops);
        }
    }

    @Inject(method = "setPlacedBy", at = @At("HEAD"))
    private void touchups$framePlaced(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack,
                                      CallbackInfo ci) {
        if (state.is(Blocks.END_PORTAL_FRAME)) {
            PortalFrames.orientRing(level, pos);
        }
    }

    @Inject(method = "playerDestroy", at = @At("HEAD"))
    private void touchups$frameBroken(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state,
                                      @Nullable BlockEntity be, ItemStack tool, CallbackInfo ci) {
        if (state.is(Blocks.END_PORTAL_FRAME)) {
            PortalFrames.frameBroken(level, pos);
        }
    }
}
