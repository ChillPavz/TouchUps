package com.chillpavz.touchups;

import com.chillpavz.touchups.network.FrameBreakablePayload;
import com.chillpavz.touchups.network.TrialCooldownPayload;
import com.chillpavz.touchups.registry.TouchUpsBlocks;
import com.chillpavz.touchups.registry.TouchUpsItems;
import com.chillpavz.touchups.registry.TouchUpsRegistries;
import com.chillpavz.touchups.tweak.DefaultComponents;
import com.chillpavz.touchups.tweak.PortalCoords;
import com.chillpavz.touchups.tweak.PortalFrames;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(TouchUps.MOD_ID)
public final class TouchUpsNeoForge {
    public TouchUpsNeoForge(IEventBus modBus, ModContainer container) {
        TouchUps.init();
        // MOD bus events (IModBusEvent).
        modBus.addListener(TouchUpsNeoForge::onRegister);
        modBus.addListener(TouchUpsNeoForge::onDefaultComponents);
        modBus.addListener(TouchUpsNeoForge::onCreativeTab);
        modBus.addListener(TouchUpsNeoForge::onPayloads);
        // GAME bus.
        NeoForge.EVENT_BUS.addListener(TouchUpsNeoForge::onCommands);
        if (FMLEnvironment.getDist().isClient()) {
            TouchUpsNeoForgeClient.init(container, modBus);
        }
    }

    /** Fired once per registry, in vanilla's registry order, so effects come before potions. */
    private static void onRegister(RegisterEvent event) {
        event.register(Registries.MOB_EFFECT, helper -> TouchUpsRegistries.registerEffects(helper::register));
        event.register(Registries.POTION, helper -> TouchUpsRegistries.registerPotions(helper::register));
        event.register(Registries.RECIPE_SERIALIZER, helper -> TouchUpsRegistries.registerRecipeSerializers(helper::register));
        event.register(Registries.BLOCK, helper -> TouchUpsBlocks.register((key, block) -> helper.register(key, block)));
        event.register(Registries.ITEM, helper -> TouchUpsItems.register((key, item) -> helper.register(key, item)));
    }

    private static void onDefaultComponents(ModifyDefaultComponentsEvent event) {
        DefaultComponents.forEach((item, change) -> event.modify(item, (builder, registries, it) -> change.accept(builder)));
    }

    private static void onPayloads(RegisterPayloadHandlersEvent event) {
        // Both handlers only touch concurrent maps, so they may run on the network thread.
        var registrar = event.registrar("1");
        registrar.playToClient(FrameBreakablePayload.TYPE, FrameBreakablePayload.STREAM_CODEC,
                (payload, context) -> PortalFrames.clientMayBreak(payload.pos()));
        registrar.playToClient(TrialCooldownPayload.TYPE, TrialCooldownPayload.STREAM_CODEC,
                (payload, context) -> TouchUpsNeoForgeClient.trialCooldown(payload));
    }

    private static void onCommands(RegisterCommandsEvent event) {
        PortalCoords.register(event.getDispatcher());
    }

    private static void onCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            TouchUpsItems.all().forEach(event::accept);
        } else if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            try {
                event.insertAfter(new ItemStack(Items.REDSTONE_TORCH), new ItemStack(TouchUpsItems.AQUATIC_TORCH),
                        CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            } catch (RuntimeException noRedstoneTorch) { // another mod took it out of the tab
                event.accept(TouchUpsItems.AQUATIC_TORCH);
            }
        }
    }
}
