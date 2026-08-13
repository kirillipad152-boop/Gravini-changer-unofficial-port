package com.moigferdsrte.n.network;

import com.moigferdsrte.n.N;
import com.moigferdsrte.n.zone.GravityZone;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public record GravityZoneSyncPayload(List<GravityZone> zones) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<GravityZoneSyncPayload> TYPE =
        new CustomPacketPayload.Type<>(N.id("gravity_zones"));

    public static final StreamCodec<FriendlyByteBuf, GravityZoneSyncPayload> STREAM_CODEC =
        StreamCodec.of(GravityZoneSyncPayload::encode, GravityZoneSyncPayload::decode);

    private static void encode(final FriendlyByteBuf buf, final GravityZoneSyncPayload payload) {
        List<GravityZone> zones = payload.zones();
        buf.writeVarInt(zones.size());
        for (GravityZone zone : zones) {
            buf.writeUtf(zone.name());
            buf.writeIdentifier(zone.dimension().identifier());
            buf.writeDouble(zone.minX());
            buf.writeDouble(zone.minY());
            buf.writeDouble(zone.minZ());
            buf.writeDouble(zone.maxX());
            buf.writeDouble(zone.maxY());
            buf.writeDouble(zone.maxZ());
            Direction.STREAM_CODEC.encode(buf, zone.direction());
        }
    }

    private static GravityZoneSyncPayload decode(final FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<GravityZone> zones = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            String name = buf.readUtf();
            ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, buf.readIdentifier());
            double minX = buf.readDouble();
            double minY = buf.readDouble();
            double minZ = buf.readDouble();
            double maxX = buf.readDouble();
            double maxY = buf.readDouble();
            double maxZ = buf.readDouble();
            Direction direction = Direction.STREAM_CODEC.decode(buf);
            zones.add(new GravityZone(name, dimension, minX, minY, minZ, maxX, maxY, maxZ, direction));
        }

        return new GravityZoneSyncPayload(zones);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}