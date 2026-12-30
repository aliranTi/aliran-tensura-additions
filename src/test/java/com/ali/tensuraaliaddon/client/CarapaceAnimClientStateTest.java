package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.client.geo.CarapaceAnimClientState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CarapaceAnimClientStateTest {

    @Test
    void equipCascadeExpandsMuscleBeforePlatesBeforeHorns() {
        CarapaceAnimClientState.LayerScales start = CarapaceAnimClientState.computeEquipScales(0.0F);
        assertTrue(start.muscleScale() < 0.15F);
        assertTrue(start.plateScale() < 0.10F);
        assertTrue(start.hornScale() < 0.10F);

        CarapaceAnimClientState.LayerScales mid = CarapaceAnimClientState.computeEquipScales(0.35F);
        assertTrue(mid.muscleScale() > mid.plateScale(), "Muscle wraps before bone plates surge out");
        assertTrue(mid.plateScale() > mid.hornScale(), "Bone plates surge before horns burst out");

        CarapaceAnimClientState.LayerScales end = CarapaceAnimClientState.computeEquipScales(1.0F);
        assertEquals(1.0F, end.muscleScale(), 1e-4F);
        assertEquals(1.0F, end.plateScale(), 1e-4F);
        assertEquals(1.0F, end.hornScale(), 1e-4F);
        assertEquals(0.0F, end.hornFlareRad(), 1e-4F);
    }

    @Test
    void retractCascadeShrinksHornsBeforePlatesBeforeMuscle() {
        CarapaceAnimClientState.LayerScales start = CarapaceAnimClientState.computeRetractScales(0.0F);
        assertEquals(1.0F, start.muscleScale(), 1e-4F);
        assertEquals(1.0F, start.plateScale(), 1e-4F);
        assertEquals(1.0F, start.hornScale(), 1e-4F);

        CarapaceAnimClientState.LayerScales mid = CarapaceAnimClientState.computeRetractScales(0.45F);
        assertTrue(mid.hornScale() < mid.plateScale(), "Horns retract before bone plates");
        assertTrue(mid.plateScale() < mid.muscleScale(), "Bone plates retract before muscle sheath");

        CarapaceAnimClientState.LayerScales end = CarapaceAnimClientState.computeRetractScales(1.0F);
        assertEquals(0.0F, end.muscleScale(), 1e-4F);
        assertEquals(0.0F, end.plateScale(), 1e-4F);
        assertEquals(0.0F, end.hornScale(), 1e-4F);
    }

    @Test
    void idlePulseStaysSubtleAroundUnitScale() {
        for (int t = 0; t < 120; t += 7) {
            CarapaceAnimClientState.LayerScales idle = CarapaceAnimClientState.computeIdleScales(t);
            assertEquals(1.0F, idle.muscleScale(), 1e-4F);
            assertTrue(idle.plateScale() >= 0.98F && idle.plateScale() <= 1.02F);
            assertTrue(idle.hornScale() >= 0.97F && idle.hornScale() <= 1.03F);
        }
    }
}
