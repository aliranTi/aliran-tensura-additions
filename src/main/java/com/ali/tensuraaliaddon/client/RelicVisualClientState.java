package com.ali.tensuraaliaddon.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure-data client cache storing the synced equipped-relic bitmask per entity ID
 * so equipped Curios Relics render visibly in both singleplayer and multiplayer.
 */
public final class RelicVisualClientState {
    public static final int BIT_CROWN = 1;
    public static final int BIT_UMBRAL_CLOAK = 1 << 1;
    public static final int BIT_SOVEREIGN_INSIGNIA = 1 << 2;
    public static final int BIT_USURPER_SEAL = 1 << 3;
    public static final int BIT_ADAPTATION_CHARM = 1 << 4;
    public static final int BIT_MAGICULE_CORE = 1 << 5;
    public static final int BIT_ARTIFICE_GAUNTLETS = 1 << 6;
    public static final int BIT_ECLIPSE_RELIQUARY = 1 << 7;
    public static final int BIT_SOVEREIGN_FORGE_RELIQUARY = 1 << 8;

    public static final int MASK_BASIC = BIT_UMBRAL_CLOAK
            | BIT_SOVEREIGN_INSIGNIA
            | BIT_USURPER_SEAL
            | BIT_ADAPTATION_CHARM
            | BIT_MAGICULE_CORE
            | BIT_ARTIFICE_GAUNTLETS;
    public static final int MASK_INTERMEDIATE = BIT_ECLIPSE_RELIQUARY | BIT_SOVEREIGN_FORGE_RELIQUARY;
    public static final int MASK_ADVANCED = BIT_CROWN;

    private static final Map<Integer, Integer> MASKS = new ConcurrentHashMap<>();

    private RelicVisualClientState() {
    }

    public static void setMask(int entityId, int mask) {
        if (mask <= 0) {
            MASKS.put(entityId, 0);
        } else {
            MASKS.put(entityId, mask);
        }
        if (MASKS.size() > 256) {
            MASKS.clear();
            MASKS.put(entityId, Math.max(0, mask));
        }
    }

    public static int getMask(int entityId) {
        return MASKS.getOrDefault(entityId, -1);
    }

    public static void clear() {
        MASKS.clear();
    }
}
