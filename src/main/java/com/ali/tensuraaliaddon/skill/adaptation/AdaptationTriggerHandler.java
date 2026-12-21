package com.ali.tensuraaliaddon.skill.adaptation;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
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
 * Handles natural gameplay triggers for awakening the Unique Skill: Adaptive Resistance.
 * 1) Unlocking X real Tensura Resistances
 * 2A) Surviving X distinct damage resistance categories
 * 2B) Surviving X near-death blows (dropping to <= threshold% HP and living)
 * 3) Being afflicted by X simultaneous harmful status effects
 */
public final class AdaptationTriggerHandler {
    private static final String TAG_ROOT = "TensuraAliAddonTriggers";
    private static final String TAG_SURVIVED_TYPES = "SurvivedDamageTypes";
    private static final String TAG_NEAR_DEATH_COUNT = "NearDeathCount";
    private static final String TAG_NEAR_DEATH_LAST_TICK = "NearDeathLastTick";

    private AdaptationTriggerHandler() {
    }

    public static void register(IEventBus forgeEventBus) {
        // Trigger 1: Unlocking real Tensura Resistances
        SkillEvents.UNLOCK_SKILL.register((instance, entity, message) -> {
            if (entity instanceof ServerPlayer player && isEligible(player)) {
                if (AliAddonConfig.TRIGGER_RESISTANCE_COUNT_ENABLED.get() && isResistanceSkill(instance)) {
                    checkResistanceCountTrigger(player, instance.getSkillId());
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
    }

    private static void onPlayerClone(PlayerEvent.Clone event) {
        CompoundTag oldData = event.getOriginal().getPersistentData();
        if (oldData.contains(TAG_ROOT)) {
            event.getEntity().getPersistentData().put(TAG_ROOT, oldData.getCompound(TAG_ROOT).copy());
        }
    }

    private static boolean isEligible(ServerPlayer player) {
        if (player == null || player.level().isClientSide() || player.isSpectator() || !player.isAlive()) {
            return false;
        }
        if (!AliAddonConfig.SPEC.isLoaded() || !AliAddonConfig.TRIGGERS_ENABLED.get()) {
            return false;
        }
        if (player.isCreative() && !AliAddonConfig.TRIGGERS_ALLOW_CREATIVE.get()) {
            return false;
        }
        if (SkillUtils.hasSkill(player, ModSkills.ADAPTIVE_RESISTANCE.get())
                || SkillUtils.hasSkill(player, ModSkills.LORD_OF_ADAPTATION.get())) {
            return false;
        }
        return true;
    }

    public static int getUnlockedResistanceCount(ServerPlayer player) {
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

    private static boolean isResistanceSkill(ManasSkillInstance instance) {
        return instance != null
                && instance.getSkill() instanceof ResistSkill resistSkill
                && resistSkill.getResistType() == ResistSkill.ResistType.RESISTANCE;
    }

    private static void checkResistanceCountTrigger(ServerPlayer player, ResourceLocation newlyUnlockedId) {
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

        int required = AliAddonConfig.TRIGGER_RESISTANCE_COUNT_REQUIRED.get();
        if (unlockedResists.size() >= required) {
            grantAdaptiveResistance(player, "message.tensura_ali_addon.trigger.resistances");
        }
    }

    private static void onLivingDamagePost(LivingDamageEvent.Post event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof ServerPlayer player) || !isEligible(player)) {
            return;
        }
        if (event.getNewDamage() <= 0.0F || player.getHealth() <= 0.0F || !player.isAlive()) {
            return;
        }

        CompoundTag persistent = player.getPersistentData();
        CompoundTag data = persistent.getCompound(TAG_ROOT);

        // Trigger 2A: Surviving distinct damage types
        if (AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_ENABLED.get()) {
            Set<String> matchedCategories = classifyDamageCategories(player, event.getSource());
            if (!matchedCategories.isEmpty()) {
                ListTag list = data.getList(TAG_SURVIVED_TYPES, Tag.TAG_STRING);
                Set<String> survived = new HashSet<>();
                for (int i = 0; i < list.size(); i++) {
                    survived.add(list.getString(i));
                }

                boolean addedNew = false;
                for (String category : matchedCategories) {
                    if (survived.add(category)) {
                        list.add(StringTag.valueOf(category));
                        addedNew = true;
                    }
                }

                if (addedNew) {
                    data.put(TAG_SURVIVED_TYPES, list);
                    persistent.put(TAG_ROOT, data);

                    int required = AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_TYPES_REQUIRED.get();
                    if (survived.size() >= required) {
                        grantAdaptiveResistance(player, "message.tensura_ali_addon.trigger.damage_types");
                        return;
                    }
                }
            }
        }

        // Trigger 2B: Surviving near-death blows
        if (AliAddonConfig.TRIGGER_NEAR_DEATH_ENABLED.get()) {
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

                    int required = AliAddonConfig.TRIGGER_NEAR_DEATH_COUNT_REQUIRED.get();
                    if (count >= required) {
                        grantAdaptiveResistance(player, "message.tensura_ali_addon.trigger.near_death");
                    }
                }
            }
        }
    }

    private static void onMobEffectAdded(MobEffectEvent.Added event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof ServerPlayer player) || !isEligible(player)) {
            return;
        }
        if (!AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_ENABLED.get()) {
            return;
        }

        MobEffectInstance added = event.getEffectInstance();
        if (added == null || added.getEffect().value().getCategory() != MobEffectCategory.HARMFUL) {
            return;
        }

        Set<MobEffect> harmfulEffects = new HashSet<>();
        harmfulEffects.add(added.getEffect().value());
        for (MobEffectInstance active : player.getActiveEffects()) {
            if (active != null && active.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                harmfulEffects.add(active.getEffect().value());
            }
        }

        int required = AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_REQUIRED.get();
        if (harmfulEffects.size() >= required) {
            grantAdaptiveResistance(player, "message.tensura_ali_addon.trigger.debuffs");
        }
    }

    private static Set<String> classifyDamageCategories(ServerPlayer player, DamageSource source) {
        Set<String> categories = new HashSet<>();
        if (source == null) {
            return categories;
        }

        Registrar<ManasSkill> registry = SkillAPI.getSkillRegistry();
        for (ManasSkill skill : registry) {
            if (!(skill instanceof ResistSkill resistSkill)) {
                continue;
            }
            if (resistSkill.getResistType() != ResistSkill.ResistType.RESISTANCE) {
                continue;
            }
            // Skip PainResistanceSkill so generic pain doesn't inflate distinct element/damage variety
            if (resistSkill instanceof PainResistanceSkill) {
                continue;
            }

            try {
                if (resistSkill.isDamageResisted(player, source, resistSkill.createDefaultInstance())) {
                    ResourceLocation id = resistSkill.getRegistryName();
                    if (id != null) {
                        categories.add(id.toString());
                    }
                }
            } catch (Throwable ignored) {
                // Ignore custom resist exceptions
            }
        }

        // Fallback to raw damage type id if no specific ResistSkill matched (e.g. fall, drown, cactus, starve)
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
