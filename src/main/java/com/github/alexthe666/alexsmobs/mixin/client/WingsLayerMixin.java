package com.github.alexthe666.alexsmobs.mixin.client;

import com.github.alexthe666.alexsmobs.client.render.item.CustomArmorRenderProperties;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WingsLayer.class)
public class WingsLayerMixin {

    @Unique
    private static final Identifier ALEXSMOBS$TARANTULA_HAWK_ELYTRA = Identifier.fromNamespaceAndPath("alexsmobs", "textures/armor/tarantula_hawk_elytra.png");

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void alexsmobs$tarantulaHawkElytra(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, HumanoidRenderState state, float yRot, float xRot, CallbackInfo ci) {
        if (!state.chestEquipment.is(AMItemRegistry.TARANTULA_HAWK_ELYTRA)) {
            return;
        }
        if (CustomArmorRenderProperties.ELYTRA_MODEL == null) {
            CustomArmorRenderProperties.initializeModels();
        }
        collector.submitModel(CustomArmorRenderProperties.ELYTRA_MODEL, state, poseStack, RenderTypes.armorCutoutNoCull(ALEXSMOBS$TARANTULA_HAWK_ELYTRA), lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        if (state.chestEquipment.hasFoil()) {
            collector.order(1).submitModel(CustomArmorRenderProperties.ELYTRA_MODEL, state, poseStack, RenderTypes.armorEntityGlint(), lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        }
        ci.cancel();
    }
}
