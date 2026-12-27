package com.ali.tensuraaliaddon.race.shadowborn;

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
 * Stage 1 Starter Race: Shadowkin (Nascido das Sombras).
 * Slender build (0.90x scale), fragile ethereal body (16 HP, 0 natural Armor), fast movement (+15%),
 * natural evasion, Night Vision, and Intrinsic Skill Umbral Domain.
 */
public class ShadowkinRace extends AbstractShadowbornRace {
    public ShadowkinRace() {
        super(Difficulty.HARD);
        addAttributeModifier(Attributes.SCALE, DEFAULT_RACE_ID, -0.10D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, -4.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 25.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 2.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, 0.15D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public int getShadowbornStage() {
        return 1;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(900.0D, 1500.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(900.0D, 1500.0D);
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.PHANTOM_STALKER.get();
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
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.PHANTOM_STALKER.get());
    }
}
