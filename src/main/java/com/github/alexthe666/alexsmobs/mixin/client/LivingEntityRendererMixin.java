package com.github.alexthe666.alexsmobs.mixin.client;

import com.github.alexthe666.alexsmobs.client.AlexsMobsClientKeys;
import com.github.alexthe666.alexsmobs.client.event.ClientEvents;
import com.github.alexthe666.alexsmobs.effect.AMEffectRegistry;
import com.github.alexthe666.alexsmobs.effect.EffectClinging;
import com.github.alexthe666.alexsmobs.entity.AMEntityRegistry;
import com.github.alexthe666.alexsmobs.entity.EntityBaldEagle;
import com.github.alexthe666.alexsmobs.entity.util.RockyChestplateUtil;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {

    @ModifyExpressionValue(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isPassenger()Z"))
    private boolean alexsmobs$standOnVehicle(boolean riding, LivingEntity entity) {
        return riding && AMEntityRegistry.isSittingPassenger(entity);
    }

    @Unique
    private static final RenderStateDataKey<Vector3f> ENDER_FLU_JITTER = RenderStateDataKey.create(() -> "alexsmobs:ender_flu_jitter");

    /** 26.1 submit pipeline: replaces NeoForge {@code RenderLivingEvent.Pre} for rocky chestplate roll. */
    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void alexsmobs$preSubmitLiving(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        LivingEntity entity = AlexsMobsClientKeys.getLiving(state);
        if (entity != null && RockyChestplateUtil.isRockyRolling(entity)) {
            ClientEvents.getInstance().renderRockyRolling(entity, state, poseStack, collector);
            ci.cancel();
            return;
        }
        Vector3f jitter = state.getData(ENDER_FLU_JITTER);
        if (jitter != null) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees((float) (Math.cos(Mth.floor(state.ageInTicks) * 7F) * Math.PI * 1.2F)));
            poseStack.translate(jitter.x, jitter.y, jitter.z);
        }
    }

    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("RETURN")
    )
    private void alexsmobs$postSubmitLiving(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        if (state.getData(ENDER_FLU_JITTER) != null) {
            poseStack.popPose();
        }
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void alexsmobs$extractEnderFlu(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
        if (entity.hasEffect(AMEffectRegistry.holder(AMEffectRegistry.ENDER_FLU))) {
            RandomSource random = entity.getRandom();
            float vibrate = 0.05F;
            state.setData(ENDER_FLU_JITTER, new Vector3f((random.nextFloat() - 0.5F) * vibrate, (random.nextFloat() - 0.5F) * vibrate, (random.nextFloat() - 0.5F) * vibrate));
        }
    }

    @Inject(method = "isEntityUpsideDown(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    private void alexsmobs$isEntityUpsideDown(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (EffectClinging.isFlippedUpsideDown(entity) || entity.hasEffect(AMEffectRegistry.holder(AMEffectRegistry.DEBILITATING_STING)) && entity.getType().builtInRegistryHolder().is(EntityTypeTags.ARTHROPOD) && entity.getBbWidth() > entity.getBbHeight()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z", at = @At("HEAD"), cancellable = true)
    private void alexsmobs$hideOwnNameWhileSteeringEagle(LivingEntity entity, double distanceToCameraSq, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (entity == mc.player && mc.getCameraEntity() instanceof EntityBaldEagle && mc.hasSingleplayerServer()) {
            cir.setReturnValue(false);
        }
    }
}
