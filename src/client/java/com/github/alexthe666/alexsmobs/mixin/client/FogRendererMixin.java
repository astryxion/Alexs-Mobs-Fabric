package com.github.alexthe666.alexsmobs.mixin.client;

import com.github.alexthe666.alexsmobs.config.AMConfig;
import com.github.alexthe666.alexsmobs.effect.AMEffectRegistry;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogRendererMixin {

    @Shadow
    private static float fogRed;
    @Shadow
    private static float fogGreen;
    @Shadow
    private static float fogBlue;

    @Unique
    private static int alexsmobs$powerDownStart = -1;
    @Unique
    private static int alexsmobs$powerDownLast = -1;

    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void alexsmobs$powerDownColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!AMConfig.shadersCompat && minecraft.player != null && minecraft.player.hasEffect(AMEffectRegistry.holder(AMEffectRegistry.POWER_DOWN))) {
            fogRed = 0.0F;
            fogGreen = 0.0F;
            fogBlue = 0.0F;
            RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
        }
    }

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void alexsmobs$customFog(Camera camera, FogRenderer.FogMode fogMode, float viewDistance, boolean thickFog, float partialTick, CallbackInfo ci) {
        if (AMConfig.shadersCompat) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        if (camera.getFluidInCamera() == FogType.LAVA && minecraft.player.hasEffect(AMEffectRegistry.holder(AMEffectRegistry.LAVA_VISION))) {
            RenderSystem.setShaderFogStart(-8.0F);
            RenderSystem.setShaderFogEnd(50.0F);
            return;
        }
        MobEffectInstance instance = minecraft.player.getEffect(AMEffectRegistry.holder(AMEffectRegistry.POWER_DOWN));
        if (instance == null) {
            alexsmobs$powerDownLast = -1;
            return;
        }
        int duration = instance.getDuration();
        if (duration > alexsmobs$powerDownLast) {
            alexsmobs$powerDownStart = duration;
        }
        alexsmobs$powerDownLast = duration;
        if (camera.getFluidInCamera() == FogType.NONE) {
            float initEnd = RenderSystem.getShaderFogEnd();
            float tickDelta = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
            float f = Math.min(20, Math.min(alexsmobs$powerDownStart - duration + tickDelta, duration + tickDelta)) * 0.05F;
            RenderSystem.setShaderFogStart(-8.0F);
            RenderSystem.setShaderFogEnd(8.0F + (1 - f) * Math.max(0, initEnd - 8.0F));
        }
    }
}
