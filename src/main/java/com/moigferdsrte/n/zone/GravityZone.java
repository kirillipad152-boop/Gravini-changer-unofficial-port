package com.moigferdsrte.n.zone;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public record GravityZone(
    String name,
    ResourceKey<Level> dimension,
    double minX,
    double minY,
    double minZ,
    double maxX,
    double maxY,
    double maxZ,
    Direction direction
) {
    public static final Codec<GravityZone> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.fieldOf("name").forGetter(GravityZone::name),
        ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(GravityZone::dimension),
        Codec.DOUBLE.fieldOf("minX").forGetter(GravityZone::minX),
        Codec.DOUBLE.fieldOf("minY").forGetter(GravityZone::minY),
        Codec.DOUBLE.fieldOf("minZ").forGetter(GravityZone::minZ),
        Codec.DOUBLE.fieldOf("maxX").forGetter(GravityZone::maxX),
        Codec.DOUBLE.fieldOf("maxY").forGetter(GravityZone::maxY),
        Codec.DOUBLE.fieldOf("maxZ").forGetter(GravityZone::maxZ),
        Direction.CODEC.fieldOf("direction").forGetter(GravityZone::direction)
    ).apply(instance, GravityZone::new));

    public static GravityZone fromAABB(
        final String name,
        final ResourceKey<Level> dimension,
        final AABB box,
        final Direction direction
    ) {
        return new GravityZone(
            name,
            dimension,
            box.minX, box.minY, box.minZ,
            box.maxX, box.maxY, box.maxZ,
            direction
        );
    }

    public AABB box() {
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }
}
