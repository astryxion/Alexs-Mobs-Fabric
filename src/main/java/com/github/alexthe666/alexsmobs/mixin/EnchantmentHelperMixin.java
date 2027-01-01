package com.github.alexthe666.alexsmobs.mixin;

import net.minecraft.world.entity.LivingEntity;
import com.github.alexthe666.alexsmobs.entity.EntitySnowLeopard;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.github.alexthe666.alexsmobs.enchantment.StraddleEnchantment;
import com.github.alexthe666.alexsmobs.item.ItemPigshoes;
import com.github.alexthe666.alexsmobs.item.ItemStraddleboard;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {

    @ModifyReturnValue(method = "getMobLooting", at = @At("RETURN"))
    private static int alexsmobs$snowLeopardLooting(int level, LivingEntity entity) {
        return entity instanceof EntitySnowLeopard ? level + 2 : level;
    }

    @Inject(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static void alexsmobs$tableRules(int power, ItemStack stack, boolean treasure, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        if (stack.is(Items.BOOK)) {
            return;
        }
        List<EnchantmentInstance> list = cir.getReturnValue();
        boolean ours = stack.getItem() instanceof ItemStraddleboard || stack.getItem() instanceof ItemPigshoes;
        list.removeIf(instance -> (ours || instance.enchantment instanceof StraddleEnchantment) && !instance.enchantment.canEnchant(stack));
        if (stack.getItem() instanceof ItemPigshoes) {
            for (Enchantment enchantment : BuiltInRegistries.ENCHANTMENT) {
                if ((!enchantment.isTreasureOnly() || treasure) && enchantment.isDiscoverable() && enchantment.canEnchant(stack)) {
                    for (int level = enchantment.getMaxLevel(); level >= enchantment.getMinLevel(); level--) {
                        if (power >= enchantment.getMinCost(level) && power <= enchantment.getMaxCost(level)) {
                            list.add(new EnchantmentInstance(enchantment, level));
                            break;
                        }
                    }
                }
            }
        }
    }
}
