package com.ali.tensuraaliaddon.client.geo;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure client-side animation state & easing math for Rib Aegis (3D Living Flesh Shield).
 * Safe to reference from common network handlers (zero Minecraft client class imports):
 * tracks per-entity Perfect Parry timestamps and computes articulated bone-spike burst
 * extension (0.35s) + raised guard flare + living heart/vein pulse.
 */
public final class ShieldAnimClientState {
    public static final double PARRY_BURST_DURATION_SECONDS = 0.35D;

    public record ShieldPose(
            float spikeZScale,
            float spikeOffsetZ,
            float heartPulseScale,
            float veinPulseScale
    ) {
        public static final ShieldPose REST = new ShieldPose(1.0F, 0.0F, 1.0F, 1.0F);
    }

    private static final Map<Integer, Long> PARRY_START_NANOS = new ConcurrentHashMap<>();

    private ShieldAnimClientState() {
    }

    public static void triggerParry(int entityId) {
        PARRY_START_NANOS.put(entityId, System.nanoTime());
    }

    public static double getParryElapsedSeconds(int entityId) {
        Long start = PARRY_START_NANOS.get(entityId);
        if (start == null) {
            return -1.0D;
        }
        double elapsed = (System.nanoTime() - start) / 1_000_000_000.0D;
        if (elapsed > PARRY_BURST_DURATION_SECONDS + 0.05D) {
            PARRY_START_NANOS.remove(entityId, start);
            return -1.0D;
        }
        return elapsed;
    }

    public static void remove(int entityId) {
        PARRY_START_NANOS.remove(entityId);
    }

    public static void clear() {
        PARRY_START_NANOS.clear();
    }

    // ==================== Pure Testable Animation Math ====================

    /**
     * Computes live bone-spike & living-core pose for Rib Aegis:
     * - Idle: subtle arterial heartbeat pulse, spikes retracted (scale 1.0, offset 0.0).
     * - Blocking: spikes flare outward (+28% length, +0.35 forward offset) to menace attackers.
     * - Perfect Parry (0.35s): explosive forward spike burst (up to 2.25x length & +1.65 offset)
     *   peaking sharply at ~25% of the burst and retracting with damped smoothness.
     */
    public static ShieldPose computePose(double parryElapsedSeconds, boolean isBlocking, double timeTick) {
        float beat = (float) Math.sin(timeTick * 0.16D);
        float heartScale = 1.0F + beat * 0.06F;
        float veinScale = 1.0F + beat * 0.04F;

        float baseScale = isBlocking ? 1.28F : 1.00F;
        float baseOffset = isBlocking ? 0.35F : 0.00F;

        float burstFactor = computeParryBurstEnvelope(parryElapsedSeconds);
        float spikeScale = baseScale + burstFactor * 1.15F;
        float spikeOffset = baseOffset + burstFactor * 1.50F;
        float parryHeartBoost = 1.0F + burstFactor * 0.18F;

        return new ShieldPose(spikeScale, spikeOffset, heartScale * parryHeartBoost, veinScale);
    }

    /**
     * Pure normalized [0..1] spike burst envelope over PARRY_BURST_DURATION_SECONDS (0.35s):
     * Fast ballistic snap-out in first 25% (~0.09s), smooth cubic retraction over remaining 75%.
     */
    public static float computeParryBurstEnvelope(double elapsedSeconds) {
        if (elapsedSeconds < 0.0D || elapsedSeconds >= PARRY_BURST_DURATION_SECONDS) {
            return 0.0F;
        }
        double p = elapsedSeconds / PARRY_BURST_DURATION_SECONDS;
        if (p < 0.25D) {
            double t = p / 0.25D;
            double inv = 1.0D - t;
            return (float) (1.0D - inv * inv);
        }
        double t = (p - 0.25D) / 0.75D;
        double inv = 1.0D - t;
        return (float) (inv * inv * inv);
    }
}
