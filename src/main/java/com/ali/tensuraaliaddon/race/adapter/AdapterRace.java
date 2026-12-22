package com.ali.tensuraaliaddon.race.adapter;

import com.ali.tensuraaliaddon.registry.ModRaces;
import com.mojang.datafixers.util.Pair;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.List;

/**
 * Stage 1 Starter Challenge Race: The Adapter.
 * Begins with Adaptive Resistance and is restricted solely to the Adaptation Unique/Ultimate line.
 */
public class AdapterRace extends AbstractAdapterRace {
    public AdapterRace() {
        super(Difficulty.HARD);
        // Towering raw form (1.55x scale) with deliberately low HP (12 HP = 6 hearts)
        addAttributeModifier(Attributes.SCALE, DEFAULT_RACE_ID, 0.55D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.STEP_HEIGHT, DEFAULT_RACE_ID, 0.40D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, -8.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 10.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 2.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 1.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, 0.005D, AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public int getAdapterStage() {
        return 1;
    }

    @Override
    public String getIconPathName() {
        return "adapter";
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(600.0D, 1200.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(600.0D, 1200.0D);
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.EVOLVED_ADAPTER.get();
    }

    @Override
    public ManasRace getHarvestFestivalEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.TRUE_ADAPTER.get();
    }

    @Override
    public ManasRace getAwakeningEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.APEX_ADAPTER.get();
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.EVOLVED_ADAPTER.get());
    }
}
