package com.moigferdsrte.n.zone;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class GravityZoneManager {
    private static final int TICK_INTERVAL = 2;

    private static volatile List<GravityZone> zones = List.of();

    private static long version = 0;

    private static long tickCounter = 0;

    private GravityZoneManager() {
    }

    public static void tick(final MinecraftServer server) {
        tickCounter++;
        if (tickCounter % TICK_INTERVAL != 0) {
            return;
        }

        updateZones(GravityZoneSavedData.get(server).getZones());
    }

    public static void updateZones(final List<GravityZone> newZones) {
        List<GravityZone> snapshot = List.copyOf(newZones);
        if (snapshot.equals(zones)) {
            return;
        }

        zones = snapshot;
        version++;
    }

    public static long getVersion() {
        return version;
    }

    public static List<GravityZone> getZones() {
        return zones;
    }

    public static Direction getZoneDirection(final Entity entity) {
        if (entity == null) {
            return null;
        }

        return getZoneDirectionAt(entity.level().dimension(), entity.getX(), entity.getY(), entity.getZ());
    }

    public static Direction getZoneDirectionAt(final ResourceKey<Level> dimension, final double x, final double y, final double z) {
        for (GravityZone zone : zones) {
            if (!zone.dimension().equals(dimension)) {
                continue;
            }

            AABB box = zone.box();
            if (x < box.minX || x > box.maxX || z < box.minZ || z > box.maxZ) {
                continue;
            }

            if (y >= (box.minY + box.maxY) / 2.0) {
                return zone.direction();
            }
        }

        return null;
    }
}