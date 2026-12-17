package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.citadel.client.shader.CitadelShaderRenderTypes;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.api.v0.IrisProgram;
import net.irisshaders.iris.api.v0.IrisShadowProgram;

import java.util.List;

public final class IrisCompat {

    public static void register() {
        for (RenderPipeline pipeline : List.of(AMRenderTypes.RAINBOW_OVERLAY_PIPELINE, AMRenderTypes.UNDERMINER_PIPELINE, AMRenderTypes.GHOST_PICKAXE_PIPELINE, CitadelShaderRenderTypes.RAINBOW_AURA_PIPELINE)) {
            IrisApi.getInstance().assignPipeline(pipeline, IrisProgram.ENTITIES_TRANSLUCENT);
            IrisApi.getInstance().assignPipelineShadow(pipeline, IrisShadowProgram.SHADOW_ENTITIES);
        }
    }
}
