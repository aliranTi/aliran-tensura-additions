package com.ali.tensuraaliaddon.race.chimera;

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
 * Stage 1 Starter Race: Lesser Chimera.
 * Deliberately starts as the weakest form (8 HP, 0 Armor, -25% attack damage, 0% passive HP/MP regen),
 * growing exponentially by absorbing traits, siphoning prey, and branching up to Absolute Being.
 */
public class LesserChimeraRace extends AbstractChimeraRace {
    public LesserChimeraRace() {
        super(Difficulty.EXTREME);
        addAttributeModifier(Attributes.SCALE, DEFAULT_RACE_ID, -0.08D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, -12.0D, AttributeModifier.Operation.ADD_VALUE); // 8 HP = 4 hearts
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, -0.25D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, -10.0D, AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public int getChimeraStage() {
        return 1;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(300.0D, 600.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(300.0D, 600.0D);
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.GREATER_CHIMERA.get();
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
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.GREATER_CHIMERA.get());
    }
}
