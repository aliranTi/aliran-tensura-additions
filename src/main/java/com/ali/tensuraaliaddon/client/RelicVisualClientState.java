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
}
