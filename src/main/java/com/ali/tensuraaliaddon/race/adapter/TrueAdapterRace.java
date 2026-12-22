package com.ali.tensuraaliaddon.race.adapter;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.ResistCountEvolutionRequirement;
import com.ali.tensuraaliaddon.registry.ModRaces;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.mojang.datafixers.util.Pair;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.tensura.ability.SkillUtils;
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
 * Requires 150,000 EP + Mastered Adaptive Resistance (or Lord of Adaptation) + 10 Resistances.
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
        int resReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ADAPTER_EVO3_RESISTANCES.get() : 10;
        boolean alreadyUltimate = entity != null && SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_ADAPTATION.get());
        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 35.0F);
        reqs.put(new EvolutionRequirement.AbilityRequirement(
                alreadyUltimate ? ModSkills.LORD_OF_ADAPTATION.get() : ModSkills.ADAPTIVE_RESISTANCE.get(),
                !alreadyUltimate
        ), 30.0F);
        reqs.put(new ResistCountEvolutionRequirement(resReq, false), 35.0F);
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
