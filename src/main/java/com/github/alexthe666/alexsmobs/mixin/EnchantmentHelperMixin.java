package com.github.alexthe666.alexsmobs.mixin;

import com.github.alexthe666.alexsmobs.entity.EntitySnowLeopard;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {

    @ModifyReturnValue(method = "getEnchantmentLevel", at = @At("RETURN"))
    private static int alexsmobs$snowLeopardLooting(int level, Holder<Enchantment> enchantment, LivingEntity entity) {
        return entity instanceof EntitySnowLeopard && enchantment.is(Enchantments.LOOTING) ? level + 2 : level;
    }
}
