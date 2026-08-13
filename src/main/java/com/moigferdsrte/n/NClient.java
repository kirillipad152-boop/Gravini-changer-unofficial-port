package com.moigferdsrte.n;

import com.moigferdsrte.n.network.GravityZoneSyncPayload;
import com.moigferdsrte.n.zone.GravityZoneManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

@Environment(EnvType.CLIENT)
public final class NClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(GravityZoneSyncPayload.TYPE, (payload, context) ->
            context.client().execute(() -> GravityZoneManager.updateZones(payload.zones()))
        );
    }
}
