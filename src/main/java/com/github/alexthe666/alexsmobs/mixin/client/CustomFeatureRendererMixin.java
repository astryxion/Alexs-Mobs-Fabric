package com.github.alexthe666.alexsmobs.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Map;

@Mixin(CustomFeatureRenderer.class)
public class CustomFeatureRendererMixin {

    @ModifyArg(method = {"renderSolid", "renderTranslucent"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;render(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lcom/mojang/blaze3d/vertex/VertexConsumer;)V"))
    private VertexConsumer alexsmobs$separateStrips(VertexConsumer buffer, @Local(argsOnly = true) MultiBufferSource.BufferSource bufferSource, @Local Map.Entry<RenderType, ?> entry) {
        return entry.getKey().canConsolidateConsecutiveGeometry() ? buffer : bufferSource.getBuffer(entry.getKey());
    }
}
