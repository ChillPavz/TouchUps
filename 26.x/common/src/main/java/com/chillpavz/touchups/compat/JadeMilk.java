package com.chillpavz.touchups.compat;

import com.chillpavz.touchups.TouchUps;
import com.chillpavz.touchups.tweak.MilkSupply;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.goat.Goat;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

/**
 * Optional: Jade shows an animal's Milk Cooldown the way it shows its breeding cooldown. Only
 * Jade loads this class (its entrypoint on Fabric, the annotation on NeoForge).
 */
@WailaPlugin
public class JadeMilk implements IWailaPlugin {
    private static final Identifier ID = TouchUps.id("milk_cooldown");
    private static final String TICKS = "touchups_milk_ticks";
    private static final String BOTTLES = "touchups_milk_bottles";
    /** One instance for every animal: Jade finds a provider by id and then compares the object itself. */
    private static final Data DATA = new Data();

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(DATA, AbstractCow.class);
        registration.registerEntityDataProvider(DATA, Goat.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        Line line = new Line();
        registration.registerEntityComponent(line, AbstractCow.class);
        registration.registerEntityComponent(line, Goat.class);
    }

    /** Server side: sent only while the animal is short of milk. */
    private static final class Data implements IServerDataProvider<EntityAccessor> {
        @Override
        public void appendServerData(CompoundTag tag, EntityAccessor accessor) {
            MilkSupply supply = accessor.getEntity() instanceof Mob animal ? MilkSupply.of(animal) : null;
            if (supply == null) {
                return;
            }
            long now = accessor.getLevel().getGameTime();
            int ticks = supply.touchups$ticksLeft(now);
            if (ticks > 0) {
                tag.putInt(TICKS, ticks);
                tag.putInt(BOTTLES, supply.touchups$bottlesLeft(now));
            }
        }

        @Override
        public Identifier getUid() {
            return ID;
        }
    }

    private static final class Line implements IEntityComponentProvider {
        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            int ticks = accessor.getServerData().getIntOr(TICKS, 0);
            if (ticks <= 0) {
                return;
            }
            int bottles = accessor.getServerData().getIntOr(BOTTLES, 0);
            Component time = IThemeHelper.get().seconds(ticks, accessor.tickRate());
            tooltip.add(bottles > 0 ? Component.translatable("touchups.jade.milk_left", bottles, time)
                    : Component.translatable("touchups.jade.milk_cooldown", time));
        }

        @Override
        public Identifier getUid() {
            return ID;
        }
    }
}
