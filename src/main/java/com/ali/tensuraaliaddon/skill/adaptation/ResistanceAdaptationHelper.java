package com.ali.tensuraaliaddon.skill.adaptation;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.HudStatusSyncHandler;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.ResistCountEvolutionRequirement;
import com.ali.tensuraaliaddon.race.chimera.ChimeraGenomeEffects;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.ali.tensuraaliaddon.relic.RelicEffectHandler;
import dev.architectury.registry.registries.Registrar;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.ability.skill.resist.PainResistanceSkill;
import io.github.manasmods.tensura.ability.skill.resist.ParalysisResistanceSkill;
import io.github.manasmods.tensura.ability.skill.resist.ResistSkill;
import io.github.manasmods.tensura.registry.effect.TensuraMobEffects;
import io.github.manasmods.tensura.registry.skill.ResistanceSkills;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ResistanceAdaptationHelper {
    public static final String TAG_LAST_ADAPT_TICK = "AliLastAdaptTick";
    private static final String TAG_COOLDOWNS = "AliAdaptCooldowns";
    private static final String TAG_NULLIFY_PROGRESS = "AliNullifyProgress";

    private static final Set<UUID> PENDING_AWAKENING_CHECKS = ConcurrentHashMap.newKeySet();
    private static volatile Map<ManasSkill, ManasSkill> vanillaNullificationMap;
    private static final Map<ResistSkill, Optional<ManasSkill>> ADDON_NULLIFICATION_CACHE = new ConcurrentHashMap<>();
    private static volatile List<CachedResistance> cachedResistances;
    private static volatile Map<Holder<MobEffect>, List<ResistSkill>> cachedEffectResistances;
    private static volatile Method getNullificationFormMethod;
    private static volatile Method getImmuneEffectsMethod;
    private static volatile boolean reflectionInitialized = false;

    private ResistanceAdaptationHelper() {
    }

    public static void registerEvents(IEventBus forgeBus) {
        forgeBus.addListener(ResistanceAdaptationHelper::onPlayerTick);
        forgeBus.addListener(ResistanceAdaptationHelper::onPlayerLoggedOut);
    }

    public static void scheduleAwakeningCheck(LivingEntity entity) {
        if (entity instanceof ServerPlayer player && !player.level().isClientSide()) {
            PENDING_AWAKENING_CHECKS.add(player.getUUID());
        }
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        if (PENDING_AWAKENING_CHECKS.remove(player.getUUID())) {
            tryEvolveOnAwakening(player);
        }
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() != null) {
            PENDING_AWAKENING_CHECKS.remove(event.getEntity().getUUID());
        }
    }

    public record ActiveAdaptor(ManasSkillInstance instance, boolean isUltimate) {
    }

    public static Optional<ActiveAdaptor> findActiveAdaptor(LivingEntity entity) {
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);

        Optional<ManasSkillInstance> ultimate = storage.getSkill(ModSkills.LORD_OF_ADAPTATION.get());
        if (ultimate.isPresent() && isUnlockedAndToggled(ultimate.get())) {
            return Optional.of(new ActiveAdaptor(ultimate.get(), true));
        }

        Optional<ManasSkillInstance> unique = storage.getSkill(ModSkills.ADAPTIVE_RESISTANCE.get());
        if (unique.isPresent() && isUnlockedAndToggled(unique.get())) {
            return Optional.of(new ActiveAdaptor(unique.get(), false));
        }

        return Optional.empty();
    }

    private static boolean isUnlockedAndToggled(ManasSkillInstance instance) {
        return instance != null && instance.getMastery() >= 0.0D && instance.isToggled();
    }

    public static void handleIncomingDamage(LivingEntity entity, DamageSource source, float amount) {
        if (entity == null || source == null || amount <= 0.0F || entity.level().isClientSide()) {
            return;
        }
        Optional<ActiveAdaptor> activeOpt = findActiveAdaptor(entity);
        if (activeOpt.isEmpty()) {
            return;
        }

        ActiveAdaptor active = activeOpt.get();
        List<ResistSkill> matched = findMatchingResistancesForDamage(entity, source);
        if (matched.isEmpty()) {
            return;
        }

        processResistances(entity, active, matched);
    }

    public static void handleIncomingEffect(LivingEntity entity, Holder<MobEffect> effectHolder) {
        if (entity == null || effectHolder == null || entity.level().isClientSide()) {
            return;
        }
        // Beneficial buffs (Shadow Step, Night Vision, War Aura, beacons) are never resisted — skip O(1)
        if (effectHolder.value().getCategory() == MobEffectCategory.BENEFICIAL) {
            return;
        }
        Optional<ActiveAdaptor> activeOpt = findActiveAdaptor(entity);
        if (activeOpt.isEmpty()) {
            return;
        }

        ActiveAdaptor active = activeOpt.get();
        List<ResistSkill> matched = findMatchingResistancesForEffect(entity, effectHolder);
        if (matched.isEmpty()) {
            return;
        }

        processResistances(entity, active, matched);
    }

    private record CachedResistance(ResistSkill skill, ManasSkillInstance defaultInstance) {
    }

    private static List<CachedResistance> getCachedResistances() {
        List<CachedResistance> existing = cachedResistances;
        if (existing != null) {
            return existing;
        }
        List<CachedResistance> list = new ArrayList<>();
        for (ManasSkill skill : SkillAPI.getSkillRegistry()) {
            if (skill instanceof ResistSkill resistSkill && resistSkill.getResistType() == ResistSkill.ResistType.RESISTANCE) {
                list.add(new CachedResistance(resistSkill, resistSkill.createDefaultInstance()));
            }
        }
        cachedResistances = List.copyOf(list);
        return cachedResistances;
    }

    private static List<ResistSkill> findMatchingResistancesForDamage(LivingEntity entity, DamageSource source) {
        return findMatchingResistancesForDamage(entity, source, AliAddonConfig.INCLUDE_PAIN_RESISTANCE.get());
    }

    static List<ResistSkill> findMatchingResistancesForDamage(LivingEntity entity, DamageSource source, boolean includePain) {
        List<ResistSkill> matches = new ArrayList<>();
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);

        for (CachedResistance entry : getCachedResistances()) {
            ResistSkill resistSkill = entry.skill();
            ManasSkillInstance existing = storage.getSkill(resistSkill).orElse(null);
            ManasSkillInstance testInstance = existing != null ? existing : entry.defaultInstance();

            boolean matched = false;
            if (resistSkill instanceof PainResistanceSkill) {
                matched = includePain;
            } else {
                try {
                    matched = resistSkill.isDamageResisted(entity, source, testInstance);
                } catch (Exception e) {
                    TensuraAliAddon.LOGGER.debug("Ignoring exception in ResistSkill#isDamageResisted for {}", resistSkill.getRegistryName(), e);
                    matched = false;
                }
                if (!matched && resistSkill instanceof ParalysisResistanceSkill) {
                    try {
                        matched = entity.hasEffect(TensuraMobEffects.getReference(TensuraMobEffects.PARALYSIS));
                    } catch (Exception e) {
                        TensuraAliAddon.LOGGER.debug("Ignoring exception checking paralysis effect", e);
                        matched = false;
                    }
                }
            }

            if (matched) {
                matches.add(resistSkill);
            }
        }
        return matches;
    }

    private static List<ResistSkill> findMatchingResistancesForEffect(LivingEntity entity, Holder<MobEffect> effectHolder) {
        Map<Holder<MobEffect>, List<ResistSkill>> map = cachedEffectResistances;
        if (map == null) {
            Map<Holder<MobEffect>, List<ResistSkill>> built = new HashMap<>();
            for (CachedResistance entry : getCachedResistances()) {
                List<Holder<MobEffect>> immuneEffects = invokeGetImmuneEffects(entry.skill(), entry.defaultInstance(), entity);
                if (immuneEffects != null) {
                    for (Holder<MobEffect> eff : immuneEffects) {
                        if (eff != null) {
                            built.computeIfAbsent(eff, k -> new ArrayList<>()).add(entry.skill());
                        }
                    }
                }
            }
            Map<Holder<MobEffect>, List<ResistSkill>> frozen = new HashMap<>(built.size());
            for (Map.Entry<Holder<MobEffect>, List<ResistSkill>> e : built.entrySet()) {
                frozen.put(e.getKey(), List.copyOf(e.getValue()));
            }
            cachedEffectResistances = frozen;
            map = frozen;
        }
        return map.getOrDefault(effectHolder, List.of());
    }

    private static void processResistances(LivingEntity entity, ActiveAdaptor active, List<ResistSkill> matchedResistances) {
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        ManasSkillInstance adaptorInstance = active.instance();
        boolean isUltimate = active.isUltimate();
        CompoundTag tag = adaptorInstance.getOrCreateTag();
        CompoundTag cooldowns = tag.getCompound(TAG_COOLDOWNS);
        CompoundTag nullifyProgress = tag.getCompound(TAG_NULLIFY_PROGRESS);

        long now = entity.level().getGameTime();
        int cooldownTicks = AliAddonConfig.ADAPTATION_COOLDOWN_TICKS.get();
        int baseHitsToUnlock = isUltimate
                ? AliAddonConfig.ULTIMATE_HITS_TO_UNLOCK_RESISTANCE.get()
                : AliAddonConfig.UNIQUE_HITS_TO_UNLOCK_RESISTANCE.get();
        int hitsToUnlock = RelicEffectHandler.getAdjustedAdaptationHits(entity, baseHitsToUnlock);
        // Only Lord of Adaptation (Ultimate) can evolve Resistances into Nullifications
        boolean canEvolveNullification = isUltimate;
        int hitsToNullify = RelicEffectHandler.getAdjustedAdaptationHits(entity, AliAddonConfig.ULTIMATE_HITS_TO_EVOLVE_NULLIFICATION.get());
        double baseMpCost = isUltimate
                ? AliAddonConfig.ULTIMATE_MP_COST_PER_ADAPTATION.get()
                : AliAddonConfig.UNIQUE_MP_COST_PER_ADAPTATION.get();
        double mpCost = RelicEffectHandler.getAdjustedOtherSkillMpCost(entity, baseMpCost);

        boolean adaptedAny = false;
        boolean completedAny = false;
        boolean nullificationEvolved = false;
        MutableComponent lastActionBar = null;

        for (ResistSkill resistSkill : matchedResistances) {
            ResourceLocation resistId = resistSkill.getRegistryName();
            if (resistId == null) {
                continue;
            }
            String key = resistId.toString();

            // Check per-resistance cooldown to avoid rapid tick spam
            if (cooldownTicks > 0 && cooldowns.contains(key)) {
                long lastTick = cooldowns.getLong(key);
                if (now - lastTick < cooldownTicks) {
                    continue;
                }
            }

            ManasSkill nullificationSkill = resolveNullificationForm(resistSkill);
            boolean alreadyHasNullification = nullificationSkill != null && SkillUtils.hasSkillFully(entity, nullificationSkill);
            if (alreadyHasNullification) {
                nullifyProgress.remove(key);
                continue;
            }

            Optional<ManasSkillInstance> existingOpt = storage.getSkill(resistSkill);
            boolean alreadyUnlocked = existingOpt.isPresent() && existingOpt.get().getMastery() >= 0.0D;

            if (!alreadyUnlocked) {
                // Phase 1: Unlock the real Tensura Resistance
                if (mpCost > 0.0D && !consumeMagicules(entity, mpCost)) {
                    continue;
                }

                ManasSkillInstance resistInstance;
                int requirement = Math.max(1, resistSkill.getLearningPointRequirement());
                if (existingOpt.isEmpty()) {
                    TensuraSkillInstance learning = new TensuraSkillInstance(resistSkill);
                    learning.setMastery(-requirement);
                    learning.markDirty();
                    storage.learnSkill(learning, Component.empty());
                    resistInstance = storage.getSkill(resistSkill).orElse(learning);
                } else {
                    resistInstance = existingOpt.get();
                }

                double pointsToAdd = Math.max(1.0D, Math.ceil((double) requirement / Math.max(1, hitsToUnlock)));
                resistSkill.addLearnPoint(resistInstance, entity, 0, pointsToAdd);
                resistInstance.markDirty();
                storage.markDirty();

                cooldowns.putLong(key, now);
                adaptedAny = true;

                if (resistInstance.getMastery() >= 0.0D) {
                    // Ensure newly unlocked resistance is toggled ON
                    if (!resistInstance.isToggled()) {
                        resistInstance.setToggled(true);
                        resistInstance.onToggleOn(entity);
                        resistInstance.markDirty();
                    }
                    completedAny = true;
                    lastActionBar = Component.translatable(
                            "message.tensura_ali_addon.resistance_unlocked",
                            resistSkill.getName()
                    ).withStyle(ChatFormatting.AQUA);
                } else {
                    int pct = Math.max(1, Math.min(99, (int) Math.round(((requirement + resistInstance.getMastery()) / requirement) * 100.0D)));
                    if (entity instanceof ServerPlayer sp) {
                        int approxHits = Math.max(1, Math.min(hitsToUnlock, (int) Math.round((pct / 100.0D) * hitsToUnlock)));
                        HudStatusSyncHandler.recordAdaptationProgress(sp, resistSkill.getName().getString(), approxHits, hitsToUnlock, false);
                    }
                    lastActionBar = Component.translatable(
                            "message.tensura_ali_addon.adapting_resistance",
                            resistSkill.getName(),
                            pct
                    ).withStyle(ChatFormatting.AQUA);
                }
            } else if (canEvolveNullification && nullificationSkill != null) {
                // Phase 2: Continue adapting unlocked Resistance into Nullification
                if (mpCost > 0.0D && !consumeMagicules(entity, mpCost)) {
                    continue;
                }

                int currentHits = nullifyProgress.getInt(key) + 1;
                cooldowns.putLong(key, now);
                adaptedAny = true;

                if (currentHits >= Math.max(1, hitsToNullify)) {
                    boolean evolved = evolveResistanceToNullification(entity, resistSkill, existingOpt.get(), nullificationSkill);
                    nullifyProgress.remove(key);
                    if (evolved) {
                        completedAny = true;
                        nullificationEvolved = true;
                        MutableComponent msg = Component.translatable(
                                "message.tensura_ali_addon.nullification_evolved",
                                nullificationSkill.getName()
                        ).withStyle(ChatFormatting.GOLD);
                        lastActionBar = msg;
                        sendChat(entity, msg);
                    }
                } else {
                    nullifyProgress.putInt(key, currentHits);
                    if (entity instanceof ServerPlayer sp) {
                        HudStatusSyncHandler.recordAdaptationProgress(sp, nullificationSkill.getName().getString(), currentHits, hitsToNullify, true);
                    }
                    lastActionBar = Component.translatable(
                            "message.tensura_ali_addon.adapting_nullification",
                            nullificationSkill.getName(),
                            currentHits,
                            hitsToNullify
                    ).withStyle(ChatFormatting.GOLD);
                }
            }
        }

        if (adaptedAny) {
            tag.putLong(TAG_LAST_ADAPT_TICK, now);
            tag.put(TAG_COOLDOWNS, cooldowns);
            if (canEvolveNullification) {
                tag.put(TAG_NULLIFY_PROGRESS, nullifyProgress);
            }
            adaptorInstance.addMasteryPoint(entity);
            adaptorInstance.markDirty();
            storage.markDirty();

            if (completedAny) {
                if (isUltimate) {
                    float healPct = AliAddonConfig.ULTIMATE_HEAL_ON_COMPLETE_PERCENT.get().floatValue();
                    if (healPct > 0.0F) {
                        entity.heal(entity.getMaxHealth() * healPct);
                    }
                }
                ModNetwork.sendWheelSpin(entity, nullificationEvolved ? 4 : 2, true);
                playCompleteSound(entity);
                ChimeraGenomeEffects.onAdaptationProgress(entity, true);
            } else {
                ModNetwork.sendWheelSpin(entity, 1, false);
                playAdaptStepSound(entity);
                ChimeraGenomeEffects.onAdaptationProgress(entity, false);
            }

            if (lastActionBar != null && AliAddonConfig.SEND_PROGRESS_ACTIONBAR.get()) {
                sendActionBar(entity, lastActionBar);
            }
        }
    }

    public static boolean evolveResistanceToNullification(
            LivingEntity entity,
            ResistSkill resistSkill,
            ManasSkillInstance resistInstance,
            ManasSkill nullificationSkill
    ) {
        if (nullificationSkill == null) {
            return false;
        }
        if (SkillUtils.hasSkillFully(entity, nullificationSkill)) {
            return false;
        }

        SkillStorage storage = SkillAPI.getSkillsFrom(entity);

        // Use Tensura's native evolution first (also handles intrinsic race updates)
        if (resistInstance != null && !resistInstance.isTemporarySkill() && resistInstance.getMastery() >= 0.0D) {
            resistSkill.evolveToNullification(resistInstance, entity);
        }

        // Fallback if not yet learned or was temporary
        if (!SkillUtils.hasSkillFully(entity, nullificationSkill)) {
            TensuraSkillInstance nullInstance = new TensuraSkillInstance(nullificationSkill);
            SkillHelper.learnSkill(entity, nullInstance);
        }

        Optional<ManasSkillInstance> learnedOpt = storage.getSkill(nullificationSkill);
        if (learnedOpt.isPresent()) {
            ManasSkillInstance learned = learnedOpt.get();
            if (learned.getMastery() < 0.0D) {
                learned.setMastery(0.0D);
            }
            if (!learned.isToggled()) {
                learned.setToggled(true);
                learned.onToggleOn(entity);
            }
            learned.markDirty();
            storage.markDirty();
            return true;
        }
        return false;
    }

    public static void tryEvolveOnAwakening(LivingEntity entity) {
        if (entity == null || !entity.isAlive() || entity.isRemoved()) {
            return;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        Optional<ManasSkillInstance> uniqueOpt = storage.getSkill(ModSkills.ADAPTIVE_RESISTANCE.get());
        if (uniqueOpt.isEmpty()) {
            return;
        }
        ManasSkillInstance uniqueInstance = uniqueOpt.get();
        // Deferred to the tick after AWAKENING_EVENT so RaceHelper.awakening has finished applying
        // the post-awakening EP multiplier and any cancellation by other mods has taken effect.
        if (meetsUltimateEvolutionRequirements(entity, uniqueInstance, false)) {
            evolveToUltimate(entity, uniqueInstance);
        }
    }

    public static boolean meetsUltimateEvolutionRequirements(
            LivingEntity entity,
            ManasSkillInstance uniqueInstance,
            boolean assumeAwakened
    ) {
        if (entity == null || uniqueInstance == null) {
            return false;
        }
        boolean mastered = uniqueInstance.isMastered(entity);
        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        boolean awakened = assumeAwakened || existence.isTrueDemonLord() || existence.isTrueHero();
        boolean eitherAllowed = AliAddonConfig.UNIQUE_REQUIRE_AWAKENED_OR_MASTERED_TO_EVOLVE.get();
        boolean masteryAndAwakenOk = eitherAllowed ? (mastered || awakened) : (mastered && awakened);
        if (!masteryAndAwakenOk) {
            return false;
        }
        double minEp = AliAddonConfig.UNIQUE_EVOLVE_MIN_EP.get();
        if (minEp > 0.0D && existence.getEP() < minEp) {
            return false;
        }
        int minResists = AliAddonConfig.UNIQUE_EVOLVE_MIN_RESISTANCES.get();
        if (minResists > 0 && ResistCountEvolutionRequirement.countUnlocked(entity, false) < minResists) {
            return false;
        }
        if (!SkillUtils.isSkillMastered(entity, ModSkills.ADAPTIVE_PULSE.get())) {
            return false;
        }
        return true;
    }

    public static boolean tryManualEvolveToUltimate(LivingEntity entity, ManasSkillInstance uniqueInstance) {
        if (SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_ADAPTATION.get())) {
            sendActionBar(entity, Component.translatable("message.tensura_ali_addon.already_ultimate").withStyle(ChatFormatting.YELLOW));
            return false;
        }

        if (!meetsUltimateEvolutionRequirements(entity, uniqueInstance, false)) {
            int currentMastery = (int) Math.max(0, uniqueInstance.getMastery());
            int maxMastery = uniqueInstance.getMaxMastery();
            IExistence existence = TensuraStorages.getExistenceFrom(entity);
            boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
            double minEp = AliAddonConfig.UNIQUE_EVOLVE_MIN_EP.get();
            int minResists = AliAddonConfig.UNIQUE_EVOLVE_MIN_RESISTANCES.get();
            int currentResists = ResistCountEvolutionRequirement.countUnlocked(entity, false);

            MutableComponent msg = AliAddonConfig.UNIQUE_REQUIRE_AWAKENED_OR_MASTERED_TO_EVOLVE.get()
                    ? Component.translatable("message.tensura_ali_addon.evolve_need_either", currentMastery, maxMastery)
                    : Component.translatable("message.tensura_ali_addon.evolve_need_both", currentMastery, maxMastery);
            sendChat(entity, msg.withStyle(ChatFormatting.RED));
            if (minEp > 0.0D && existence.getEP() < minEp) {
                sendChat(entity, Component.translatable(
                        "message.tensura_ali_addon.possession_req_ep",
                        (long) existence.getEP(),
                        (long) minEp
                ).withStyle(ChatFormatting.RED));
            }
            if (minResists > 0 && currentResists < minResists) {
                sendChat(entity, Component.translatable(
                        "evolution.tensura_ali_addon.requirement.resistances",
                        currentResists,
                        minResists
                ).withStyle(ChatFormatting.RED));
            }
            if (!awakened && !AliAddonConfig.UNIQUE_REQUIRE_AWAKENED_OR_MASTERED_TO_EVOLVE.get()) {
                sendChat(entity, Component.translatable("command.tensura_ali_addon.progress.req.awakened")
                        .withStyle(ChatFormatting.RED));
            }
            if (!SkillUtils.isSkillMastered(entity, ModSkills.ADAPTIVE_PULSE.get())) {
                Optional<ManasSkillInstance> pulseOpt = SkillAPI.getSkillsFrom(entity).getSkill(ModSkills.ADAPTIVE_PULSE.get());
                int pulseCur = pulseOpt.map(i -> (int) Math.max(0.0D, i.getMastery())).orElse(0);
                int pulseMax = pulseOpt.map(ManasSkillInstance::getMaxMastery).orElse(ModSkills.ADAPTIVE_PULSE.get().getMaxMastery());
                sendChat(entity, Component.translatable(
                        "command.tensura_ali_addon.progress.req.skill_mastery",
                        ModSkills.ADAPTIVE_PULSE.get().getName(),
                        pulseCur,
                        pulseMax
                ).withStyle(ChatFormatting.RED));
            }
            return false;
        }

        return evolveToUltimate(entity, uniqueInstance);
    }

    public static boolean evolveToUltimate(LivingEntity entity, ManasSkillInstance uniqueInstance) {
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        LordOfAdaptationSkill ultimateSkill = ModSkills.LORD_OF_ADAPTATION.get();
        if (SkillUtils.hasSkillFully(entity, ultimateSkill)) {
            return false;
        }

        TensuraSkillInstance ultimateInstance = new TensuraSkillInstance(ultimateSkill);
        // Carry over any in-progress nullification counts
        if (uniqueInstance != null && uniqueInstance.getTag() != null && uniqueInstance.getTag().contains(TAG_NULLIFY_PROGRESS)) {
            ultimateInstance.getOrCreateTag().put(TAG_NULLIFY_PROGRESS, uniqueInstance.getTag().getCompound(TAG_NULLIFY_PROGRESS).copy());
        }

        boolean learned = SkillHelper.learnSkill(entity, ultimateInstance);
        if (!learned && !SkillUtils.hasSkillFully(entity, ultimateSkill)) {
            storage.learnSkill(ultimateInstance, Component.empty());
        }

        Optional<ManasSkillInstance> finalUltimate = storage.getSkill(ultimateSkill);
        if (finalUltimate.isPresent()) {
            ManasSkillInstance inst = finalUltimate.get();
            if (AliAddonConfig.AUTO_TOGGLE_ON_LEARN.get() && !inst.isToggled()) {
                inst.setToggled(true);
                inst.onToggleOn(entity);
            }
            inst.markDirty();
            // Replace Unique skill cleanly (keeps all resistances intact!)
            storage.forgetSkill(ModSkills.ADAPTIVE_RESISTANCE.get());
            storage.markDirty();

            MutableComponent announcement = Component.translatable(
                    "message.tensura_ali_addon.evolved_ultimate",
                    ultimateSkill.getName()
            ).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
            sendChat(entity, announcement);
            sendActionBar(entity, announcement);
            entity.level().playSound(
                    null,
                    entity.blockPosition(),
                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                    SoundSource.PLAYERS,
                    0.9F,
                    1.0F
            );
            return true;
        }
        return false;
    }

    public static int triggerAdaptationSurge(LivingEntity entity, ManasSkillInstance ultimateInstance) {
        double mpCost = RelicEffectHandler.getAdjustedOtherSkillMpCost(entity, AliAddonConfig.ULTIMATE_SURGE_MP_COST.get());
        if (mpCost > 0.0D && !hasEnoughMagicules(entity, mpCost)) {
            sendActionBar(entity, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost).withStyle(ChatFormatting.RED));
            return 0;
        }

        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        CompoundTag tag = ultimateInstance.getOrCreateTag();
        CompoundTag nullifyProgress = tag.getCompound(TAG_NULLIFY_PROGRESS);

        List<ResistSkill> inProgressCandidates = new ArrayList<>();
        List<ResistSkill> fallbackCandidates = new ArrayList<>();

        for (ManasSkillInstance inst : new ArrayList<>(storage.getLearnedSkills())) {
            if (inst.getMastery() < 0.0D) {
                continue;
            }
            if (!(inst.getSkill() instanceof ResistSkill resistSkill)) {
                continue;
            }
            if (resistSkill.getResistType() != ResistSkill.ResistType.RESISTANCE) {
                continue;
            }
            ManasSkill nullForm = resolveNullificationForm(resistSkill);
            if (nullForm == null || SkillUtils.hasSkillFully(entity, nullForm)) {
                continue;
            }
            ResourceLocation id = resistSkill.getRegistryName();
            if (id != null && nullifyProgress.getInt(id.toString()) > 0) {
                inProgressCandidates.add(resistSkill);
            } else {
                fallbackCandidates.add(resistSkill);
            }
        }

        // Sort in-progress candidates by highest adaptation progress first
        inProgressCandidates.sort((a, b) -> {
            int hitsA = a.getRegistryName() != null ? nullifyProgress.getInt(a.getRegistryName().toString()) : 0;
            int hitsB = b.getRegistryName() != null ? nullifyProgress.getInt(b.getRegistryName().toString()) : 0;
            return Integer.compare(hitsB, hitsA);
        });

        int maxPerCast = AliAddonConfig.ULTIMATE_SURGE_MAX_EVOLUTIONS.get();
        List<ResistSkill> targets;
        if (!inProgressCandidates.isEmpty()) {
            if (maxPerCast > 0 && inProgressCandidates.size() > maxPerCast) {
                targets = new ArrayList<>(inProgressCandidates.subList(0, maxPerCast));
            } else {
                targets = inProgressCandidates;
            }
        } else if (!fallbackCandidates.isEmpty()) {
            targets = List.of(fallbackCandidates.get(0));
        } else {
            targets = List.of();
        }

        if (targets.isEmpty()) {
            sendActionBar(entity, Component.translatable("message.tensura_ali_addon.surge_nothing").withStyle(ChatFormatting.GRAY));
            return 0;
        }

        if (mpCost > 0.0D && !consumeMagicules(entity, mpCost)) {
            sendActionBar(entity, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost).withStyle(ChatFormatting.RED));
            return 0;
        }

        int evolvedCount = 0;
        for (ResistSkill resistSkill : targets) {
            ManasSkill nullForm = resolveNullificationForm(resistSkill);
            ManasSkillInstance resistInst = storage.getSkill(resistSkill).orElse(null);
            if (evolveResistanceToNullification(entity, resistSkill, resistInst, nullForm)) {
                evolvedCount++;
                ResourceLocation id = resistSkill.getRegistryName();
                if (id != null) {
                    nullifyProgress.remove(id.toString());
                }
            }
        }

        tag.put(TAG_NULLIFY_PROGRESS, nullifyProgress);
        ultimateInstance.markDirty();
        storage.markDirty();

        if (evolvedCount > 0) {
            MutableComponent msg = Component.translatable("message.tensura_ali_addon.surge_success", evolvedCount)
                    .withStyle(ChatFormatting.GOLD);
            sendChat(entity, msg);
            sendActionBar(entity, msg);
            playCompleteSound(entity);
        }
        return evolvedCount;
    }

    public static void sendAdaptationStatus(LivingEntity entity, ManasSkillInstance adaptorInstance, boolean isUltimate) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        int unlockedResists = 0;
        int unlockedNulls = 0;
        List<Component> inProgressLines = new ArrayList<>();

        for (ManasSkillInstance inst : storage.getLearnedSkills()) {
            if (!(inst.getSkill() instanceof ResistSkill resistSkill)) {
                continue;
            }
            if (resistSkill.getResistType() == ResistSkill.ResistType.NULLIFICATION && inst.getMastery() >= 0.0D) {
                unlockedNulls++;
            } else if (resistSkill.getResistType() == ResistSkill.ResistType.RESISTANCE) {
                if (inst.getMastery() >= 0.0D) {
                    unlockedResists++;
                } else {
                    int req = Math.max(1, resistSkill.getLearningPointRequirement());
                    int pct = Math.max(0, Math.min(99, (int) Math.round(((req + inst.getMastery()) / req) * 100.0D)));
                    inProgressLines.add(Component.literal(" - ")
                            .append(resistSkill.getName())
                            .append(Component.literal(" (" + pct + "%)"))
                            .withStyle(ChatFormatting.AQUA));
                }
            }
        }

        CompoundTag tag = adaptorInstance.getTag();
        if (isUltimate && tag != null && tag.contains(TAG_NULLIFY_PROGRESS)) {
            CompoundTag nullifyProgress = tag.getCompound(TAG_NULLIFY_PROGRESS);
            int targetHits = RelicEffectHandler.getAdjustedAdaptationHits(entity, AliAddonConfig.ULTIMATE_HITS_TO_EVOLVE_NULLIFICATION.get());
            Registrar<ManasSkill> registry = SkillAPI.getSkillRegistry();
            for (String key : nullifyProgress.getAllKeys()) {
                int hits = nullifyProgress.getInt(key);
                if (hits <= 0) {
                    continue;
                }
                ResourceLocation id = ResourceLocation.tryParse(key);
                ManasSkill skill = id != null ? registry.get(id) : null;
                if (skill instanceof ResistSkill resistSkill) {
                    ManasSkill nullForm = resolveNullificationForm(resistSkill);
                    if (nullForm != null && !SkillUtils.hasSkillFully(entity, nullForm)) {
                        inProgressLines.add(Component.literal(" - ")
                                .append(nullForm.getName())
                                .append(Component.literal(" (" + hits + "/" + targetHits + ")"))
                                .withStyle(ChatFormatting.GOLD));
                    }
                }
            }
        }

        player.sendSystemMessage(Component.translatable(
                "message.tensura_ali_addon.status_header",
                adaptorInstance.getSkill().getName(),
                unlockedResists,
                unlockedNulls
        ).withStyle(isUltimate ? ChatFormatting.GOLD : ChatFormatting.AQUA));

        if (!isUltimate) {
            player.sendSystemMessage(Component.translatable(
                    "message.tensura_ali_addon.status_mastery",
                    (int) Math.max(0, adaptorInstance.getMastery()),
                    adaptorInstance.getMaxMastery()
            ).withStyle(ChatFormatting.GRAY));
        }

        if (inProgressLines.isEmpty()) {
            player.sendSystemMessage(Component.translatable("message.tensura_ali_addon.status_none")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            for (Component line : inProgressLines) {
                player.sendSystemMessage(line);
            }
        }
    }

    public static ManasSkill resolveNullificationForm(ResistSkill resistSkill) {
        if (resistSkill == null) {
            return null;
        }
        Map<ManasSkill, ManasSkill> map = getVanillaNullificationMap();
        ManasSkill mapped = map.get(resistSkill);
        if (mapped != null) {
            return mapped;
        }
        return ADDON_NULLIFICATION_CACHE.computeIfAbsent(resistSkill, skill -> {
            initReflection();
            Method method = getNullificationFormMethod;
            if (method != null) {
                try {
                    Object result = method.invoke(skill);
                    if (result instanceof ManasSkill manasSkill) {
                        return Optional.of(manasSkill);
                    }
                } catch (Exception e) {
                    TensuraAliAddon.LOGGER.debug("Addon ResistSkill {} has no nullification form", skill.getRegistryName(), e);
                }
            }
            return Optional.empty();
        }).orElse(null);
    }

    @SuppressWarnings("unchecked")
    private static List<Holder<MobEffect>> invokeGetImmuneEffects(ResistSkill resistSkill, ManasSkillInstance instance, LivingEntity entity) {
        initReflection();
        Method method = getImmuneEffectsMethod;
        if (method == null) {
            return List.of();
        }
        try {
            Object result = method.invoke(resistSkill, instance, entity);
            if (result instanceof List<?> list) {
                return (List<Holder<MobEffect>>) list;
            }
        } catch (Exception e) {
            TensuraAliAddon.LOGGER.debug("Failed to invoke ResistSkill#getImmuneEffects for {}", resistSkill.getRegistryName(), e);
        }
        return List.of();
    }

    private static synchronized void initReflection() {
        if (reflectionInitialized) {
            return;
        }
        try {
            Method nullForm = ResistSkill.class.getDeclaredMethod("getNullificationForm");
            nullForm.setAccessible(true);
            getNullificationFormMethod = nullForm;
        } catch (ReflectiveOperationException e) {
            TensuraAliAddon.LOGGER.warn("Could not access ResistSkill#getNullificationForm reflectively: {}", e.getMessage());
        }
        try {
            Method immuneEff = ResistSkill.class.getDeclaredMethod("getImmuneEffects", ManasSkillInstance.class, LivingEntity.class);
            immuneEff.setAccessible(true);
            getImmuneEffectsMethod = immuneEff;
        } catch (ReflectiveOperationException e) {
            TensuraAliAddon.LOGGER.warn("Could not access ResistSkill#getImmuneEffects reflectively: {}", e.getMessage());
        }
        reflectionInitialized = true;
    }

    private static Map<ManasSkill, ManasSkill> getVanillaNullificationMap() {
        if (vanillaNullificationMap != null) {
            return vanillaNullificationMap;
        }
        Map<ManasSkill, ManasSkill> map = new HashMap<>();
        putIfPresent(map, ResistanceSkills.ABNORMAL_CONDITION_RESISTANCE.get(), ResistanceSkills.ABNORMAL_CONDITION_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.COLD_RESISTANCE.get(), ResistanceSkills.COLD_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.CORROSION_RESISTANCE.get(), ResistanceSkills.CORROSION_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.DARKNESS_ATTACK_RESISTANCE.get(), ResistanceSkills.DARKNESS_ATTACK_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.EARTH_ATTACK_RESISTANCE.get(), ResistanceSkills.EARTH_ATTACK_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.ELECTRICITY_RESISTANCE.get(), ResistanceSkills.ELECTRICITY_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.FLAME_ATTACK_RESISTANCE.get(), ResistanceSkills.FLAME_ATTACK_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.GRAVITY_ATTACK_RESISTANCE.get(), ResistanceSkills.GRAVITY_ATTACK_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.HEAT_RESISTANCE.get(), ResistanceSkills.HEAT_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.HOLY_ATTACK_RESISTANCE.get(), ResistanceSkills.HOLY_ATTACK_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.LIGHT_ATTACK_RESISTANCE.get(), ResistanceSkills.LIGHT_ATTACK_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.MAGIC_RESISTANCE.get(), ResistanceSkills.MAGIC_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.PAIN_RESISTANCE.get(), ResistanceSkills.PAIN_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.PARALYSIS_RESISTANCE.get(), ResistanceSkills.PARALYSIS_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.PHYSICAL_ATTACK_RESISTANCE.get(), ResistanceSkills.PHYSICAL_ATTACK_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.PIERCE_RESISTANCE.get(), ResistanceSkills.PIERCE_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.POISON_RESISTANCE.get(), ResistanceSkills.POISON_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.SPATIAL_ATTACK_RESISTANCE.get(), ResistanceSkills.SPATIAL_ATTACK_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.SPIRITUAL_ATTACK_RESISTANCE.get(), ResistanceSkills.SPIRITUAL_ATTACK_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.THERMAL_FLUCTUATION_RESISTANCE.get(), ResistanceSkills.THERMAL_FLUCTUATION_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.WATER_ATTACK_RESISTANCE.get(), ResistanceSkills.WATER_ATTACK_NULLIFICATION.get());
        putIfPresent(map, ResistanceSkills.WIND_ATTACK_RESISTANCE.get(), ResistanceSkills.WIND_ATTACK_NULLIFICATION.get());
        vanillaNullificationMap = map;
        return map;
    }

    private static void putIfPresent(Map<ManasSkill, ManasSkill> map, ManasSkill resist, ManasSkill nullification) {
        if (resist != null && nullification != null) {
            map.put(resist, nullification);
        }
    }

    private static boolean hasEnoughMagicules(LivingEntity entity, double cost) {
        if (cost <= 0.0D || (entity instanceof Player p && p.isCreative())) {
            return true;
        }
        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        return existence.getMagicule() >= cost;
    }

    private static boolean consumeMagicules(LivingEntity entity, double cost) {
        if (cost <= 0.0D || (entity instanceof Player p && p.isCreative())) {
            return true;
        }
        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        if (existence.getMagicule() < cost) {
            return false;
        }
        existence.setMagicule(Math.max(0.0D, existence.getMagicule() - cost));
        existence.markDirty();
        return true;
    }

    private static void playAdaptStepSound(LivingEntity entity) {
        entity.level().playSound(
                null,
                entity.blockPosition(),
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS,
                0.7F,
                1.25F
        );
    }

    private static void playCompleteSound(LivingEntity entity) {
        entity.level().playSound(
                null,
                entity.blockPosition(),
                SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS,
                0.75F,
                1.15F
        );
    }

    private static void sendActionBar(LivingEntity entity, Component message) {
        if (entity instanceof ServerPlayer player) {
            player.displayClientMessage(message, true);
        }
    }

    private static void sendChat(LivingEntity entity, Component message) {
        if (entity instanceof ServerPlayer player) {
            player.sendSystemMessage(message);
        }
    }
}
