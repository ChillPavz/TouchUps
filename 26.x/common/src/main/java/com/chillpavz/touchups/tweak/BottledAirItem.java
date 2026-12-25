package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.StackGroup;
import com.chillpavz.touchups.config.TouchUpsConfig;
import com.chillpavz.touchups.config.Tweak;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * An empty bottle filled from open air. Drinking it (a quick sip, 0.8 s) gives back 100 of the
 * 300 air ticks, about three bubbles, and returns the bottle.
 */
public final class BottledAirItem extends Item {
    public static final int AIR = 100;

    public BottledAirItem(Properties properties) {
        super(properties);
    }

    /** Stacks like potions when Stackables is on; one otherwise. Read once, at registration. */
    public static int stackSize() {
        return Tweak.STACKABLES.on() ? Math.max(1, TouchUpsConfig.get().stackSize(StackGroup.POTIONS)) : 1;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            entity.setAirSupply(Math.min(entity.getMaxAirSupply(), entity.getAirSupply() + AIR));
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
