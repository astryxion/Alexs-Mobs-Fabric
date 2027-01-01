package com.github.alexthe666.alexsmobs.misc;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Blocks;

public class AMPointOfInterestRegistry {

    public static PoiType END_PORTAL_FRAME;
    public static PoiType LEAFCUTTER_ANT_HILL;
    public static PoiType BEACON;
    public static PoiType HUMMINGBIRD_FEEDER;

    public static void init() {
        END_PORTAL_FRAME = PointOfInterestHelper.register(ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "end_portal_frame"), 32, 6, Blocks.END_PORTAL_FRAME);
        LEAFCUTTER_ANT_HILL = PointOfInterestHelper.register(ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "leafcutter_anthill"), 32, 6, AMBlockRegistry.LEAFCUTTER_ANTHILL);
        BEACON = PointOfInterestHelper.register(ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "am_beacon"), 32, 6, Blocks.BEACON);
        HUMMINGBIRD_FEEDER = PointOfInterestHelper.register(ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "hummingbird_feeder"), 32, 6, AMBlockRegistry.HUMMINGBIRD_FEEDER);
    }

    public static ResourceKey<PoiType> getKey(PoiType type) {
        return BuiltInRegistries.POINT_OF_INTEREST_TYPE.getResourceKey(type).orElseThrow();
    }
}
