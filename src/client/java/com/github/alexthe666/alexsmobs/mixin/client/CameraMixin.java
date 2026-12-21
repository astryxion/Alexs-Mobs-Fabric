package com.github.alexthe666.alexsmobs.mixin.client;

import com.github.alexthe666.alexsmobs.effect.AMEffectRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {

    @Inject(method = "setup", at = @At("TAIL"))
    private void alexsmobs$earthquakeShake(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        MobEffectInstance earthquake = player == null ? null : player.getEffect(AMEffectRegistry.holder(AMEffectRegistry.EARTHQUAKE));
        if (earthquake != null && !minecraft.isPaused()) {
            float intensity = (Math.min(10, earthquake.getDuration()) + partialTick) * 0.1F * minecraft.options.screenEffectScale().get().floatValue();
            RandomSource rng = player.getRandom();
            ((Camera) (Object) this).move(rng.nextFloat() * 0.1F * intensity, rng.nextFloat() * 0.2F * intensity, rng.nextFloat() * 0.4F * intensity);
        }
    }
}
