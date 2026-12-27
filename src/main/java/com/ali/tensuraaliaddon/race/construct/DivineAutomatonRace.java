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
 * Stage 4: Divine Automaton (Awakened Endgame Spiritual/Divine Form).
 * Requires 1,500,000 EP + Awakening (TDL/Hero) + Mastered Steel Strength + 10 real Tensura Resistances.
 * Sheds movement speed penalty, gains Spiritual/Divine flight, and maximizes Forge synergy & physical mitigation.
 */
public class DivineAutomatonRace extends AbstractConstructRace {
    public DivineAutomatonRace() {
        super(Difficulty.EXTREME);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, 110.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 600.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 18.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 20.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR_TOUGHNESS, DEFAULT_RACE_ID, 10.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, DEFAULT_RACE_ID, 0.95D, AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public int getConstructStage() {
        return 4;
    }

    @Override
    public String getIconPathName() {
        return "divine_automaton";
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(220000.0D, 320000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(260000.0D, 380000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CONSTRUCT_EVO4_EP.get() : 1500000.0D;
        int resReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CONSTRUCT_EVO4_RESISTANCES.get() : 10;
        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 25.0F);
        reqs.put(new EvolutionRequirement.AwakenRequirement(), 25.0F);
        reqs.put(new EvolutionRequirement.AbilityRequirement(ExtraSkills.STEEL_STRENGTH.get(), true), 25.0F);
        reqs.put(new ResistCountEvolutionRequirement(resReq, false), 25.0F);
        return reqs;
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.SOVEREIGN_CONSTRUCT.get());
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of();
    }
}
