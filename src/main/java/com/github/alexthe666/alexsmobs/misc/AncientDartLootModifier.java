package com.github.alexthe666.alexsmobs.misc;

import com.github.alexthe666.alexsmobs.config.AMConfig;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class AncientDartLootModifier  {

    public static final Supplier<MapCodec<AncientDartLootModifier>> CODEC =
            () -> MapCodec.unit(() -> new AncientDartLootModifier(new net.minecraft.world.level.storage.loot.predicates.LootItemCondition[0]));

    private final LootItemCondition[] conditions;

    public AncientDartLootModifier(LootItemCondition[] conditionsIn) {
        this.conditions = conditionsIn;
    }

    @NotNull
    public ObjectArrayList<ItemStack> apply(LootTable table, ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        ReloadableServerRegistries.Holder registries = context.getLevel().getServer().reloadableRegistries();
        if (table == registries.getLootTable(BuiltInLootTables.JUNGLE_TEMPLE) || table == registries.getLootTable(BuiltInLootTables.JUNGLE_TEMPLE_DISPENSER)) {
            return this.doApply(generatedLoot, context);
        }
        return generatedLoot;
    }

    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (AMConfig.addLootToChests) {
            generatedLoot.add(new ItemStack(AMItemRegistry.ANCIENT_DART));
        }
        return generatedLoot;
    }


    
    
}