package com.github.alexthe666.alexsmobs.mixin.client;

import com.github.alexthe666.alexsmobs.config.AMConfig;
import com.github.alexthe666.alexsmobs.effect.EffectClinging;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Unique
    private static final Identifier ALEXSMOBS$CLINGING_FLIP = Identifier.fromNamespaceAndPath("alexsmobs", "clinging_flip");

    @Shadow
    @Final
    private List<Identifier> requestedPostEffects;

    @Inject(method = "update", at = @At("TAIL"))
    private void alexsmobs$clingingFlip(DeltaTracker deltaTracker, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (AMConfig.clingingFlipEffect && !AMConfig.shadersCompat && minecraft.player != null && EffectClinging.isFlippedUpsideDown(minecraft.player)) {
            this.requestedPostEffects.add(ALEXSMOBS$CLINGING_FLIP);
        }
    }
}
