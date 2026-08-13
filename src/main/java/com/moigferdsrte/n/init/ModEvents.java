package com.moigferdsrte.n.init;

import com.moigferdsrte.n.network.GravityZoneSyncPayload;
import com.moigferdsrte.n.zone.GravityZoneManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class ModEvents {
    private static long lastSyncedZoneVersion = -1;

    private ModEvents() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            GravityZoneManager.tick(server);
            syncZonesIfChanged(server);
        });

        ServerPlayConnectionEvents.JOIN.register((connection, sender, server) ->
            ServerPlayNetworking.send(connection.getPlayer(), new GravityZoneSyncPayload(GravityZoneManager.getZones()))
        );
    }

    private static void syncZonesIfChanged(final MinecraftServer server) {
        long version = GravityZoneManager.getVersion();
        if (version == lastSyncedZoneVersion) {
            return;
        }

        lastSyncedZoneVersion = version;
        GravityZoneSyncPayload payload = new GravityZoneSyncPayload(GravityZoneManager.getZones());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
