package com.github.alexthe666.alexsmobs.misc;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.Level;

import java.util.List;
import java.util.Map;

public class CapsidRecipeManager extends SimpleJsonResourceReloadListener<JsonElement> {
    private final List<CapsidRecipe> capsidRecipes = Lists.newArrayList();
    private HolderLookup.Provider registries;

    public CapsidRecipeManager() {
        super(ExtraCodecs.JSON, FileToIdConverter.json("capsid_recipes"));
    }

    @Override
    public void prepareSharedState(SharedState state) {
        registries = state.get(ResourceLoader.REGISTRY_LOOKUP_KEY);
    }

    @Override
    protected void apply(Map<Identifier, JsonElement> jsonMap, ResourceManager resourceManager, ProfilerFiller profile) {
        this.capsidRecipes.clear();
        AlexsMobs.LOGGER.log(Level.ALL, "Loading in capsid_recipes jsons...");
        DynamicOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
        jsonMap.forEach((id, jsonElement) -> {
            try {
                capsidRecipes.add(CapsidRecipe.fromJson(jsonElement.getAsJsonObject(), ops));
            } catch (Exception exception) {
                AlexsMobs.LOGGER.error("Couldn't parse capsid recipe {}", id, exception);
            }
        });
    }

    public CapsidRecipe getRecipeFor(ItemStack stack) {
        for (CapsidRecipe recipe : capsidRecipes) {
            if (recipe.matches(stack)) {
                return recipe;
            }
        }

        return null;
    }

    public List<CapsidRecipe> getCapsidRecipes() {
        return capsidRecipes;
    }

    @Override
    public String getName() {
        return "CapsidRecipeManager";
    }
}
