package com.ali.tensuraaliaddon.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure-data client animation and synced tier state for each entity's floating Adaptation Dharma wheel.
 * Safe to reference from common network handlers (no client-only Minecraft imports).
 */
public final class AdapterWheelClientState {
    private static final float DEGREES_PER_CLICK = 45.0F;
    private static final Map<Integer, WheelState> STATES = new ConcurrentHashMap<>();

    private AdapterWheelClientState() {
    }

    public static void handlePayload(int entityId, int clicks, boolean major, int tier) {
        long now = System.currentTimeMillis();
        STATES.compute(entityId, (id, existing) -> {
            WheelState state = existing != null ? existing : new WheelState();
            state.syncedTier = Math.max(0, Math.min(4, tier));
            state.hasSyncedTier = true;
            if (clicks > 0) {
                float current = state.sampleSpinDegrees(now);
                state.startDegrees = current;
                state.targetDegrees = current + (clicks * DEGREES_PER_CLICK);
                state.startTimeMs = now;
                state.durationMs = major ? Math.min(720L, 340L + clicks * 75L) : 320L;
                state.flashUntilMs = now + (major ? 780L : 320L);
                state.majorFlash = major;
            }
            state.lastUpdatedMs = now;
            return state;
        });

        // Periodic lightweight cleanup to prevent stale IDs across long sessions
        if (STATES.size() > 128) {
            STATES.entrySet().removeIf(entry -> (now - entry.getValue().lastUpdatedMs) > 60_000L);
        }
    }

    public static int getSyncedTier(int entityId) {
        WheelState state = STATES.get(entityId);
        return (state != null && state.hasSyncedTier) ? state.syncedTier : -1;
    }

    public static float getSpinDegrees(int entityId) {
        WheelState state = STATES.get(entityId);
        if (state == null) {
            return 0.0F;
        }
        return state.sampleSpinDegrees(System.currentTimeMillis());
    }

    /**
     * Returns a 0..1 flash intensity factor when the wheel recently clicked/adapted.
     */
    public static float getFlashIntensity(int entityId) {
        WheelState state = STATES.get(entityId);
        if (state == null) {
            return 0.0F;
        }
        long now = System.currentTimeMillis();
        if (now >= state.flashUntilMs) {
            return 0.0F;
        }
        long total = state.majorFlash ? 780L : 320L;
        float remaining = (float) (state.flashUntilMs - now) / (float) total;
        return Math.max(0.0F, Math.min(1.0F, remaining));
    }

    public static boolean isMajorFlash(int entityId) {
        WheelState state = STATES.get(entityId);
        return state != null && state.majorFlash && System.currentTimeMillis() < state.flashUntilMs;
    }

    public static void clear() {
        STATES.clear();
    }

    private static final class WheelState {
        int syncedTier;
        boolean hasSyncedTier;
        float startDegrees;
        float targetDegrees;
        long startTimeMs;
        long durationMs = 320L;
        long flashUntilMs;
        boolean majorFlash;
        long lastUpdatedMs;

        float sampleSpinDegrees(long now) {
            if (durationMs <= 0L || now >= startTimeMs + durationMs) {
                return targetDegrees;
            }
            if (now <= startTimeMs) {
                return startDegrees;
            }
            float t = (float) (now - startTimeMs) / (float) durationMs;
            // Snappy mechanical cubic ease-out with slight detent lock-in
            float eased = 1.0F - (float) Math.pow(1.0F - t, 3.0D);
            return startDegrees + (targetDegrees - startDegrees) * eased;
        }
    }
}
