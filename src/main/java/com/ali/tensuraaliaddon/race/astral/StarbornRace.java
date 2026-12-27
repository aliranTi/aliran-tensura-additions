package com.ali.tensuraaliaddon.race.astral;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.ResistCountEvolutionRequirement;
import com.ali.tensuraaliaddon.registry.ModRaces;
import com.ali.tensuraaliaddon.registry.ModSkills;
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
 * Stage 2: Starborn (Nascido das Estrelas).
 * Requires 45,000 EP + mastered Celestial Seal (100%) + 3 real Tensura Resistances.
 * Grants Thought Acceleration intrinsically and amplifies Magicule/Chant Speed scaling.
 */
public class StarbornRace extends AbstractAstralRace {
    public StarbornRace() {
        super(Difficulty.HARD);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, 0.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 2.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, -0.20D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 130.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_MAGICULE, DEFAULT_RACE_ID, 0.40D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, DEFAULT_RACE_ID, 0.75D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.CHANT_SPEED, DEFAULT_RACE_ID, 0.60D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(TensuraAttributes.MAGIC_COST_MULTIPLIER, DEFAULT_RACE_ID, -0.14D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public int getAstralStage() {
        return 2;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(4000.0D, 7000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(18000.0D, 28000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ASTRAL_EVO2_EP.get() : 45000.0D;
        int resReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ASTRAL_EVO2_RESISTANCES.get() : 3;
        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 35.0F);
        reqs.put(new EvolutionRequirement.AbilityRequirement(ModSkills.CELESTIAL_SEAL.get(), true), 35.0F);
        reqs.put(new ResistCountEvolutionRequirement(resReq, false), 30.0F);
        return reqs;
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.ASTRAL_SAGE.get();
    }

    @Override
    public ManasRace getHarvestFestivalEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.ASTRAL_SAGE.get();
    }

    @Override
    public ManasRace getAwakeningEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.CELESTIAL_SOVEREIGN.get();
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.ASTRAL_KIN.get());
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.ASTRAL_SAGE.get());
    }
}
