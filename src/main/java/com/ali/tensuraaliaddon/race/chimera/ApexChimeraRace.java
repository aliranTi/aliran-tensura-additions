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
 * Stage 4 Convergence: Apex Chimera (Awakened tier).
 * Retains the passive heritage of the chosen Stage 3 branch, restores 50% passive HP/Magicule regen,
 * and expands Genome capacity to 4 slots / 2 active fusions.
 */
public class ApexChimeraRace extends AbstractChimeraRace {
    public ApexChimeraRace() {
        super(Difficulty.EXTREME);
        addAttributeModifier(Attributes.SCALE, DEFAULT_RACE_ID, 0.04D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, -12.0D, AttributeModifier.Operation.ADD_VALUE); // 8 HP base (continuous milestone curve)
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 10.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR_TOUGHNESS, DEFAULT_RACE_ID, 4.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 14.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, DEFAULT_RACE_ID, 0.35D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, 0.020D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 320.0D, AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public int getChimeraStage() {
        return 4;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(180000.0D, 260000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(180000.0D, 260000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO4_EP.get() : 850000.0D;
        int traitsReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO4_TRAITS.get() : 10;
        int killsReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO4_KILLS.get() : 650;
        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 20.0F);
        reqs.put(new EvolutionRequirement.AwakenRequirement(), 20.0F);
        reqs.put(ChimeraEvolutionRequirement.traitCount(traitsReq), 20.0F);
        reqs.put(ChimeraEvolutionRequirement.availableFusions(1), 20.0F);
        reqs.put(ChimeraEvolutionRequirement.weaponKills(killsReq), 20.0F);
        return reqs;
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.ABSOLUTE_BEING.get();
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(
                ModRaces.FERAL_CHIMERA.get(),
                ModRaces.UMBRAL_CHIMERA.get(),
                ModRaces.ARCANE_CHIMERA.get()
        );
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.ABSOLUTE_BEING.get());
    }
}
