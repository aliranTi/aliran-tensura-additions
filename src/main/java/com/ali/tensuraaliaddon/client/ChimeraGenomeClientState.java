package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.network.ChimeraDataSyncPayload;
import com.ali.tensuraaliaddon.race.chimera.ChimeraBranch;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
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
    private static volatile int surgeRemainingTicks = 0;
    private static volatile int activeCooldownRemainingTicks = 0;
    private static volatile int combatLockRemainingTicks = 0;
    private static volatile int version = 0;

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
        surgeRemainingTicks = Math.max(0, payload.surgeRemainingTicks());
        activeCooldownRemainingTicks = Math.max(0, payload.activeCooldownRemainingTicks());
        combatLockRemainingTicks = Math.max(0, payload.combatLockRemainingTicks());
        version++;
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
        surgeRemainingTicks = 0;
        activeCooldownRemainingTicks = 0;
        combatLockRemainingTicks = 0;
        version++;
    }

    public static void tickDown() {
        boolean changed = false;
        if (surgeRemainingTicks > 0) {
            surgeRemainingTicks--;
            changed = true;
        }
        if (activeCooldownRemainingTicks > 0) {
            activeCooldownRemainingTicks--;
            changed = true;
        }
        if (combatLockRemainingTicks > 0) {
            combatLockRemainingTicks--;
            changed = true;
        }
        if (changed) {
            version++;
        }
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
        return ChimeraFusion.resolveActive(equippedGenome, ChimeraData.getMaxFusionsForStage(stage));
    }

    public static int getSharedFusionSlotDiscount(int stage) {
        return ChimeraData.computeSharedGenomeSlotDiscount(equippedGenome, stage);
    }

    public static int getEffectiveSlotUsage(int stage) {
        return ChimeraData.computeEffectiveSlotUsage(equippedGenome, stage);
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

    public static int getSurgeRemainingTicks() {
        return surgeRemainingTicks;
    }

    public static int getActiveCooldownRemainingTicks() {
        return activeCooldownRemainingTicks;
    }

    public static int getCombatLockRemainingTicks() {
        return combatLockRemainingTicks;
    }

    public static int getVersion() {
        return version;
    }

    public static boolean isFusionDiscovered(ChimeraFusion fusion) {
        return fusion != null && fusion.isDiscovered(unlockedTraits);
    }

    public static boolean isGenomeEquipped(ChimeraTrait trait) {
        return trait != null && equippedGenome.contains(trait.getId());
    }

    public static int getAvailableFusionCount() {
        return ChimeraFusion.countAvailableFusions(unlockedTraits);
    }
}
