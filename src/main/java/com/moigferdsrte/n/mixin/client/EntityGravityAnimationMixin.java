package com.moigferdsrte.n.mixin.client;

import com.moigferdsrte.n.api.GravityCoreAnimationEntity;
import com.moigferdsrte.n.api.GravityMovementEntity;
import com.moigferdsrte.n.client.GravityAnimationEntity;
import com.moigferdsrte.n.client.GravityCoreRotationAnimation;
import com.moigferdsrte.n.client.GravityRotationAnimation;
import com.moigferdsrte.n.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public abstract class EntityGravityAnimationMixin implements GravityAnimationEntity, GravityCoreAnimationEntity {
    @Unique
    private final GravityRotationAnimation n$gravityRotationAnimation = new GravityRotationAnimation();

    @Unique
    private final GravityCoreRotationAnimation n$coreRotationAnimation = new GravityCoreRotationAnimation();

    @Unique
    private boolean n$coreTransitionActive;

    @Unique
    private Direction n$observedGravityDirection = Direction.DOWN;

    @Unique
    private boolean n$gravityDirectionInitialized;

    @Override
    public void n$startCoreGravityTransition(
        final Direction previousGravity,
        final Direction targetGravity
    ) {
        long nowNanos = System.nanoTime();
        this.n$coreRotationAnimation.start(previousGravity, targetGravity, nowNanos);
        // 核心动画只覆盖过渡阶段；完成后回到标准重力姿态，保证输入坐标系与视角一致。
        this.n$gravityRotationAnimation.forceSet(targetGravity, nowNanos);
        this.n$coreTransitionActive = true;
    }

    @Override
    public Quaternionf n$getVisualGravityRotation(final Direction gravityDirection) {
        long nowNanos = System.nanoTime();
        if (!this.n$gravityDirectionInitialized) {
            this.n$observedGravityDirection = gravityDirection;
            this.n$gravityDirectionInitialized = true;
        } else if (gravityDirection != this.n$observedGravityDirection) {
            if (this.n$hasRecentCoreContact()) {
                this.n$startCoreGravityTransition(
                    this.n$observedGravityDirection,
                    gravityDirection
                );
            }
            this.n$observedGravityDirection = gravityDirection;
        }

        if (this.n$coreTransitionActive
            && this.n$coreRotationAnimation.isActive(nowNanos)) {
            return this.n$coreRotationAnimation.getRotation(nowNanos);
        }
        this.n$coreTransitionActive = false;
        return this.n$gravityRotationAnimation.getRotation(gravityDirection, nowNanos);
    }

    @Unique
    private boolean n$hasRecentCoreContact() {
        Entity entity = (Entity)(Object)this;
        if (!(entity instanceof GravityMovementEntity movementEntity)) {
            return false;
        }

        BlockPos corePos = movementEntity.n$getLastGravityCore();
        if (corePos == null || entity.tickCount - movementEntity.n$getLastGravityCoreTick() > 2) {
            return false;
        }

        return entity.level().getBlockState(corePos).is(ModBlocks.GRAVITY_CORE)
            && entity.distanceToSqr(
                corePos.getX() + 0.5D,
                corePos.getY() + 0.5D,
                corePos.getZ() + 0.5D
            ) < 9.0D;
    }
}
