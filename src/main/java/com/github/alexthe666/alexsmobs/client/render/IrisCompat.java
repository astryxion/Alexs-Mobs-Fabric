package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.citadel.client.shader.CitadelShaderRenderTypes;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.api.v0.IrisProgram;
import net.irisshaders.iris.api.v0.IrisShadowProgram;

import java.util.List;

public final class IrisCompat {

    public static void register() {
        for (RenderPipeline pipeline : List.of(AMRenderTypes.RAINBOW_OVERLAY_PIPELINE, AMRenderTypes.UNDERMINER_PIPELINE, AMRenderTypes.GHOST_PICKAXE_PIPELINE, AMRenderTypes.STATIC_PIPELINE, AMRenderTypes.COMB_JELLY_PIPELINE, AMRenderTypes.SUNBIRD_SHINE_PIPELINE, AMRenderTypes.GHOST_PIPELINE, AMRenderTypes.GHOST_CRUMBLING_PIPELINE, AMRenderTypes.EYES_ALPHA_PIPELINE, AMRenderTypes.EYES_NO_FOG_PIPELINE, AMRenderTypes.EYES_NO_CULL_PIPELINE, CitadelShaderRenderTypes.RAINBOW_AURA_PIPELINE)) {
            IrisApi.getInstance().assignPipeline(pipeline, IrisProgram.ENTITIES_TRANSLUCENT);
            IrisApi.getInstance().assignPipelineShadow(pipeline, IrisShadowProgram.SHADOW_ENTITIES);
        }
    }
}
