package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.client.geo.KatanaAnimClientState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KatanaAnimClientStateTest {

    @Test
    void drawCascadeUnfurlsGuardBeforeSproutingBladeLength() {
        KatanaAnimClientState.KatanaPose start = KatanaAnimClientState.computeDrawPose(0.0F, 0.0D);
        assertTrue(start.guardScale() < 0.20F);
        assertTrue(start.bladeLengthScale() < 0.12F);

        KatanaAnimClientState.KatanaPose early = KatanaAnimClientState.computeDrawPose(0.32F, 3.0D);
        assertTrue(early.guardScale() > early.bladeLengthScale(), "Ribbed guard unfurls before blade fully sprouts");

        KatanaAnimClientState.KatanaPose end = KatanaAnimClientState.computeDrawPose(1.0F, 8.0D);
        assertEquals(1.0F, end.guardScale(), 1e-4F);
        assertEquals(1.0F, end.bladeLengthScale(), 1e-4F);
        assertEquals(1.0F, end.bladeThicknessScale(), 1e-4F);
    }

    @Test
    void idleHeartbeatStaysSubtleAndBounded() {
        for (int t = 0; t < 120; t += 5) {
            KatanaAnimClientState.KatanaPose idle = KatanaAnimClientState.computeIdlePose(t);
            assertEquals(1.0F, idle.guardScale(), 1e-4F);
            assertEquals(1.0F, idle.bladeLengthScale(), 1e-4F);
            assertTrue(idle.heartPulseScale() >= 0.94F && idle.heartPulseScale() <= 1.06F);
            assertTrue(idle.veinPulseScale() >= 0.96F && idle.veinPulseScale() <= 1.04F);
        }
    }
}
