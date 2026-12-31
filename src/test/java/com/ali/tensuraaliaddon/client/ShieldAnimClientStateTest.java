package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.client.geo.ShieldAnimClientState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShieldAnimClientStateTest {

    @AfterEach
    void tearDown() {
        ShieldAnimClientState.clear();
    }

    @Test
    void parryBurstEnvelopePeaksSharplyAndRetractsCleanly() {
        assertEquals(0.0F, ShieldAnimClientState.computeParryBurstEnvelope(-0.01D), 1e-5F);
        assertEquals(0.0F, ShieldAnimClientState.computeParryBurstEnvelope(0.0D), 1e-5F);

        float rising = ShieldAnimClientState.computeParryBurstEnvelope(0.04D);
        float peak = ShieldAnimClientState.computeParryBurstEnvelope(
                ShieldAnimClientState.PARRY_BURST_DURATION_SECONDS * 0.25D);
        float midRetract = ShieldAnimClientState.computeParryBurstEnvelope(0.20D);
        float end = ShieldAnimClientState.computeParryBurstEnvelope(
                ShieldAnimClientState.PARRY_BURST_DURATION_SECONDS);

        assertTrue(rising > 0.5F && rising < peak, "Spike burst should snap out rapidly");
        assertEquals(1.0F, peak, 1e-4F);
        assertTrue(midRetract > 0.0F && midRetract < peak, "Spike burst should retract smoothly");
        assertEquals(0.0F, end, 1e-5F);
    }

    @Test
    void shieldPoseDifferentiatesIdleBlockingAndParryBurst() {
        ShieldAnimClientState.ShieldPose idle = ShieldAnimClientState.computePose(-1.0D, false, 10.0D);
        ShieldAnimClientState.ShieldPose blocking = ShieldAnimClientState.computePose(-1.0D, true, 10.0D);
        ShieldAnimClientState.ShieldPose parrying = ShieldAnimClientState.computePose(0.0875D, true, 10.0D);

        assertEquals(1.0F, idle.spikeZScale(), 1e-4F);
        assertEquals(0.0F, idle.spikeOffsetZ(), 1e-4F);

        assertTrue(blocking.spikeZScale() > idle.spikeZScale());
        assertTrue(blocking.spikeOffsetZ() > idle.spikeOffsetZ());

        assertTrue(parrying.spikeZScale() > blocking.spikeZScale() + 0.9F,
                "Perfect Parry should burst spikes significantly further forward than normal blocking");
        assertTrue(parrying.spikeOffsetZ() > blocking.spikeOffsetZ() + 1.0F);
        assertTrue(parrying.heartPulseScale() > blocking.heartPulseScale());
    }

    @Test
    void entityParryTimestampTracksAndCleansUp() {
        assertTrue(ShieldAnimClientState.getParryElapsedSeconds(42) < 0.0D);
        ShieldAnimClientState.triggerParry(42);
        double elapsed = ShieldAnimClientState.getParryElapsedSeconds(42);
        assertTrue(elapsed >= 0.0D && elapsed < 1.0D);

        ShieldAnimClientState.remove(42);
        assertTrue(ShieldAnimClientState.getParryElapsedSeconds(42) < 0.0D);
    }
}
