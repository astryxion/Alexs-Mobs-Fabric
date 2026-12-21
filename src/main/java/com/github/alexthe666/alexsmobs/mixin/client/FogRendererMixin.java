package com.github.alexthe666.alexsmobs.mixin.client;

import com.github.alexthe666.alexsmobs.effect.AMEffectRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogRendererMixin {

    @Unique
    private static int alexsmobs$powerDownStart = -1;
    @Unique
    private static int alexsmobs$powerDownLast = -1;

    @Inject(method = "setupFog", at = @At("RETURN"))
    private void alexsmobs$powerDown(Camera camera, int renderDistanceInChunks, DeltaTracker deltaTracker, float darkenWorldAmount, ClientLevel level, CallbackInfoReturnable<FogData> cir) {
        LocalPlayer player = Minecraft.getInstance().player;
        MobEffectInstance instance = player == null ? null : player.getEffect(AMEffectRegistry.holder(AMEffectRegistry.POWER_DOWN));
        if (instance == null) {
            alexsmobs$powerDownLast = -1;
            return;
        }
        int duration = instance.getDuration();
        if (duration > alexsmobs$powerDownLast) {
            alexsmobs$powerDownStart = duration;
        }
        alexsmobs$powerDownLast = duration;
        FogData fog = cir.getReturnValue();
        fog.color.set(0.0F, 0.0F, 0.0F, 1.0F);
        if (camera.getFluidInCamera() == FogType.NONE) {
            float initEnd = Math.min(fog.environmentalEnd, fog.renderDistanceEnd);
            float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(true);
            float f = Math.min(20, Math.min(alexsmobs$powerDownStart - duration + partialTicks, duration + partialTicks)) * 0.05F;
            fog.environmentalStart = -8.0F;
            fog.environmentalEnd = 8.0F + (1 - f) * Math.max(0, initEnd - 8.0F);
            fog.skyEnd = fog.environmentalEnd;
            fog.cloudEnd = fog.environmentalEnd;
        }
    }
}
