package com.ali.tensuraaliaddon.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure-data client state for synced Spiritual Chimera 3D bone exoskeleton & dynamic wings.
 * Safe to reference from common network handlers (no client-only Minecraft imports).
 */
public final class ChimeraVisualClientState {
    private static final Map<Integer, VisualState> STATES = new ConcurrentHashMap<>();

    private ChimeraVisualClientState() {
    }

    public static void handlePayload(int entityId, int stage, int branchOrdinal, boolean wingedActive, boolean ornamentVisible) {
        if (stage <= 0) {
            STATES.remove(entityId);
            return;
        }
        STATES.put(entityId, new VisualState(
                Math.max(0, Math.min(5, stage)),
                Math.max(0, branchOrdinal),
                wingedActive,
                ornamentVisible
        ));
    }

    public static VisualState getState(int entityId) {
        return STATES.get(entityId);
    }

    public static void remove(int entityId) {
        STATES.remove(entityId);
    }

    public static void clear() {
        STATES.clear();
    }

    public record VisualState(int stage, int branchOrdinal, boolean wingedActive, boolean ornamentVisible) {
    }
}
