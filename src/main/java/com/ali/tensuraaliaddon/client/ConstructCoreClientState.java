package com.ali.tensuraaliaddon.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure-data client state for synced Construct of Magicule stages and Core Overload pulse animations.
 * Safe to reference from common network handlers (no client-only Minecraft imports).
 */
public final class ConstructCoreClientState {
    private static final long PULSE_DURATION_MS = 950L;
    private static final Map<Integer, CoreState> STATES = new ConcurrentHashMap<>();

    private ConstructCoreClientState() {
    }

    public static void handlePayload(int entityId, int stage, boolean pulse) {
        long now = System.currentTimeMillis();
        STATES.compute(entityId, (id, existing) -> {
            CoreState state = existing != null ? existing : new CoreState();
            state.syncedStage = Math.max(0, Math.min(4, stage));
            state.hasSynced = true;
            if (pulse) {
                state.pulseUntilMs = now + PULSE_DURATION_MS;
            }
            state.lastUpdatedMs = now;
            return state;
        });

        if (STATES.size() > 128) {
            STATES.entrySet().removeIf(entry -> (now - entry.getValue().lastUpdatedMs) > 60_000L);
        }
    }

    public static int getSyncedStage(int entityId) {
        CoreState state = STATES.get(entityId);
        return (state != null && state.hasSynced) ? state.syncedStage : -1;
    }

    public static float getPulseIntensity(int entityId) {
        CoreState state = STATES.get(entityId);
        if (state == null) {
            return 0.0F;
        }
        long now = System.currentTimeMillis();
        if (now >= state.pulseUntilMs) {
            return 0.0F;
        }
        float remaining = (float) (state.pulseUntilMs - now) / (float) PULSE_DURATION_MS;
        return Math.max(0.0F, Math.min(1.0F, remaining));
    }

    public static void clear() {
        STATES.clear();
    }

    private static final class CoreState {
        int syncedStage;
        boolean hasSynced;
        long pulseUntilMs;
        long lastUpdatedMs;
    }
}
