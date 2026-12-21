package com.github.alexthe666.alexsmobs.effect;

import com.github.alexthe666.alexsmobs.entity.AMEntityRegistry;
import com.github.alexthe666.alexsmobs.entity.EntityEnderiophage;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class EffectEnderFlu extends MobEffect {

    public EffectEnderFlu() {
        super(MobEffectCategory.HARMFUL, 0X6836AA);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (isLastTick(entity)) {
            int phages = amplifier + 1;
            entity.hurt(entity.damageSources().magic(), phages * 10);
            for (int i = 0; i < phages; i++) {
                EntityEnderiophage phage = AMEntityRegistry.ENDERIOPHAGE.create(entity.level());
                phage.copyPosition(entity);
                phage.onSpawnFromEffect();
                phage.setSkinForDimension();
                if (!entity.level().isClientSide) {
                    phage.setStandardFleeTime();
                    entity.level().addFreshEntity(phage);
                }
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration > 0;
    }

    private boolean isLastTick(LivingEntity entity) {
        MobEffectInstance instance = entity.getEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
        return instance != null && instance.getDuration() == 1;
    }

    public String getDescriptionId() {
        return "alexsmobs.potion.ender_flu";
    }

}
