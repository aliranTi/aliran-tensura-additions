package com.ali.tensuraaliaddon.race.shadowborn;

/**
 * Pure math helper for Shadowborn racial + Umbral Domain dodge calculations on Tensura's
 * native 0..100 AUTO_MELEE_DODGE_CHANCE / AUTO_PROJECTILE_DODGE_CHANCE scale.
 * Kept free of Tensura/ManasCore class references so unit tests can verify it directly.
 */
public final class ShadowbornDodgeMath {
    public static final double MAX_DODGE_PERCENT = 65.0D;

    private ShadowbornDodgeMath() {
    }

    public static double getRacialDodgeChance(int stage) {
        return switch (stage) {
            case 1 -> 0.08D;
            case 2 -> 0.12D;
            case 3 -> 0.16D;
            case 4 -> 0.22D;
            default -> 0.0D;
        };
    }

    /**
     * Computes the total Shadowborn + Umbral Domain dodge bonus on Tensura's native 0..100 attribute scale.
     * Direct sunlight halves the racial portion at Stages 1-3 (negated when Umbral Domain is active).
     */
    public static double computeDodgeBonusPercent(int stage, boolean underDirectSunlight, boolean domainActive, int domainStage) {
        double chance = getRacialDodgeChance(stage);
        if (stage >= 1 && stage <= 3 && underDirectSunlight && !domainActive) {
            chance *= 0.5D;
        }
        if (domainActive) {
            chance += switch (Math.max(1, domainStage)) {
                case 1 -> 0.10D;
                case 2 -> 0.14D;
                case 3 -> 0.18D;
                default -> 0.24D;
            };
        }
        return Math.min(MAX_DODGE_PERCENT, Math.max(0.0D, chance * 100.0D));
    }
}
