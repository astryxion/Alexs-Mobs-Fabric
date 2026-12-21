package com.github.alexthe666.alexsmobs.mixin;

import com.github.alexthe666.alexsmobs.config.AMConfig;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.github.alexthe666.alexsmobs.item.ItemPigshoes;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Enchantment.class)
public class EnchantmentCanEnchantMixin {

    @Inject(method = "canEnchant", at = @At("HEAD"), cancellable = true)
    private void alexsmobs$canEnchant(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        Enchantment self = (Enchantment) (Object) this;
        if (stack.is(Items.ENCHANTED_BOOK)) {
            cir.setReturnValue(true);
            return;
        }
        if (stack.getItem() instanceof ItemPigshoes) {
            cir.setReturnValue(isBootEnchant(self));
            return;
        }
        if (isStraddleEnchant(self)) {
            // Only the straddleboard may receive these enchants (unless explicitly allowed elsewhere).
            cir.setReturnValue(stack.is(AMItemRegistry.STRADDLEBOARD));
        }
    }

    @Inject(method = "isSupportedItem", at = @At("HEAD"), cancellable = true)
    private void alexsmobs$isSupportedItem(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.getItem() instanceof ItemPigshoes) {
            cir.setReturnValue(isBootEnchant((Enchantment) (Object) this));
        }
    }

    private static boolean isBootEnchant(Enchantment enchantment) {
        return enchantment.definition().supportedItems().unwrapKey().filter(ItemTags.FOOT_ARMOR_ENCHANTABLE::equals).isPresent();
    }

    private static boolean isStraddleEnchant(Enchantment enchantment) {
        if (enchantment.description().getContents() instanceof TranslatableContents contents) {
            String key = contents.getKey();
            return key.contains("straddle_jump") || key.contains("lavawax") || key.contains("serpentfriend") || key.contains("board_return");
        }
        return false;
    }
}
