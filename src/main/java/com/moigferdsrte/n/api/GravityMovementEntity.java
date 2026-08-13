package com.moigferdsrte.n.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public interface GravityMovementEntity {
    Vec3 n$getLastMoveDelta();

    void n$rememberGravityCore(BlockPos pos, int tick);

    @Nullable BlockPos n$getLastGravityCore();

    int n$getLastGravityCoreTick();

    void n$clearGravityCore();
}
