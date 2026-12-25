package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.DataToggles;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.ServerAdvancementManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

/** Leaves a switched-off tweak's recipe-book advancements out, so none unlocks a recipe that is not there. */
@Mixin(ServerAdvancementManager.class)
abstract class ServerAdvancementManagerMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/HolderLookup$RegistryLookup;listElements()Ljava/util/stream/Stream;"))
    private Stream<Holder.Reference<Advancement>> touchups$switchedAdvancements(HolderLookup.RegistryLookup<Advancement> lookup,
                                                                               Operation<Stream<Holder.Reference<Advancement>>> original) {
        return original.call(lookup).filter(h -> DataToggles.advancementAllowed(h.key().identifier()));
    }
}
