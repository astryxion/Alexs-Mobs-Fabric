package com.github.alexthe666.alexsmobs.mixin;

import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PistonMovingBlockEntity.class)
public class PistonMovingBlockEntityMixin {

    @ModifyExpressionValue(method = "moveCollidedEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private static boolean alexsmobs$slugSlimeLaunches(boolean slime, Level level, BlockPos pos, float progress, PistonMovingBlockEntity piston) {
        return slime || piston.getMovedState().is(AMBlockRegistry.BANANA_SLUG_SLIME_BLOCK);
    }
}
