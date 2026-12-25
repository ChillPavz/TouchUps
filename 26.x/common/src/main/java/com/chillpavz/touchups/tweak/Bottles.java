package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import com.chillpavz.touchups.registry.TouchUpsItems;
import com.chillpavz.touchups.registry.TouchUpsRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.util.StringUtil;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * Bottled Air: an empty bottle used at open air (it reaches no block and no fluid, and the player
 * is not in water) fills with air. Bottled Milk: an empty bottle used on a grown cow, mooshroom or
 * goat gives a Bottle of Milk, the milk potion. Milk Cooldown: bottles and vanilla's buckets both draw
 * on the animal's {@link MilkSupply}.
 */
public final class Bottles {
    private Bottles() {
    }

    /** After vanilla's bottle use found nothing to fill from. null: leave vanilla's result. */
    public static InteractionResult fillWithAir(Level level, Player player, InteractionHand hand) {
        if (!Tweak.BOTTLED_AIR.on() || player.isInWater() || player.isUnderWater()) {
            return null;
        }
        try {
            HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, true);
            if (hit.getType() != HitResult.Type.MISS) {
                return null;
            }
            ItemStack bottle = player.getItemInHand(hand);
            player.playSound(SoundEvents.BOTTLE_FILL, 0.6F, 1.6F);
            player.setItemInHand(hand, ItemUtils.createFilledResult(bottle, player, new ItemStack(TouchUpsItems.BOTTLED_AIR)));
            return InteractionResult.SUCCESS;
        } catch (Throwable t) {
            Tweak.BOTTLED_AIR.fail(t);
            return null;
        }
    }

    /** null: not ours. */
    public static InteractionResult milk(Mob animal, Player player, InteractionHand hand, SoundEvent sound) {
        ItemStack held = player.getItemInHand(hand);
        boolean bottle = held.is(Items.GLASS_BOTTLE) && Tweak.BOTTLED_MILK.on();
        if (animal.isBaby() || !(bottle || held.is(Items.BUCKET))) {
            return null;
        }
        MilkSupply supply = MilkSupply.of(animal);
        if (supply != null) {
            try {
                return limited(supply, animal, player, hand, held, bottle, sound);
            } catch (Throwable t) {
                Tweak.MILK_COOLDOWN.fail(t);
            }
        }
        if (!bottle) {
            return null; // vanilla's bucket
        }
        try {
            player.playSound(sound, 1.0F, 1.0F);
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, bottleOfMilk()));
            return InteractionResult.SUCCESS;
        } catch (Throwable t) {
            Tweak.BOTTLED_MILK.fail(t);
            return null;
        }
    }

    /**
     * Milk Cooldown. Only the server knows what an animal has left, so the client does nothing on
     * its own: the item, the sound and the arm swing all follow from the server's answer.
     */
    private static InteractionResult limited(MilkSupply supply, Mob animal, Player player, InteractionHand hand,
                                             ItemStack held, boolean bottle, SoundEvent sound) {
        Level level = animal.level();
        if (level.isClientSide()) {
            return InteractionResult.CONSUME;
        }
        ItemStack milk = bottle ? bottleOfMilk() : new ItemStack(Items.MILK_BUCKET);
        long now = level.getGameTime();
        if (!supply.touchups$take(bottle ? 1 : MilkSupply.BOTTLES_PER_BUCKET, now)) {
            String time = StringUtil.formatTickDuration(supply.touchups$ticksLeft(now), level.tickRateManager().tickrate());
            player.sendOverlayMessage(Component.translatable(supply.touchups$bottlesLeft(now) == 0
                    ? "message.touchups.no_milk" : "message.touchups.not_enough_milk", time));
            return InteractionResult.CONSUME;
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, milk));
        return InteractionResult.SUCCESS_SERVER;
    }

    private static ItemStack bottleOfMilk() {
        return PotionContents.createItemStack(Items.POTION, TouchUpsRegistries.milk());
    }

    public static SoundEvent cowSound() {
        return SoundEvents.COW_MILK;
    }

    public static SoundEvent goatSound(Goat goat) {
        return goat.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_MILK : SoundEvents.GOAT_MILK;
    }
}
