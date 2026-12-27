package com.ali.tensuraaliaddon.race.construct;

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
 * Stage 1 Starter Race: Magisteel Automaton.
 * Standard human height (1.00x), sturdy armor & spiritual health, Heavy Body (-10% speed),
 * Core Maintenance (no free natural food regen), and initial Lightning/Corrosion vulnerability.
 */
public class MagisteelAutomatonRace extends AbstractConstructRace {
    public MagisteelAutomatonRace() {
        super(Difficulty.INTERMEDIATE);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, 4.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 35.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 2.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 6.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR_TOUGHNESS, DEFAULT_RACE_ID, 2.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, DEFAULT_RACE_ID, 0.30D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, -0.10D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public int getConstructStage() {
        return 1;
    }

    @Override
    public String getIconPathName() {
        return "magisteel_automaton";
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(800.0D, 1400.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(1000.0D, 1600.0D);
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.ARCANE_GOLEM.get();
    }

    @Override
    public ManasRace getHarvestFestivalEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.SOVEREIGN_CONSTRUCT.get();
    }

    @Override
    public ManasRace getAwakeningEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.DIVINE_AUTOMATON.get();
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.ARCANE_GOLEM.get());
    }
}
