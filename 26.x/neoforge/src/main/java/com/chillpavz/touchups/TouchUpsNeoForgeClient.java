package com.chillpavz.touchups;

import com.chillpavz.touchups.client.InfoHud;
import com.chillpavz.touchups.client.TouchUpsClient;
import com.chillpavz.touchups.client.TrialTimerClient;
import com.chillpavz.touchups.config.TouchUpsConfigScreen;
import com.chillpavz.touchups.config.Tweak;
import com.chillpavz.touchups.network.TrialCooldownPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * Client only, kept out of the main class so a dedicated server never loads a screen type.
 * The Config button in NeoForge's mod list opens the Cloth screen when Cloth is installed;
 * without it there is no button and config/touchups.json still works.
 */
final class TouchUpsNeoForgeClient {
    private TouchUpsNeoForgeClient() {
    }

    static void init(ModContainer container, IEventBus modBus) {
        if (ModList.get().isLoaded("cloth_config")) {
            container.registerExtensionPoint(IConfigScreenFactory.class,
                    (mod, parent) -> TouchUpsConfigScreen.create(parent));
        }
        modBus.addListener(TouchUpsNeoForgeClient::onHudLayers);
        modBus.addListener(TouchUpsNeoForgeClient::onPackFinders);
        NeoForge.EVENT_BUS.addListener(TouchUpsNeoForgeClient::onClientTick);
    }

    static void trialCooldown(TrialCooldownPayload payload) {
        TrialTimerClient.receive(payload.pos(), payload.ticksLeft());
    }

    private static void onHudLayers(RegisterHudLayersEvent event) {
        event.registerBelow(VanillaHudLayers.TITLE, TouchUps.id("info_hud"), InfoHud::render);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        TouchUpsClient.tick();
    }

    /** The flower-head glow is a resource pack, always on while the tweak is on at startup. */
    private static void onPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.CLIENT_RESOURCES && Tweak.GLOWING_TORCHFLOWER.on()) {
            event.addPackFinders(TouchUps.id("resourcepacks/glowing_torchflower"), PackType.CLIENT_RESOURCES,
                    Component.translatable("touchups.pack.glowing_torchflower"), PackSource.BUILT_IN, true, Pack.Position.TOP);
        }
    }
}
