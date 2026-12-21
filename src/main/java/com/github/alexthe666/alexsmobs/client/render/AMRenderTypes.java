package com.github.alexthe666.alexsmobs.client.render;

import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.util.function.Function;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.util.Util;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

/**
 * Custom {@link RenderType} factories for Alex's Mobs. Minecraft 26.1 uses {@link RenderSetup} instead of
 * {@code RenderStateShard} / {@code CompositeState}.
 */
public final class AMRenderTypes {

    private AMRenderTypes() {
    }

    public static final Identifier STATIC_TEXTURE = Identifier.parse("alexsmobs:textures/static.png");


    private static Matrix4f rainbowMatrix1(float in, long time) {
        long i = Util.getMillis() * time;
        float f1 = (float) (i % 30000L) / 30000.0F;
        Matrix4f matrix4f = new Matrix4f().translation(0, f1, 0.0F);
        matrix4f.scale(in);
        return matrix4f;
    }

    private static Matrix4f rainbowMatrix2(float in, long time) {
        long i = Util.getMillis() * time;
        float f1 = (float) (i % 30000L) / 30000.0F;
        float f2 = (float) Math.sin(i / 30000F);
        Matrix4f matrix4f = new Matrix4f().translation(f1, f2, 0.0F);
        matrix4f.scale(in);
        return matrix4f;
    }

    private static Matrix4f staticMatrix(float in, long time) {
        long i = Util.getMillis() * time;
        float f1 = (float) (i % 30000L) / 30000.0F;
        float f2 = (float) Math.floor((i % 3000L) / 3000.0F * 4.0F);
        float f3 = (float) Math.sin(i / 30000F) * 0.05F;
        Matrix4f matrix4f = new Matrix4f().translation(f1, f2 * 0.25F + f3, 0.0F);
        matrix4f.scale(in * 1.5F, in * 0.25F, in);
        return matrix4f;
    }

    private static final TextureTransform RAINBOW_TEXTURING = new TextureTransform("entity_glint_texturing", () -> rainbowMatrix1(1.2F, 4L));
    private static final TextureTransform COMB_JELLY_TEXTURING = new TextureTransform("entity_glint_texturing", () -> rainbowMatrix1(2F, 16L));
    private static final TextureTransform RAINBOW_TEXTURING_LARGE = new TextureTransform("entity_glint_texturing", () -> rainbowMatrix2(5F, 14L));
    private static final TextureTransform WEEZER_TEXTURING = new TextureTransform("entity_glint_texturing", () -> rainbowMatrix2(7F, 16L));
    private static final TextureTransform STATIC_PORTAL_TEXTURING = new TextureTransform("entity_glint_texturing", () -> staticMatrix(1.1F, 12L));
    private static final TextureTransform STATIC_PARTICLE_TEXTURING = new TextureTransform("entity_glint_texturing", () -> staticMatrix(0.1F, 12L));
    private static final TextureTransform STATIC_ENTITY_TEXTURING = new TextureTransform("entity_glint_texturing", () -> staticMatrix(3F, 12L));

    /**
     * Entity overlay with a scrolling texture matrix. Vanilla {@link RenderPipelines#GLINT} is item-enchantment
     * geometry ({@code POSITION_TEX}, additive glint blend) and turns living models into a solid white silhouette.
     * Vanilla {@link RenderPipelines#ENERGY_SWIRL} is the same shader path but additive, which also blows out skin quads.
     */
    public static final RenderPipeline UNDERMINER_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(Identifier.parse("alexsmobs:pipeline/underminer"))
            .withVertexShader("core/entity")
            .withFragmentShader("core/entity")
            .withShaderDefine("ALPHA_CUTOUT", 0.1F)
            .withShaderDefine("EMISSIVE")
            .withShaderDefine("NO_OVERLAY")
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withShaderDefine("APPLY_TEXTURE_MATRIX")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .build();

    /**
     * Scrolling rainbow overlay on living models. Vanilla {@link RenderPipelines#GLINT} is item geometry
     * ({@code POSITION_TEX}) and cannot draw entity meshes. {@link RenderPipelines#BREEZE_WIND} is translucent
     * and replaces the skin with an opaque rainbow. This matches original Alex's Mobs: entity shader +
     * {@link BlendFunction#GLINT} + equal depth so the skin stays and the rainbow tints it.
     */
    public static final RenderPipeline RAINBOW_OVERLAY_PIPELINE = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
            .withLocation(Identifier.parse("alexsmobs:pipeline/rainbow_overlay"))
            .withShaderDefine("ALPHA_CUTOUT", 0.1F)
            .withShaderDefine("APPLY_TEXTURE_MATRIX")
            .withShaderDefine("NO_OVERLAY")
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withColorTargetState(new ColorTargetState(BlendFunction.GLINT))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.EQUAL, false))
            .build();

    private static final OitPipelineSet OIT_RAINBOW_OVERLAY = OitPipelineSet.builder("alexsmobs_rainbow_overlay", RenderPipeline.builder(RenderPipelines.OIT_ENTITY_SNIPPET)
                    .withShaderDefine("OIT_ADDITIVE")
                    .withShaderDefine("APPLY_TEXTURE_MATRIX")
                    .withShaderDefine("NO_OVERLAY")
                    .withShaderDefine("NO_CARDINAL_LIGHTING")
                    .withCull(false))
            .withDepthBoundsModifier(builder -> builder.withDepthStencilState(new DepthStencilState(CompareOp.EQUAL, false)))
            .withTransmittanceModifier(builder -> builder.withDepthStencilState(new DepthStencilState(CompareOp.EQUAL, false)))
            .withAccumulateModifier(accumulate -> accumulate.withBindGroupLayout(BindGroupLayouts.SAMPLER2).withDepthStencilState(new DepthStencilState(CompareOp.EQUAL, false)))
            .build();

    private static final OitPipelineSet OIT_ENERGY_TRANSLUCENT = OitPipelineSet.builder("alexsmobs_energy_translucent", RenderPipeline.builder(RenderPipelines.ENERGY_SWIRL_SNIPPET)).build();

    private static final OitPipelineSet OIT_GHOST_PICKAXE = OitPipelineSet.builder("alexsmobs_ghost_pickaxe", RenderPipeline.builder(RenderPipelines.OIT_ENTITY_SNIPPET)
                    .withShaderDefine("OIT_ADDITIVE")
                    .withCull(false))
            .withAccumulateModifier(accumulate -> accumulate.withBindGroupLayout(BindGroupLayouts.SAMPLER1).withBindGroupLayout(BindGroupLayouts.SAMPLER2))
            .build();

    private static final DepthStencilState EQUAL_DEPTH = new DepthStencilState(CompareOp.EQUAL, false);

    private static RenderPipeline emissivePipeline(String name, ColorTargetState color, DepthStencilState depth, boolean alphaCutout) {
        RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.ENTITY_NO_LIGHTMAP_SNIPPET, RenderPipelines.EYES_SNIPPET)
                .withLocation(Identifier.parse("alexsmobs:pipeline/" + name))
                .withShaderDefine("APPLY_TEXTURE_MATRIX")
                .withColorTargetState(color)
                .withCull(false)
                .withDepthStencilState(depth);
        if (alphaCutout) {
            builder.withShaderDefine("ALPHA_CUTOUT", 0.1F);
        }
        return builder.build();
    }

    private static OitPipelineSet emissiveOit(String name, boolean additive, boolean equalDepth) {
        RenderPipeline.Builder base = RenderPipeline.builder(RenderPipelines.OIT_ENTITY_SNIPPET, RenderPipelines.EYES_SNIPPET)
                .withShaderDefine("APPLY_TEXTURE_MATRIX")
                .withCull(false);
        if (additive) {
            base.withShaderDefine("OIT_ADDITIVE");
        }
        OitPipelineSet.Builder builder = OitPipelineSet.builder("alexsmobs_" + name, base);
        if (equalDepth) {
            builder.withDepthBoundsModifier(stage -> stage.withDepthStencilState(EQUAL_DEPTH))
                    .withTransmittanceModifier(stage -> stage.withDepthStencilState(EQUAL_DEPTH))
                    .withAccumulateModifier(stage -> stage.withDepthStencilState(EQUAL_DEPTH));
        }
        return builder.build();
    }

    private static RenderType emissiveType(String name, RenderPipeline pipeline, OitPipelineSet oit, Identifier texture, TextureTransform transform) {
        return RenderType.create(name, RenderSetup.builder(pipeline)
                .setOitPipelines(oit)
                .withTexture("Sampler0", texture)
                .setTextureTransform(transform)
                .sortOnUpload()
                .createRenderSetup());
    }

    public static final RenderPipeline STATIC_PIPELINE = emissivePipeline("static", new ColorTargetState(BlendFunction.TRANSLUCENT), EQUAL_DEPTH, true);
    public static final RenderPipeline COMB_JELLY_PIPELINE = emissivePipeline("comb_jelly_rainbow", new ColorTargetState(BlendFunction.TRANSLUCENT), EQUAL_DEPTH, true);
    public static final RenderPipeline SUNBIRD_SHINE_PIPELINE = emissivePipeline("sunbird_shine", new ColorTargetState(BlendFunction.TRANSLUCENT), DepthStencilState.DEFAULT, true);
    public static final RenderPipeline GHOST_PIPELINE = emissivePipeline("ghost", new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA), DepthStencilState.DEFAULT, false);
    public static final RenderPipeline GHOST_CRUMBLING_PIPELINE = emissivePipeline("ghost_crumbling", new ColorTargetState(BlendFunction.LIGHTNING), DepthStencilState.DEFAULT, true);
    public static final RenderPipeline EYES_ALPHA_PIPELINE = emissivePipeline("eyes_alpha", new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_ALPHA)), EQUAL_DEPTH, false);
    public static final RenderPipeline EYES_NO_FOG_PIPELINE = emissivePipeline("eyes_no_fog", new ColorTargetState(BlendFunction.LIGHTNING), DepthStencilState.DEFAULT, true);
    public static final RenderPipeline EYES_NO_CULL_PIPELINE = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
            .withLocation(Identifier.parse("alexsmobs:pipeline/eyes_no_cull"))
            .withShaderDefine("ALPHA_CUTOUT", 0.1F)
            .withShaderDefine("NO_OVERLAY")
            .withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();

    private static final OitPipelineSet OIT_STATIC = emissiveOit("static", false, true);
    private static final OitPipelineSet OIT_EMISSIVE = emissiveOit("emissive", false, false);
    private static final OitPipelineSet OIT_EMISSIVE_ADDITIVE = emissiveOit("emissive_additive", true, false);
    private static final OitPipelineSet OIT_EYES_ALPHA = emissiveOit("eyes_alpha", true, true);
    private static final OitPipelineSet OIT_EYES_NO_CULL = OitPipelineSet.builder("alexsmobs_eyes_no_cull", RenderPipeline.builder(RenderPipelines.OIT_ENTITY_SNIPPET)
                    .withShaderDefine("OIT_ADDITIVE")
                    .withShaderDefine("NO_OVERLAY")
                    .withCull(false))
            .withAccumulateModifier(accumulate -> accumulate.withBindGroupLayout(BindGroupLayouts.SAMPLER2))
            .build();

    private static final Function<Identifier, RenderType> GHOST = Util.memoize(texture -> RenderType.create("ghost_am",
            RenderSetup.builder(GHOST_PIPELINE).setOitPipelines(OIT_EMISSIVE).withTexture("Sampler0", texture).sortOnUpload().createRenderSetup()));

    private static final Function<Identifier, RenderType> FREDDY = Util.memoize(texture -> RenderType.create("freddy",
            RenderSetup.builder(RenderPipelines.ENTITY_TRANSLUCENT).setOitPipelines(RenderPipelines.OIT_ENTITY).withTexture("Sampler0", texture).useOverlay().createRenderSetup()));

    private static final Function<Identifier, RenderType> EYES_ALPHA_ENABLED = Util.memoize(texture -> RenderType.create("eye_alpha",
            RenderSetup.builder(EYES_ALPHA_PIPELINE).setOitPipelines(OIT_EYES_ALPHA).withTexture("Sampler0", texture).sortOnUpload().createRenderSetup()));

    private static final Function<Identifier, RenderType> EYES_NO_CULL = Util.memoize(texture -> RenderType.create("eyes_no_cull",
            RenderSetup.builder(EYES_NO_CULL_PIPELINE).setOitPipelines(OIT_EYES_NO_CULL).withTexture("Sampler0", texture).useLightmap().createRenderSetup()));

    private static final Function<Identifier, RenderType> EYES_NO_FOG = Util.memoize(texture -> RenderType.create("eyes_nofog",
            RenderSetup.builder(EYES_NO_FOG_PIPELINE).setOitPipelines(OIT_EMISSIVE_ADDITIVE).withTexture("Sampler0", texture).sortOnUpload().createRenderSetup()));

    private static final Function<Identifier, RenderType> GHOST_CRUMBLING = Util.memoize(texture -> RenderType.create("ghost_crumbling_am",
            RenderSetup.builder(GHOST_CRUMBLING_PIPELINE).setOitPipelines(OIT_EMISSIVE_ADDITIVE).withTexture("Sampler0", texture).setLayeringTransform(net.minecraft.client.renderer.rendertype.LayeringTransform.VIEW_OFFSET_Z_LAYERING).sortOnUpload().createRenderSetup()));

    private static final RenderType SUNBIRD_SHINE = emissiveType("sunbird_shine", SUNBIRD_SHINE_PIPELINE, OIT_EMISSIVE, Identifier.parse("alexsmobs:textures/entity/sunbird_shine.png"), TextureTransform.DEFAULT_TEXTURING);

    private static final RenderType FARSEER_BEAM = RenderType.create("farseer_beam", RenderSetup.builder(RenderPipelines.ENERGY_SWIRL)
            .setOitPipelines(RenderPipelines.OIT_ENERGY_SWIRL)
            .withTexture("Sampler0", STATIC_TEXTURE)
            .useLightmap()
            .useOverlay()
            .setLayeringTransform(net.minecraft.client.renderer.rendertype.LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup());

    private static RenderType glintType(String name, Identifier texture, TextureTransform transform) {
        RenderSetup setup = RenderSetup.builder(RAINBOW_OVERLAY_PIPELINE)
                .setOitPipelines(OIT_RAINBOW_OVERLAY)
                .withTexture("Sampler0", texture)
                .useLightmap()
                .setTextureTransform(transform)
                .sortOnUpload()
                .createRenderSetup();
        return RenderType.create(name, setup);
    }

    public static final RenderType COMBJELLY_RAINBOW_GLINT = emissiveType("cj_rainbow_glint", COMB_JELLY_PIPELINE, OIT_STATIC, Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_rainbow.png"), COMB_JELLY_TEXTURING);

    public static final RenderType RAINBOW_GLINT = glintType("rainbow_glint", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_rainbow.png"), RAINBOW_TEXTURING);
    public static final RenderType TRANS_GLINT = glintType("trans_glint", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_trans.png"), RAINBOW_TEXTURING);
    public static final RenderType NONBI_GLINT = glintType("nonbi_glint", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_nonbi.png"), RAINBOW_TEXTURING);
    public static final RenderType BI_GLINT = glintType("bi_glint", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_bi.png"), RAINBOW_TEXTURING);
    public static final RenderType ACE_GLINT = glintType("ace_glint", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_ace.png"), RAINBOW_TEXTURING);
    public static final RenderType BRAZIL_GLINT = glintType("brazil_glint", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_brazil.png"), RAINBOW_TEXTURING_LARGE);
    public static final RenderType WEEZER_GLINT = glintType("weezer_glint", Identifier.parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_weezer.png"), WEEZER_TEXTURING);

    public static final RenderType STATIC_PORTAL = emissiveType("static_portal", STATIC_PIPELINE, OIT_STATIC, STATIC_TEXTURE, STATIC_PORTAL_TEXTURING);
    public static final RenderType STATIC_PARTICLE = emissiveType("static_particle", STATIC_PIPELINE, OIT_STATIC, STATIC_TEXTURE, STATIC_PARTICLE_TEXTURING);
    public static final RenderType STATIC_ENTITY = emissiveType("static_entity", STATIC_PIPELINE, OIT_STATIC, STATIC_TEXTURE, STATIC_ENTITY_TEXTURING);

    /** Same layered end portal as vanilla {@link RenderTypes#endPortal()}. */
    public static final RenderType VOID_WORM_PORTAL_OVERLAY = RenderTypes.endPortal();

    protected static final TextureTransform MIMICUBE_TRANSPARENCY = new TextureTransform("mimicube_transparency", () -> new Matrix4f());

    /**
     * 26.1 {@link net.minecraft.client.renderer.RenderPipelines#ENTITY_CUTOUT} already uses {@code withCull(false)};
     * this matches {@link RenderTypes#entityCutout(Identifier)} for texture-backed entity geometry.
     */
    public static RenderType entityCutoutNoCull(Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }

    public static RenderType entityTranslucent(Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }

    public static RenderType getTransparentMimicube(Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }

    public static RenderType getEyesFlickering(Identifier texture, float lightLevel) {
        return RenderTypes.entityTranslucentEmissive(texture);
    }

    public static RenderType getFullBright(Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }

    public static RenderType getFreddy(Identifier texture) {
        return FREDDY.apply(texture);
    }

    public static RenderType getFrilledSharkTeeth(Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }

    public static RenderType getEyesNoCull(Identifier texture) {
        return EYES_NO_CULL.apply(texture);
    }

    public static RenderType getGhost(Identifier texture) {
        return GHOST.apply(texture);
    }

    public static RenderType getEyesAlphaEnabled(Identifier locationIn) {
        return EYES_ALPHA_ENABLED.apply(locationIn);
    }

    public static RenderType getEyesNoFog(Identifier locationIn) {
        return EYES_NO_FOG.apply(locationIn);
    }

    public static RenderType getSunbirdShine() {
        return SUNBIRD_SHINE;
    }

    private static final Function<Identifier, RenderType> UNDERMINER_TYPE = Util.memoize(
            texture -> {
                RenderSetup state = RenderSetup.builder(UNDERMINER_PIPELINE)
                        .setOitPipelines(OIT_ENERGY_TRANSLUCENT)
                        .withTexture("Sampler0", texture)
                        .setTextureTransform(new TextureTransform.OffsetTextureTransform(0.0F, 0.0F))
                        .useLightmap()
                        .useOverlay()
                        .sortOnUpload()
                        .createRenderSetup();
                return RenderType.create("underminer", state);
            });

    public static RenderType getUnderminer(Identifier texture) {
        return UNDERMINER_TYPE.apply(texture);
    }

    /**
     * Same visual pipeline as 1.21.1 {@code getGhostPickaxe}: item-entity translucent entity shader, lightning blend,
     * no cull, item-entity output target (see {@link RenderTypes} {@code ENTITY_TRANSLUCENT_CULL_ITEM_TARGET} but with
     * {@link RenderTypes#entityTranslucentCull} ({@link RenderPipelines#ENTITY_TRANSLUCENT_CULL}) but with
     * {@link BlendFunction#LIGHTNING} and no cull. {@link BindGroupLayouts#SAMPLER1} matches vanilla translucent-cull
     * item-entity layout without duplicating {@code Sampler0} from {@link RenderPipelines#ENTITY_SNIPPET}.
     */
    public static final RenderPipeline GHOST_PICKAXE_PIPELINE = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
            .withLocation(Identifier.parse("alexsmobs:pipeline/ghost_pickaxe"))
            .withShaderDefine("ALPHA_CUTOUT", 0.1F)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
            .withCull(false)
            .build();

    private static final Function<Identifier, RenderType> GHOST_PICKAXE_TYPE = Util.memoize(
            texture -> {
                RenderSetup state = RenderSetup.builder(GHOST_PICKAXE_PIPELINE)
                        .setOitPipelines(OIT_GHOST_PICKAXE)
                        .withTexture("Sampler0", texture)
                        .useLightmap()
                        .useOverlay()
                        .affectsCrumbling()
                        .sortOnUpload()
                        .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                        .createRenderSetup();
                return RenderType.create("ghost_pickaxe", state);
            });

    public static RenderType getGhostPickaxe(Identifier texture) {
        return GHOST_PICKAXE_TYPE.apply(texture);
    }

    public static RenderType getGhostCrumbling(Identifier texture) {
        return GHOST_CRUMBLING.apply(texture);
    }

    public static RenderType getFarseerBeam() {
        return FARSEER_BEAM;
    }
}
