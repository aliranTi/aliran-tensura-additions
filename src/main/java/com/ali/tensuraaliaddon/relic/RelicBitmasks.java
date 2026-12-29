package com.ali.tensuraaliaddon.relic;

/**
 * Pure bitmask constants for the 9 Gateway Relics and their 3 progression tiers.
 * Kept free of Minecraft/client imports so common code and unit tests can use them directly.
 */
public final class RelicBitmasks {
    public static final int BIT_CROWN = 1 << 0;
    public static final int BIT_UMBRAL_CLOAK = 1 << 1;
    public static final int BIT_SOVEREIGN_INSIGNIA = 1 << 2;
    public static final int BIT_USURPER_SEAL = 1 << 3;
    public static final int BIT_ADAPTATION_CHARM = 1 << 4;
    public static final int BIT_MAGICULE_CORE = 1 << 5;
    public static final int BIT_ARTIFICE_GAUNTLETS = 1 << 6;
    public static final int BIT_ECLIPSE_RELIQUARY = 1 << 7;
    public static final int BIT_SOVEREIGN_FORGE_RELIQUARY = 1 << 8;

    public static final int MASK_BASIC = BIT_ADAPTATION_CHARM
            | BIT_USURPER_SEAL
            | BIT_SOVEREIGN_INSIGNIA
            | BIT_MAGICULE_CORE
            | BIT_UMBRAL_CLOAK
            | BIT_ARTIFICE_GAUNTLETS;
    public static final int MASK_INTERMEDIATE = BIT_ECLIPSE_RELIQUARY | BIT_SOVEREIGN_FORGE_RELIQUARY;
    public static final int MASK_ADVANCED = BIT_CROWN;

    private RelicBitmasks() {
    }
}
