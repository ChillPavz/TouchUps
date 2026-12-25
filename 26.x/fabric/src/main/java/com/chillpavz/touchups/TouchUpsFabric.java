package com.chillpavz.touchups;

import com.chillpavz.touchups.network.FrameBreakablePayload;
import com.chillpavz.touchups.network.TrialCooldownPayload;
import com.chillpavz.touchups.registry.TouchUpsBlocks;
import com.chillpavz.touchups.registry.TouchUpsItems;
import com.chillpavz.touchups.registry.TouchUpsRegistries;
import com.chillpavz.touchups.tweak.DefaultComponents;
import com.chillpavz.touchups.tweak.PortalCoords;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;

public final class TouchUpsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        TouchUps.init();
        // Effects before potions: the milk potion holds the Cleanse effect.
        TouchUpsRegistries.registerEffects((id, effect) -> Registry.register(BuiltInRegistries.MOB_EFFECT, id, effect));
        TouchUpsRegistries.registerPotions((id, potion) -> Registry.register(BuiltInRegistries.POTION, id, potion));
        TouchUpsRegistries.registerRecipeSerializers((id, s) -> Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id, s));
        TouchUpsBlocks.register((key, block) -> Registry.register(BuiltInRegistries.BLOCK, key, block));
        TouchUpsItems.register((key, item) -> Registry.register(BuiltInRegistries.ITEM, key, item));
        DefaultItemComponentEvents.MODIFY.register(context -> DefaultComponents.forEach(
                (item, change) -> context.modify(item, change::accept)));
        PayloadTypeRegistry.clientboundPlay().register(FrameBreakablePayload.TYPE, FrameBreakablePayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TrialCooldownPayload.TYPE, TrialCooldownPayload.STREAM_CODEC);
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> PortalCoords.register(dispatcher));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register(output -> TouchUpsItems.all().forEach(output::accept));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(output -> output.insertAfter(Items.REDSTONE_TORCH, TouchUpsItems.AQUATIC_TORCH));
    }
}
