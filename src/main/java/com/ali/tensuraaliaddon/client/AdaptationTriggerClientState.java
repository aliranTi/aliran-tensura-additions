package com.ali.tensuraaliaddon.client;

/**
 * Pure-data client mirror of the local player's Adaptation survival trigger progress
 * (used by Tensura's client-side Race Evolution UI).
 */
public final class AdaptationTriggerClientState {
    private static volatile int survivedDamageTypes = 0;
    private static volatile int nearDeathCount = 0;
    private static volatile int peakDebuffs = 0;

    private AdaptationTriggerClientState() {
    }

    public static void update(int damageTypes, int nearDeath, int debuffs) {
        survivedDamageTypes = Math.max(0, damageTypes);
        nearDeathCount = Math.max(0, nearDeath);
        peakDebuffs = Math.max(0, debuffs);
    }

    public static int getSurvivedDamageTypes() {
        return survivedDamageTypes;
    }

    public static int getNearDeathCount() {
        return nearDeathCount;
    }

    public static int getPeakDebuffs() {
        return peakDebuffs;
    }

    public static void clear() {
        survivedDamageTypes = 0;
        nearDeathCount = 0;
        peakDebuffs = 0;
    }
}
