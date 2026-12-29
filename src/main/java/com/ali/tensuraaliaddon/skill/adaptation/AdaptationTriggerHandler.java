package com.ali.tensuraaliaddon.skill.adaptation;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import com.ali.tensuraaliaddon.registry.ModSkills;
import dev.architectury.event.EventResult;
import dev.architectury.registry.registries.Registrar;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.ability.skill.resist.PainResistanceSkill;
import io.github.manasmods.tensura.ability.skill.resist.ResistSkill;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Handles the evolution of mastered Intrinsic Skill [Adaptive Pulse] into Unique Skill [Adaptive Resistance]
 * once ALL enabled survival triggers are completed:
 * 0) Mastered Adaptive Pulse (100% mastery)
 * 1) Unlocking X real Tensura Resistances
 * 2A) Surviving X distinct damage resistance categories
 * 2B) Surviving X near-death blows (dropping to <= threshold% HP and living)
 * 3) Reaching X simultaneous harmful status effects (persisted once achieved)
 */
public final class AdaptationTriggerHandler {
    private static final String TAG_ROOT = "TensuraAliAddonTriggers";
    private static final String TAG_SURVIVED_TYPES = "SurvivedDamageTypes";
    private static final String TAG_NEAR_DEATH_COUNT = "NearDeathCount";
    private static final String TAG_NEAR_DEATH_LAST_TICK = "NearDeathLastTick";
    private static final String TAG_PEAK_DEBUFFS = "PeakHarmfulDebuffs";

    private AdaptationTriggerHandler() {
    }

    public static void register(IEventBus forgeEventBus) {
        // Trigger 0 & 1: Mastering Adaptive Pulse or unlocking real Tensura Resistances
        SkillEvents.SKILL_MASTERY.register((instance, entity, newMastery) -> {
            if (entity instanceof ServerPlayer player && isEligible(player) && instance != null) {
                if (instance.getSkill().equals(ModSkills.ADAPTIVE_PULSE.get())
                        && newMastery != null && newMastery.get() != null
                        && newMastery.get() >= instance.getMaxMastery()) {
                    tryEvolveAdaptivePulse(player, null, true);
                }
            }
            return EventResult.pass();
        });

        SkillEvents.UNLOCK_SKILL.register((instance, entity, message) -> {
            if (entity instanceof ServerPlayer player && isEligible(player)) {
                if (isResistanceSkill(instance)) {
                    tryEvolveAdaptivePulse(player, instance.getSkillId(), false);
                }
            }
            return EventResult.pass();
        });

        // Trigger 2A & 2B: Surviving distinct damage types & near-death hits
        forgeEventBus.addListener(AdaptationTriggerHandler::onLivingDamagePost);

        // Trigger 3: Simultaneous harmful status effects
        forgeEventBus.addListener(AdaptationTriggerHandler::onMobEffectAdded);

        // Keep trigger progress across player death / dimension respawn
        forgeEventBus.addListener(AdaptationTriggerHandler::onPlayerClone);
        forgeEventBus.addListener(AdaptationTriggerHandler::onPlayerLoggedIn);
        forgeEventBus.addListener(AdaptationTriggerHandler::onPlayerRespawn);
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetwork.syncAdaptationTriggers(player);
        }
    }

    private static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetwork.syncAdaptationTriggers(player);
        }
    }

    private static void onPlayerClone(PlayerEvent.Clone event) {
        CompoundTag oldData = event.getOriginal().getPersistentData();
        if (oldData.contains(TAG_ROOT)) {
            event.getEntity().getPersistentData().put(TAG_ROOT, oldData.getCompound(TAG_ROOT).copy());
        }
    }

    private static boolean shouldTrackProgress(ServerPlayer player) {
        if (player == null || player.level().isClientSide() || player.isSpectator() || !player.isAlive()) {
            return false;
        }
        if (player.isCreative() && (!AliAddonConfig.SPEC.isLoaded() || !AliAddonConfig.TRIGGERS_ALLOW_CREATIVE.get())) {
            return false;
        }
        // Always track while playing Adapter Stages 1-2 (needed for Stage 2 -> 3 race evolution),
        // or whenever natural skill triggers are enabled and Adaptive Resistance is not yet owned.
        if (AdapterRaceHandler.getAdapterStage(player) >= 1 && AdapterRaceHandler.getAdapterStage(player) <= 2) {
            return true;
        }
        if (!AliAddonConfig.SPEC.isLoaded() || !AliAddonConfig.TRIGGERS_ENABLED.get()) {
            return false;
        }
        return !SkillUtils.hasSkill(player, ModSkills.ADAPTIVE_RESISTANCE.get())
                && !SkillUtils.hasSkill(player, ModSkills.LORD_OF_ADAPTATION.get());
    }

    private static boolean isEligible(ServerPlayer player) {
        if (!shouldTrackProgress(player)) {
            return false;
        }
        if (!AliAddonConfig.SPEC.isLoaded() || !AliAddonConfig.TRIGGERS_ENABLED.get()) {
            return false;
        }
        return !SkillUtils.hasSkill(player, ModSkills.ADAPTIVE_RESISTANCE.get())
                && !SkillUtils.hasSkill(player, ModSkills.LORD_OF_ADAPTATION.get());
    }

    public static int getUnlockedResistanceCount(ServerPlayer player) {
        return getUnlockedResistanceCount(player, null);
    }

    private static int getUnlockedResistanceCount(ServerPlayer player, ResourceLocation newlyUnlockedId) {
        if (player == null) {
            return 0;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        Set<ResourceLocation> unlockedResists = new HashSet<>();
        for (ManasSkillInstance inst : storage.getLearnedSkills()) {
            if (isResistanceSkill(inst) && inst.getMastery() >= 0.0D && inst.getSkillId() != null) {
                unlockedResists.add(inst.getSkillId());
            }
        }
        if (newlyUnlockedId != null) {
            unlockedResists.add(newlyUnlockedId);
        }
        return unlockedResists.size();
    }

    public static int getSurvivedDamageTypeCount(ServerPlayer player) {
        if (player == null) {
            return 0;
        }
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(TAG_ROOT)) {
            return 0;
        }
        ListTag list = persistent.getCompound(TAG_ROOT).getList(TAG_SURVIVED_TYPES, Tag.TAG_STRING);
        Set<String> unique = new HashSet<>();
        for (int i = 0; i < list.size(); i++) {
            unique.add(list.getString(i));
        }
        return unique.size();
    }

    public static int getNearDeathCount(ServerPlayer player) {
        if (player == null) {
            return 0;
        }
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(TAG_ROOT)) {
            return 0;
        }
        return persistent.getCompound(TAG_ROOT).getInt(TAG_NEAR_DEATH_COUNT);
    }

    public static int getCurrentHarmfulDebuffCount(ServerPlayer player) {
        if (player == null) {
            return 0;
        }
        Set<MobEffect> harmfulEffects = new HashSet<>();
        for (MobEffectInstance active : player.getActiveEffects()) {
            if (active != null && active.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                harmfulEffects.add(active.getEffect().value());
            }
        }
        return harmfulEffects.size();
    }

    public static int getPeakHarmfulDebuffCount(ServerPlayer player) {
        if (player == null) {
            return 0;
        }
        int peak = 0;
        CompoundTag persistent = player.getPersistentData();
        if (persistent.contains(TAG_ROOT)) {
            peak = persistent.getCompound(TAG_ROOT).getInt(TAG_PEAK_DEBUFFS);
        }
        return Math.max(peak, getCurrentHarmfulDebuffCount(player));
    }

    /**
     * Admin helper: marks all survival trigger milestones complete so Adaptive Pulse can evolve immediately.
     */
    public static void markAllTriggersComplete(ServerPlayer player) {
        if (player == null) {
            return;
        }
        CompoundTag persistent = player.getPersistentData();
        CompoundTag data = persistent.getCompound(TAG_ROOT);

        int reqTypes = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_TYPES_REQUIRED.get() : 5;
        ListTag list = new ListTag();
        for (int i = 1; i <= reqTypes; i++) {
            list.add(StringTag.valueOf("admin:category_" + i));
        }
        data.put(TAG_SURVIVED_TYPES, list);

        int reqNearDeath = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.TRIGGER_NEAR_DEATH_COUNT_REQUIRED.get() : 3;
        data.putInt(TAG_NEAR_DEATH_COUNT, reqNearDeath);

        int reqDebuffs = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_REQUIRED.get() : 3;
        data.putInt(TAG_PEAK_DEBUFFS, reqDebuffs);

        persistent.put(TAG_ROOT, data);
        ModNetwork.syncAdaptationTriggers(player);
    }

    private static boolean isResistanceSkill(ManasSkillInstance instance) {
        return instance != null
                && instance.getSkill() instanceof ResistSkill resistSkill
                && resistSkill.getResistType() == ResistSkill.ResistType.RESISTANCE;
    }

    /**
     * Checks whether mastered Adaptive Pulse + ALL enabled survival triggers are complete,
     * and if so awakens Unique Skill: Adaptive Resistance.
     */
    public static boolean tryEvolveAdaptivePulse(ServerPlayer player, ResourceLocation newlyUnlockedResist, boolean assumePulseMastered) {
        if (!isEligible(player)) {
            return false;
        }
        // Adapter race players unlock Adaptive Resistance by evolving from Evolved Adapter (2) -> True Adapter (3)
        // directly through Tensura's Race Evolution screen using these survival triggers.
        if (AdapterRaceHandler.isAdapterRace(player)) {
            return false;
        }

        // Core prerequisite: Adaptive Pulse must be mastered (100%)
        if (!assumePulseMastered && !SkillUtils.isSkillMastered(player, ModSkills.ADAPTIVE_PULSE.get())) {
            return false;
        }

        if (AliAddonConfig.TRIGGER_RESISTANCE_COUNT_ENABLED.get()) {
            int req = AliAddonConfig.TRIGGER_RESISTANCE_COUNT_REQUIRED.get();
            if (getUnlockedResistanceCount(player, newlyUnlockedResist) < req) {
                return false;
            }
        }

        if (AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_ENABLED.get()) {
            int req = AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_TYPES_REQUIRED.get();
            if (getSurvivedDamageTypeCount(player) < req) {
                return false;
            }
        }

        if (AliAddonConfig.TRIGGER_NEAR_DEATH_ENABLED.get()) {
            int req = AliAddonConfig.TRIGGER_NEAR_DEATH_COUNT_REQUIRED.get();
            if (getNearDeathCount(player) < req) {
                return false;
            }
        }

        if (AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_ENABLED.get()) {
            int req = AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_REQUIRED.get();
            if (getPeakHarmfulDebuffCount(player) < req) {
                return false;
            }
        }

        grantAdaptiveResistance(player, "message.tensura_ali_addon.trigger.pulse_evolved");
        return true;
    }

    private static void onLivingDamagePost(LivingDamageEvent.Post event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof ServerPlayer player) || !shouldTrackProgress(player)) {
            return;
        }
        if (event.getNewDamage() <= 0.0F || player.getHealth() <= 0.0F || !player.isAlive()) {
            return;
        }

        CompoundTag persistent = player.getPersistentData();
        CompoundTag data = persistent.getCompound(TAG_ROOT);
        boolean progressed = false;

        // Trigger 2A: Surviving distinct damage types (early-skip once already satisfied)
        if (AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_ENABLED.get()) {
            int requiredTypes = AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_TYPES_REQUIRED.get();
            ListTag list = data.getList(TAG_SURVIVED_TYPES, Tag.TAG_STRING);
            if (list.size() < requiredTypes) {
                Set<String> matchedCategories = classifyDamageCategories(player, event.getSource());
                if (!matchedCategories.isEmpty()) {
                    Set<String> survived = new HashSet<>(list.size() + matchedCategories.size());
                    for (int i = 0; i < list.size(); i++) {
                        survived.add(list.getString(i));
                    }

                    boolean addedAny = false;
                    for (String category : matchedCategories) {
                        if (survived.add(category)) {
                            list.add(StringTag.valueOf(category));
                            addedAny = true;
                        }
                    }

                    if (addedAny) {
                        data.put(TAG_SURVIVED_TYPES, list);
                        persistent.put(TAG_ROOT, data);
                        progressed = true;
                    }
                }
            }
        }

        // Trigger 2B: Surviving near-death blows (early-skip once already satisfied)
        if (AliAddonConfig.TRIGGER_NEAR_DEATH_ENABLED.get()) {
            int requiredNearDeaths = AliAddonConfig.TRIGGER_NEAR_DEATH_COUNT_REQUIRED.get();
            if (data.getInt(TAG_NEAR_DEATH_COUNT) < requiredNearDeaths) {
                float maxHealth = Math.max(1.0F, player.getMaxHealth());
                float hpFraction = player.getHealth() / maxHealth;
                double threshold = AliAddonConfig.TRIGGER_NEAR_DEATH_HP_THRESHOLD.get();

                if (hpFraction <= threshold) {
                    long now = player.level().getGameTime();
                    long lastTick = data.getLong(TAG_NEAR_DEATH_LAST_TICK);
                    int cooldown = AliAddonConfig.TRIGGER_NEAR_DEATH_COOLDOWN_TICKS.get();

                    if (lastTick == 0L || (now - lastTick) >= cooldown) {
                        int count = data.getInt(TAG_NEAR_DEATH_COUNT) + 1;
                        data.putInt(TAG_NEAR_DEATH_COUNT, count);
                        data.putLong(TAG_NEAR_DEATH_LAST_TICK, now);
                        persistent.put(TAG_ROOT, data);
                        progressed = true;
                    }
                }
            }
        }

        if (progressed) {
            ModNetwork.syncAdaptationTriggers(player);
            tryEvolveAdaptivePulse(player, null, false);
        }
    }

    private static void onMobEffectAdded(MobEffectEvent.Added event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof ServerPlayer player) || !shouldTrackProgress(player)) {
            return;
        }
        if (!AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_ENABLED.get()) {
            return;
        }

        MobEffectInstance added = event.getEffectInstance();
        if (added == null || added.getEffect().value().getCategory() != MobEffectCategory.HARMFUL) {
            return;
        }

        CompoundTag persistent = player.getPersistentData();
        CompoundTag data = persistent.getCompound(TAG_ROOT);
        int prevPeak = data.getInt(TAG_PEAK_DEBUFFS);
        if (prevPeak >= AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_REQUIRED.get()) {
            return;
        }

        Set<MobEffect> harmfulEffects = new HashSet<>();
        harmfulEffects.add(added.getEffect().value());
        for (MobEffectInstance active : player.getActiveEffects()) {
            if (active != null && active.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                harmfulEffects.add(active.getEffect().value());
            }
        }

        int currentCount = harmfulEffects.size();
        if (currentCount > prevPeak) {
            data.putInt(TAG_PEAK_DEBUFFS, currentCount);
            persistent.put(TAG_ROOT, data);
            ModNetwork.syncAdaptationTriggers(player);
            tryEvolveAdaptivePulse(player, null, false);
        }
    }

    private static Set<String> classifyDamageCategories(ServerPlayer player, DamageSource source) {
        Set<String> categories = new HashSet<>();
        if (source == null) {
            return categories;
        }

        for (ResistSkill resistSkill : ResistanceAdaptationHelper.findMatchingResistancesForDamage(player, source, false)) {
            ResourceLocation id = resistSkill.getRegistryName();
            if (id != null) {
                categories.add(id.toString());
            }
        }

        if (categories.isEmpty()) {
            String msgId = source.getMsgId();
            if (msgId != null && !msgId.isBlank()) {
                categories.add("damage:" + msgId);
            }
        }

        return categories;
    }

    private static void grantAdaptiveResistance(ServerPlayer player, String reasonTranslationKey) {
        AdaptiveResistanceSkill skill = ModSkills.ADAPTIVE_RESISTANCE.get();
        SkillStorage storage = SkillAPI.getSkillsFrom(player);

        if (SkillUtils.hasSkill(player, skill) || SkillUtils.hasSkill(player, ModSkills.LORD_OF_ADAPTATION.get())) {
            return;
        }

        TensuraSkillInstance instance = new TensuraSkillInstance(skill);
        boolean learned = SkillHelper.learnSkill(player, instance);
        if (!learned && !SkillUtils.hasSkill(player, skill)) {
            storage.learnSkill(instance, Component.empty());
        }

        Optional<ManasSkillInstance> finalInstOpt = storage.getSkill(skill);
        if (finalInstOpt.isPresent()) {
            ManasSkillInstance finalInst = finalInstOpt.get();
            if (finalInst.getMastery() < 0.0D) {
                finalInst.setMastery(0.0D);
            }
            if (AliAddonConfig.AUTO_TOGGLE_ON_LEARN.get() && !finalInst.isToggled()) {
                finalInst.setToggled(true);
                finalInst.onToggleOn(player);
            }
            finalInst.markDirty();
            storage.markDirty();

            // Clean trigger tracking data now that the skill is awakened
            player.getPersistentData().remove(TAG_ROOT);

            MutableComponent voiceHeader = Component.translatable(reasonTranslationKey)
                    .withStyle(ChatFormatting.AQUA);
            MutableComponent acquiredMsg = Component.translatable(
                    "message.tensura_ali_addon.trigger.awakened",
                    skill.getName()
            ).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);

            player.sendSystemMessage(voiceHeader);
            player.sendSystemMessage(acquiredMsg);
            player.displayClientMessage(acquiredMsg, true);

            player.level().playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                    SoundSource.PLAYERS,
                    0.9F,
                    1.05F
            );
        }
    }
}
