package com.chillpavz.touchups.mixin.client;

import com.chillpavz.touchups.client.WorldPlayTime;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** World Play Time: drawn after the entry's own content, at its top right. */
@Mixin(WorldSelectionList.WorldListEntry.class)
abstract class WorldListEntryMixin {
    @Shadow
    @Final
    private LevelSummary summary;

    @Inject(method = "extractContent", at = @At("TAIL"))
    private void touchups$playTime(GuiGraphicsExtractor g, boolean hovered, CallbackInfo ci) {
        WorldSelectionList.WorldListEntry self = (WorldSelectionList.WorldListEntry) (Object) this;
        WorldPlayTime.draw(g, summary, self.getContentRight() - 2, self.getContentY() + 1);
    }
}
