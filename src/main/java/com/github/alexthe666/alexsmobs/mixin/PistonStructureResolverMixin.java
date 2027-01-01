package com.github.alexthe666.alexsmobs.mixin;

import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonStructureResolver.class)
public class PistonStructureResolverMixin {

    @Inject(method = "isSticky", at = @At("HEAD"), cancellable = true)
    private static void alexsmobs$slugSlimeIsSticky(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (state.is(AMBlockRegistry.BANANA_SLUG_SLIME_BLOCK)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "canStickToEachOther", at = @At("HEAD"), cancellable = true)
    private static void alexsmobs$slugSlimeIgnoresOtherSlime(BlockState first, BlockState second, CallbackInfoReturnable<Boolean> cir) {
        if (alexsmobs$isSlugAndOtherSlime(first, second) || alexsmobs$isSlugAndOtherSlime(second, first)) {
            cir.setReturnValue(false);
        }
    }

    private static boolean alexsmobs$isSlugAndOtherSlime(BlockState slug, BlockState other) {
        return slug.is(AMBlockRegistry.BANANA_SLUG_SLIME_BLOCK) && (other.is(Blocks.SLIME_BLOCK) || other.is(Blocks.HONEY_BLOCK));
    }
}
