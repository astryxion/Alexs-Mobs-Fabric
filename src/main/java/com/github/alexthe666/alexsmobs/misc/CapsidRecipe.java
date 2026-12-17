package com.github.alexthe666.alexsmobs.misc;

import com.github.alexthe666.citadel.client.model.container.JsonUtils;
import com.google.gson.*;
import com.mojang.serialization.DynamicOps;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public class CapsidRecipe {
    private final NonNullList<Ingredient> ingredients;
    private final Item result;
    private final int count;
    private final int time;

    public CapsidRecipe(NonNullList<Ingredient> ingredients, Item result, int count, int time) {
        this.result = result;
        this.count = count;
        this.ingredients = ingredients;
        this.time = time;
    }

    private static NonNullList<Ingredient> readIngredients(JsonArray ingredientArray, DynamicOps<JsonElement> ops) {
        NonNullList<Ingredient> nonnulllist = NonNullList.create();

        for (int i = 0; i < ingredientArray.size(); ++i) {
            nonnulllist.add(Ingredient.CODEC.decode(ops, ingredientArray.get(i))
                    .getOrThrow(msg -> new JsonParseException(String.valueOf(msg)))
                    .getFirst());
        }
        return nonnulllist;
    }

    public ItemStack getResult() {
        return new ItemStack(result, count);
    }

    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    public int getTime() {
        return time;
    }

    public boolean matches(ItemStack... stacks) {
        IntList taken = new IntArrayList();
        ItemStack[] copy = new ItemStack[stacks.length];
        for (int j = 0; j < copy.length; j++) {
            copy[j] = stacks[j].copy();
            for (int i = 0; i < ingredients.size(); i++) {
                if (ingredients.get(i).test(copy[j])) {
                    taken.add(j);
                    copy[j].shrink(1);
                }
            }
        }
        return taken.size() >= ingredients.size();
    }

    public static CapsidRecipe fromJson(JsonObject jsonobject, DynamicOps<JsonElement> ops) {
        int time = JsonUtils.getInt(jsonobject, "time");
        Item item = Items.AIR;
        int count = 1;
        if (jsonobject.has("result")) {
            JsonObject resultObj = JsonUtils.getJsonObject(jsonobject, "result");
            net.minecraft.resources.Identifier itemId = net.minecraft.resources.Identifier.parse(resultObj.get("item").getAsString());
            item = BuiltInRegistries.ITEM.get(itemId).map(Holder::value).orElse(Items.AIR);
            count = resultObj.has("count") ? resultObj.get("count").getAsInt() : 1;
        }
        NonNullList<Ingredient> nonnulllist = readIngredients(JsonUtils.getJsonArray(jsonobject, "ingredients"), ops);
        return new CapsidRecipe(nonnulllist, item, count, time);
    }
}
