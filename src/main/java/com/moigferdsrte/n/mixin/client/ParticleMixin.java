package com.moigferdsrte.n.mixin.client;

import com.moigferdsrte.n.zone.GravityZoneManager;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FallingDustParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Particle.class)
public abstract class ParticleMixin {
    @Shadow
    protected ClientLevel level;

    @Shadow
    protected double x;

    @Shadow
    protected double y;

    @Shadow
    protected double z;

    @Shadow
    protected double yd;

    @Unique
    private static final double GRAVITY_INCREMENT = 0.003;

    @Unique
    private static final double TERMINAL_VELOCITY = 0.14;

    @WrapMethod(method = "move")
    private void n$moveWithZoneGravity(
        final double xd,
        final double yd,
        final double zd,
        final Operation<Void> original
    ) {
        if (!((Object)this instanceof FallingDustParticle)) {
            original.call(xd, yd, zd);
            return;
        }

        Direction gravityDirection = GravityZoneManager.getZoneDirectionAt(
            this.level.dimension(),
            this.x,
            this.y,
            this.z
        );
        if (gravityDirection == null || gravityDirection == Direction.DOWN) {
            original.call(xd, yd, zd);
            return;
        }

        double gravityX = gravityDirection.getStepX() * GRAVITY_INCREMENT;
        double gravityY = gravityDirection.getStepY() * GRAVITY_INCREMENT;
        double gravityZ = gravityDirection.getStepZ() * GRAVITY_INCREMENT;
        double newXd = xd + gravityX;
        double newYd = yd + gravityY;
        double newZd = zd + gravityZ;

        double speedTowardGravity = newXd * gravityDirection.getStepX()
            + newYd * gravityDirection.getStepY()
            + newZd * gravityDirection.getStepZ();
        if (speedTowardGravity > TERMINAL_VELOCITY) {
            double excess = speedTowardGravity - TERMINAL_VELOCITY;
            newXd -= gravityDirection.getStepX() * excess;
            newYd -= gravityDirection.getStepY() * excess;
            newZd -= gravityDirection.getStepZ() * excess;
        }

        original.call(newXd, newYd, newZd);

        // FallingDustParticle.tick() applies world-down `yd -= 0.003` and clamps
        // `yd = max(yd, -0.14)` right after move(). Bake in the compensation so the
        // stored velocity remains correct for the next tick instead of drifting down.
        this.yd = newYd + GRAVITY_INCREMENT;
    }
}