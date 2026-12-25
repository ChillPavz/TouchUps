package com.chillpavz.touchups.client;

import com.chillpavz.touchups.config.TouchUpsConfig;
import com.chillpavz.touchups.config.Tweak;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The Info HUD: a clock, a compass line and the matching position in the other dimension, each
 * its own switch and corner, with no item needed in the inventory. Coordinates follow vanilla's
 * reducedDebugInfo rule; the clock reads ??:?? where a vanilla clock spins. Hidden with F1, and
 * the top corners give way to the debug screen.
 */
public final class InfoHud {
    private static final int MARGIN = 3;
    private static final int ROW = 18;
    private static final int TEXT = 0xFFFFFFFF;

    private enum Corner { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

    private record Line(ItemStack icon, String text) {
    }

    private InfoHud() {
    }

    public static void render(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.hud.isHidden()) {
            return;
        }
        boolean clock = Tweak.INFO_HUD_CLOCK.on(), compass = Tweak.INFO_HUD_COMPASS.on(), other = Tweak.INFO_HUD_OTHER_DIMENSION.on();
        if (!clock && !compass && !other) {
            return;
        }
        try {
            boolean reduced = mc.showOnlyReducedInfo();
            Map<Corner, List<Line>> corners = new EnumMap<>(Corner.class);
            if (clock) {
                add(corners, "clock", new Line(new ItemStack(Items.CLOCK), time(mc.level)));
            }
            if (compass) {
                Direction facing = mc.player.getDirection();
                String dir = Component.translatable("touchups.hud.facing." + facing.getName()).getString();
                String text = reduced ? dir
                        : String.format("%d %d %d  %s", mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ(), dir);
                add(corners, "compass", new Line(new ItemStack(Items.COMPASS), text));
            }
            if (other && !reduced) {
                String line = otherDimension(mc);
                if (line != null) {
                    add(corners, "other_dimension", new Line(ItemStack.EMPTY, line));
                }
            }
            boolean debug = mc.debugEntries.isOverlayVisible();
            for (Map.Entry<Corner, List<Line>> e : corners.entrySet()) {
                Corner c = e.getKey();
                if (debug && (c == Corner.TOP_LEFT || c == Corner.TOP_RIGHT)) {
                    continue;
                }
                draw(g, mc, c, e.getValue());
            }
        } catch (Throwable t) {
            Tweak.INFO_HUD_CLOCK.fail(t);
            Tweak.INFO_HUD_COMPASS.fail(t);
            Tweak.INFO_HUD_OTHER_DIMENSION.fail(t);
        }
    }

    private static void add(Map<Corner, List<Line>> corners, String element, Line line) {
        Corner c = Corner.valueOf(TouchUpsConfig.get().hudCorner(element).toUpperCase(java.util.Locale.ROOT));
        corners.computeIfAbsent(c, k -> new ArrayList<>()).add(line);
    }

    private static void draw(GuiGraphicsExtractor g, Minecraft mc, Corner c, List<Line> lines) {
        boolean right = c == Corner.TOP_RIGHT || c == Corner.BOTTOM_RIGHT;
        boolean bottom = c == Corner.BOTTOM_LEFT || c == Corner.BOTTOM_RIGHT;
        int y = bottom ? g.guiHeight() - MARGIN - lines.size() * ROW : MARGIN;
        for (Line line : lines) {
            int width = 18 + mc.font.width(line.text());
            int x = right ? g.guiWidth() - MARGIN - width : MARGIN;
            if (!line.icon().isEmpty()) {
                g.item(mc.player, line.icon(), x, y + 1, 0);
            }
            g.text(mc.font, line.text(), x + 18, y + 5, TEXT, true);
            y += ROW;
        }
    }

    /** Day and time of day by the overworld clock, or ??:?? where a vanilla clock would spin. */
    private static String time(Level level) {
        if (level.dimensionType().hasFixedTime()) {
            return "??:??";
        }
        long ticks = level.getOverworldClockTime();
        long day = ticks / 24000L + 1;
        int t = (int) Math.floorMod(ticks, 24000L);
        int hours = (t / 1000 + 6) % 24;
        int minutes = (t % 1000) * 60 / 1000;
        return Component.translatable("touchups.hud.time", day, String.format("%02d:%02d", hours, minutes)).getString();
    }

    /** The player's position in the Nether from the Overworld and back, by coordinate_scale. */
    private static String otherDimension(Minecraft mc) {
        boolean inNether = mc.level.dimension() == Level.NETHER;
        if (!inNether && mc.level.dimension() != Level.OVERWORLD) {
            return null;
        }
        var types = mc.level.registryAccess().lookupOrThrow(Registries.DIMENSION_TYPE);
        DimensionType target = types.getValue(inNether ? BuiltinDimensionTypes.OVERWORLD : BuiltinDimensionTypes.NETHER);
        if (target == null) {
            return null;
        }
        double scale = mc.level.dimensionType().coordinateScale() / target.coordinateScale();
        int x = (int) Math.floor(mc.player.getX() * scale), z = (int) Math.floor(mc.player.getZ() * scale);
        return Component.translatable(inNether ? "touchups.hud.overworld" : "touchups.hud.nether", x, z).getString();
    }
}
