package com.ali.tensuraaliaddon.race.construct;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.ResistCountEvolutionRequirement;
import com.ali.tensuraaliaddon.registry.ModRaces;
import com.mojang.datafixers.util.Pair;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.tensura.race.template.EvolutionRequirement;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.skill.ExtraSkills;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stage 3: Sovereign Construct (Pre-Awakening / Harvest Festival tier).
 * Requires 250,000 EP + Mastered Strengthen Body + 7 real Tensura Resistances.
 * Overcomes natural Lightning/Corrosion vulnerability.
 */
public class SovereignConstructRace extends AbstractConstructRace {
    public SovereignConstructRace() {
        super(Difficulty.HARD);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, 45.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 240.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 10.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 14.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR_TOUGHNESS, DEFAULT_RACE_ID, 7.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, DEFAULT_RACE_ID, 0.75D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, -0.05D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public int getConstructStage() {
        return 3;
    }

    @Override
    public String getIconPathName() {
        return "sovereign_construct";
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(45000.0D, 65000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(55000.0D, 80000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CONSTRUCT_EVO3_EP.get() : 250000.0D;
        int resReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CONSTRUCT_EVO3_RESISTANCES.get() : 7;
        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 35.0F);
        reqs.put(new EvolutionRequirement.AbilityRequirement(ExtraSkills.STRENGTHEN_BODY.get(), true), 30.0F);
        reqs.put(new ResistCountEvolutionRequirement(resReq, false), 35.0F);
        return reqs;
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.DIVINE_AUTOMATON.get();
    }

    @Override
    public ManasRace getAwakeningEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.DIVINE_AUTOMATON.get();
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.ARCANE_GOLEM.get());
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.DIVINE_AUTOMATON.get());
    }
}
