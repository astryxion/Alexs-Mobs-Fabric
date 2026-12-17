package com.github.alexthe666.alexsmobs.client.render;

import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.api.v0.IrisProgram;

public final class IrisCompat {

    public static void register() {
        IrisApi.getInstance().assignPipeline(AMRenderTypes.GHOST_PICKAXE_ITEM_PIPELINE, IrisProgram.ENTITIES_TRANSLUCENT);
        IrisApi.getInstance().assignPipeline(AMRenderTypes.GHOST_PICKAXE_ENTITY_PIPELINE, IrisProgram.ENTITIES_TRANSLUCENT);
    }
}
