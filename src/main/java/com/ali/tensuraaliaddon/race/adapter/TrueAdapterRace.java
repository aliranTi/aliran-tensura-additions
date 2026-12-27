package com.ali.tensuraaliaddon.race.adapter;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.AdaptationTriggerEvolutionRequirement;
import com.ali.tensuraaliaddon.race.AdaptationTriggerEvolutionRequirement.TriggerKind;
import com.ali.tensuraaliaddon.race.ResistCountEvolutionRequirement;
import com.ali.tensuraaliaddon.registry.ModRaces;
import com.mojang.datafixers.util.Pair;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.tensura.race.template.EvolutionRequirement;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stage 3: True Adapter (Pre-Awakening / Harvest Festival tier).
 * Evolving from Evolved Adapter (2) -> True Adapter (3) requires completing the Adaptive Resistance
 * survival triggers (displayed live on Tensura's Race Evolution screen) and awakens the Unique Skill:
 * Adaptive Resistance as an intrinsic skill!
 */
public class TrueAdapterRace extends AbstractAdapterRace {
    public TrueAdapterRace() {
        super(Difficulty.HARD);
        // Refined form (1.15x scale) with low HP for its tier (40 HP = 20 hearts)
        addAttributeModifier(Attributes.SCALE, DEFAULT_RACE_ID, 0.15D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, 20.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 140.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 10.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 6.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR_TOUGHNESS, DEFAULT_RACE_ID, 3.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, DEFAULT_RACE_ID, 0.30D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, 0.015D, AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public int getAdapterStage() {
        return 3;
    }

    @Override
    public String getIconPathName() {
        return "true_adapter";
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(40000.0D, 60000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(40000.0D, 60000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ADAPTER_EVO3_EP.get() : 300000.0D;
        int resReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ADAPTER_EVO3_RESISTANCES.get() : 7;
        int dmgTypesReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_TYPES_REQUIRED.get() : 5;
        int nearDeathReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.TRIGGER_NEAR_DEATH_COUNT_REQUIRED.get() : 3;
        int debuffsReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_REQUIRED.get() : 3;

        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 20.0F);
        reqs.put(new ResistCountEvolutionRequirement(resReq, false), 20.0F);
        reqs.put(new AdaptationTriggerEvolutionRequirement(TriggerKind.DISTINCT_DAMAGE_TYPES, dmgTypesReq), 20.0F);
        reqs.put(new AdaptationTriggerEvolutionRequirement(TriggerKind.NEAR_DEATH_SURVIVALS, nearDeathReq), 20.0F);
        reqs.put(new AdaptationTriggerEvolutionRequirement(TriggerKind.SIMULTANEOUS_DEBUFFS, debuffsReq), 20.0F);
        return reqs;
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.APEX_ADAPTER.get();
    }

    @Override
    public ManasRace getAwakeningEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.APEX_ADAPTER.get();
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.EVOLVED_ADAPTER.get());
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.APEX_ADAPTER.get());
    }
}
