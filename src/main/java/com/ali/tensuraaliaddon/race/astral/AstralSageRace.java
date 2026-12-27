package com.ali.tensuraaliaddon.race.astral;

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
 * Stage 3: Astral Sage (Sábio Astral — Pre-Awakening / Harvest Festival tier).
 * Requires 280,000 EP + mastered Thought Acceleration + 6 real Tensura Resistances.
 * Overcomes melee physical vulnerability, halves underground penalty, and grants Magic Resistance.
 */
public class AstralSageRace extends AbstractAstralRace {
    public AstralSageRace() {
        super(Difficulty.HARD);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, 18.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 5.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, -0.15D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 320.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_MAGICULE, DEFAULT_RACE_ID, 0.60D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, DEFAULT_RACE_ID, 1.20D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.CHANT_SPEED, DEFAULT_RACE_ID, 0.95D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(TensuraAttributes.MAGIC_COST_MULTIPLIER, DEFAULT_RACE_ID, -0.20D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public int getAstralStage() {
        return 3;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(25000.0D, 40000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(95000.0D, 140000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ASTRAL_EVO3_EP.get() : 280000.0D;
        int resReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ASTRAL_EVO3_RESISTANCES.get() : 6;
        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 35.0F);
        reqs.put(new EvolutionRequirement.AbilityRequirement(ExtraSkills.THOUGHT_ACCELERATION.get(), true), 35.0F);
        reqs.put(new ResistCountEvolutionRequirement(resReq, false), 30.0F);
        return reqs;
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.CELESTIAL_SOVEREIGN.get();
    }

    @Override
    public ManasRace getAwakeningEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.CELESTIAL_SOVEREIGN.get();
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.STARBORN.get());
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.CELESTIAL_SOVEREIGN.get());
    }
}
