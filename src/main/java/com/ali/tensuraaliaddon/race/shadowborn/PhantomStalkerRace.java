package com.ali.tensuraaliaddon.race.shadowborn;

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
 * Stage 2: Phantom Stalker.
 * Requires 40,000 EP + mastered Umbral Domain (100%) + 3 real Tensura Resistances.
 * Grants Shadow Motion as an intrinsic skill.
 */
public class PhantomStalkerRace extends AbstractShadowbornRace {
    public PhantomStalkerRace() {
        super(Difficulty.HARD);
        addAttributeModifier(Attributes.SCALE, DEFAULT_RACE_ID, -0.06D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, 2.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 75.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 5.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 2.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, 0.20D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public int getShadowbornStage() {
        return 2;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(8500.0D, 14000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(8500.0D, 14000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOWBORN_EVO2_EP.get() : 40000.0D;
        int resReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOWBORN_EVO2_RESISTANCES.get() : 3;
        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 35.0F);
        reqs.put(new EvolutionRequirement.AbilityRequirement(ModSkills.UMBRAL_DOMAIN.get(), true), 35.0F);
        reqs.put(new ResistCountEvolutionRequirement(resReq, false), 30.0F);
        return reqs;
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.UMBRAL_LORD.get();
    }

    @Override
    public ManasRace getHarvestFestivalEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.UMBRAL_LORD.get();
    }

    @Override
    public ManasRace getAwakeningEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.ABYSSAL_SOVEREIGN.get();
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.SHADOWKIN.get());
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.UMBRAL_LORD.get());
    }
}
