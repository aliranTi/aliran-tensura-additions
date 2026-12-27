package com.ali.tensuraaliaddon.race.astral;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.ResistCountEvolutionRequirement;
import com.ali.tensuraaliaddon.registry.ModRaces;
import com.mojang.datafixers.util.Pair;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.race.template.EvolutionRequirement;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.skill.ResistanceSkills;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stage 4: Celestial Sovereign (Soberano Celestial — Awakened Endgame Spiritual/Divine Form).
 * Requires 1,500,000 EP + Awakening (TDL/Hero) + Magic Resistance (or Magic Nullification) + 9 Resistances.
 * Sheds underground sky-dependency, grants Divine flight, Chant Annulment, Magic Nullification,
 * and extreme Max Magicule (+85%), Regen (+1.80), Chant Speed (+140%), and Magic Cost reduction (-28%).
 */
public class CelestialSovereignRace extends AbstractAstralRace {
    public CelestialSovereignRace() {
        super(Difficulty.EXTREME);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, 65.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 8.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, -0.10D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 750.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_MAGICULE, DEFAULT_RACE_ID, 0.85D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, DEFAULT_RACE_ID, 1.80D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.CHANT_SPEED, DEFAULT_RACE_ID, 1.40D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(TensuraAttributes.MAGIC_COST_MULTIPLIER, DEFAULT_RACE_ID, -0.28D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public int getAstralStage() {
        return 4;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(120000.0D, 180000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(420000.0D, 620000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ASTRAL_EVO4_EP.get() : 1500000.0D;
        int resReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ASTRAL_EVO4_RESISTANCES.get() : 9;
        boolean hasMagicNull = entity != null && SkillUtils.hasSkillFully(entity, ResistanceSkills.MAGIC_NULLIFICATION.get());

        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 25.0F);
        reqs.put(new EvolutionRequirement.AwakenRequirement(), 25.0F);
        reqs.put(new EvolutionRequirement.AbilityRequirement(
                hasMagicNull ? ResistanceSkills.MAGIC_NULLIFICATION.get() : ResistanceSkills.MAGIC_RESISTANCE.get(),
                false
        ), 25.0F);
        reqs.put(new ResistCountEvolutionRequirement(resReq, false), 25.0F);
        return reqs;
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.ASTRAL_SAGE.get());
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of();
    }
}
