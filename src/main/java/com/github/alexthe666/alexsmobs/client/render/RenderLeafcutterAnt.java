package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.AlexsMobsClientKeys;
import com.github.alexthe666.alexsmobs.client.model.ModelLeafcutterAnt;
import com.github.alexthe666.alexsmobs.client.model.ModelLeafcutterAntQueen;
import com.github.alexthe666.alexsmobs.client.render.layer.LayerLeafcutterAntLeaf;
import com.github.alexthe666.alexsmobs.entity.EntityLeafcutterAnt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;

public class RenderLeafcutterAnt extends MobRenderer<EntityLeafcutterAnt, LivingEntityRenderState, CitadelEntityModelBridge<EntityLeafcutterAnt>> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/leafcutter_ant.png");
    private static final Identifier TEXTURE_QUEEN = Identifier.parse("alexsmobs:textures/entity/leafcutter_ant_queen.png");
    private static final Identifier TEXTURE_ANGRY = Identifier.parse("alexsmobs:textures/entity/leafcutter_ant_angry.png");
    private static final Identifier TEXTURE_QUEEN_ANGRY = Identifier.parse("alexsmobs:textures/entity/leafcutter_ant_queen_angry.png");
    private final CitadelEntityModelBridge<EntityLeafcutterAnt> bridgeAnt;
    private final CitadelEntityModelBridge<EntityLeafcutterAnt> bridgeQueen;

    public RenderLeafcutterAnt(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new CitadelEntityModelBridge<>(new ModelLeafcutterAnt()), 0.25F);
        this.bridgeAnt = this.getModel();
        this.bridgeQueen = new CitadelEntityModelBridge<>(new ModelLeafcutterAntQueen());
        this.addLayer(new LayerLeafcutterAntLeaf(this));
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public void submit(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraState) {
        this.model = AlexsMobsClientKeys.getLiving(state) instanceof EntityLeafcutterAnt ant && ant.isQueen() ? this.bridgeQueen : this.bridgeAnt;
        super.submit(state, poseStack, submitNodeCollector, cameraState);
    }

    @Override
    protected void setupRotations(LivingEntityRenderState state, PoseStack matrixStackIn, float ageInTicks, float rotationYaw) {
        EntityLeafcutterAnt entityLiving = AlexsMobsClientKeys.getLiving(state) instanceof EntityLeafcutterAnt a ? a : null;
        if (entityLiving == null) {
            super.setupRotations(state, matrixStackIn, ageInTicks, rotationYaw);
            return;
        }
        float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
        float bodyRot = state.bodyRot;
        if (this.isShaking(state)) {
            bodyRot += (float) (Math.cos((double) entityLiving.tickCount * 3.25D) * Math.PI * (double) 0.4F);
        }
        float trans = state.isBaby ? 0.25F : 0.5F;
        Pose pose = state.pose;
        if (pose != Pose.SLEEPING) {
            float progresso = 1F - (entityLiving.prevAttachChangeProgress + (entityLiving.attachChangeProgress - entityLiving.prevAttachChangeProgress) * partialTicks);

            if (entityLiving.getAttachmentFacing() == Direction.DOWN) {
                matrixStackIn.mulPose(Axis.YP.rotationDegrees(180.0F - bodyRot));
                matrixStackIn.translate(0.0D, trans, 0.0D);
                if (entityLiving.yOld <= entityLiving.getY()) {
                    matrixStackIn.mulPose(Axis.XP.rotationDegrees(90 * (1 - progresso)));
                } else {
                    matrixStackIn.mulPose(Axis.XP.rotationDegrees(-90 * (1 - progresso)));
                }
                matrixStackIn.translate(0.0D, -trans, 0.0D);

            } else if (entityLiving.getAttachmentFacing() == Direction.UP) {
                matrixStackIn.mulPose(Axis.YP.rotationDegrees(180.0F - bodyRot));
                matrixStackIn.mulPose(Axis.XP.rotationDegrees(180));
                matrixStackIn.mulPose(Axis.YP.rotationDegrees(180));
                matrixStackIn.translate(0.0D, -trans, 0.0D);

            } else {
                matrixStackIn.translate(0.0D, trans, 0.0D);
                switch (entityLiving.getAttachmentFacing()) {
                    case NORTH:
                        matrixStackIn.mulPose(Axis.XP.rotationDegrees(90.0F * progresso));
                        matrixStackIn.mulPose(Axis.ZP.rotationDegrees(0));
                        break;
                    case SOUTH:
                        matrixStackIn.mulPose(Axis.YP.rotationDegrees(180.0F));
                        matrixStackIn.mulPose(Axis.XP.rotationDegrees(90.0F * progresso));
                        break;
                    case WEST:
                        matrixStackIn.mulPose(Axis.XP.rotationDegrees(90.0F));
                        matrixStackIn.mulPose(Axis.YP.rotationDegrees(90F - 90.0F * progresso));
                        matrixStackIn.mulPose(Axis.ZP.rotationDegrees(-90.0F));
                        break;
                    case EAST:
                        matrixStackIn.mulPose(Axis.XP.rotationDegrees(90.0F));
                        matrixStackIn.mulPose(Axis.YP.rotationDegrees(90.0F * progresso - 90F));
                        matrixStackIn.mulPose(Axis.ZP.rotationDegrees(90.0F));
                        break;
                    default:
                        break;
                }
                matrixStackIn.translate(0.0D, -trans, 0.0D);
            }
        }

        if (state.deathTime > 0) {
            float f = ((float) state.deathTime + partialTicks - 1.0F) / 20.0F * 1.6F;
            f = Mth.sqrt(f);
            if (f > 1.0F) {
                f = 1.0F;
            }

            matrixStackIn.mulPose(Axis.ZP.rotationDegrees(f * this.getFlipDegrees()));
        } else if (state.isAutoSpinAttack) {
            matrixStackIn.mulPose(Axis.XP.rotationDegrees(-90.0F - state.xRot));
            matrixStackIn.mulPose(Axis.YP.rotationDegrees(((float) entityLiving.tickCount + partialTicks) * -75.0F));
        } else if (entityLiving.hasCustomName()) {
            String s = ChatFormatting.stripFormatting(entityLiving.getName().getString());
            if (("Dinnerbone".equals(s) || "Grumm".equals(s))) {
                matrixStackIn.translate(0.0D, (double) (entityLiving.getBbHeight() + 0.1F), 0.0D);
                matrixStackIn.mulPose(Axis.ZP.rotationDegrees(180.0F));
            }
        }
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        EntityLeafcutterAnt entity = AlexsMobsClientKeys.getLiving(state) instanceof EntityLeafcutterAnt a ? a : null;
        if (entity == null) {
            return TEXTURE;
        }
        if (entity.getRemainingPersistentAngerTime() > 0) {
            return entity.isQueen() ? TEXTURE_QUEEN_ANGRY : TEXTURE_ANGRY;
        } else {
            return entity.isQueen() ? TEXTURE_QUEEN : TEXTURE;
        }
    }
}
