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
    private static volatile List<ChimeraDataSyncPayload.ActiveMimicEntry> activeMimics = List.of();
    private static volatile List<String> mimicLibrary = List.of();
    private static volatile int maxSimultaneousMimics = 2;
    private static volatile int mimicSecondTickCounter = 0;
    private static volatile ChimeraBranch inheritedBranch = ChimeraBranch.NONE;
    private static volatile ChimeraRacialActive selectedRacialActive = ChimeraRacialActive.PREDATORY_LUNGE;
    private static volatile int weaponKills = 0;
    private static volatile int bossKills = 0;
    private static volatile int mimickedSkillsCount = 0;
    private static volatile int surgeRemainingTicks = 0;
    private static volatile int activeCooldownRemainingTicks = 0;
    private static volatile int combatLockRemainingTicks = 0;
    private static volatile boolean canConvertChimericPredator = false;
    private static volatile boolean hasChimericPredator = false;
    private static volatile boolean ritualMutated = false;
    private static volatile double ritualStartingHpBonus = 0.0D;
    private static volatile boolean ritualEmpowered = false;
    private static volatile boolean ornamentVisible = true;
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
        activeMimics = List.copyOf(payload.activeMimics());
        mimicLibrary = List.copyOf(payload.mimicLibrary());
        maxSimultaneousMimics = Math.max(1, payload.maxSimultaneousMimics());
        mimicSecondTickCounter = 0;
        inheritedBranch = ChimeraBranch.fromId(payload.inheritedBranchId());
        selectedRacialActive = ChimeraRacialActive.fromId(payload.selectedRacialActiveId());
        weaponKills = Math.max(0, payload.weaponKills());
        bossKills = Math.max(0, payload.bossKills());
        mimickedSkillsCount = Math.max(0, payload.mimickedSkillsCount());
        surgeRemainingTicks = Math.max(0, payload.surgeRemainingTicks());
        activeCooldownRemainingTicks = Math.max(0, payload.activeCooldownRemainingTicks());
        combatLockRemainingTicks = Math.max(0, payload.combatLockRemainingTicks());
        canConvertChimericPredator = payload.canConvertChimericPredator();
        hasChimericPredator = payload.hasChimericPredator();
        ritualMutated = payload.ritualMutated();
        ritualStartingHpBonus = Math.max(0.0D, payload.ritualStartingHpBonus());
        ritualEmpowered = payload.ritualEmpowered();
        ornamentVisible = payload.ornamentVisible();
        version++;
    }

    public static void clear() {
        absorptionProgress = Map.of();
        unlockedTraits = Set.of();
        disabledMobility = Set.of();
        equippedGenome = List.of();
        activeMimics = List.of();
        mimicLibrary = List.of();
        maxSimultaneousMimics = 2;
        mimicSecondTickCounter = 0;
        inheritedBranch = ChimeraBranch.NONE;
        selectedRacialActive = ChimeraRacialActive.PREDATORY_LUNGE;
        weaponKills = 0;
        bossKills = 0;
        mimickedSkillsCount = 0;
        surgeRemainingTicks = 0;
        activeCooldownRemainingTicks = 0;
        combatLockRemainingTicks = 0;
        canConvertChimericPredator = false;
        hasChimericPredator = false;
        ritualMutated = false;
        ritualStartingHpBonus = 0.0D;
        ritualEmpowered = false;
        ornamentVisible = true;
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
        if (!activeMimics.isEmpty()) {
            mimicSecondTickCounter++;
            if (mimicSecondTickCounter >= 20) {
                mimicSecondTickCounter = 0;
                List<ChimeraDataSyncPayload.ActiveMimicEntry> next = new java.util.ArrayList<>(activeMimics.size());
                for (ChimeraDataSyncPayload.ActiveMimicEntry entry : activeMimics) {
                    int rem = entry.remainingSeconds() - 1;
                    if (rem > 0) {
                        next.add(new ChimeraDataSyncPayload.ActiveMimicEntry(entry.skillId(), rem, entry.pinned()));
                    }
                }
                activeMimics = List.copyOf(next);
                changed = true;
            }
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

    public static List<ChimeraDataSyncPayload.ActiveMimicEntry> getActiveMimics() {
        return activeMimics;
    }

    public static List<String> getMimicLibrary() {
        return mimicLibrary;
    }

    public static int getMaxSimultaneousMimics() {
        return maxSimultaneousMimics;
    }

    public static boolean isSkillActivelyMimicked(String skillId) {
        if (skillId == null) {
            return false;
        }
        for (ChimeraDataSyncPayload.ActiveMimicEntry entry : activeMimics) {
            if (skillId.equals(entry.skillId())) {
                return true;
            }
        }
        return false;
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

    public static int getMimickedSkillsCount() {
        return mimickedSkillsCount;
    }

    public static boolean canConvertChimericPredator() {
        return canConvertChimericPredator;
    }

    public static boolean hasChimericPredator() {
        return hasChimericPredator;
    }

    public static boolean isRitualMutated() {
        return ritualMutated;
    }

    public static double getRitualStartingHpBonus() {
        return ritualStartingHpBonus;
    }

    public static boolean isRitualEmpowered() {
        return ritualEmpowered;
    }

    public static boolean isOrnamentVisible() {
        return ornamentVisible;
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
