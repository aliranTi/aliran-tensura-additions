package com.ali.tensuraaliaddon.util;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * Shared attribute-modifier synchronization and environmental helpers used across
 * RelicEffectHandler and starter race handlers.
 */
public final class AttributeModifierHelper {
    private AttributeModifierHelper() {
    }

    public static void syncTransientModifier(
            LivingEntity entity,
            Holder<Attribute> attribute,
            ResourceLocation modifierId,
            boolean active,
            double amount,
            AttributeModifier.Operation operation
    ) {
        if (entity == null || attribute == null || modifierId == null) {
            return;
        }
        AttributeInstance inst = entity.getAttribute(attribute);
        if (inst == null) {
            return;
        }
        AttributeModifier existing = inst.getModifier(modifierId);
        if (!active || Math.abs(amount) < 1.0e-6D) {
            if (existing != null) {
                inst.removeModifier(modifierId);
            }
            return;
        }
        if (existing != null
                && Math.abs(existing.amount() - amount) < 1.0e-6D
                && existing.operation() == operation) {
            return;
        }
        if (existing != null) {
            inst.removeModifier(modifierId);
        }
        inst.addTransientModifier(new AttributeModifier(modifierId, amount, operation));
    }

    public static boolean isUnderDirectSunlight(LivingEntity entity) {
        return entity != null
                && entity.level().isDay()
                && !entity.level().isRaining()
                && entity.level().canSeeSky(entity.blockPosition().above());
    }
}
