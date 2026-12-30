package com.ali.tensuraaliaddon.race.chimera;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ChimeraDataSyncPayload;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.ali.tensuraaliaddon.skill.chimera.ChimericPredatorSkill;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.network.api.util.Changeable;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.ability.subclass.ISpatialStorage;
import io.github.manasmods.tensura.data.TensuraSkillTags;
import io.github.manasmods.tensura.entity.magic.beam.PredatorMistProjectile;
import io.github.manasmods.tensura.event.TensuraSkillEvents;
import io.github.manasmods.tensura.menu.container.SpatialStorageContainer;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.entity.MiscEntityTypes;
import io.github.manasmods.tensura.registry.skill.UniqueSkills;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Modular predation, temporary skill mimicry, permanent absorption, and Unique Skill progression
 * engine for the Spiritual Chimera lineage:
 * - Mimic Cell (Genome trait): borrows 1-2 temporary skills using ManasCore's native removeTime (in seconds).
 * - Stage 3+ awakening of native Unique Skill: Predator (keeping Chimeric Synthesis).
 * - Stage 4+ optional conversion of native Predator (+ Chimeric Synthesis synergy) into exclusive Unique Skill:
 *   Chimeric Predator, safely migrating all Spatial Storage items before removing Predator.
 */
public final class ChimeraPredationHelper {
    public static final String TAG_CHIMERA_MIMIC = "AliranChimeraMimic";
    public static final String TAG_CHIMERA_MIMIC_ORDER = "AliranChimeraMimicOrder";

    // Maps victims being executed by Supreme Predation -> killer UUID so LivingDropsEvent routes all drops into Chimeric Stomach
    private static final Map<UUID, UUID> SUPREME_PREDATION_LOOT_OWNERS = new ConcurrentHashMap<>();

    public static final TagKey<EntityType<?>> TAG_NO_SKILL_PLUNDER = TagKey.create(
            Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath("tensura", "no_skill_plunder")
    );

    private ChimeraPredationHelper() {
    }

    // ==================== Pure, Unit-Testable Rule & Math Helpers (delegated to ChimeraData) ====================

    public static int computeMimicDurationSeconds(int stage, boolean mastered, int baseSeconds, int stageBonusSeconds) {
        return ChimeraData.computeMimicDurationSeconds(stage, mastered, baseSeconds, stageBonusSeconds);
    }

    public static int computeMaxSimultaneousMimics(int baseCap, boolean hasChimericPredator) {
        return ChimeraData.computeMaxSimultaneousMimics(baseCap, hasChimericPredator);
    }

    public static int computeMaxSkillsPerMimic(int stage, boolean hasChimericPredator) {
        return ChimeraData.computeMaxSkillsPerMimic(stage, hasChimericPredator);
    }

    public static boolean isSkillTypeEligible(Skill.SkillType type, boolean allowUnique) {
        return type != null && ChimeraData.isSkillTypeNameEligibleForMimic(type.name(), allowUnique);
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
        return ChimeraData.meetsPredatorUnlockRequirements(
                stage, synthesisMastered, mimicCellUnlocked, mimickedCount, currentEp, reqStage, reqEp, reqMimics);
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
        return ChimeraData.meetsChimericPredatorRequirements(
                stage, predatorMastered, synthesisMastered, currentEp, mimickedCount, activeFusionCount, reqStage, reqEp, reqMimics);
    }

    // ==================== Live Runtime Eligibility & Plunder ====================

    public static boolean hasChimericPredator(LivingEntity entity) {
        return entity != null && SkillUtils.hasSkillPermanently(entity, ModSkills.CHIMERIC_PREDATOR.get());
    }

    public static boolean hasNativePredator(LivingEntity entity) {
        return entity != null && SkillUtils.hasSkillPermanently(entity, UniqueSkills.PREDATOR.get());
    }

    public static boolean isSkillTaggedNoPlundering(ServerLevel level, ManasSkillInstance inst, ManasSkill skill) {
        if (inst != null) {
            try {
                if (inst.is(TensuraSkillTags.NO_PLUNDERING)) {
                    return true;
                }
            } catch (Throwable ignored) {
                // Fall back to registry lookup below
            }
        }
        if (level == null || skill == null) {
            return true;
        }
        ResourceLocation id = skill.getRegistryName();
        if (id == null) {
            return true;
        }
        try {
            Registry<ManasSkill> reg = level.registryAccess().registryOrThrow(SkillAPI.getSkillRegistryKey());
            Optional<Holder.Reference<ManasSkill>> holder = reg.getHolder(id);
            return holder.map(ref -> ref.is(TensuraSkillTags.NO_PLUNDERING)).orElse(false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static List<ManasSkill> collectEligibleTargetSkills(
            ServerPlayer player,
            LivingEntity target,
            boolean allowUnique,
            boolean permanentSteal,
            int maxCount
    ) {
        List<ManasSkill> picked = new ArrayList<>();
        if (player == null || target == null || maxCount <= 0) {
            return picked;
        }
        if (target.getType().is(TAG_NO_SKILL_PLUNDER)) {
            return picked;
        }
        ServerLevel level = player.serverLevel();
        SkillStorage targetStorage = SkillAPI.getSkillsFrom(target);

        // Separate completely unowned skills from already-temporarily-mimicked ones,
        // and shuffle both lists so multi-skill mobs (e.g. Slimes: Self Regen + Absorb & Dissolve)
        // don't deterministically repeat index 0 forever.
        List<ManasSkill> freshCandidates = new ArrayList<>();
        List<ManasSkill> refreshableTempCandidates = new ArrayList<>();

        for (ManasSkillInstance inst : targetStorage.getLearnedSkills()) {
            if (inst == null || inst.isTemporarySkill()) {
                continue;
            }
            ManasSkill rawSkill = inst.getSkill();
            if (!(rawSkill instanceof Skill tensuraSkill)) {
                continue;
            }
            if (!isSkillTypeEligible(tensuraSkill.getType(), allowUnique)) {
                continue;
            }
            if (isSkillTaggedNoPlundering(level, inst, rawSkill)) {
                continue;
            }
            if (SkillUtils.hasSkillPermanently(player, rawSkill)) {
                continue;
            }
            // Fire Tensura's native SkillPlunderEvent so server protections/other addons can cancel or substitute
            Changeable<ManasSkill> changeable = Changeable.of(rawSkill);
            EventResult res = TensuraSkillEvents.SKILL_PLUNDER.invoker().plunder(target, player, permanentSteal, changeable);
            if (res.isFalse()) {
                continue;
            }
            ManasSkill finalSkill = changeable.get();
            if (finalSkill == null || !(finalSkill instanceof Skill finalTensura)) {
                continue;
            }
            if (!isSkillTypeEligible(finalTensura.getType(), allowUnique)) {
                continue;
            }
            if (isSkillTaggedNoPlundering(level, null, finalSkill) || SkillUtils.hasSkillPermanently(player, finalSkill)) {
                continue;
            }
            boolean alreadyTemp = !permanentSteal && SkillUtils.hasSkill(player, finalSkill);
            List<ManasSkill> bucket = alreadyTemp ? refreshableTempCandidates : freshCandidates;
            if (!bucket.contains(finalSkill)) {
                bucket.add(finalSkill);
            }
        }

        Collections.shuffle(freshCandidates);
        Collections.shuffle(refreshableTempCandidates);

        for (ManasSkill s : freshCandidates) {
            if (picked.size() >= maxCount) {
                break;
            }
            picked.add(s);
        }
        if (!permanentSteal && picked.size() < maxCount) {
            for (ManasSkill s : refreshableTempCandidates) {
                if (picked.size() >= maxCount) {
                    break;
                }
                if (!picked.contains(s)) {
                    picked.add(s);
                }
            }
        }
        return picked;
    }

    /**
     * Copies up to {@code maxSkills} temporary skills from {@code target} into {@code player}
     * using ManasCore's native removeTime (seconds). Enforces the simultaneous mimic cap by
     * evicting the oldest chimera-mimicked temporary skill if full.
     */
    public static List<ManasSkill> tryMimicSkillsFromTarget(
            ServerPlayer player,
            LivingEntity target,
            int maxSkills,
            int durationSeconds,
            boolean allowUnique
    ) {
        List<ManasSkill> learned = new ArrayList<>();
        if (player == null || target == null || maxSkills <= 0 || durationSeconds <= 0) {
            return learned;
        }
        List<ManasSkill> candidates = collectEligibleTargetSkills(player, target, allowUnique, false, maxSkills);
        if (candidates.isEmpty()) {
            return learned;
        }

        int maxSimultaneous = getMaxSimultaneousMimics(player);
        int maxLibrary = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_MIMIC_LIBRARY_MAX_SIZE.get() : 12;
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        SkillStorage playerStorage = SkillAPI.getSkillsFrom(player);
        long now = player.level().getGameTime();
        boolean recordedSampleOnly = false;

        for (ManasSkill skill : candidates) {
            ResourceLocation skillRl = skill.getRegistryName();
            if (skillRl != null) {
                data.recordMimicSample(skillRl.toString(), maxLibrary);
                recordedSampleOnly = true;
            }

            boolean alreadyTemp = playerStorage.getSkill(skill)
                    .map(ManasSkillInstance::isTemporarySkill)
                    .orElse(false);

            if (!alreadyTemp && !enforceTemporaryMimicCap(playerStorage, data, maxSimultaneous - 1)) {
                // All active mimic slots are pinned -> preserve pins while keeping the sample in the library
                continue;
            }

            ManasSkillInstance tempInst = new TensuraSkillInstance(skill);
            CompoundTag tag = tempInst.getOrCreateTag();
            tag.putBoolean(TAG_CHIMERA_MIMIC, true);
            tag.putLong(TAG_CHIMERA_MIMIC_ORDER, now + learned.size());

            if (SkillHelper.learnSkill(player, tempInst, durationSeconds)) {
                // Ensure refreshed instances also retain the mimic tag & exact duration
                playerStorage.getSkill(skill).ifPresent(stored -> {
                    if (stored.isTemporarySkill()) {
                        stored.getOrCreateTag().putBoolean(TAG_CHIMERA_MIMIC, true);
                        stored.getOrCreateTag().putLong(TAG_CHIMERA_MIMIC_ORDER, now + learned.size());
                        if (stored.getRemoveTime() < durationSeconds) {
                            stored.setRemoveTime(durationSeconds);
                        }
                        stored.markDirty();
                    }
                });
                learned.add(skill);
            }
        }

        if (!learned.isEmpty()) {
            data.recordMimickedSkills(learned.size());
            playerStorage.markDirty();
            ChimeraRaceHandler.checkAndAnnounceMilestones(player, ChimeraRaceHandler.getChimeraStage(player), data);

            Component names = joinSkillNames(learned);
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_mimicked_skills", names, durationSeconds)
                            .withStyle(ChatFormatting.LIGHT_PURPLE),
                    false
            );
            tryUnlockNativePredator(player);
            ModNetwork.syncChimeraData(player, false);
        } else if (recordedSampleOnly) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_mimic_slots_pinned")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
            ModNetwork.syncChimeraData(player, false);
        }

        return learned;
    }

    /**
     * Permanently absorbs eligible non-Unique/non-Ultimate skills from a devoured target
     * (used by Chimeric Predator Mode 0: Supreme Predation).
     */
    public static List<ManasSkill> tryPermanentlyAbsorbSkills(
            ServerPlayer player,
            LivingEntity target,
            int maxSkills
    ) {
        List<ManasSkill> absorbed = new ArrayList<>();
        if (player == null || target == null || maxSkills <= 0) {
            return absorbed;
        }
        List<ManasSkill> candidates = collectEligibleTargetSkills(player, target, false, true, maxSkills);
        for (ManasSkill skill : candidates) {
            if (SkillHelper.learnSkill(player, skill)) {
                absorbed.add(skill);
            }
        }
        if (!absorbed.isEmpty()) {
            SkillAPI.getSkillsFrom(player).markDirty();
            Component names = joinSkillNames(absorbed);
            player.sendSystemMessage(
                    Component.translatable("message.tensura_ali_addon.chimeric_predator_absorbed", names)
                            .withStyle(ChatFormatting.GOLD)
            );
        }
        return absorbed;
    }

    /**
     * Extends the remaining removeTime (seconds) of all currently active chimera-mimicked temporary skills.
     * Used by Chimeric Predator Mode 3: Genomic Feast.
     */
    public static int extendActiveMimickedSkills(ServerPlayer player, int bonusSeconds) {
        if (player == null || bonusSeconds <= 0) {
            return 0;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        int extended = 0;
        for (ManasSkillInstance inst : storage.getLearnedSkills()) {
            if (inst != null && inst.isTemporarySkill() && isChimeraMimicInstance(inst)) {
                inst.setRemoveTime(Math.min(600, inst.getRemoveTime() + bonusSeconds));
                inst.markDirty();
                extended++;
            }
        }
        if (extended > 0) {
            storage.markDirty();
        }
        return extended;
    }

    public static int getMaxSimultaneousMimics(ServerPlayer player) {
        int baseCap = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_MIMIC_MAX_SIMULTANEOUS.get() : 2;
        return computeMaxSimultaneousMimics(baseCap, hasChimericPredator(player));
    }

    /**
     * Collects live snapshots of all active temporary chimera-mimicked skills for S2C sync.
     */
    public static List<ChimeraDataSyncPayload.ActiveMimicEntry> collectActiveMimicEntries(ServerPlayer player) {
        if (player == null) {
            return List.of();
        }
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        List<ManasSkillInstance> active = new ArrayList<>();
        for (ManasSkillInstance inst : storage.getLearnedSkills()) {
            if (inst != null && inst.isTemporarySkill() && isChimeraMimicInstance(inst) && inst.getRemoveTime() > 0) {
                active.add(inst);
            }
        }
        active.sort(Comparator.comparingLong(inst -> inst.getOrCreateTag().getLong(TAG_CHIMERA_MIMIC_ORDER)));
        List<ChimeraDataSyncPayload.ActiveMimicEntry> result = new ArrayList<>(active.size());
        for (ManasSkillInstance inst : active) {
            ResourceLocation rl = inst.getSkillId();
            if (rl != null) {
                String id = rl.toString();
                result.add(new ChimeraDataSyncPayload.ActiveMimicEntry(id, inst.getRemoveTime(), data.isMimicPinned(id)));
            }
        }
        return result;
    }

    /**
     * Evicts oldest UNPINNED active mimicked skills until active count <= maxAllowedBeforeInsert.
     * Returns true if room was made (or already available); returns false if all active slots are pinned.
     */
    private static boolean enforceTemporaryMimicCap(SkillStorage storage, ChimeraData data, int maxAllowedBeforeInsert) {
        List<ManasSkillInstance> activeMimics = new ArrayList<>();
        for (ManasSkillInstance inst : storage.getLearnedSkills()) {
            if (inst != null && inst.isTemporarySkill() && isChimeraMimicInstance(inst)) {
                activeMimics.add(inst);
            }
        }
        int limit = Math.max(0, maxAllowedBeforeInsert);
        if (activeMimics.size() <= limit) {
            return true;
        }
        List<ManasSkillInstance> unpinned = new ArrayList<>();
        for (ManasSkillInstance inst : activeMimics) {
            ResourceLocation rl = inst.getSkillId();
            if (rl == null || !data.isMimicPinned(rl.toString())) {
                unpinned.add(inst);
            }
        }
        int needed = activeMimics.size() - limit;
        if (unpinned.size() < needed) {
            return false;
        }
        unpinned.sort(Comparator.comparingLong(inst -> inst.getOrCreateTag().getLong(TAG_CHIMERA_MIMIC_ORDER)));
        for (int i = 0; i < needed; i++) {
            ManasSkillInstance victim = unpinned.get(i);
            ResourceLocation rl = victim.getSkillId();
            if (rl != null) {
                data.unpinMimic(rl.toString());
            }
            storage.forgetSkill(victim);
        }
        return true;
    }

    // ==================== Mimicry Manager Authoritative Server Actions ====================

    public static void toggleMimicPin(ServerPlayer player, String skillId) {
        if (player == null || skillId == null || skillId.isBlank()) {
            return;
        }
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        data.toggleMimicPinned(skillId);
        ModNetwork.syncChimeraData(player, false);
    }

    public static void discardActiveMimic(ServerPlayer player, String skillId) {
        if (player == null || skillId == null || skillId.isBlank()) {
            return;
        }
        ResourceLocation rl = ResourceLocation.tryParse(skillId);
        if (rl == null) {
            return;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        for (ManasSkillInstance inst : new ArrayList<>(storage.getLearnedSkills())) {
            if (inst != null && inst.isTemporarySkill() && isChimeraMimicInstance(inst)
                    && rl.equals(inst.getSkillId())) {
                storage.forgetSkill(inst);
                storage.markDirty();
                break;
            }
        }
        player.getData(ModAttachments.CHIMERA_DATA).unpinMimic(skillId);
        ModNetwork.syncChimeraData(player, false);
    }

    public static void removeMimicSample(ServerPlayer player, String skillId) {
        if (player == null || skillId == null || skillId.isBlank()) {
            return;
        }
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        data.removeMimicSample(skillId);
        data.unpinMimic(skillId);
        ModNetwork.syncChimeraData(player, false);
    }

    public static void remanifestMimicSample(ServerPlayer player, String skillId) {
        if (player == null || !player.isAlive() || skillId == null || skillId.isBlank()) {
            return;
        }
        int stage = ChimeraRaceHandler.getChimeraStage(player);
        if (stage <= 0) {
            return;
        }
        int combatRem = ChimeraRaceHandler.getCombatLockRemainingTicks(player);
        if (combatRem > 0) {
            int sec = Math.max(1, (combatRem + 19) / 20);
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_mimic_combat_locked", sec)
                            .withStyle(ChatFormatting.RED),
                    true
            );
            ModNetwork.syncChimeraData(player, false);
            return;
        }

        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        if (!data.hasMimicSample(skillId)) {
            ModNetwork.syncChimeraData(player, false);
            return;
        }
        ResourceLocation rl = ResourceLocation.tryParse(skillId);
        if (rl == null) {
            return;
        }
        ManasSkill skill = SkillAPI.getSkillRegistry().get(rl);
        if (!(skill instanceof Skill tensuraSkill)) {
            data.removeMimicSample(skillId);
            ModNetwork.syncChimeraData(player, false);
            return;
        }
        boolean hasPredatorUnique = hasChimericPredator(player);
        if (!isSkillTypeEligible(tensuraSkill.getType(), hasPredatorUnique)
                || isSkillTaggedNoPlundering(player.serverLevel(), null, skill)) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_mimic_sample_ineligible")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            ModNetwork.syncChimeraData(player, false);
            return;
        }
        if (SkillUtils.hasSkillPermanently(player, skill)) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_mimic_already_permanent")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
            ModNetwork.syncChimeraData(player, false);
            return;
        }

        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        boolean alreadyTemp = storage.getSkill(skill)
                .map(ManasSkillInstance::isTemporarySkill)
                .orElse(false);

        int maxSimultaneous = getMaxSimultaneousMimics(player);
        if (!alreadyTemp) {
            // Check capacity BEFORE spending MP so pinned slots never waste MP
            int activeCount = 0;
            int unpinnedCount = 0;
            for (ManasSkillInstance inst : storage.getLearnedSkills()) {
                if (inst != null && inst.isTemporarySkill() && isChimeraMimicInstance(inst)) {
                    activeCount++;
                    ResourceLocation activeRl = inst.getSkillId();
                    if (activeRl == null || !data.isMimicPinned(activeRl.toString())) {
                        unpinnedCount++;
                    }
                }
            }
            if (activeCount >= maxSimultaneous && unpinnedCount <= 0) {
                player.displayClientMessage(
                        Component.translatable("message.tensura_ali_addon.chimera_mimic_slots_pinned")
                                .withStyle(ChatFormatting.RED),
                        true
                );
                ModNetwork.syncChimeraData(player, false);
                return;
            }
        }

        double maxMp = Math.max(0.0D, player.getAttributeValue(TensuraAttributes.MAX_MAGICULE));
        double mpRatio = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_MIMIC_REMANIFEST_MP_RATIO.get() : 0.15D;
        double mpCost = ChimeraData.computeMimicRemanifestMpCost(maxMp, hasPredatorUnique, mpRatio, 150.0D);
        if (!player.isCreative() && mpCost > 0.0D) {
            IExistence existence = TensuraStorages.getExistenceFrom(player);
            if (existence.getMagicule() < mpCost) {
                player.displayClientMessage(
                        Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) Math.ceil(mpCost))
                                .withStyle(ChatFormatting.RED),
                        true
                );
                ModNetwork.syncChimeraData(player, false);
                return;
            }
            existence.setMagicule(Math.max(0.0D, existence.getMagicule() - mpCost));
            existence.markDirty();
        }

        if (!alreadyTemp && !enforceTemporaryMimicCap(storage, data, maxSimultaneous - 1)) {
            ModNetwork.syncChimeraData(player, false);
            return;
        }

        boolean synthMastered = SkillUtils.isSkillMastered(player, ModSkills.CHIMERIC_SYNTHESIS.get());
        int baseSec = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_MIMIC_BASE_DURATION_SECONDS.get() : 60;
        int stageBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_MIMIC_STAGE_BONUS_SECONDS.get() : 15;
        boolean milestonesOn = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.CHIMERA_MILESTONES_ENABLED.get();
        int durSec = computeMimicDurationSeconds(stage, synthMastered, baseSec, stageBonus)
                + ChimeraData.computeMimicMilestoneBonusSeconds(data.getMimickedSkillsCount(), milestonesOn);

        ManasSkillInstance tempInst = new TensuraSkillInstance(skill);
        CompoundTag tag = tempInst.getOrCreateTag();
        tag.putBoolean(TAG_CHIMERA_MIMIC, true);
        tag.putLong(TAG_CHIMERA_MIMIC_ORDER, player.level().getGameTime());

        if (SkillHelper.learnSkill(player, tempInst, durSec)) {
            storage.getSkill(skill).ifPresent(stored -> {
                if (stored.isTemporarySkill()) {
                    stored.getOrCreateTag().putBoolean(TAG_CHIMERA_MIMIC, true);
                    stored.getOrCreateTag().putLong(TAG_CHIMERA_MIMIC_ORDER, player.level().getGameTime());
                    stored.setRemoveTime(durSec);
                    stored.markDirty();
                }
            });
            storage.markDirty();
            ServerLevel level = player.serverLevel();
            level.sendParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1.0D, player.getZ(),
                    14, 0.35D, 0.45D, 0.35D, 0.04D);
            level.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE,
                    SoundSource.PLAYERS, 0.85F, 1.15F);
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_mimic_remanifested",
                            skill.getName(), durSec, (long) Math.ceil(mpCost)).withStyle(ChatFormatting.LIGHT_PURPLE),
                    true
            );
        }
        ModNetwork.syncChimeraData(player, false);
    }

    public static boolean isChimeraMimicInstance(ManasSkillInstance inst) {
        return inst != null && inst.getTag() != null && inst.getTag().getBoolean(TAG_CHIMERA_MIMIC);
    }

    /**
     * Repairs persisted ManasSkillInstance cooldown lists when new modes are added to an existing skill
     * (e.g. Chimeric Synthesis expanding from 2 to 3 modes on existing worlds).
     * Returns true if the list was resized.
     */
    public static boolean ensureCooldownListSize(ManasSkillInstance instance, int requiredModes) {
        if (instance == null || requiredModes <= 0) {
            return false;
        }
        List<Integer> current = instance.getCooldownList();
        if (current == null || current.size() < requiredModes) {
            instance.setCoolDownList(ChimeraData.resizeCooldownList(current, requiredModes));
            instance.markDirty();
            return true;
        }
        return false;
    }

    /**
     * Marks a victim about to be damaged/executed by Supreme Predation so its loot drops
     * are routed directly into the killer's Chimeric Stomach instead of dropping on the ground.
     */
    public static void markVictimForStomachLoot(LivingEntity victim, ServerPlayer killer) {
        if (victim != null && killer != null) {
            SUPREME_PREDATION_LOOT_OWNERS.put(victim.getUUID(), killer.getUUID());
        }
    }

    public static void unmarkVictimForStomachLoot(LivingEntity victim) {
        if (victim != null) {
            SUPREME_PREDATION_LOOT_OWNERS.remove(victim.getUUID());
        }
    }

    public static UUID consumeStomachLootOwner(LivingEntity victim) {
        return victim == null ? null : SUPREME_PREDATION_LOOT_OWNERS.remove(victim.getUUID());
    }

    /**
     * Routes all ItemEntity drops from a Supreme Predation kill directly into the killer's Chimeric Stomach
     * in a single atomic load/save of the SpatialStorageContainer. Removes every stored drop from {@code drops}.
     */
    public static int storeDropsInChimericStomach(ServerPlayer player, java.util.Collection<ItemEntity> drops) {
        if (player == null || drops == null || drops.isEmpty()) {
            return 0;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        ChimericPredatorSkill skill = ModSkills.CHIMERIC_PREDATOR.get();
        Optional<ManasSkillInstance> instOpt = storage.getSkill(skill);
        if (instOpt.isEmpty()) {
            return 0;
        }
        ManasSkillInstance inst = instOpt.get();
        SpatialStorageContainer container = skill.getSpatialStorage(inst, player.registryAccess());
        int storedCount = 0;
        Iterator<ItemEntity> it = drops.iterator();
        while (it.hasNext()) {
            ItemEntity drop = it.next();
            if (drop == null || !drop.isAlive()) {
                continue;
            }
            ItemStack stack = drop.getItem();
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack remainder = container.addItem(stack.copy());
            if (remainder.isEmpty()) {
                it.remove();
                drop.discard();
                storedCount++;
            } else if (remainder.getCount() < stack.getCount()) {
                drop.setItem(remainder);
                storedCount++;
            }
        }
        if (storedCount > 0) {
            skill.saveContainer(inst, player, container);
            inst.markDirty();
            storage.markDirty();
        }
        return storedCount;
    }

    /**
     * Vacuums loose ItemEntities inside the Supreme Predation cone directly into Chimeric Stomach.
     */
    public static int vacuumConeItemsToStomach(ServerPlayer player, double range) {
        if (player == null || player.level().isClientSide()) {
            return 0;
        }
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        AABB box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(2.2D);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, box, e -> e != null && e.isAlive() && !e.getItem().isEmpty());
        if (items.isEmpty()) {
            return 0;
        }
        List<ItemEntity> inCone = new ArrayList<>();
        for (ItemEntity item : items) {
            Vec3 toItem = item.position().subtract(eye);
            double dist = toItem.length();
            if (dist <= range && (dist < 1.8D || toItem.normalize().dot(look) >= 0.45D)) {
                inCone.add(item);
            }
        }
        return storeDropsInChimericStomach(player, inCone);
    }

    /**
     * Spawns Tensura's authentic black Predator cone mesh (PredatorMistProjectile) purely as a visual effect.
     * - For short one-shot casts (lifeTicks <= 28): triggers immediate smooth retraction.
     * - For channeled Supreme Predation (lifeTicks >= 40, e.g. 60): keeps getLife() - getAge() >= 29 so GeckoLib
     *   plays animation.gluttony_mist.loop continuously without disappearing, while damage=0 & blockMode=0 guarantee
     *   zero unwanted vanilla damage, hurt-frames, or block destruction.
     */
    public static PredatorMistProjectile spawnPredationMistVisual(ServerPlayer player, double range, int lifeTicks) {
        if (player == null || player.level().isClientSide()) {
            return null;
        }
        int clampedLife = Math.max(12, Math.min(200, lifeTicks));
        float clampedRange = (float) Math.max(2.0D, Math.min(12.0D, range));
        PredatorMistProjectile mist = new PredatorMistProjectile(
                MiscEntityTypes.PREDATOR_MIST.get(),
                player.level(),
                player
        );
        mist.setLife(clampedLife);
        mist.setDamage(0.0F);
        mist.setSecondaryDamage(0.0F);
        mist.setAttackingRange(clampedRange);
        mist.setRange(clampedRange);
        mist.setSize(Math.max(1.2F, 5.0F * clampedRange / 10.0F));
        mist.setBlockMode(0);
        mist.setConsumeProjectile(false);
        mist.setPos(player.position().add(0.0D, player.getEyeHeight() * 0.7D, 0.0D));
        player.level().addFreshEntity(mist);
        mist.triggerAnim("controller", "start");
        return mist;
    }

    // ==================== Step 1: Awaken Native Unique Skill: Predator ====================

    public static boolean canUnlockNativePredator(ServerPlayer player) {
        if (player == null) {
            return false;
        }
        if (hasNativePredator(player) || hasChimericPredator(player)) {
            return false;
        }
        int stage = ChimeraRaceHandler.getChimeraStage(player);
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        boolean synthMastered = SkillUtils.isSkillMastered(player, ModSkills.CHIMERIC_SYNTHESIS.get());
        boolean mimicUnlocked = data.isTraitUnlocked(ChimeraTrait.MIMIC_CELL);
        double ep = EnergyHelper.getMaxEP(player);

        int reqStage = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_PREDATOR_UNLOCK_MIN_STAGE.get() : 3;
        double reqEp = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_PREDATOR_UNLOCK_MIN_EP.get() : 150000.0D;
        int reqMimics = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_PREDATOR_UNLOCK_MIN_MIMICS.get() : 10;

        return meetsPredatorUnlockRequirements(
                stage, synthMastered, mimicUnlocked, data.getMimickedSkillsCount(), ep,
                reqStage, reqEp, reqMimics
        );
    }

    public static boolean tryUnlockNativePredator(ServerPlayer player) {
        if (!canUnlockNativePredator(player)) {
            return false;
        }
        ManasSkill predator = UniqueSkills.PREDATOR.get();
        if (SkillHelper.learnSkill(player, predator)) {
            ServerLevel level = player.serverLevel();
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0D, player.getZ(),
                    28, 0.55D, 0.7D, 0.55D, 0.08D);
            level.playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                    SoundSource.PLAYERS, 1.0F, 1.05F);
            player.sendSystemMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_awakened_predator")
                            .withStyle(ChatFormatting.GOLD)
            );
            ModNetwork.syncChimeraData(player, false);
            return true;
        }
        return false;
    }

    // ==================== Step 2: Optional Conversion to Exclusive Chimeric Predator ====================

    public static boolean canConvertToChimericPredator(ServerPlayer player) {
        if (player == null || hasChimericPredator(player) || !hasNativePredator(player)) {
            return false;
        }
        int stage = ChimeraRaceHandler.getChimeraStage(player);
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        boolean predatorMastered = SkillUtils.isSkillMastered(player, UniqueSkills.PREDATOR.get());
        boolean synthMastered = SkillUtils.isSkillMastered(player, ModSkills.CHIMERIC_SYNTHESIS.get());
        double ep = EnergyHelper.getMaxEP(player);
        int activeFusions = data.getActiveFusions(stage).size();

        int reqStage = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_CHIMERIC_PREDATOR_MIN_STAGE.get() : 4;
        double reqEp = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_CHIMERIC_PREDATOR_MIN_EP.get() : 850000.0D;
        int reqMimics = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_CHIMERIC_PREDATOR_MIN_MIMICS.get() : 20;

        return meetsChimericPredatorRequirements(
                stage, predatorMastered, synthMastered, ep, data.getMimickedSkillsCount(), activeFusions,
                reqStage, reqEp, reqMimics
        );
    }

    /**
     * Voluntarily converts native Predator into the Chimera-exclusive Unique Skill Chimeric Predator,
     * preserving Chimeric Synthesis and safely migrating all items stored inside Predator's Stomach.
     */
    public static boolean tryConvertToChimericPredator(ServerPlayer player) {
        if (player == null || !player.isAlive()) {
            return false;
        }
        if (hasChimericPredator(player)) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimeric_predator_already_owned")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
            return false;
        }
        if (!canConvertToChimericPredator(player)) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimeric_predator_req_missing")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return false;
        }

        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        Optional<ManasSkillInstance> predatorOpt = storage.getSkill(UniqueSkills.PREDATOR.get());
        if (predatorOpt.isEmpty()) {
            return false;
        }
        ManasSkillInstance oldPredatorInst = predatorOpt.get();

        // 1) Learn Chimeric Predator first
        ChimericPredatorSkill newSkill = ModSkills.CHIMERIC_PREDATOR.get();
        if (!SkillHelper.learnSkill(player, newSkill)) {
            return false;
        }
        Optional<ManasSkillInstance> newOpt = storage.getSkill(newSkill);
        if (newOpt.isEmpty()) {
            return false;
        }
        ManasSkillInstance newInst = newOpt.get();

        // 2) Safely migrate every ItemStack from native Predator's Spatial Storage into Chimeric Stomach
        int migratedStacks = 0;
        if (oldPredatorInst.getSkill() instanceof ISpatialStorage oldStorageSkill) {
            SpatialStorageContainer oldContainer = oldStorageSkill.getSpatialStorage(oldPredatorInst, player.registryAccess());
            SpatialStorageContainer newContainer = newSkill.getSpatialStorage(newInst, player.registryAccess());
            for (int i = 0; i < oldContainer.getContainerSize(); i++) {
                ItemStack stack = oldContainer.getItem(i);
                if (!stack.isEmpty()) {
                    ItemStack remainder = newContainer.addItem(stack.copy());
                    if (!remainder.isEmpty()) {
                        // Safety net: never destroy overflow items — drop into player inventory/feet
                        if (!player.getInventory().add(remainder)) {
                            player.drop(remainder, false);
                        }
                    }
                    oldContainer.setItem(i, ItemStack.EMPTY);
                    migratedStacks++;
                }
            }
            newSkill.saveContainer(newInst, player, newContainer);
            oldStorageSkill.saveContainer(oldPredatorInst, player, oldContainer);
            newInst.markDirty();
        }

        // 3) Remove native Predator only after new skill & migrated storage are safely saved
        storage.forgetSkill(oldPredatorInst);
        storage.markDirty();

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.DRAGON_BREATH, player.getX(), player.getY() + 1.0D, player.getZ(),
                40, 0.7D, 0.8D, 0.7D, 0.08D);
        level.playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                SoundSource.PLAYERS, 1.0F, 0.9F);

        player.sendSystemMessage(
                Component.translatable("message.tensura_ali_addon.chimeric_predator_evolved", migratedStacks)
                        .withStyle(ChatFormatting.LIGHT_PURPLE)
        );
        ModNetwork.syncChimeraData(player, false);
        return true;
    }

    private static Component joinSkillNames(List<ManasSkill> skills) {
        net.minecraft.network.chat.MutableComponent out = Component.empty();
        for (int i = 0; i < skills.size(); i++) {
            if (i > 0) {
                out.append(Component.literal(", "));
            }
            Component name = skills.get(i).getName();
            out.append(name != null ? name.copy().withStyle(ChatFormatting.GOLD)
                    : Component.literal(String.valueOf(skills.get(i).getRegistryName())).withStyle(ChatFormatting.GOLD));
        }
        return out;
    }
}
