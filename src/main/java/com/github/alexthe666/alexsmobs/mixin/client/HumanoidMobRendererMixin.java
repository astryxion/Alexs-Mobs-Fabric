package com.github.alexthe666.alexsmobs.mixin.client;

import com.github.alexthe666.alexsmobs.entity.AMEntityRegistry;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HumanoidMobRenderer.class)
public class HumanoidMobRendererMixin {

    @ModifyExpressionValue(method = "extractHumanoidRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isPassenger()Z"))
    private static boolean alexsmobs$standOnVehicle(boolean riding, LivingEntity entity) {
        return riding && AMEntityRegistry.isSittingPassenger(entity);
    }
}
