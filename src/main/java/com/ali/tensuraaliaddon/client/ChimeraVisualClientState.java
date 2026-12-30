package com.ali.tensuraaliaddon.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure-data client state for synced Spiritual Chimera 3D bone exoskeleton & dynamic wings.
 * Safe to reference from common network handlers (no client-only Minecraft imports).
 */
public final class ChimeraVisualClientState {
    private static final Map<Integer, VisualState> STATES = new ConcurrentHashMap<>();
    private static final Map<Integer, float[]> WING_OPEN_ANIM = new ConcurrentHashMap<>();

    private ChimeraVisualClientState() {
    }

    public static void handlePayload(int entityId, int stage, int branchOrdinal, boolean wingedActive, boolean ornamentVisible) {
        if (stage <= 0) {
            STATES.remove(entityId);
            WING_OPEN_ANIM.remove(entityId);
            return;
        }
        STATES.put(entityId, new VisualState(
                Math.max(0, Math.min(5, stage)),
                Math.max(0, branchOrdinal),
                wingedActive,
                ornamentVisible
        ));
    }

    /**
     * Smoothly interpolates wing unfold progress (0.0 = folded tight on back, 1.0 = fully spread in flight)
     * using frame-rate independent ageInTicks deltas. Returns smoothstep-eased 0..1 factor.
     */
    public static float stepWingOpenFactor(int entityId, boolean flying, float ageInTicks) {
        float[] state = WING_OPEN_ANIM.computeIfAbsent(entityId,
                k -> new float[]{flying ? 1.0F : 0.0F, ageInTicks});
        float dt = ageInTicks - state[1];
        if (dt < 0.0F || dt > 10.0F) {
            dt = 0.0F;
        }
        state[1] = ageInTicks;
        float current = state[0];
        if (flying) {
            current = Math.min(1.0F, current + dt * 0.20F);
        } else {
            current = Math.max(0.0F, current - dt * 0.12F);
        }
        state[0] = current;
        return current * current * (3.0F - 2.0F * current);
    }

    public static VisualState getState(int entityId) {
        return STATES.get(entityId);
    }

    public static void remove(int entityId) {
        STATES.remove(entityId);
        WING_OPEN_ANIM.remove(entityId);
    }

    public static void clear() {
        STATES.clear();
        WING_OPEN_ANIM.clear();
    }

    public record VisualState(int stage, int branchOrdinal, boolean wingedActive, boolean ornamentVisible) {
    }
}
