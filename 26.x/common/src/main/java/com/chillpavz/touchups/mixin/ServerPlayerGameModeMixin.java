package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.PortalFrames;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import com.chillpavz.touchups.tweak.StackRefill;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin {
    @Shadow
    protected ServerLevel level;
    @Shadow
    @Final
    protected ServerPlayer player;

    @Inject(method = "handleBlockBreakAction", at = @At("HEAD"))
    private void touchups$frameHit(BlockPos pos, ServerboundPlayerActionPacket.Action action, Direction face, int maxY,
                                   int sequence, CallbackInfo ci) {
        if (action == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK) {
            PortalFrames.startedHitting(player, level, pos);
        }
    }

    /** Stack Refill after placing, or using an item on a block. */
    @WrapMethod(method = "useItemOn")
    private InteractionResult touchups$refillAfterUseOn(ServerPlayer p, Level l, ItemStack stack, InteractionHand hand,
                                                         BlockHitResult hit, Operation<InteractionResult> original) {
        ItemStack before = stack.copy();
        InteractionResult result = original.call(p, l, stack, hand, hit);
        StackRefill.afterUse(p, hand, before);
        return result;
    }

    /** Stack Refill after throwing or otherwise using the last item. */
    @WrapMethod(method = "useItem")
    private InteractionResult touchups$refillAfterUseItem(ServerPlayer p, Level l, ItemStack stack, InteractionHand hand,
                                                           Operation<InteractionResult> original) {
        ItemStack before = stack.copy();
        InteractionResult result = original.call(p, l, stack, hand);
        StackRefill.afterUse(p, hand, before);
        return result;
    }
}
