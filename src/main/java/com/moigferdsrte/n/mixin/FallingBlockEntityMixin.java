package com.moigferdsrte.n.mixin;

import com.moigferdsrte.n.util.GravityDirectionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin {
    @Unique
    private Direction n$gravityDirection() {
        return GravityDirectionUtil.getGravityDirection((Entity)(Object)this);
    }

    @Redirect(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/BlockPos;below()Lnet/minecraft/core/BlockPos;"
        )
    )
    private BlockPos n$getSupportPos(final BlockPos pos) {
        Direction gravityDirection = this.n$gravityDirection();
        return gravityDirection == Direction.DOWN ? pos.below() : pos.relative(gravityDirection);
    }

    @ModifyArg(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/context/DirectionalPlaceContext;<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Direction;)V"
        ),
        index = 2
    )
    private Direction n$placeContextLookingDirection(final Direction direction) {
        Direction gravityDirection = this.n$gravityDirection();
        return gravityDirection == Direction.DOWN ? direction : gravityDirection;
    }

    @ModifyArg(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/context/DirectionalPlaceContext;<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Direction;)V"
        ),
        index = 4
    )
    private Direction n$placeContextClickedDirection(final Direction direction2) {
        Direction gravityDirection = this.n$gravityDirection();
        return gravityDirection == Direction.DOWN ? direction2 : gravityDirection.getOpposite();
    }
}