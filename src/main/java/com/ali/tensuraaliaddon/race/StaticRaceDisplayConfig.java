package com.ali.tensuraaliaddon.race;

import com.mojang.datafixers.util.Pair;
import io.github.manasmods.tensura.config.race.RaceConfig;

import java.util.function.Supplier;

/**
 * Lightweight RaceConfig.Default adapter used by custom starter races extending DefaultRace
 * so Tensura's ReincarnationScreen renders their Difficulty, Aura/Magicule ranges, Intrinsic
 * Skills, Race Description, and accurate preview scale without requiring a separate ManasConfig file.
 */
public final class StaticRaceDisplayConfig extends RaceConfig.Default {
    private final Supplier<Pair<Double, Double>> auraRangeSupplier;
    private final Supplier<Pair<Double, Double>> magiculeRangeSupplier;
    private final double sizeOffset;

    public StaticRaceDisplayConfig(
            Supplier<Pair<Double, Double>> auraRangeSupplier,
            Supplier<Pair<Double, Double>> magiculeRangeSupplier,
            double sizeOffset
    ) {
        this.auraRangeSupplier = auraRangeSupplier;
        this.magiculeRangeSupplier = magiculeRangeSupplier;
        this.sizeOffset = sizeOffset;
    }

    @Override
    public double getMinAura() {
        Pair<Double, Double> range = auraRangeSupplier.get();
        return range != null && range.getFirst() != null ? range.getFirst() : 0.0D;
    }

    @Override
    public double getMaxAura() {
        Pair<Double, Double> range = auraRangeSupplier.get();
        return range != null && range.getSecond() != null ? range.getSecond() : 0.0D;
    }

    @Override
    public double getMinMagicule() {
        Pair<Double, Double> range = magiculeRangeSupplier.get();
        return range != null && range.getFirst() != null ? range.getFirst() : 0.0D;
    }

    @Override
    public double getMaxMagicule() {
        Pair<Double, Double> range = magiculeRangeSupplier.get();
        return range != null && range.getSecond() != null ? range.getSecond() : 0.0D;
    }

    @Override
    public double getSize() {
        return sizeOffset;
    }

    @Override
    public double getMaxHealth() {
        return 0.0D;
    }

    @Override
    public double getMaxSpiritualHealth() {
        return 0.0D;
    }

    @Override
    public double getAttack() {
        return 0.0D;
    }

    @Override
    public double getAttackSpeed() {
        return 0.0D;
    }

    @Override
    public double getKnockbackResistance() {
        return 0.0D;
    }

    @Override
    public double getMovementSpeed() {
        return 0.0D;
    }

    @Override
    public double getSwimSpeed() {
        return 0.0D;
    }
}
