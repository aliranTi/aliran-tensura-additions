package com.ali.tensuraaliaddon.race.chimera;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Persistent per-player Spiritual Chimera progression & genome configuration.
 * Backed by NeoForge's AttachmentType (copyOnDeath) and designed to remain backward-compatible
 * across future Chimera expansions (v2.0.1+).
 */
public final class ChimeraData {
    public static final int SCHEMA_VERSION = 1;

    public static final Codec<ChimeraData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("version", SCHEMA_VERSION).forGetter(d -> SCHEMA_VERSION),
            Codec.unboundedMap(Codec.STRING, Codec.INT)
                    .optionalFieldOf("absorption_progress", Map.of())
                    .forGetter(d -> Map.copyOf(d.absorptionProgress)),
            Codec.STRING.listOf()
                    .optionalFieldOf("unlocked_traits", List.of())
                    .forGetter(d -> List.copyOf(d.unlockedTraits)),
            Codec.STRING.listOf()
                    .optionalFieldOf("disabled_mobility", List.of())
                    .forGetter(d -> List.copyOf(d.disabledMobilityTraits)),
            Codec.STRING.listOf()
                    .optionalFieldOf("equipped_genome", List.of())
                    .forGetter(d -> List.copyOf(d.equippedGenomeTraits)),
            Codec.STRING.listOf()
                    .optionalFieldOf("mimic_library", List.of())
                    .forGetter(d -> List.copyOf(d.mimicLibrary)),
            Codec.STRING.listOf()
                    .optionalFieldOf("pinned_mimic_skills", List.of())
                    .forGetter(d -> List.copyOf(d.pinnedMimicSkills)),
            Codec.STRING.optionalFieldOf("inherited_branch", ChimeraBranch.NONE.getId())
                    .forGetter(d -> d.inheritedBranch.getId()),
            Codec.STRING.optionalFieldOf("selected_racial_active", ChimeraRacialActive.PREDATORY_LUNGE.getId())
                    .forGetter(d -> d.selectedRacialActive.getId()),
            Codec.INT.optionalFieldOf("weapon_kills", 0).forGetter(ChimeraData::getWeaponKills),
            Codec.INT.optionalFieldOf("boss_kills", 0).forGetter(ChimeraData::getBossKills),
            Codec.INT.optionalFieldOf("mimicked_skills_count", 0).forGetter(ChimeraData::getMimickedSkillsCount),
            Codec.LONG.optionalFieldOf("overclock_until_tick", 0L).forGetter(ChimeraData::getOverclockUntilTick),
            Codec.LONG.optionalFieldOf("feast_overclock_until_tick", 0L).forGetter(ChimeraData::getFeastOverclockUntilTick),
            Codec.LONG.optionalFieldOf("racial_active_cd_until_tick", 0L).forGetter(ChimeraData::getRacialActiveCooldownUntilTick),
            RitualAndVisualState.CODEC.optionalFieldOf("ritual_state", RitualAndVisualState.DEFAULT)
                    .forGetter(ChimeraData::toRitualAndVisualState)
    ).apply(instance, ChimeraData::fromCodec));

    private record RitualAndVisualState(
            boolean ritualMutated,
            double ritualStartingHpBonus,
            boolean ritualEmpowered,
            boolean ornamentVisible,
            int announcedKillMilestone,
            int announcedBossTier,
            int announcedTraitTier,
            int announcedMimicTier,
            String selectedWeaponFormId
    ) {
        static final RitualAndVisualState DEFAULT = new RitualAndVisualState(
                false, 0.0D, false, true, 0, 0, 0, 0, "flesh_razor"
        );

        static final Codec<RitualAndVisualState> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.BOOL.optionalFieldOf("ritual_mutated", false).forGetter(RitualAndVisualState::ritualMutated),
                Codec.DOUBLE.optionalFieldOf("ritual_starting_hp_bonus", 0.0D).forGetter(RitualAndVisualState::ritualStartingHpBonus),
                Codec.BOOL.optionalFieldOf("ritual_empowered", false).forGetter(RitualAndVisualState::ritualEmpowered),
                Codec.BOOL.optionalFieldOf("ornament_visible", true).forGetter(RitualAndVisualState::ornamentVisible),
                Codec.INT.optionalFieldOf("announced_kill_milestone", 0).forGetter(RitualAndVisualState::announcedKillMilestone),
                Codec.INT.optionalFieldOf("announced_boss_tier", 0).forGetter(RitualAndVisualState::announcedBossTier),
                Codec.INT.optionalFieldOf("announced_trait_tier", 0).forGetter(RitualAndVisualState::announcedTraitTier),
                Codec.INT.optionalFieldOf("announced_mimic_tier", 0).forGetter(RitualAndVisualState::announcedMimicTier),
                Codec.STRING.optionalFieldOf("selected_weapon_form", "flesh_razor").forGetter(RitualAndVisualState::selectedWeaponFormId)
        ).apply(inst, RitualAndVisualState::new));
    }

    private final Map<String, Integer> absorptionProgress = new LinkedHashMap<>();
    private final Set<String> unlockedTraits = new LinkedHashSet<>();
    private final Set<String> disabledMobilityTraits = new LinkedHashSet<>();
    private final List<String> equippedGenomeTraits = new ArrayList<>();
    private final List<String> mimicLibrary = new ArrayList<>();
    private final Set<String> pinnedMimicSkills = new LinkedHashSet<>();
    private ChimeraBranch inheritedBranch = ChimeraBranch.NONE;
    private ChimeraRacialActive selectedRacialActive = ChimeraRacialActive.PREDATORY_LUNGE;
    private int weaponKills;
    private int bossKills;
    private int mimickedSkillsCount;
    private long overclockUntilTick;
    private long feastOverclockUntilTick;
    private long racialActiveCooldownUntilTick;
    private boolean ritualMutated;
    private double ritualStartingHpBonus;
    private boolean ritualEmpowered;
    private boolean ornamentVisible = true;
    private int announcedKillMilestone;
    private int announcedBossTier;
    private int announcedTraitTier;
    private int announcedMimicTier;
    private String selectedWeaponFormId = "flesh_razor";
    private long weaponMorphCooldownUntilTick;

    public ChimeraData() {
    }

    private RitualAndVisualState toRitualAndVisualState() {
        return new RitualAndVisualState(
                ritualMutated,
                ritualStartingHpBonus,
                ritualEmpowered,
                ornamentVisible,
                announcedKillMilestone,
                announcedBossTier,
                announcedTraitTier,
                announcedMimicTier,
                selectedWeaponFormId
        );
    }

    private static ChimeraData fromCodec(
            int version,
            Map<String, Integer> progress,
            List<String> unlocked,
            List<String> disabledMob,
            List<String> equippedGenome,
            List<String> mimicLibrary,
            List<String> pinnedMimicSkills,
            String branchId,
            String racialActiveId,
            int weaponKills,
            int bossKills,
            int mimickedSkillsCount,
            long overclockUntilTick,
            long feastOverclockUntilTick,
            long racialActiveCdUntilTick,
            RitualAndVisualState ritualState
    ) {
        ChimeraData data = new ChimeraData();
        if (progress != null) {
            progress.forEach((k, v) -> {
                if (k != null && v != null && v > 0) {
                    data.absorptionProgress.put(k, v);
                }
            });
        }
        if (unlocked != null) {
            for (String id : unlocked) {
                if (ChimeraTrait.fromId(id) != null) {
                    data.unlockedTraits.add(id);
                }
            }
        }
        if (disabledMob != null) {
            for (String id : disabledMob) {
                if (ChimeraTrait.fromId(id) != null) {
                    data.disabledMobilityTraits.add(id);
                }
            }
        }
        if (equippedGenome != null) {
            for (String id : equippedGenome) {
                ChimeraTrait t = ChimeraTrait.fromId(id);
                if (t != null && t.isGenome() && data.unlockedTraits.contains(id) && !data.equippedGenomeTraits.contains(id)) {
                    data.equippedGenomeTraits.add(id);
                }
            }
        }
        if (mimicLibrary != null) {
            for (String id : mimicLibrary) {
                if (id != null && !id.isBlank() && !data.mimicLibrary.contains(id)) {
                    data.mimicLibrary.add(id);
                }
            }
        }
        if (pinnedMimicSkills != null) {
            for (String id : pinnedMimicSkills) {
                if (id != null && !id.isBlank()) {
                    data.pinnedMimicSkills.add(id);
                }
            }
        }
        data.inheritedBranch = ChimeraBranch.fromId(branchId);
        data.selectedRacialActive = ChimeraRacialActive.fromId(racialActiveId);
        if (!data.selectedRacialActive.isUnlocked(data)) {
            data.selectedRacialActive = ChimeraRacialActive.PREDATORY_LUNGE;
        }
        data.weaponKills = Math.max(0, weaponKills);
        data.bossKills = Math.max(0, bossKills);
        data.mimickedSkillsCount = Math.max(0, mimickedSkillsCount);
        data.overclockUntilTick = Math.max(0L, overclockUntilTick);
        data.feastOverclockUntilTick = Math.max(0L, feastOverclockUntilTick);
        data.racialActiveCooldownUntilTick = Math.max(0L, racialActiveCdUntilTick);
        RitualAndVisualState rs = ritualState != null ? ritualState : RitualAndVisualState.DEFAULT;
        data.ritualMutated = rs.ritualMutated();
        data.ritualStartingHpBonus = Math.max(0.0D, Math.min(32.0D, rs.ritualStartingHpBonus()));
        data.ritualEmpowered = rs.ritualEmpowered() && !data.ritualMutated;
        data.ornamentVisible = rs.ornamentVisible();
        data.announcedKillMilestone = Math.max(0, rs.announcedKillMilestone());
        data.announcedBossTier = Math.max(0, rs.announcedBossTier());
        data.announcedTraitTier = Math.max(0, rs.announcedTraitTier());
        data.announcedMimicTier = Math.max(0, rs.announcedMimicTier());
        data.selectedWeaponFormId = (rs.selectedWeaponFormId() == null || rs.selectedWeaponFormId().isBlank())
                ? "flesh_razor" : rs.selectedWeaponFormId();
        return data;
    }

    public ChimeraData copy() {
        return fromCodec(
                SCHEMA_VERSION,
                this.absorptionProgress,
                List.copyOf(this.unlockedTraits),
                List.copyOf(this.disabledMobilityTraits),
                List.copyOf(this.equippedGenomeTraits),
                List.copyOf(this.mimicLibrary),
                List.copyOf(this.pinnedMimicSkills),
                this.inheritedBranch.getId(),
                this.selectedRacialActive.getId(),
                this.weaponKills,
                this.bossKills,
                this.mimickedSkillsCount,
                this.overclockUntilTick,
                this.feastOverclockUntilTick,
                this.racialActiveCooldownUntilTick,
                this.toRitualAndVisualState()
        );
    }

    // ==================== Absorption & Trait Unlocking ====================

    public int getAbsorptionProgress(ChimeraTrait trait) {
        return trait == null ? 0 : absorptionProgress.getOrDefault(trait.getId(), 0);
    }

    /**
     * Adds absorption progress toward a trait and unlocks it once the threshold is reached.
     * Returns true if this call newly unlocked the trait.
     */
    public boolean addAbsorptionProgress(ChimeraTrait trait, int amount) {
        if (trait == null || amount <= 0) {
            return false;
        }
        int next = absorptionProgress.getOrDefault(trait.getId(), 0) + amount;
        absorptionProgress.put(trait.getId(), next);
        if (!unlockedTraits.contains(trait.getId()) && next >= trait.getRequiredAbsorptions()) {
            unlockedTraits.add(trait.getId());
            return true;
        }
        return false;
    }

    public boolean unlockTraitDirectly(ChimeraTrait trait) {
        if (trait == null) {
            return false;
        }
        int current = absorptionProgress.getOrDefault(trait.getId(), 0);
        if (current < trait.getRequiredAbsorptions()) {
            absorptionProgress.put(trait.getId(), trait.getRequiredAbsorptions());
        }
        return unlockedTraits.add(trait.getId());
    }

    public boolean isTraitUnlocked(ChimeraTrait trait) {
        return trait != null && unlockedTraits.contains(trait.getId());
    }

    public int getUnlockedTraitCount() {
        return unlockedTraits.size();
    }

    public Set<String> getUnlockedTraitsView() {
        return Collections.unmodifiableSet(unlockedTraits);
    }

    public Map<String, Integer> getAbsorptionProgressView() {
        return Collections.unmodifiableMap(absorptionProgress);
    }

    // ==================== Mobility Toggles ====================

    public boolean isMobilityTraitActive(ChimeraTrait trait) {
        return trait != null
                && trait.isMobility()
                && unlockedTraits.contains(trait.getId())
                && !disabledMobilityTraits.contains(trait.getId());
    }

    public boolean toggleMobilityTrait(ChimeraTrait trait) {
        if (trait == null || !trait.isMobility() || !unlockedTraits.contains(trait.getId())) {
            return false;
        }
        if (disabledMobilityTraits.contains(trait.getId())) {
            disabledMobilityTraits.remove(trait.getId());
            return true;
        }
        disabledMobilityTraits.add(trait.getId());
        return false;
    }

    public Set<String> getDisabledMobilityTraitsView() {
        return Collections.unmodifiableSet(disabledMobilityTraits);
    }

    // ==================== Genome Slots & Fusions ====================

    public static int getGenomeSlotsForStage(int stage) {
        return Math.max(0, Math.min(5, stage));
    }

    public static boolean isGenomeSwapLocked(long nowTick, long lastCombatTick, int lockSeconds) {
        if (lockSeconds <= 0 || lastCombatTick < 0L) {
            return false;
        }
        return (nowTick - lastCombatTick) < (lockSeconds * 20L);
    }

    public static int getMaxFusionsForStage(int stage) {
        return switch (stage) {
            case 2 -> 1;
            case 3, 4 -> 2;
            case 5 -> 4;
            default -> 0;
        };
    }

    /**
     * Shared-genome fusion slot discount:
     * Each equipped Genome trait that participates simultaneously in 2+ active Fusions
     * saves 1 Genome Slot (stacks per distinct shared hub trait).
     */
    public static int computeSharedGenomeSlotDiscount(Collection<String> equippedTraits, int stage) {
        if (equippedTraits == null || equippedTraits.size() < 3) {
            return 0;
        }
        int maxFusions = getMaxFusionsForStage(stage);
        if (maxFusions < 2) {
            return 0;
        }
        List<ChimeraFusion> active = ChimeraFusion.resolveActive(equippedTraits, maxFusions);
        if (active.size() < 2) {
            return 0;
        }
        Map<String, Integer> fusionCountsByTrait = new HashMap<>();
        for (ChimeraFusion fusion : active) {
            fusionCountsByTrait.merge(fusion.getFirst().getId(), 1, Integer::sum);
            fusionCountsByTrait.merge(fusion.getSecond().getId(), 1, Integer::sum);
        }
        int discount = 0;
        for (int count : fusionCountsByTrait.values()) {
            if (count >= 2) {
                discount++;
            }
        }
        return discount;
    }

    /**
     * Effective Genome Slot usage after applying any shared-genome fusion discount.
     */
    public static int computeEffectiveSlotUsage(Collection<String> equippedTraits, int stage) {
        int raw = equippedTraits == null ? 0 : equippedTraits.size();
        return Math.max(0, raw - computeSharedGenomeSlotDiscount(equippedTraits, stage));
    }

    public int getSharedGenomeSlotDiscount(int stage) {
        return computeSharedGenomeSlotDiscount(equippedGenomeTraits, stage);
    }

    public int getEffectiveSlotUsage(int stage) {
        return computeEffectiveSlotUsage(equippedGenomeTraits, stage);
    }

    public static double getPassiveRegenFactorForStage(int stage) {
        if (stage <= 3) {
            return 0.0D;
        }
        if (stage == 4) {
            return 0.5D;
        }
        return 1.0D;
    }

    public boolean isGenomeTraitEquipped(ChimeraTrait trait) {
        return trait != null && trait.isGenome() && equippedGenomeTraits.contains(trait.getId());
    }

    public boolean toggleGenomeTrait(ChimeraTrait trait, int stage) {
        if (trait == null || !trait.isGenome() || !unlockedTraits.contains(trait.getId())) {
            return false;
        }
        String id = trait.getId();
        if (equippedGenomeTraits.contains(id)) {
            equippedGenomeTraits.remove(id);
            return true;
        }
        int maxSlots = getGenomeSlotsForStage(stage);
        List<String> candidate = new ArrayList<>(equippedGenomeTraits.size() + 1);
        candidate.addAll(equippedGenomeTraits);
        candidate.add(id);
        if (computeEffectiveSlotUsage(candidate, stage) > maxSlots) {
            return false;
        }
        equippedGenomeTraits.add(id);
        return true;
    }

    /**
     * Trims trailing equipped traits until effective slot usage fits within the stage cap.
     * Returns the list of auto-removed trait IDs (empty if no trimming was needed).
     */
    public List<String> clampEquippedSlots(int stage) {
        int maxSlots = getGenomeSlotsForStage(stage);
        List<String> removed = new ArrayList<>();
        while (!equippedGenomeTraits.isEmpty() && computeEffectiveSlotUsage(equippedGenomeTraits, stage) > maxSlots) {
            removed.add(equippedGenomeTraits.remove(equippedGenomeTraits.size() - 1));
        }
        return removed;
    }

    public List<String> getEquippedGenomeTraitsView() {
        return Collections.unmodifiableList(equippedGenomeTraits);
    }

    public List<ChimeraFusion> getActiveFusions(int stage) {
        return ChimeraFusion.resolveActive(equippedGenomeTraits, getMaxFusionsForStage(stage));
    }

    public boolean hasActiveFusion(ChimeraFusion fusion, int stage) {
        return fusion != null && getActiveFusions(stage).contains(fusion);
    }

    // ==================== Branch Heritage & Racial Active (R) ====================

    public ChimeraBranch getInheritedBranch() {
        return inheritedBranch;
    }

    public void setInheritedBranch(ChimeraBranch branch) {
        this.inheritedBranch = branch != null ? branch : ChimeraBranch.NONE;
    }

    public ChimeraRacialActive getSelectedRacialActive() {
        if (!selectedRacialActive.isUnlocked(this)) {
            return ChimeraRacialActive.PREDATORY_LUNGE;
        }
        return selectedRacialActive;
    }

    public boolean selectRacialActive(ChimeraRacialActive active) {
        if (active == null || !active.isUnlocked(this)) {
            return false;
        }
        this.selectedRacialActive = active;
        return true;
    }

    // ==================== Symbiotic Armament Kill Scaling ====================

    public int getWeaponKills() {
        return weaponKills;
    }

    public int getBossKills() {
        return bossKills;
    }

    public void addWeaponKill(boolean isBoss) {
        this.weaponKills = Math.min(1_000_000, this.weaponKills + (isBoss ? 5 : 1));
        if (isBoss) {
            this.bossKills = Math.min(100_000, this.bossKills + 1);
        }
    }

    public void setWeaponKills(int kills) {
        this.weaponKills = Math.max(0, Math.min(1_000_000, kills));
    }

    /**
     * Raw evolutionary tier (1..5) for the Symbiotic Armament based on accumulated kills:
     * Tier 1: 0-49 | Tier 2: 50-199 | Tier 3: 200-499 | Tier 4: 500-1199 | Tier 5: 1200+
     */
    public static int computeWeaponTier(int kills) {
        if (kills >= 1200) {
            return 5;
        }
        if (kills >= 500) {
            return 4;
        }
        if (kills >= 200) {
            return 3;
        }
        if (kills >= 50) {
            return 2;
        }
        return 1;
    }

    /**
     * Effective evolutionary tier (1..5), capped by the Chimera's current evolution stage (1..5).
     * Accumulated kills beyond the stage cap are preserved and unlock automatically upon evolving.
     */
    public static int computeEffectiveWeaponTier(int stage, int kills) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        return Math.min(clampedStage, computeWeaponTier(kills));
    }

    /**
     * Maximum effective kills counted toward Living Blade / Claw damage scaling for a given stage.
     * Surplus kills remain stored and immediately unlock upon evolving to the next stage.
     */
    public static int getMaxEffectiveKillsForStage(int stage) {
        return switch (Math.max(1, Math.min(5, stage))) {
            case 1 -> 50;
            case 2 -> 200;
            case 3 -> 500;
            case 4 -> 1200;
            default -> Integer.MAX_VALUE;
        };
    }

    public static int computeEffectiveKills(int stage, int kills) {
        return Math.min(Math.max(0, kills), getMaxEffectiveKillsForStage(stage));
    }

    /**
     * Smooth diminishing-returns attack bonus from kills, bounded by maxBonus (default 32.0).
     * Reaches ~25% of cap around 50 kills, ~58% around 350 kills, ~85% around 1000 kills, and 100% at 1600+.
     */
    public static double computeWeaponDamageBonus(int kills, double maxBonus) {
        if (kills <= 0 || maxBonus <= 0.0D) {
            return 0.0D;
        }
        double ratio = Math.log1p(kills / 25.0D) / Math.log1p(1600.0D / 25.0D);
        return Math.min(maxBonus, maxBonus * Math.max(0.0D, ratio));
    }

    // ==================== Predation & Temporary Mimicry Progress ====================

    public static int computeMimicDurationSeconds(int stage, boolean mastered, int baseSeconds, int stageBonusSeconds) {
        int s = Math.max(1, Math.min(5, stage));
        int base = Math.max(10, baseSeconds);
        int bonus = Math.max(0, stageBonusSeconds);
        return base + (s - 1) * bonus + (mastered ? 15 : 0);
    }

    public static int computeMaxSimultaneousMimics(int baseCap, boolean hasChimericPredator) {
        return Math.max(1, baseCap) + (hasChimericPredator ? 1 : 0);
    }

    public static int computeMaxSkillsPerMimic(int stage, boolean hasChimericPredator) {
        return (stage >= 4 || hasChimericPredator) ? 2 : 1;
    }

    public static boolean isSkillTypeNameEligibleForMimic(String typeName, boolean allowUnique) {
        if (typeName == null || "ULTIMATE".equalsIgnoreCase(typeName)) {
            return false;
        }
        return switch (typeName.toUpperCase(java.util.Locale.ROOT)) {
            case "COMMON", "INTRINSIC", "EXTRA", "RESISTANCE" -> true;
            case "UNIQUE" -> allowUnique;
            default -> false;
        };
    }

    public static boolean meetsPredatorUnlockRequirements(
            int stage,
            boolean synthesisMastered,
            boolean mimicCellUnlocked,
            int mimickedCount,
            double currentEp,
            int reqStage,
            double reqEp,
            int reqMimics
    ) {
        return stage >= reqStage
                && synthesisMastered
                && mimicCellUnlocked
                && mimickedCount >= reqMimics
                && currentEp >= reqEp;
    }

    public static boolean meetsChimericPredatorRequirements(
            int stage,
            boolean predatorMastered,
            boolean synthesisMastered,
            double currentEp,
            int mimickedCount,
            int activeFusionCount,
            int reqStage,
            double reqEp,
            int reqMimics
    ) {
        return stage >= reqStage
                && predatorMastered
                && synthesisMastered
                && currentEp >= reqEp
                && mimickedCount >= reqMimics
                && activeFusionCount >= 1;
    }

    /**
     * Ensures a ManasSkillInstance's persisted cooldown list has at least {@code requiredModes} entries.
     * Existing saves that learned a skill before a new mode was added deserialize with a shorter list,
     * causing ManasCore's setCoolDown/onCoolDown to silently ignore the newly added mode index.
     */
    public static List<Integer> resizeCooldownList(List<Integer> existing, int requiredModes) {
        int targetSize = Math.max(1, requiredModes);
        List<Integer> resized = new ArrayList<>(targetSize);
        if (existing != null) {
            for (Integer value : existing) {
                resized.add(value != null ? Math.max(0, value) : 0);
            }
        }
        while (resized.size() < targetSize) {
            resized.add(0);
        }
        return resized;
    }

    /**
     * Conservative progressive player Max MP/AP recovery ratio across Stages/Tiers 1..5:
     * 0.50% / 0.65% / 0.80% / 0.95% / 1.10%.
     */
    public static double computePredatoryPlayerPoolRatio(int stageOrTier) {
        int s = Math.max(1, Math.min(5, stageOrTier));
        return 0.0050D + (s - 1) * 0.0015D;
    }

    /**
     * Conservative progressive victim EP-weight recovery ratio PER POOL (split 50/50 between MP & AP):
     * 4% / 5% / 6% / 7% / 8% per pool (= 8%..16% of victim EP combined across MP + AP).
     */
    public static double computePredatoryVictimEpRatioPerPool(int stageOrTier) {
        int s = Math.max(1, Math.min(5, stageOrTier));
        return 0.04D + (s - 1) * 0.01D;
    }

    /**
     * Percentage-based MP/AP recovery on Predation or Living Blade kills:
     * min(playerMaxPool * maxCapRatio, (playerMaxPool * playerPoolRatio) + (victimEpWeight * victimEpRatioPerPool)).
     * Falls back to victimMaxHp * 10 when a vanilla mob has 0 Tensura EP.
     */
    public static double computePredatoryEnergyRecovery(
            double playerMaxPool,
            double victimEp,
            float victimMaxHp,
            double playerPoolRatio,
            double victimEpRatioPerPool,
            double maxCapRatio
    ) {
        if (playerMaxPool <= 0.0D) {
            return 0.0D;
        }
        double victimWeight = Math.max(Math.max(0.0D, victimEp), Math.max(0.0D, victimMaxHp) * 10.0D);
        double raw = (playerMaxPool * Math.max(0.0D, playerPoolRatio))
                + (victimWeight * Math.max(0.0D, victimEpRatioPerPool));
        double cap = maxCapRatio > 0.0D ? (playerMaxPool * maxCapRatio) : Double.MAX_VALUE;
        return Math.max(0.0D, Math.min(cap, raw));
    }

    public int getMimickedSkillsCount() {
        return mimickedSkillsCount;
    }

    public void recordMimickedSkills(int count) {
        if (count > 0) {
            this.mimickedSkillsCount = Math.min(100_000, this.mimickedSkillsCount + count);
        }
    }

    public void setMimickedSkillsCount(int count) {
        this.mimickedSkillsCount = Math.max(0, Math.min(100_000, count));
    }

    // ==================== Mimicry Manager: Sample Library & Pinned Skills ====================

    public List<String> getMimicLibraryView() {
        return Collections.unmodifiableList(mimicLibrary);
    }

    /**
     * Records a copied skill ID at the front of the LRU sample library, deduplicating
     * and trimming trailing oldest samples to {@code maxSamples}.
     */
    public void recordMimicSample(String skillId, int maxSamples) {
        if (skillId == null || skillId.isBlank()) {
            return;
        }
        int cap = Math.max(1, maxSamples);
        mimicLibrary.remove(skillId);
        mimicLibrary.add(0, skillId);
        while (mimicLibrary.size() > cap) {
            mimicLibrary.remove(mimicLibrary.size() - 1);
        }
    }

    public boolean removeMimicSample(String skillId) {
        return skillId != null && mimicLibrary.remove(skillId);
    }

    public boolean hasMimicSample(String skillId) {
        return skillId != null && mimicLibrary.contains(skillId);
    }

    public Set<String> getPinnedMimicSkillsView() {
        return Collections.unmodifiableSet(pinnedMimicSkills);
    }

    public boolean isMimicPinned(String skillId) {
        return skillId != null && pinnedMimicSkills.contains(skillId);
    }

    public boolean toggleMimicPinned(String skillId) {
        if (skillId == null || skillId.isBlank()) {
            return false;
        }
        if (pinnedMimicSkills.contains(skillId)) {
            pinnedMimicSkills.remove(skillId);
            return false;
        }
        pinnedMimicSkills.add(skillId);
        return true;
    }

    public void unpinMimic(String skillId) {
        if (skillId != null) {
            pinnedMimicSkills.remove(skillId);
        }
    }

    /**
     * Computes MP cost to re-manifest a saved Mimic Sample from the Mimicry Manager.
     * Grants a -20% discount when the player owns Chimeric Predator.
     */
    public static double computeMimicRemanifestMpCost(
            double maxMp,
            boolean hasChimericPredator,
            double mpRatio,
            double floorMp
    ) {
        double raw = Math.max(Math.max(0.0D, floorMp), Math.max(0.0D, maxMp) * Math.max(0.0D, mpRatio));
        if (hasChimericPredator) {
            raw *= 0.80D;
        }
        return Math.max(0.0D, Math.round(raw));
    }

    // ==================== Overclock & Cooldowns ====================

    public long getOverclockUntilTick() {
        return overclockUntilTick;
    }

    public void setOverclockUntilTick(long tick) {
        this.overclockUntilTick = Math.max(0L, tick);
    }

    public long getFeastOverclockUntilTick() {
        return feastOverclockUntilTick;
    }

    public void setFeastOverclockUntilTick(long tick) {
        this.feastOverclockUntilTick = Math.max(0L, tick);
    }

    public boolean isOverclockActive(long gameTime) {
        return gameTime < overclockUntilTick || gameTime < feastOverclockUntilTick;
    }

    public boolean isFeastOverclockActive(long gameTime) {
        return gameTime < feastOverclockUntilTick;
    }

    public double getOverclockMultiplier(long gameTime) {
        if (gameTime < feastOverclockUntilTick) {
            return 1.35D;
        }
        if (gameTime < overclockUntilTick) {
            return 1.25D;
        }
        return 1.0D;
    }

    public int getRemainingOverclockTicks(long gameTime) {
        long until = Math.max(overclockUntilTick, feastOverclockUntilTick);
        return until > gameTime ? (int) Math.min(Integer.MAX_VALUE, until - gameTime) : 0;
    }

    public long getRacialActiveCooldownUntilTick() {
        return racialActiveCooldownUntilTick;
    }

    public void setRacialActiveCooldownUntilTick(long tick) {
        this.racialActiveCooldownUntilTick = Math.max(0L, tick);
    }

    public boolean isRacialActiveOnCooldown(long gameTime) {
        return gameTime < racialActiveCooldownUntilTick;
    }

    public String getSelectedWeaponFormId() {
        return (selectedWeaponFormId == null || selectedWeaponFormId.isBlank()) ? "flesh_razor" : selectedWeaponFormId;
    }

    public void setSelectedWeaponFormId(String formId) {
        this.selectedWeaponFormId = (formId == null || formId.isBlank()) ? "flesh_razor" : formId;
    }

    public long getWeaponMorphCooldownUntilTick() {
        return weaponMorphCooldownUntilTick;
    }

    public void setWeaponMorphCooldownUntilTick(long tick) {
        this.weaponMorphCooldownUntilTick = Math.max(0L, tick);
    }

    public int getRemainingWeaponMorphCooldownTicks(long gameTime) {
        return weaponMorphCooldownUntilTick > gameTime
                ? (int) Math.min(Integer.MAX_VALUE, weaponMorphCooldownUntilTick - gameTime) : 0;
    }

    // ==================== Continuous Zero-Jump HP Curve, Milestones & Ritual State ====================

    public static final double CHIMERA_BASE_HP = 8.0D;
    public static final double RITUAL_MUTATION_MAX_START_HP = 40.0D;
    public static final int KILLS_PER_MILESTONE = 25;

    public boolean isRitualMutated() {
        return ritualMutated;
    }

    public double getRitualStartingHpBonus() {
        return ritualStartingHpBonus;
    }

    public boolean isRitualEmpowered() {
        return ritualEmpowered && !ritualMutated;
    }

    /**
     * Marks a non-Chimera player who mutated into Lesser Chimera via the Chimera Core Ritual,
     * preserving their previous race's Max HP up to 40 HP (never eligible for the 2x Reincarnation bonus).
     */
    public void applyRitualMutation(double previousMaxHp) {
        this.ritualMutated = true;
        this.ritualEmpowered = false;
        this.ritualStartingHpBonus = computeRitualStartingHpBonus(previousMaxHp);
    }

    /**
     * Activates the 1x permanent 2x HP Ritual Empowerment for Reincarnation-origin Chimeras only.
     * Returns true if newly activated, false if already empowered or if mutated via Ritual.
     */
    public boolean tryApplyRitualEmpowerment() {
        if (this.ritualMutated || this.ritualEmpowered) {
            return false;
        }
        this.ritualEmpowered = true;
        return true;
    }

    public boolean isOrnamentVisible() {
        return ornamentVisible;
    }

    public void setOrnamentVisible(boolean visible) {
        this.ornamentVisible = visible;
    }

    public boolean toggleOrnamentVisible() {
        this.ornamentVisible = !this.ornamentVisible;
        return this.ornamentVisible;
    }

    public int getAnnouncedKillMilestone() {
        return announcedKillMilestone;
    }

    public void setAnnouncedKillMilestone(int milestone) {
        this.announcedKillMilestone = Math.max(0, milestone);
    }

    public int getAnnouncedBossTier() {
        return announcedBossTier;
    }

    public void setAnnouncedBossTier(int tier) {
        this.announcedBossTier = Math.max(0, tier);
    }

    public int getAnnouncedTraitTier() {
        return announcedTraitTier;
    }

    public void setAnnouncedTraitTier(int tier) {
        this.announcedTraitTier = Math.max(0, tier);
    }

    public int getAnnouncedMimicTier() {
        return announcedMimicTier;
    }

    public void setAnnouncedMimicTier(int tier) {
        this.announcedMimicTier = Math.max(0, tier);
    }

    /**
     * Starting HP bonus above 8 HP for a non-Chimera player mutating via Chimera Core (capped at 40 HP total -> +32 bonus).
     */
    public static double computeRitualStartingHpBonus(double previousMaxHp) {
        double clampedTarget = Math.max(CHIMERA_BASE_HP, Math.min(RITUAL_MUTATION_MAX_START_HP, previousMaxHp));
        return Math.max(0.0D, Math.round((clampedTarget - CHIMERA_BASE_HP) * 2.0D) / 2.0D);
    }

    /**
     * Kill milestone caps aligned with Chimera evolution kill gates (zero jump upon evolving):
     * Stage 1: 75 | Stage 2: 250 | Stage 3: 650 | Stage 4: 1500 | Stage 5: uncapped.
     */
    public static int getMilestoneKillCapForStage(int stage) {
        return switch (Math.max(1, Math.min(5, stage))) {
            case 1 -> 75;
            case 2 -> 250;
            case 3 -> 650;
            case 4 -> 1500;
            default -> Integer.MAX_VALUE;
        };
    }

    public static int computeEffectiveMilestoneKills(int stage, int weaponKills) {
        return Math.min(Math.max(0, weaponKills), getMilestoneKillCapForStage(stage));
    }

    public static int computeKillMilestoneCount(int stage, int weaponKills) {
        return computeEffectiveMilestoneKills(stage, weaponKills) / KILLS_PER_MILESTONE;
    }

    /**
     * Smooth zero-jump continuous HP bonus above the uniform 8 HP Chimera racial base:
     * - Steps 1..3   (kills 25..75,   Stage 1): +8 HP/step  ->  8 ->  32 HP
     * - Steps 4..10  (kills 100..250, Stage 2): +12 HP/step -> 32 -> 116 HP
     * - Steps 11..26 (kills 275..650, Stage 3): +16 HP/step -> 116 -> 372 HP
     * - Steps 27..60 (kills 675..1500,Stage 4): +18 HP/step -> 372 -> 984 HP
     * - Steps 61..80 (kills 1525..2000,Stg 5):  +16 HP/step -> 1,000 HP at 1,525 kills; 1,304 HP at 2,000 kills
     * - Steps > 80   (kills > 2000,   Stg 5 ∞): gentle logarithmic diminishing tail with no hard cap.
     */
    public static double computeKillMilestoneHpBonus(int stage, int weaponKills) {
        int steps = computeKillMilestoneCount(stage, weaponKills);
        if (steps <= 0) {
            return 0.0D;
        }
        double bonus = 0.0D;
        int s1 = Math.min(steps, 3);
        bonus += s1 * 8.0D;
        if (steps > 3) {
            int s2 = Math.min(steps - 3, 7);
            bonus += s2 * 12.0D;
        }
        if (steps > 10) {
            int s3 = Math.min(steps - 10, 16);
            bonus += s3 * 16.0D;
        }
        if (steps > 26) {
            int s4 = Math.min(steps - 26, 34);
            bonus += s4 * 18.0D;
        }
        if (steps > 60) {
            int s5 = Math.min(steps - 60, 20);
            bonus += s5 * 16.0D;
        }
        if (steps > 80) {
            double extraKills = (steps - 80) * (double) KILLS_PER_MILESTONE;
            bonus += Math.floor(220.0D * Math.log1p(extraKills / 600.0D));
        }
        return bonus;
    }

    /**
     * Smooth zero-jump continuous SHP bonus from 25-kill milestones matching the HP curve.
     */
    public static double computeKillMilestoneShpBonus(int stage, int weaponKills) {
        int steps = computeKillMilestoneCount(stage, weaponKills);
        if (steps <= 0) {
            return 0.0D;
        }
        double bonus = 0.0D;
        bonus += Math.min(steps, 3) * 10.0D;
        if (steps > 3) {
            bonus += Math.min(steps - 3, 7) * 15.0D;
        }
        if (steps > 10) {
            bonus += Math.min(steps - 10, 16) * 20.0D;
        }
        if (steps > 26) {
            bonus += Math.min(steps - 26, 54) * 25.0D;
        }
        if (steps > 80) {
            double extraKills = (steps - 80) * (double) KILLS_PER_MILESTONE;
            bonus += Math.floor(300.0D * Math.log1p(extraKills / 600.0D));
        }
        return bonus;
    }

    /**
     * Total additive MAX_HEALTH modifier above the uniform 8 HP Chimera base:
     * - Reincarnation-origin with Ritual Empowerment (2x): 8 + 2 * milestoneHp  (total = 2 * (8 + milestoneHp))
     * - Ritual-mutated player: milestoneHp + ritualStartingHpBonus (up to +32 -> 40 HP start, never 2x)
     * - Standard Chimera: milestoneHp
     */
    public static double computeTotalChimeraHpModifier(
            int stage,
            int weaponKills,
            boolean milestonesEnabled,
            boolean ritualMutated,
            double ritualStartingHpBonus,
            boolean ritualEmpowered
    ) {
        double milestoneHp = milestonesEnabled ? computeKillMilestoneHpBonus(stage, weaponKills) : 0.0D;
        if (ritualEmpowered && !ritualMutated) {
            return CHIMERA_BASE_HP + (2.0D * milestoneHp);
        }
        if (ritualMutated) {
            return milestoneHp + Math.max(0.0D, Math.min(32.0D, ritualStartingHpBonus));
        }
        return milestoneHp;
    }

    /**
     * Boss kills milestone tier (0..5) at 1 / 3 / 5 / 10 / 20 bosses slain.
     */
    public static int computeBossMilestoneTier(int bossKills) {
        if (bossKills >= 20) return 5;
        if (bossKills >= 10) return 4;
        if (bossKills >= 5) return 3;
        if (bossKills >= 3) return 2;
        if (bossKills >= 1) return 1;
        return 0;
    }

    /**
     * Absorbed trait milestone tier (0..4) at 4 / 8 / 12 / 16 unlocked traits.
     */
    public static int computeTraitMilestoneTier(int unlockedTraits) {
        if (unlockedTraits >= 16) return 4;
        if (unlockedTraits >= 12) return 3;
        if (unlockedTraits >= 8) return 2;
        if (unlockedTraits >= 4) return 1;
        return 0;
    }

    /**
     * Mimicked skills milestone tier (0..4) at 5 / 15 / 30 / 50 mimicked skills (+5s duration per tier).
     */
    public static int computeMimicMilestoneTier(int mimickedCount) {
        if (mimickedCount >= 50) return 4;
        if (mimickedCount >= 30) return 3;
        if (mimickedCount >= 15) return 2;
        if (mimickedCount >= 5) return 1;
        return 0;
    }

    public static int computeMimicMilestoneBonusSeconds(int mimickedCount, boolean milestonesEnabled) {
        return milestonesEnabled ? computeMimicMilestoneTier(mimickedCount) * 5 : 0;
    }
}
