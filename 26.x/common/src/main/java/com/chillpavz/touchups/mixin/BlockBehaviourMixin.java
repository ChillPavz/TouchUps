package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.PortalFrames;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import com.chillpavz.touchups.tweak.JungleSaplings;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
abstract class BlockBehaviourMixin {
    @Inject(method = "getDestroyProgress", at = @At("HEAD"), cancellable = true)
    private void touchups$portalFrame(BlockState state, Player player, BlockGetter level, BlockPos pos, CallbackInfoReturnable<Float> cir) {
        Float progress = PortalFrames.destroyProgress(state, player, level, pos);
        if (progress != null) {
            cir.setReturnValue(progress);
        }
    }

    /** Jungle Saplings: every drop of jungle leaves (broken, decayed) passes here. */
    @Inject(method = "getDrops", at = @At("RETURN"), cancellable = true)
    private void touchups$jungleSaplings(BlockState state, LootParams.Builder params, CallbackInfoReturnable<List<ItemStack>> cir) {
        if (!state.is(Blocks.JUNGLE_LEAVES)) {
            return;
        }
        List<ItemStack> drops = cir.getReturnValue();
        List<ItemStack> adjusted = JungleSaplings.adjust(state, params.getLevel(),
                params.getOptionalParameter(LootContextParams.TOOL),
                params.getOptionalParameter(LootContextParams.EXPLOSION_RADIUS) != null, drops);
        if (adjusted != drops) {
            cir.setReturnValue(adjusted);
        }
    }
}
