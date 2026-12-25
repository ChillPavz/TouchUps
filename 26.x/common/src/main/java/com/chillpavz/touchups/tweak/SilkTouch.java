package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.TouchUps;
import com.chillpavz.touchups.config.Tweak;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Extra drops for the Silk Touch group, added to whatever the block's own loot gives.
 * Budding Amethyst: golden pickaxe only. Spawner: diamond or netherite, dropped empty.
 * Trial Spawner: netherite, keeps its configuration. End Portal Frame: netherite (see PortalFrames).
 */
public final class SilkTouch {
    /** Custom-data key holding a mined trial spawner's configuration, restored when it is placed. */
    public static final String TRIAL_DATA = TouchUps.MOD_ID + ":trial_spawner";
    private static final int MAX_MOBS_LISTED = 3;
    private static final String[] TRIAL_KEYS = {"normal_config", "ominous_config", "required_player_range", "target_cooldown_length"};

    private SilkTouch() {
    }

    public static List<ItemStack> extraDrops(BlockState state, ServerLevel level, BlockPos pos, BlockEntity be, ItemInstance tool) {
        if (tool == null) {
            return List.of();
        }
        Tweak tweak = null;
        try {
            List<ItemStack> out = new ArrayList<>(2);
            if (state.is(Blocks.BUDDING_AMETHYST)) {
                tweak = Tweak.SILK_TOUCH_BUDDING_AMETHYST;
                if (tweak.on() && tool.is(Items.GOLDEN_PICKAXE) && silk(level, tool)) {
                    out.add(new ItemStack(Items.BUDDING_AMETHYST));
                }
            } else if (state.is(Blocks.SPAWNER)) {
                tweak = Tweak.SILK_TOUCH_SPAWNER;
                if (tweak.on() && (tool.is(Items.DIAMOND_PICKAXE) || tool.is(Items.NETHERITE_PICKAXE)) && silk(level, tool)) {
                    out.add(new ItemStack(Items.SPAWNER));
                }
            } else if (state.is(Blocks.TRIAL_SPAWNER)) {
                tweak = Tweak.SILK_TOUCH_TRIAL_SPAWNER;
                if (tweak.on() && tool.is(Items.NETHERITE_PICKAXE) && silk(level, tool)) {
                    out.add(trialSpawner(level, be));
                }
            } else if (state.is(Blocks.END_PORTAL_FRAME)) {
                tweak = Tweak.SILK_TOUCH_END_PORTAL_FRAME;
                if (tweak.on() && tool.is(Items.NETHERITE_PICKAXE)) {
                    if (silk(level, tool)) {
                        out.add(new ItemStack(Items.END_PORTAL_FRAME));
                    }
                    if (state.getValue(EndPortalFrameBlock.HAS_EYE)) {
                        out.add(new ItemStack(Items.ENDER_EYE));
                    }
                }
            }
            return out;
        } catch (Throwable t) {
            if (tweak != null) {
                tweak.fail(t);
            }
            return List.of();
        }
    }

    private static boolean silk(ServerLevel level, ItemInstance tool) {
        var silk = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
        return EnchantmentHelper.getItemEnchantmentLevel(silk, tool) > 0;
    }

    /**
     * Keeps what the spawner IS (its configs and ranges) and drops what it was DOING (mobs, cooldown,
     * players). Stored as custom data, not block_entity_data, so the item carries no command-data
     * warning and no operator check applies; {@link #placedTrialSpawner} puts it back. The lore names the mob.
     */
    private static ItemStack trialSpawner(ServerLevel level, BlockEntity be) {
        ItemStack stack = new ItemStack(Items.TRIAL_SPAWNER);
        if (!(be instanceof TrialSpawnerBlockEntity spawner)) {
            return stack;
        }
        CompoundTag saved = be.saveCustomOnly(level.registryAccess());
        CompoundTag kept = new CompoundTag();
        for (String key : TRIAL_KEYS) {
            if (saved.contains(key)) {
                kept.put(key, saved.get(key).copy());
            }
        }
        if (!kept.isEmpty()) {
            CompoundTag custom = new CompoundTag();
            custom.put(TRIAL_DATA, kept);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(custom));
        }
        List<Component> lore = new ArrayList<>();
        Set<EntityType<?>> seen = new LinkedHashSet<>();
        for (var weighted : spawner.getTrialSpawner().normalConfig().spawnPotentialsDefinition().unwrap()) {
            Identifier id = Identifier.tryParse(weighted.value().entityToSpawn().getStringOr("id", ""));
            if (id != null) {
                BuiltInRegistries.ENTITY_TYPE.getOptional(id).ifPresent(seen::add);
            }
        }
        for (EntityType<?> type : seen) {
            if (lore.size() == MAX_MOBS_LISTED) {
                break;
            }
            lore.add(Component.translatable("item.touchups.trial_spawner.mob", type.getDescription())
                    .withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)));
        }
        if (!lore.isEmpty()) {
            stack.set(DataComponents.LORE, new ItemLore(lore));
        }
        return stack;
    }

    /** Server, right after a trial spawner item is placed: restores the configuration it was mined with. */
    public static void placedTrialSpawner(ServerLevel level, BlockPos pos, ItemStack stack) {
        if (!stack.is(Items.TRIAL_SPAWNER) || !Tweak.SILK_TOUCH_TRIAL_SPAWNER.on()) {
            return;
        }
        try {
            CustomData data = stack.get(DataComponents.CUSTOM_DATA);
            CompoundTag kept = data == null ? null : data.copyTag().getCompoundOrEmpty(TRIAL_DATA);
            BlockEntity be = level.getBlockEntity(pos);
            if (kept == null || kept.isEmpty() || be == null || be.getType() != BlockEntityTypes.TRIAL_SPAWNER) {
                return;
            }
            TypedEntityData.of(BlockEntityTypes.TRIAL_SPAWNER, kept).loadInto(be, level.registryAccess());
            be.setChanged();
            level.sendBlockUpdated(pos, be.getBlockState(), be.getBlockState(), Block.UPDATE_ALL);
        } catch (Throwable t) {
            Tweak.SILK_TOUCH_TRIAL_SPAWNER.fail(t);
        }
    }
}
