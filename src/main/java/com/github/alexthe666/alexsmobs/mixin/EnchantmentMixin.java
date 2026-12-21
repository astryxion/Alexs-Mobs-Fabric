package com.github.alexthe666.alexsmobs.mixin;

import com.github.alexthe666.alexsmobs.item.ItemPigshoes;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Enchantment.class)
public class EnchantmentMixin {

    @Inject(method = {"isSupportedItem", "canEnchant"}, at = @At("HEAD"), cancellable = true)
    private void alexsmobs$pigshoesBootEnchantsOnly(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.getItem() instanceof ItemPigshoes) {
            cir.setReturnValue(((Enchantment) (Object) this).definition().supportedItems().unwrapKey().filter(ItemTags.FOOT_ARMOR_ENCHANTABLE::equals).isPresent());
        }
    }
}
