package com.ali.tensuraaliaddon.race;

import com.ali.tensuraaliaddon.client.AdaptationTriggerClientState;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.skill.adaptation.AdaptationTriggerHandler;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.tensura.race.template.EvolutionRequirement;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Custom Tensura EvolutionRequirement surfacing the Adaptive Resistance survival triggers
 * directly on Tensura's Race Evolution screen (Evolved Adapter -> True Adapter).
 */
public class AdaptationTriggerEvolutionRequirement extends EvolutionRequirement {
    public enum TriggerKind {
        DISTINCT_DAMAGE_TYPES,
        NEAR_DEATH_SURVIVALS,
        SIMULTANEOUS_DEBUFFS
    }

    private final TriggerKind kind;
    private final int required;

    public AdaptationTriggerEvolutionRequirement(TriggerKind kind, int required) {
        this.kind = kind;
        this.required = Math.max(1, required);
    }

    @Override
    public float getProgress(ManasRaceInstance instance, LivingEntity entity) {
        int current = getCurrentValue(entity);
        return Math.min(1.0F, (float) current / (float) required);
    }

    @Override
    public Component getRequirementComponent(ManasRaceInstance instance, LivingEntity entity) {
        int current = getCurrentValue(entity);
        return switch (kind) {
            case DISTINCT_DAMAGE_TYPES -> Component.translatable(
                    "evolution.tensura_ali_addon.requirement.damage_types", current, required);
            case NEAR_DEATH_SURVIVALS -> {
                int hpPct = (int) Math.round((AliAddonConfig.SPEC.isLoaded()
                        ? AliAddonConfig.TRIGGER_NEAR_DEATH_HP_THRESHOLD.get() : 0.20D) * 100.0D);
                yield Component.translatable(
                        "evolution.tensura_ali_addon.requirement.near_death", current, required, hpPct);
            }
            case SIMULTANEOUS_DEBUFFS -> Component.translatable(
                    "evolution.tensura_ali_addon.requirement.simultaneous_debuffs", current, required);
        };
    }

    private int getCurrentValue(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        if (entity instanceof ServerPlayer serverPlayer) {
            return switch (kind) {
                case DISTINCT_DAMAGE_TYPES -> AdaptationTriggerHandler.getSurvivedDamageTypeCount(serverPlayer);
                case NEAR_DEATH_SURVIVALS -> AdaptationTriggerHandler.getNearDeathCount(serverPlayer);
                case SIMULTANEOUS_DEBUFFS -> AdaptationTriggerHandler.getPeakHarmfulDebuffCount(serverPlayer);
            };
        }
        if (entity.level().isClientSide()) {
            return switch (kind) {
                case DISTINCT_DAMAGE_TYPES -> AdaptationTriggerClientState.getSurvivedDamageTypes();
                case NEAR_DEATH_SURVIVALS -> AdaptationTriggerClientState.getNearDeathCount();
                case SIMULTANEOUS_DEBUFFS -> AdaptationTriggerClientState.getPeakDebuffs();
            };
        }
        return 0;
    }
}
