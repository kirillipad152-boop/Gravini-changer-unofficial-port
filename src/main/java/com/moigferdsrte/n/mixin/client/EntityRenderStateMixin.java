package com.moigferdsrte.n.mixin.client;

import com.moigferdsrte.n.client.GravityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements GravityRenderState {
    @Unique
    private final Quaternionf n$gravityRotation = new Quaternionf();

    @Override
    public Quaternionf n$getGravityRotation() {
        return this.n$gravityRotation;
    }

    @Override
    public void n$setGravityRotation(final Quaternionf rotation) {
        this.n$gravityRotation.set(rotation);
    }
}
