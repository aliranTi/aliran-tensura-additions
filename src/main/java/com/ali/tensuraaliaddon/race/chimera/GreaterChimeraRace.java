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
 * Stage 2: Greater Chimera.
 * Opens the 3-way branching evolution into Feral, Umbral, or Arcane Chimera.
 */
public class GreaterChimeraRace extends AbstractChimeraRace {
    public GreaterChimeraRace() {
        super(Difficulty.EXTREME);
        addAttributeModifier(Attributes.SCALE, DEFAULT_RACE_ID, -0.04D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, -12.0D, AttributeModifier.Operation.ADD_VALUE); // 8 HP base (continuous milestone curve)
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 2.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 2.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, 0.008D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 20.0D, AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public int getChimeraStage() {
        return 2;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(8000.0D, 14000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(8000.0D, 14000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO2_EP.get() : 25000.0D;
        int traitsReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO2_TRAITS.get() : 3;
        int killsReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO2_KILLS.get() : 75;
        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 35.0F);
        reqs.put(ChimeraEvolutionRequirement.traitCount(traitsReq), 35.0F);
        reqs.put(ChimeraEvolutionRequirement.weaponKills(killsReq), 30.0F);
        return reqs;
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.FERAL_CHIMERA.get();
    }

    @Override
    public ManasRace getHarvestFestivalEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.APEX_CHIMERA.get();
    }

    @Override
    public ManasRace getAwakeningEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.APEX_CHIMERA.get();
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.LESSER_CHIMERA.get());
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(
                ModRaces.FERAL_CHIMERA.get(),
                ModRaces.UMBRAL_CHIMERA.get(),
                ModRaces.ARCANE_CHIMERA.get()
        );
    }
}
