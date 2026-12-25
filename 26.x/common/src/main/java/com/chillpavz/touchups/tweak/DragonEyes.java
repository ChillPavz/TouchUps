package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import com.chillpavz.touchups.registry.TouchUpsItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Every Ender Dragon kill leaves two Dragon Eyes on top of the exit portal's pillar, where the egg goes. */
public final class DragonEyes {
    public static final int PER_KILL = 2;

    private DragonEyes() {
    }

    public static void dragonKilled(ServerLevel level, BlockPos top) {
        if (!Tweak.END_PORTAL_FRAME_RECIPE.on()) {
            return;
        }
        try {
            ItemEntity eyes = new ItemEntity(level, top.getX() + 0.5, top.getY() + 0.1, top.getZ() + 0.5,
                    new ItemStack(TouchUpsItems.DRAGON_EYE, PER_KILL));
            eyes.setDeltaMovement(Vec3.ZERO);
            eyes.setUnlimitedLifetime();
            level.addFreshEntity(eyes);
        } catch (Throwable t) {
            Tweak.END_PORTAL_FRAME_RECIPE.fail(t);
        }
    }
}
