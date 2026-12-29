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
            Codec.STRING.optionalFieldOf("inherited_branch", ChimeraBranch.NONE.getId())
                    .forGetter(d -> d.inheritedBranch.getId()),
            Codec.STRING.optionalFieldOf("selected_racial_active", ChimeraRacialActive.PREDATORY_LUNGE.getId())
                    .forGetter(d -> d.selectedRacialActive.getId()),
            Codec.INT.optionalFieldOf("weapon_kills", 0).forGetter(ChimeraData::getWeaponKills),
            Codec.INT.optionalFieldOf("boss_kills", 0).forGetter(ChimeraData::getBossKills),
            Codec.LONG.optionalFieldOf("overclock_until_tick", 0L).forGetter(ChimeraData::getOverclockUntilTick),
            Codec.LONG.optionalFieldOf("racial_active_cd_until_tick", 0L).forGetter(ChimeraData::getRacialActiveCooldownUntilTick)
    ).apply(instance, ChimeraData::fromCodec));

    private final Map<String, Integer> absorptionProgress = new LinkedHashMap<>();
    private final Set<String> unlockedTraits = new LinkedHashSet<>();
    private final Set<String> disabledMobilityTraits = new LinkedHashSet<>();
    private final List<String> equippedGenomeTraits = new ArrayList<>();
    private ChimeraBranch inheritedBranch = ChimeraBranch.NONE;
    private ChimeraRacialActive selectedRacialActive = ChimeraRacialActive.PREDATORY_LUNGE;
    private int weaponKills;
    private int bossKills;
    private long overclockUntilTick;
    private long racialActiveCooldownUntilTick;

    public ChimeraData() {
    }

    private static ChimeraData fromCodec(
            int version,
            Map<String, Integer> progress,
            List<String> unlocked,
            List<String> disabledMob,
            List<String> equippedGenome,
            String branchId,
            String racialActiveId,
            int weaponKills,
            int bossKills,
            long overclockUntilTick,
            long racialActiveCdUntilTick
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
        data.inheritedBranch = ChimeraBranch.fromId(branchId);
        data.selectedRacialActive = ChimeraRacialActive.fromId(racialActiveId);
        if (!data.selectedRacialActive.isUnlocked(data)) {
            data.selectedRacialActive = ChimeraRacialActive.PREDATORY_LUNGE;
        }
        data.weaponKills = Math.max(0, weaponKills);
        data.bossKills = Math.max(0, bossKills);
        data.overclockUntilTick = Math.max(0L, overclockUntilTick);
        data.racialActiveCooldownUntilTick = Math.max(0L, racialActiveCdUntilTick);
        return data;
    }

    public ChimeraData copy() {
        return fromCodec(
                SCHEMA_VERSION,
                this.absorptionProgress,
                List.copyOf(this.unlockedTraits),
                List.copyOf(this.disabledMobilityTraits),
                List.copyOf(this.equippedGenomeTraits),
                this.inheritedBranch.getId(),
                this.selectedRacialActive.getId(),
                this.weaponKills,
                this.bossKills,
                this.overclockUntilTick,
                this.racialActiveCooldownUntilTick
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

    // ==================== Overclock & Cooldowns ====================

    public long getOverclockUntilTick() {
        return overclockUntilTick;
    }

    public void setOverclockUntilTick(long tick) {
        this.overclockUntilTick = Math.max(0L, tick);
    }

    public boolean isOverclockActive(long gameTime) {
        return gameTime < overclockUntilTick;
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

    // ==================== Devour Essence Fuel Allow-List ====================

    private static final Set<String> VALID_VANILLA_DEVOUR_ITEMS = Set.of(
            // Raw meats & raw fish
            "beef", "porkchop", "mutton", "chicken", "rabbit",
            "cod", "salmon", "tropical_fish", "pufferfish",
            // Monster drops
            "rotten_flesh", "spider_eye", "fermented_spider_eye", "phantom_membrane",
            "blaze_powder", "magma_cream", "ender_pearl", "ghast_tear", "slime_ball", "bone"
    );

    private static final Set<String> VALID_ADDON_DEVOUR_ITEMS = Set.of(
            "adaptive_essence", "artifice_core", "umbral_shard",
            "raw_magicule_crystal", "usurper_fragment", "sovereign_crest"
    );

    private static final Set<String> VALID_TENSURA_DEVOUR_ITEMS = Set.of(
            "low_quality_magic_crystal", "medium_quality_magic_crystal", "high_quality_magic_crystal",
            "low_magisteel_nugget", "low_magisteel_ingot",
            "high_magisteel_nugget", "high_magisteel_ingot",
            "pure_magisteel_nugget", "pure_magisteel_ingot"
    );

    /**
     * Strict allow-list for Chimeric Synthesis -> Devour Essence consumable fuel.
     * Accepts only raw meats, monster drops, Tensura magic crystals/Magisteel, and Gateway essences.
     * Rejects cooked food, plants/bread, blocks, tools, and arbitrary items.
     */
    public static boolean isDevourableFuelId(String namespace, String path) {
        if (namespace == null || path == null || namespace.isEmpty() || path.isEmpty()) {
            return false;
        }
        return switch (namespace) {
            case "minecraft" -> VALID_VANILLA_DEVOUR_ITEMS.contains(path);
            case "tensura_ali_addon" -> VALID_ADDON_DEVOUR_ITEMS.contains(path);
            case "tensura" -> VALID_TENSURA_DEVOUR_ITEMS.contains(path)
                    || (path.startsWith("raw_") && path.endsWith("_meat"));
            default -> false;
        };
    }
}
