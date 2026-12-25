package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * /portalcoords [x y z]: in the Overworld, where a position is in the Nether, and the other way
 * round, by the two dimensions' coordinate_scale. Nether portals light in no other dimension, and
 * the way to the End and back does not depend on coordinates, so elsewhere it only says so.
 */
public final class PortalCoords {
    private PortalCoords() {
    }

    /**
     * Registered only while the switch is on; commands are rebuilt on every data reload, so
     * /reload applies a change. (26.4 refuses a plain lambda in requires(): it takes only
     * permission checks.)
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        if (!Tweak.PORTAL_COORDS_COMMAND.on()) {
            return;
        }
        dispatcher.register(Commands.literal("portalcoords")
                .executes(ctx -> run(ctx.getSource(), ctx.getSource().getPosition()))
                .then(Commands.argument("pos", Vec3Argument.vec3(false))
                        .executes(ctx -> run(ctx.getSource(), Vec3Argument.getVec3(ctx, "pos")))));
    }

    private static int run(CommandSourceStack source, Vec3 pos) {
        ServerLevel from = source.getLevel();
        ResourceKey<Level> to = from.dimension() == Level.OVERWORLD ? Level.NETHER
                : from.dimension() == Level.NETHER ? Level.OVERWORLD : null;
        if (to == null) {
            source.sendFailure(Component.translatable("commands.touchups.portalcoords.wrong_dimension", name(from)));
            return 0;
        }
        ServerLevel target = source.getServer().getLevel(to);
        if (target == null) {
            source.sendFailure(Component.translatable("commands.touchups.portalcoords.no_dimension"));
            return 0;
        }
        double scale = from.dimensionType().coordinateScale() / target.dimensionType().coordinateScale();
        int x = (int) Math.floor(pos.x * scale), y = (int) Math.floor(pos.y), z = (int) Math.floor(pos.z * scale);
        Component msg = Component.translatable("commands.touchups.portalcoords.result",
                (int) Math.floor(pos.x), y, (int) Math.floor(pos.z), name(from), x, y, z, name(target));
        source.sendSuccess(() -> msg, false);
        return 1;
    }

    private static Component name(ServerLevel level) {
        var id = level.dimension().identifier();
        return Component.translatableWithFallback("touchups.dimension." + id.getNamespace() + "." + id.getPath(), id.toString());
    }
}
