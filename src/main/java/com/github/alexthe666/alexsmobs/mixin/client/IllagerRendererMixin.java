package com.github.alexthe666.alexsmobs.mixin.client;

import com.github.alexthe666.alexsmobs.entity.AMEntityRegistry;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(IllagerRenderer.class)
public class IllagerRendererMixin {

    @ModifyExpressionValue(method = "extractRenderState(Lnet/minecraft/world/entity/monster/illager/AbstractIllager;Lnet/minecraft/client/renderer/entity/state/IllagerRenderState;F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/illager/AbstractIllager;isPassenger()Z"))
    private boolean alexsmobs$standOnVehicle(boolean riding, AbstractIllager entity) {
        return riding && AMEntityRegistry.isSittingPassenger(entity);
    }
}
