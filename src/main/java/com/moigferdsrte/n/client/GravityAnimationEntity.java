package com.moigferdsrte.n.client;

import net.minecraft.core.Direction;
import org.joml.Quaternionf;

public interface GravityAnimationEntity {
    Quaternionf n$getVisualGravityRotation(Direction gravityDirection);
}
