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
 * Stage 3B Branch: Umbral Chimera (Shadow / Spiritual specialization).
 * Ascends to Alignment.CHAOS and emphasizes agility, natural evasion, and Shadow/Possession synergy.
 */
public class UmbralChimeraRace extends AbstractChimeraRace {
    public UmbralChimeraRace() {
        super(Difficulty.EXTREME);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, -12.0D, AttributeModifier.Operation.ADD_VALUE); // 8 HP base (continuous milestone curve)
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 3.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 7.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, 0.022D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.AUTO_MELEE_DODGE_CHANCE, DEFAULT_RACE_ID, 12.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.AUTO_PROJECTILE_DODGE_CHANCE, DEFAULT_RACE_ID, 12.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 110.0D, AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public int getChimeraStage() {
        return 3;
    }

    @Override
    public ChimeraBranch getChimeraBranch() {
        return ChimeraBranch.UMBRAL;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(40000.0D, 60000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(45000.0D, 70000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO3_EP.get() : 150000.0D;
        int traitsReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO3_TRAITS.get() : 6;
        int killsReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO3_KILLS.get() : 250;
        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 20.0F);
        reqs.put(ChimeraEvolutionRequirement.traitCount(traitsReq), 20.0F);
        reqs.put(ChimeraEvolutionRequirement.weaponKills(killsReq), 20.0F);
        reqs.put(ChimeraEvolutionRequirement.specificTrait(ChimeraTrait.NOCTURNAL), 20.0F);
        reqs.put(new EvolutionRequirement.AbilityRequirement(ModSkills.SHIFTING_FLESH.get(), true), 20.0F);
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
