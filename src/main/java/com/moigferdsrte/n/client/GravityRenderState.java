package com.moigferdsrte.n.client;

import org.joml.Quaternionf;

public interface GravityRenderState {
    Quaternionf n$getGravityRotation();

    void n$setGravityRotation(Quaternionf rotation);
}
