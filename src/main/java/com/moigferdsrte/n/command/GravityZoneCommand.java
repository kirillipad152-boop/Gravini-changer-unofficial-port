package com.moigferdsrte.n.command;

import com.moigferdsrte.n.zone.GravityZone;
import com.moigferdsrte.n.zone.GravityZoneSavedData;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class GravityZoneCommand {
    private static final double DEFAULT_THICKNESS = 1.0;
    private static final String DEFAULT_ERROR = "Недопустимое направление. Доступно: down, up, north, south, west, east";

    private GravityZoneCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                Commands.literal("gravityzone")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("create")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .then(Commands.argument("direction", StringArgumentType.word())
                                .then(Commands.argument("x1", IntegerArgumentType.integer())
                                    .then(Commands.argument("z1", IntegerArgumentType.integer())
                                        .then(Commands.argument("x2", IntegerArgumentType.integer())
                                            .then(Commands.argument("z2", IntegerArgumentType.integer())
                                                .then(Commands.argument("y", IntegerArgumentType.integer())
                                                    .executes(ctx -> createZone(ctx, DEFAULT_THICKNESS))
                                                    .then(Commands.argument("thickness", IntegerArgumentType.integer(1))
                                                        .executes(ctx -> createZone(ctx, IntegerArgumentType.getInteger(ctx, "thickness"))))))))))))
                    .then(Commands.literal("createworld")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .then(Commands.argument("direction", StringArgumentType.word())
                                .then(Commands.argument("y", IntegerArgumentType.integer())
                                    .executes(ctx -> createWorldZone(ctx, DEFAULT_THICKNESS))
                                    .then(Commands.argument("thickness", IntegerArgumentType.integer(1))
                                        .executes(ctx -> createWorldZone(ctx, IntegerArgumentType.getInteger(ctx, "thickness"))))))))
                    .then(Commands.literal("remove")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .executes(ctx -> removeZone(ctx))))
                    .then(Commands.literal("list")
                        .executes(ctx -> listZones(ctx)))
                    .then(Commands.literal("clear")
                        .executes(ctx -> clearZones(ctx)))
            );
        });
    }

    private static int createZone(
        final CommandContext<CommandSourceStack> ctx,
        final double thickness
    ) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "name");
        Direction direction = Direction.byName(StringArgumentType.getString(ctx, "direction"));
        if (direction == null) {
            source.sendFailure(Component.literal(DEFAULT_ERROR));
            return 0;
        }

        int x1 = IntegerArgumentType.getInteger(ctx, "x1");
        int z1 = IntegerArgumentType.getInteger(ctx, "z1");
        int x2 = IntegerArgumentType.getInteger(ctx, "x2");
        int z2 = IntegerArgumentType.getInteger(ctx, "z2");
        int y = IntegerArgumentType.getInteger(ctx, "y");

        double minX = Math.min(x1, x2);
        double maxX = Math.max(x1, x2);
        double minZ = Math.min(z1, z2);
        double maxZ = Math.max(z1, z2);
        double half = thickness / 2.0;
        double minY = y - half;
        double maxY = y + half;

        ResourceKey<Level> dimension = source.getLevel().dimension();
        GravityZone zone = new GravityZone(
            name,
            dimension,
            minX, minY, minZ,
            maxX, maxY, maxZ,
            direction
        );

        GravityZoneSavedData data = GravityZoneSavedData.get(source.getServer());
        if (!data.addZone(zone)) {
            source.sendFailure(Component.literal("Зона с именем \"" + name + "\" уже существует"));
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Зона \"" + name + "\" создана"), true);
        return 1;
    }

    private static int createWorldZone(
        final CommandContext<CommandSourceStack> ctx,
        final double thickness
    ) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "name");
        Direction direction = Direction.byName(StringArgumentType.getString(ctx, "direction"));
        if (direction == null) {
            source.sendFailure(Component.literal(DEFAULT_ERROR));
            return 0;
        }

        int y = IntegerArgumentType.getInteger(ctx, "y");
        double half = thickness / 2.0;

        var worldBorder = source.getLevel().getWorldBorder();
        double minX = worldBorder.getMinX();
        double minZ = worldBorder.getMinZ();
        double maxX = worldBorder.getMaxX();
        double maxZ = worldBorder.getMaxZ();

        ResourceKey<Level> dimension = source.getLevel().dimension();
        GravityZone zone = new GravityZone(
            name,
            dimension,
            minX, y - half, minZ,
            maxX, y + half, maxZ,
            direction
        );

        GravityZoneSavedData data = GravityZoneSavedData.get(source.getServer());
        if (!data.addZone(zone)) {
            source.sendFailure(Component.literal("Зона с именем \"" + name + "\" уже существует"));
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Зона \"" + name + "\" создана"), true);
        return 1;
    }

    private static int removeZone(final CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "name");

        GravityZoneSavedData data = GravityZoneSavedData.get(source.getServer());
        if (!data.removeZone(name)) {
            source.sendFailure(Component.literal("Зона \"" + name + "\" не найдена"));
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Зона \"" + name + "\" удалена"), true);
        return 1;
    }

    private static int listZones(final CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        var zones = GravityZoneSavedData.get(source.getServer()).getZones();
        if (zones.isEmpty()) {
            source.sendSuccess(() -> Component.literal("Зоны не созданы"), false);
            return 1;
        }

        for (GravityZone zone : zones) {
            source.sendSuccess(() -> Component.literal(
                truncate(zone.name(), 16) + " | " + zone.dimension().identifier() + " | " + zone.direction().getName()
            ), false);
        }

        return zones.size();
    }

    private static int clearZones(final CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        GravityZoneSavedData.get(source.getServer()).clearZones();
        source.sendSuccess(() -> Component.literal("Все зоны удалены"), true);
        return 1;
    }

    private static String truncate(final String value, final int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }
}