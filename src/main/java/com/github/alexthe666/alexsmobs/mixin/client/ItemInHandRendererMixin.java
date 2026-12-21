package com.github.alexthe666.alexsmobs.mixin.client;

import com.github.alexthe666.alexsmobs.entity.IFalconry;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.github.alexthe666.alexsmobs.item.ItemDimensionalCarver;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class ItemInHandRendererMixin {

    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void alexsmobs$falconryHand(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState, float frameInterp, float xRot, InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, CallbackInfo ci) {
        if (Minecraft.getInstance().getCameraEntity() instanceof IFalconry) {
            ci.cancel();
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (hand != InteractionHand.MAIN_HAND || player == null) {
            return;
        }
        boolean leftHand = false;
        if (player.getMainHandItem().is(AMItemRegistry.FALCONRY_GLOVE)) {
            leftHand = player.getMainArm() == HumanoidArm.LEFT;
        } else if (player.getOffhandItem().is(AMItemRegistry.FALCONRY_GLOVE)) {
            leftHand = player.getMainArm() != HumanoidArm.LEFT;
        }
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        for (Entity entity : player.getPassengers()) {
            if (entity instanceof IFalconry falconry) {
                EntityRenderState state = dispatcher.extractEntity(entity, frameInterp);
                poseStack.pushPose();
                poseStack.scale(0.5F, 0.5F, 0.5F);
                poseStack.translate(leftHand ? -falconry.getHandOffset() : falconry.getHandOffset(), -0.6F, -1F);
                poseStack.rotate(Axis.YP.rotationDegrees(player.getPreciseBodyRotation(frameInterp)));
                poseStack.rotate((leftHand ? Axis.YP : Axis.YN).rotationDegrees(90));
                dispatcher.getRenderer(state).submit(state, poseStack, collector, new CameraRenderState());
                poseStack.popPose();
            }
        }
    }

    @Inject(method = "applyItemArmAttackTransform", at = @At("HEAD"), cancellable = true)
    private void alexsmobs$carverSwingTranslatesOnly(PoseStack poseStack, HumanoidArm arm, float attackValue, CallbackInfo ci) {
        if (Minecraft.getInstance().player.getUseItem().getItem() instanceof ItemDimensionalCarver) {
            ci.cancel();
        }
    }
}
