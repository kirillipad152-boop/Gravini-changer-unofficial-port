package com.moigferdsrte.n.zone;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GravityZoneSavedData extends SavedData {
    public static final String DATA_ID = "nr_zones";

    public static final Codec<GravityZoneSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.list(GravityZone.CODEC).fieldOf("zones").forGetter(data -> data.zones)
    ).apply(instance, GravityZoneSavedData::new));

    public static final SavedDataType<GravityZoneSavedData> TYPE = new SavedDataType<>(
        DATA_ID,
        GravityZoneSavedData::new,
        CODEC,
        DataFixTypes.LEVEL
    );

    private final List<GravityZone> zones = new ArrayList<>();

    public GravityZoneSavedData() {
    }

    public GravityZoneSavedData(final List<GravityZone> zones) {
        this.zones.addAll(zones);
    }

    public static GravityZoneSavedData get(final MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        return overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    public List<GravityZone> getZones() {
        return zones;
    }

    public Optional<GravityZone> getZone(final String name) {
        return zones.stream().filter(zone -> zone.name().equals(name)).findFirst();
    }

    public boolean addZone(final GravityZone zone) {
        if (zones.stream().anyMatch(existing -> existing.name().equals(zone.name()))) {
            return false;
        }

        zones.add(zone);
        this.setDirty();
        return true;
    }

    public boolean removeZone(final String name) {
        boolean removed = zones.removeIf(zone -> zone.name().equals(name));
        if (removed) {
            this.setDirty();
        }

        return removed;
    }

    public void clearZones() {
        if (!zones.isEmpty()) {
            zones.clear();
            this.setDirty();
        }
    }
}
