package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.SpawnEggDrops;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import com.chillpavz.touchups.tweak.InventoryTotem;
import com.chillpavz.touchups.tweak.StackRefill;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** dropCustomDeathLoot runs inside vanilla's mob-loot gate, so the mobLoot game rule also stops eggs. */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @Inject(method = "dropCustomDeathLoot", at = @At("HEAD"))
    private void touchups$spawnEgg(ServerLevel level, DamageSource source, boolean killedByPlayer, CallbackInfo ci) {
        SpawnEggDrops.onLoot((LivingEntity) (Object) this, level, source);
    }

    /** Inventory Totem: when neither hand holds a totem, the offhand check is handed one from the inventory. */
    @WrapOperation(method = "checkTotemDeathProtection",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack touchups$inventoryTotem(LivingEntity self, InteractionHand hand, Operation<ItemStack> original) {
        ItemStack held = original.call(self, hand);
        if (hand == InteractionHand.OFF_HAND && self instanceof Player player && !held.has(DataComponents.DEATH_PROTECTION)) {
            ItemStack spare = InventoryTotem.find(player);
            if (spare != null) {
                return spare;
            }
        }
        return held;
    }

    /** Stack Refill after eating or drinking the last item. */
    @WrapMethod(method = "completeUsingItem")
    private void touchups$refillAfterUse(Operation<Void> original) {
        LivingEntity self = (LivingEntity) (Object) this;
        InteractionHand hand = self.getUsedItemHand();
        ItemStack before = self instanceof ServerPlayer ? self.getUseItem().copy() : ItemStack.EMPTY;
        original.call();
        if (self instanceof ServerPlayer player) {
            StackRefill.afterUse(player, hand, before);
        }
    }
}
