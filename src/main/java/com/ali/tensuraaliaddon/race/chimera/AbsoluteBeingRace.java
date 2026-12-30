package com.ali.tensuraaliaddon.race.chimera;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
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
 * Stage 5 Post-Awakening Endgame Pinnacle: Absolute Being.
 * Spiritual & Divine Chaos form with full passive regen restored + peak siphon,
 * Divine flight, 5 Genome Slots, and up to 3 simultaneous Fusion Synergies.
 */
public class AbsoluteBeingRace extends AbstractChimeraRace {
    public AbsoluteBeingRace() {
        super(Difficulty.EXTREME);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, -12.0D, AttributeModifier.Operation.ADD_VALUE); // 8 HP base (continuous milestone curve)
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 14.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR_TOUGHNESS, DEFAULT_RACE_ID, 7.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 22.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, DEFAULT_RACE_ID, 0.60D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, 0.028D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 700.0D, AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public int getChimeraStage() {
        return 5;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(450000.0D, 650000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(450000.0D, 650000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO5_EP.get() : 2500000.0D;
        int traitsReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO5_TRAITS.get() : ChimeraTrait.values().length;
        int killsReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO5_KILLS.get() : 1500;
        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 20.0F);
        reqs.put(new EvolutionRequirement.AwakenRequirement(), 20.0F);
        reqs.put(ChimeraEvolutionRequirement.traitCount(traitsReq), 20.0F);
        reqs.put(ChimeraEvolutionRequirement.availableFusions(2), 20.0F);
        reqs.put(ChimeraEvolutionRequirement.weaponKills(killsReq), 20.0F);
        return reqs;
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.APEX_CHIMERA.get());
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of();
    }
}
