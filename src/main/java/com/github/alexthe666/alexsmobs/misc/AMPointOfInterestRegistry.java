package com.github.alexthe666.alexsmobs.misc;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class AMPointOfInterestRegistry {

    public static final ResourceKey<PoiType> END_PORTAL_FRAME = key("end_portal_frame");
    public static final ResourceKey<PoiType> LEAFCUTTER_ANT_HILL = key("leafcutter_anthill");
    public static final ResourceKey<PoiType> BEACON = key("am_beacon");
    public static final ResourceKey<PoiType> HUMMINGBIRD_FEEDER = key("hummingbird_feeder");

    private static ResourceKey<PoiType> key(String id) {
        return ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Identifier.fromNamespaceAndPath(AlexsMobs.MODID, id));
    }

    private static void register(ResourceKey<PoiType> key, Block block) {
        PoiHelper.register(key.identifier(), 32, 6, block);
    }

    public static void init() {
        register(END_PORTAL_FRAME, Blocks.END_PORTAL_FRAME);
        register(LEAFCUTTER_ANT_HILL, AMBlockRegistry.LEAFCUTTER_ANTHILL);
        register(BEACON, Blocks.BEACON);
        register(HUMMINGBIRD_FEEDER, AMBlockRegistry.HUMMINGBIRD_FEEDER);
    }

}
