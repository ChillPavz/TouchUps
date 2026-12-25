package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import com.chillpavz.touchups.mixin.PaintingInvoker;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.PaintingVariantTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Two right-clicks on entities, handled on the server before the entity's own interaction.
 * Cycle Paintings: an empty hand turns a painting to the next placeable variant of the same size
 * (sneak: the previous one). Dismount Mobs: sneak + right-click on anything a mob rides puts the
 * mob passengers off; players are never moved.
 */
public final class EntityUse {
    private EntityUse() {
    }

    /** null: not ours, carry on with vanilla. */
    public static InteractionResult interact(ServerPlayer player, Entity target, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return null;
        }
        if (target instanceof Painting painting && player.getMainHandItem().isEmpty() && Tweak.CYCLE_PAINTINGS.on()) {
            try {
                return cycle(player, painting);
            } catch (Throwable t) {
                Tweak.CYCLE_PAINTINGS.fail(t);
                return null;
            }
        }
        if (player.isSecondaryUseActive() && Tweak.DISMOUNT_MOBS.on()) {
            try {
                boolean any = false;
                for (Entity p : List.copyOf(target.getPassengers())) {
                    if (!(p instanceof Player)) {
                        p.stopRiding();
                        any = true;
                    }
                }
                return any ? InteractionResult.SUCCESS : null;
            } catch (Throwable t) {
                Tweak.DISMOUNT_MOBS.fail(t);
            }
        }
        return null;
    }

    private static InteractionResult cycle(ServerPlayer player, Painting painting) {
        Holder<PaintingVariant> current = painting.getVariant();
        HolderSet.Named<PaintingVariant> placeable = player.level().registryAccess()
                .lookupOrThrow(Registries.PAINTING_VARIANT).get(PaintingVariantTags.PLACEABLE).orElse(null);
        if (placeable == null) {
            return null;
        }
        List<Holder<PaintingVariant>> same = new ArrayList<>();
        for (Holder<PaintingVariant> v : placeable) {
            if (v.value().width() == current.value().width() && v.value().height() == current.value().height()) {
                same.add(v);
            }
        }
        if (same.size() < 2) {
            return InteractionResult.PASS;
        }
        int i = same.indexOf(current);
        int step = player.isSecondaryUseActive() ? -1 : 1;
        Holder<PaintingVariant> next = same.get(Math.floorMod((i < 0 ? 0 : i) + step, same.size()));
        ((PaintingInvoker) painting).touchups$setVariant(next);
        painting.level().playSound(null, painting.blockPosition(), SoundEvents.PAINTING_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }
}
