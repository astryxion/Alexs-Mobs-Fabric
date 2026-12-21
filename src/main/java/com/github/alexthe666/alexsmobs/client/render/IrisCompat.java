package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.citadel.client.shader.CitadelShaderRenderTypes;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.api.v0.IrisProgram;
import net.irisshaders.iris.api.v0.IrisShadowProgram;

public final class IrisCompat {

    public static void register() {
        assign(IrisProgram.ENTITIES_TRANSLUCENT, IrisShadowProgram.SHADOW_ENTITIES, AMRenderTypes.GHOST_PICKAXE_ITEM_PIPELINE, AMRenderTypes.GHOST_PICKAXE_ENTITY_PIPELINE, AMRenderTypes.GHOST_PIPELINE, AMRenderTypes.UNDERMINER_PIPELINE, AMRenderTypes.GHOST_CRUMBLING_PIPELINE, AMRenderTypes.EYES_ALPHA_PIPELINE, AMRenderTypes.EYES_NO_CULL_PIPELINE, CitadelShaderRenderTypes.RAINBOW_AURA_PIPELINE);
        assign(IrisProgram.ARMOR_GLINT, IrisShadowProgram.SHADOW, AMRenderTypes.STATIC_PIPELINE, AMRenderTypes.COMB_JELLY_PIPELINE, AMRenderTypes.SUNBIRD_SHINE_PIPELINE);
        assign(IrisProgram.EMISSIVE_ENTITIES, IrisShadowProgram.SHADOW, AMRenderTypes.EYES_NO_FOG_PIPELINE);
    }

    private static void assign(IrisProgram program, IrisShadowProgram shadow, RenderPipeline... pipelines) {
        for (RenderPipeline pipeline : pipelines) {
            IrisApi.getInstance().assignPipeline(pipeline, program);
            IrisApi.getInstance().assignPipelineShadow(pipeline, shadow);
        }
    }
}
