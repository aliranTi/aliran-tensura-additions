package com.ali.tensuraaliaddon.race.astral;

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
 * Stage 1 Starter Race: Astral Kin (Descendente Astral).
 * Pure magic glass cannon (1.00x height): fragile HP (14 HP), 0 natural armor, -25% melee damage,
 * massive Max Magicule (+25%), high Magicule Regen (+0.40), fast Chant Speed (+35%), and -8% Magic Cost.
 */
public class AstralKinRace extends AbstractAstralRace {
    public AstralKinRace() {
        super(Difficulty.HARD);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, -6.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, -0.25D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 50.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_MAGICULE, DEFAULT_RACE_ID, 0.25D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, DEFAULT_RACE_ID, 0.40D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.CHANT_SPEED, DEFAULT_RACE_ID, 0.35D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(TensuraAttributes.MAGIC_COST_MULTIPLIER, DEFAULT_RACE_ID, -0.08D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public int getAstralStage() {
        return 1;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(400.0D, 700.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(2000.0D, 3200.0D);
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.STARBORN.get();
    }

    @Override
    public ManasRace getHarvestFestivalEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.ASTRAL_SAGE.get();
    }

    @Override
    public ManasRace getAwakeningEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.CELESTIAL_SOVEREIGN.get();
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.STARBORN.get());
    }
}
