package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.network.ChimeraDataSyncPayload;
import com.ali.tensuraaliaddon.race.chimera.ChimeraBranch;
import com.ali.tensuraaliaddon.race.chimera.ChimeraFusion;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRacialActive;
import com.ali.tensuraaliaddon.race.chimera.ChimeraTrait;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Pure-data client mirror of the local player's Spiritual Chimera state.
 * Safe to reference from common network handlers (no client-only Minecraft imports).
 */
public final class ChimeraGenomeClientState {
    private static volatile Map<String, Integer> absorptionProgress = Map.of();
    private static volatile Set<String> unlockedTraits = Set.of();
    private static volatile Set<String> disabledMobility = Set.of();
    private static volatile List<String> equippedGenome = List.of();
    private static volatile ChimeraBranch inheritedBranch = ChimeraBranch.NONE;
    private static volatile ChimeraRacialActive selectedRacialActive = ChimeraRacialActive.PREDATORY_LUNGE;
    private static volatile int weaponKills = 0;
    private static volatile int bossKills = 0;

    private ChimeraGenomeClientState() {
    }

    public static void update(ChimeraDataSyncPayload payload) {
        if (payload == null) {
            return;
        }
        absorptionProgress = Collections.unmodifiableMap(new LinkedHashMap<>(payload.absorptionProgress()));
        unlockedTraits = Collections.unmodifiableSet(new LinkedHashSet<>(payload.unlockedTraits()));
        disabledMobility = Collections.unmodifiableSet(new LinkedHashSet<>(payload.disabledMobilityTraits()));
        equippedGenome = List.copyOf(payload.equippedGenomeTraits());
        inheritedBranch = ChimeraBranch.fromId(payload.inheritedBranchId());
        selectedRacialActive = ChimeraRacialActive.fromId(payload.selectedRacialActiveId());
        weaponKills = Math.max(0, payload.weaponKills());
        bossKills = Math.max(0, payload.bossKills());
    }

    public static void clear() {
        absorptionProgress = Map.of();
        unlockedTraits = Set.of();
        disabledMobility = Set.of();
        equippedGenome = List.of();
        inheritedBranch = ChimeraBranch.NONE;
        selectedRacialActive = ChimeraRacialActive.PREDATORY_LUNGE;
        weaponKills = 0;
        bossKills = 0;
    }

    public static int getAbsorptionProgress(ChimeraTrait trait) {
        return trait == null ? 0 : absorptionProgress.getOrDefault(trait.getId(), 0);
    }

    public static boolean isTraitUnlocked(ChimeraTrait trait) {
        return trait != null && unlockedTraits.contains(trait.getId());
    }

    public static int getUnlockedTraitCount() {
        return unlockedTraits.size();
    }

    public static boolean isMobilityActive(ChimeraTrait trait) {
        return trait != null && trait.isMobility()
                && unlockedTraits.contains(trait.getId())
                && !disabledMobility.contains(trait.getId());
    }

    public static List<String> getEquippedGenome() {
        return equippedGenome;
    }

    public static List<ChimeraFusion> getActiveFusions(int stage) {
        return ChimeraFusion.resolveActive(equippedGenome, Math.max(0, switch (stage) {
            case 2, 3 -> 1;
            case 4 -> 2;
            case 5 -> 3;
            default -> 0;
        }));
    }

    public static ChimeraBranch getInheritedBranch() {
        return inheritedBranch;
    }

    public static ChimeraRacialActive getSelectedRacialActive() {
        return selectedRacialActive;
    }

    public static int getWeaponKills() {
        return weaponKills;
    }

    public static int getBossKills() {
        return bossKills;
    }
}
