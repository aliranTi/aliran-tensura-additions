package com.ali.tensuraaliaddon.race.chimera;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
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
 * Stage 3A Branch: Feral Chimera (Bestial / Adaptive specialization).
 * Ascends to Alignment.CHAOS and emphasizes raw melee power, heightened siphon, and Adaptation synergy.
 */
public class FeralChimeraRace extends AbstractChimeraRace {
    public FeralChimeraRace() {
        super(Difficulty.EXTREME);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, -12.0D, AttributeModifier.Operation.ADD_VALUE); // 8 HP base (continuous milestone curve)
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 5.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 9.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, 0.015D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 80.0D, AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public int getChimeraStage() {
        return 3;
    }

    @Override
    public ChimeraBranch getChimeraBranch() {
        return ChimeraBranch.FERAL;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(50000.0D, 75000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(30000.0D, 50000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO3_EP.get() : 150000.0D;
        int traitsReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO3_TRAITS.get() : 6;
        int killsReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO3_KILLS.get() : 250;
        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 25.0F);
        reqs.put(ChimeraEvolutionRequirement.traitCount(traitsReq), 25.0F);
        reqs.put(ChimeraEvolutionRequirement.weaponKills(killsReq), 25.0F);
        reqs.put(new EvolutionRequirement.AbilityRequirement(ModSkills.CHIMERIC_SYNTHESIS.get(), true), 25.0F);
        return reqs;
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.APEX_CHIMERA.get();
    }

    @Override
    public ManasRace getAwakeningEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.APEX_CHIMERA.get();
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.GREATER_CHIMERA.get());
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.APEX_CHIMERA.get());
    }
}
