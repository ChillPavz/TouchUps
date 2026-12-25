package com.chillpavz.touchups;

import com.chillpavz.touchups.client.InfoHud;
import com.chillpavz.touchups.client.TouchUpsClient;
import com.chillpavz.touchups.client.TrialTimerClient;
import com.chillpavz.touchups.config.Tweak;
import com.chillpavz.touchups.network.FrameBreakablePayload;
import com.chillpavz.touchups.network.TrialCooldownPayload;
import com.chillpavz.touchups.tweak.PortalFrames;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

public final class TouchUpsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(FrameBreakablePayload.TYPE,
                (payload, context) -> PortalFrames.clientMayBreak(payload.pos()));
        ClientPlayNetworking.registerGlobalReceiver(TrialCooldownPayload.TYPE,
                (payload, context) -> TrialTimerClient.receive(payload.pos(), payload.ticksLeft()));
        ClientTickEvents.END_CLIENT_TICK.register(client -> TouchUpsClient.tick());
        HudElementRegistry.attachElementBefore(VanillaHudElements.TITLE_AND_SUBTITLE, TouchUps.id("info_hud"), InfoHud::render);
        // The flower-head glow is a resource pack, always on while the tweak is on at startup.
        if (Tweak.GLOWING_TORCHFLOWER.on()) {
            FabricLoader.getInstance().getModContainer(TouchUps.MOD_ID).ifPresent(mod ->
                    ResourceLoader.registerBuiltinPack(TouchUps.id("glowing_torchflower"), mod,
                            Component.translatable("touchups.pack.glowing_torchflower"), PackActivationType.ALWAYS_ENABLED));
        }
    }
}
