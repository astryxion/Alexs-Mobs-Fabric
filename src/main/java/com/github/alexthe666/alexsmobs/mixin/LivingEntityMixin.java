package com.github.alexthe666.alexsmobs.mixin;

import com.github.alexthe666.alexsmobs.effect.AMEffectRegistry;
import com.github.alexthe666.alexsmobs.event.ServerEvents;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

/**
 * Invoke Alex's Mobs living-entity tick logic per entity when it ticks.
 * Matches NeoForge {@code EntityTickEvent.Post} (both sides) so movement-based armor
 * (rocky chestplate, centipede leggings, flying fish boots) applies on the client player.
 */
@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void alexsmobs$onLivingTick(CallbackInfo ci) {
        ServerEvents.onLivingEntityTick((LivingEntity) (Object) this);
    }

    @Inject(method = "completeUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"))
    private void alexsmobs$onFinishUsingItem(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        ServerEvents.onItemUseLast(self, self.getUseItem());
    }

    @Inject(method = "onEffectAdded", at = @At("TAIL"))
    private void alexsmobs$sendAddedEffect(MobEffectInstance effect, @Nullable Entity source, CallbackInfo ci) {
        this.alexsmobs$stingOnlySlowsBugs(effect);
        this.alexsmobs$sendEffect(effect, false);
    }

    @Inject(method = "onEffectUpdated", at = @At("TAIL"))
    private void alexsmobs$sendUpdatedEffect(MobEffectInstance effect, boolean doRefreshAttributes, @Nullable Entity source, CallbackInfo ci) {
        this.alexsmobs$stingOnlySlowsBugs(effect);
        this.alexsmobs$sendEffect(effect, false);
    }

    @Inject(method = "onEffectsRemoved", at = @At("TAIL"))
    private void alexsmobs$sendRemovedEffects(Collection<MobEffectInstance> effects, CallbackInfo ci) {
        for (MobEffectInstance effect : effects) {
            this.alexsmobs$sendEffect(effect, true);
        }
    }

    private void alexsmobs$stingOnlySlowsBugs(MobEffectInstance effect) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.level().isClientSide() && effect.getEffect().value() == AMEffectRegistry.DEBILITATING_STING && !self.getType().builtInRegistryHolder().is(EntityTypeTags.ARTHROPOD)) {
            effect.getEffect().value().removeAttributeModifiers(self.getAttributes());
        }
    }

    private void alexsmobs$sendEffect(MobEffectInstance effect, boolean removed) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level() instanceof ServerLevel level && AMEffectRegistry.isVisibleToOthers(effect.getEffect())) {
            level.getChunkSource().sendToTrackingPlayers(self, removed ? new ClientboundRemoveMobEffectPacket(self.getId(), effect.getEffect()) : new ClientboundUpdateMobEffectPacket(self.getId(), effect, false));
        }
    }
}
