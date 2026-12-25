package com.chillpavz.touchups.mixin.client;

import com.chillpavz.touchups.client.DeepDarkSubtitles;
import net.minecraft.client.gui.components.SubtitleOverlay;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.WeighedSoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Deep Dark Subtitles: after leaving the biome, the subtitles on screen fade out and no new ones appear. */
@Mixin(SubtitleOverlay.class)
abstract class SubtitleOverlayMixin {
    @Inject(method = "onPlaySound", at = @At("HEAD"), cancellable = true)
    private void touchups$noNewWhileFading(SoundInstance sound, WeighedSoundEvents events, float range, boolean flag, CallbackInfo ci) {
        if (DeepDarkSubtitles.fading()) {
            ci.cancel();
        }
    }
}
