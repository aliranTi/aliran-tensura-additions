package com.ali.tensuraaliaddon.skill.possession;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.ali.tensuraaliaddon.relic.RelicEffectHandler;
import dev.architectury.event.EventResult;
import dev.architectury.registry.registries.Registrar;
import io.github.manasmods.manascore.network.api.util.Changeable;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.TensuraSkill;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.ability.skill.intrinsic.PossessionSkill;
import io.github.manasmods.tensura.ability.skill.resist.ResistSkill;
import io.github.manasmods.tensura.ability.subclass.ICloning;
import io.github.manasmods.tensura.damage.TensuraDamageSource;
import io.github.manasmods.tensura.damage.TensuraDamageTypes;
import io.github.manasmods.tensura.data.TensuraEntityTags;
import io.github.manasmods.tensura.data.TensuraSkillTags;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.event.TensuraEntityEvents;
import io.github.manasmods.tensura.event.TensuraSkillEvents;
import io.github.manasmods.tensura.particle.TensuraParticleHelper;
import io.github.manasmods.tensura.particle.TensuraParticleUtils;
import io.github.manasmods.tensura.race.RaceUtils;
import io.github.manasmods.tensura.race.TensuraRace;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.effect.TensuraMobEffects;
import io.github.manasmods.tensura.registry.entity.HumanEntityTypes;
import io.github.manasmods.tensura.registry.magic.AspectualMagics;
import io.github.manasmods.tensura.registry.skill.IntrinsicSkills;
import io.github.manasmods.tensura.registry.skill.ResistanceSkills;
import io.github.manasmods.tensura.registry.sound.TensuraSoundEvents;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.AttributeHelper;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PossessionEvolutionHelper {
    public static final String TAG_ORIGINAL_BODY = "OriginalBody";
    private static final String TAG_ABSORBED_SKILLS_COUNT = "AliAbsorbedSkillsCount";
    private static final int PERIODIC_CHECK_INTERVAL_TICKS = 40;
    private static final Set<UUID> PENDING_CHECKS = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> IN_EVOLUTION = ConcurrentHashMap.newKeySet();
    private static final Map<List<String>, List<ManasSkill>> CONFIGURED_SKILL_CACHE = new ConcurrentHashMap<>();

    // CloneEntity implements SmartBrainOwner (not on compileOnly classpath), so calls use cached volatile reflection
    private static volatile boolean cloneReflectionReady = false;
    private static volatile Method cloneGetLifeMethod;
    private static volatile Method cloneSetLifeMethod;
    private static volatile Method cloneIsOwnedByMethod;
    private static volatile Method cloneCopyInventoryMethod;
    private static volatile Method cloneResetOwnerMethod;
    private static volatile Method cloneCopyEffectsMethod;

    private PossessionEvolutionHelper() {
    }

    public static void registerEvents(IEventBus forgeBus) {
        // Trigger when Possession, Absorb & Dissolve, or Usurping Possession reaches mastery
        SkillEvents.SKILL_MASTERY.register((instance, entity, newMastery) -> {
            if (entity instanceof ServerPlayer player && !player.level().isClientSide() && instance != null) {
                ManasSkill skill = instance.getSkill();
                if ((skill.equals(IntrinsicSkills.POSSESSION.get())
                        || skill.equals(IntrinsicSkills.ABSORB_DISSOLVE.get())
                        || skill.equals(ModSkills.USURPING_POSSESSION.get()))
                        && newMastery != null
                        && newMastery.get() != null
                        && newMastery.get() >= instance.getMaxMastery()) {
                    scheduleEvolutionCheck(player);
                }
            }
            return EventResult.pass();
        });

        // Trigger when any skill is unlocked (covers Possession, Absorb & Dissolve, Usurping Possession, and configurable Extra/mob skills)
        SkillEvents.UNLOCK_SKILL.register((instance, entity, message) -> {
            if (entity instanceof ServerPlayer player && !player.level().isClientSide() && instance != null) {
                scheduleEvolutionCheck(player);
            }
            return EventResult.pass();
        });

        // Automatically evolve Usurping Possession -> Lord of Possession upon Awakening as True Demon Lord / True Hero
        TensuraEntityEvents.AWAKENING_EVENT.register((entity, canAwaken) -> {
            if (entity instanceof ServerPlayer player && !player.level().isClientSide()) {
                scheduleEvolutionCheck(player);
            }
            return EventResult.pass();
        });

        // Safety net: catches skill grants/mastery/awakening edits done via commands or external mods
        forgeBus.addListener(PossessionEvolutionHelper::onPlayerTick);
        forgeBus.addListener(PossessionEvolutionHelper::onPlayerLoggedOut);
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() != null) {
            PENDING_CHECKS.remove(event.getEntity().getUUID());
            IN_EVOLUTION.remove(event.getEntity().getUUID());
        }
    }

    public static int getAbsorbedSkillsCount(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        Optional<ManasSkillInstance> uniqueOpt = SkillAPI.getSkillsFrom(entity).getSkill(ModSkills.USURPING_POSSESSION.get());
        if (uniqueOpt.isEmpty() || uniqueOpt.get().getTag() == null) {
            return 0;
        }
        return uniqueOpt.get().getTag().getInt(TAG_ABSORBED_SKILLS_COUNT);
    }

    public static void setAbsorbedSkillsCount(LivingEntity entity, int count) {
        if (entity == null) {
            return;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        storage.getSkill(ModSkills.USURPING_POSSESSION.get()).ifPresent(inst -> {
            inst.getOrCreateTag().putInt(TAG_ABSORBED_SKILLS_COUNT, Math.max(0, count));
            inst.markDirty();
            storage.markDirty();
        });
    }

    public static double getEffectiveEp(LivingEntity entity) {
        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        return Math.max(existence.getEP(), EnergyHelper.getMaxEP(entity));
    }

    public static List<ManasSkill> resolveConfiguredSkills(List<? extends String> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return List.of();
        }
        List<String> key = List.copyOf(skillIds);
        List<ManasSkill> cached = CONFIGURED_SKILL_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        List<ManasSkill> resolved = new ArrayList<>(key.size());
        Registrar<ManasSkill> registry = SkillAPI.getSkillRegistry();
        for (String rawId : key) {
            if (rawId == null || rawId.isBlank()) {
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(rawId.trim());
            if (id == null) {
                continue;
            }
            ManasSkill skill = registry.get(id);
            if (skill != null) {
                resolved.add(skill);
            }
        }
        List<ManasSkill> immutable = List.copyOf(resolved);
        if (CONFIGURED_SKILL_CACHE.size() > 32) {
            CONFIGURED_SKILL_CACHE.clear();
        }
        CONFIGURED_SKILL_CACHE.put(key, immutable);
        return immutable;
    }

    private static boolean hasAllRequiredSkills(LivingEntity entity, List<? extends String> skillIds) {
        for (ManasSkill required : resolveConfiguredSkills(skillIds)) {
            if (!SkillUtils.hasSkillFully(entity, required)) {
                return false;
            }
        }
        return true;
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        boolean pending = PENDING_CHECKS.remove(player.getUUID());
        if (!pending && (player.tickCount % PERIODIC_CHECK_INTERVAL_TICKS) != 0) {
            return;
        }
        checkAndEvolve(player);
    }

    private static void scheduleEvolutionCheck(ServerPlayer player) {
        if (player != null) {
            PENDING_CHECKS.add(player.getUUID());
        }
    }

    private static void checkAndEvolve(LivingEntity entity) {
        if (entity == null || !entity.isAlive() || entity.isRemoved()) {
            return;
        }
        if (meetsUniqueRequirements(entity)) {
            tryAcquireUsurpingPossession(entity);
        }
        if (meetsUltimateRequirements(entity)) {
            tryAcquireLordOfPossession(entity);
        }
    }

    /**
     * Unique pre-evolution (Usurping Possession) requirements:
     * - Intrinsic Possession MASTERED
     * - Absorb and Dissolve MASTERED (or UNLOCKED if configured)
     * - Demon Lord Seed / Hero Egg (or already True Demon Lord / True Hero) if configured
     * - Minimum EP (default 200,000)
     * - Configured Extra / mob skills unlocked (default: Sage, Paralysing Breath, Poisonous Breath)
     */
    public static boolean meetsUniqueRequirements(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        if (SkillUtils.hasSkillFully(entity, ModSkills.USURPING_POSSESSION.get())
                || SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_POSSESSION.get())) {
            return false;
        }
        if (!SkillUtils.isSkillMastered(entity, IntrinsicSkills.POSSESSION.get())) {
            return false;
        }

        boolean requireAbsorbMastered = !AliAddonConfig.SPEC.isLoaded()
                || AliAddonConfig.USURPING_POSSESSION_REQUIRE_ABSORB_MASTERED.get();
        boolean hasAbsorb = requireAbsorbMastered
                ? SkillUtils.isSkillMastered(entity, IntrinsicSkills.ABSORB_DISSOLVE.get())
                : SkillUtils.hasSkillFully(entity, IntrinsicSkills.ABSORB_DISSOLVE.get());
        if (!hasAbsorb) {
            return false;
        }

        if (AliAddonConfig.SPEC.isLoaded()) {
            IExistence existence = TensuraStorages.getExistenceFrom(entity);
            if (AliAddonConfig.USURPING_POSSESSION_REQUIRE_SEED_OR_EGG.get()) {
                boolean hasSeedOrEgg = existence.isDemonLordSeed()
                        || existence.isHeroEgg()
                        || existence.isTrueDemonLord()
                        || existence.isTrueHero();
                if (!hasSeedOrEgg) {
                    return false;
                }
            }

            double minEp = AliAddonConfig.USURPING_POSSESSION_MIN_EP.get();
            if (minEp > 0.0D && getEffectiveEp(entity) < minEp) {
                return false;
            }

            if (!hasAllRequiredSkills(entity, AliAddonConfig.USURPING_POSSESSION_REQUIRED_SKILLS.get())) {
                return false;
            }
        }

        return true;
    }

    /**
     * Ultimate (Lord of Possession) requirements:
     * - Unique Usurping Possession MASTERED (or UNLOCKED if configured)
     * - Awakened as True Demon Lord or True Hero
     * - Minimum EP (default 1,000,000)
     * - Minimum skills permanently absorbed with Usurping Possession (default 10)
     * - Configured Extra skills unlocked (default: Body Double)
     */
    public static boolean meetsUltimateRequirements(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        if (SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_POSSESSION.get())) {
            return false;
        }

        boolean requireMastered = !AliAddonConfig.SPEC.isLoaded()
                || AliAddonConfig.POSSESSION_EVO_REQUIRE_UNIQUE_MASTERED.get();
        boolean hasUnique = requireMastered
                ? SkillUtils.isSkillMastered(entity, ModSkills.USURPING_POSSESSION.get())
                : SkillUtils.hasSkillFully(entity, ModSkills.USURPING_POSSESSION.get());
        if (!hasUnique) {
            return false;
        }

        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        if (!existence.isTrueDemonLord() && !existence.isTrueHero()) {
            return false;
        }

        if (AliAddonConfig.SPEC.isLoaded()) {
            double minEp = AliAddonConfig.POSSESSION_EVO_MIN_EP.get();
            if (minEp > 0.0D && getEffectiveEp(entity) < minEp) {
                return false;
            }

            int minAbsorbed = AliAddonConfig.POSSESSION_EVO_MIN_ABSORBED_SKILLS.get();
            if (minAbsorbed > 0 && getAbsorbedSkillsCount(entity) < minAbsorbed) {
                return false;
            }

            if (!hasAllRequiredSkills(entity, AliAddonConfig.POSSESSION_EVO_REQUIRED_SKILLS.get())) {
                return false;
            }
        }

        return true;
    }

    public static boolean tryAcquireUsurpingPossession(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return false;
        }
        UUID uuid = entity.getUUID();
        if (!IN_EVOLUTION.add(uuid)) {
            return false;
        }
        try {
            if (!meetsUniqueRequirements(entity)) {
                return false;
            }

            SkillStorage storage = SkillAPI.getSkillsFrom(entity);
            UsurpingPossessionSkill uniqueSkill = ModSkills.USURPING_POSSESSION.get();
            Optional<ManasSkillInstance> basePossessionOpt = storage.getSkill(IntrinsicSkills.POSSESSION.get());

            TensuraSkillInstance uniqueInstance = new TensuraSkillInstance(uniqueSkill);
            uniqueInstance.setMastery(0.0D);

            if (basePossessionOpt.isPresent()) {
                CompoundTag baseTag = basePossessionOpt.get().getTag();
                if (baseTag != null && baseTag.hasUUID(TAG_ORIGINAL_BODY)) {
                    uniqueInstance.getOrCreateTag().putUUID(TAG_ORIGINAL_BODY, baseTag.getUUID(TAG_ORIGINAL_BODY));
                }
            }

            boolean learned = SkillHelper.learnSkill(entity, uniqueInstance, -1, Component.empty());
            if (!learned && !SkillUtils.hasSkillFully(entity, uniqueSkill)) {
                storage.learnSkill(uniqueInstance, Component.empty());
            }

            Optional<ManasSkillInstance> finalUnique = storage.getSkill(uniqueSkill);
            if (finalUnique.isEmpty()) {
                return false;
            }

            ManasSkillInstance inst = finalUnique.get();
            if (inst.getMastery() < 0.0D) {
                inst.setMastery(0.0D);
            }
            inst.markDirty();

            syncFromBasePossessionOnUniqueLearn(entity, inst);

            MutableComponent announcement = Component.translatable(
                    "message.tensura_ali_addon.usurping_possession_evolved",
                    uniqueSkill.getName()
            ).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD);
            sendChat(entity, announcement);
            sendActionBar(entity, announcement);

            entity.level().playSound(
                    null,
                    entity.blockPosition(),
                    SoundEvents.PLAYER_LEVELUP,
                    SoundSource.PLAYERS,
                    0.9F,
                    1.1F
            );
            return true;
        } finally {
            IN_EVOLUTION.remove(uuid);
        }
    }

    public static boolean tryManualEvolveToUltimate(Player player, ManasSkillInstance uniqueInstance) {
        if (SkillUtils.hasSkillFully(player, ModSkills.LORD_OF_POSSESSION.get())) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.already_possession_ultimate")
                    .withStyle(ChatFormatting.YELLOW));
            return false;
        }

        if (meetsUltimateRequirements(player)) {
            return tryAcquireLordOfPossession(player);
        }

        IExistence existence = TensuraStorages.getExistenceFrom(player);
        boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
        boolean requireMastered = AliAddonConfig.POSSESSION_EVO_REQUIRE_UNIQUE_MASTERED.get();
        boolean mastered = uniqueInstance.isMastered(player);
        double minEp = AliAddonConfig.POSSESSION_EVO_MIN_EP.get();
        double currentEp = getEffectiveEp(player);
        int minAbsorbed = AliAddonConfig.POSSESSION_EVO_MIN_ABSORBED_SKILLS.get();
        int currentAbsorbed = getAbsorbedSkillsCount(player);
        List<ManasSkill> reqSkills = resolveConfiguredSkills(AliAddonConfig.POSSESSION_EVO_REQUIRED_SKILLS.get());

        sendChat(player, Component.translatable("message.tensura_ali_addon.possession_checklist_header")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));

        sendChecklistLine(player, awakened,
                Component.translatable("message.tensura_ali_addon.possession_req_awakened"));

        if (requireMastered) {
            sendChecklistLine(player, mastered,
                    Component.translatable("message.tensura_ali_addon.possession_req_mastery",
                            (int) Math.max(0, uniqueInstance.getMastery()),
                            uniqueInstance.getMaxMastery()));
        }
        if (minEp > 0.0D) {
            sendChecklistLine(player, currentEp >= minEp,
                    Component.translatable("message.tensura_ali_addon.possession_req_ep",
                            (long) currentEp, (long) minEp));
        }
        if (minAbsorbed > 0) {
            sendChecklistLine(player, currentAbsorbed >= minAbsorbed,
                    Component.translatable("message.tensura_ali_addon.possession_req_absorbed",
                            currentAbsorbed, minAbsorbed));
        }
        for (ManasSkill reqSkill : reqSkills) {
            sendChecklistLine(player, SkillUtils.hasSkillFully(player, reqSkill),
                    Component.translatable("message.tensura_ali_addon.possession_req_skill", reqSkill.getName()));
        }

        return false;
    }

    private static void sendChecklistLine(Player player, boolean done, MutableComponent label) {
        MutableComponent prefix = Component.literal(done ? " [✔] " : " [✘] ")
                .withStyle(done ? ChatFormatting.GREEN : ChatFormatting.RED);
        sendChat(player, prefix.append(label.withStyle(done ? ChatFormatting.GREEN : ChatFormatting.GRAY)));
    }

    public static boolean tryAcquireLordOfPossession(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return false;
        }
        UUID uuid = entity.getUUID();
        if (!IN_EVOLUTION.add(uuid)) {
            return false;
        }
        try {
            if (!meetsUltimateRequirements(entity)) {
                return false;
            }

            SkillStorage storage = SkillAPI.getSkillsFrom(entity);
            LordOfPossessionSkill ultimateSkill = ModSkills.LORD_OF_POSSESSION.get();

            TensuraSkillInstance ultimateInstance = new TensuraSkillInstance(ultimateSkill);
            ultimateInstance.setMastery(0.0D);

            copyOriginalBodyUuid(storage.getSkill(ModSkills.USURPING_POSSESSION.get()), ultimateInstance);
            copyOriginalBodyUuid(storage.getSkill(IntrinsicSkills.POSSESSION.get()), ultimateInstance);

            boolean learned = SkillHelper.learnSkill(entity, ultimateInstance, -1, Component.empty());
            if (!learned && !SkillUtils.hasSkillFully(entity, ultimateSkill)) {
                storage.learnSkill(ultimateInstance, Component.empty());
            }

            Optional<ManasSkillInstance> finalUltimate = storage.getSkill(ultimateSkill);
            if (finalUltimate.isEmpty()) {
                return false;
            }

            ManasSkillInstance inst = finalUltimate.get();
            if (inst.getMastery() < 0.0D) {
                inst.setMastery(0.0D);
            }
            inst.markDirty();

            syncFromPreEvolutionOnUltimateLearn(entity, inst);

            MutableComponent announcement = Component.translatable(
                    "message.tensura_ali_addon.possession_evolved",
                    ultimateSkill.getName()
            ).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
            sendChat(entity, announcement);
            sendActionBar(entity, announcement);

            entity.level().playSound(
                    null,
                    entity.blockPosition(),
                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                    SoundSource.PLAYERS,
                    0.95F,
                    1.0F
            );
            return true;
        } finally {
            IN_EVOLUTION.remove(uuid);
        }
    }

    public static void syncFromBasePossessionOnUniqueLearn(LivingEntity entity, ManasSkillInstance uniqueInstance) {
        if (entity == null || uniqueInstance == null) {
            return;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        Optional<ManasSkillInstance> baseOpt = storage.getSkill(IntrinsicSkills.POSSESSION.get());
        if (baseOpt.isEmpty()) {
            return;
        }
        copyOriginalBodyUuid(baseOpt, uniqueInstance);
        if (AliAddonConfig.SPEC.isLoaded() && AliAddonConfig.USURPING_POSSESSION_REPLACE_BASE.get()) {
            storage.forgetSkill(IntrinsicSkills.POSSESSION.get());
            storage.markDirty();
        }
    }

    public static void syncFromPreEvolutionOnUltimateLearn(LivingEntity entity, ManasSkillInstance ultimateInstance) {
        if (entity == null || ultimateInstance == null) {
            return;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        Optional<ManasSkillInstance> uniqueOpt = storage.getSkill(ModSkills.USURPING_POSSESSION.get());
        Optional<ManasSkillInstance> baseOpt = storage.getSkill(IntrinsicSkills.POSSESSION.get());

        copyOriginalBodyUuid(uniqueOpt, ultimateInstance);
        copyOriginalBodyUuid(baseOpt, ultimateInstance);

        if (AliAddonConfig.SPEC.isLoaded() && AliAddonConfig.POSSESSION_EVO_REPLACE_BASE_SKILL.get()) {
            if (uniqueOpt.isPresent()) {
                storage.forgetSkill(ModSkills.USURPING_POSSESSION.get());
            }
            if (baseOpt.isPresent()) {
                storage.forgetSkill(IntrinsicSkills.POSSESSION.get());
            }
            storage.markDirty();
        }
    }

    private static void copyOriginalBodyUuid(Optional<ManasSkillInstance> fromOpt, ManasSkillInstance toInstance) {
        if (fromOpt.isEmpty() || toInstance == null) {
            return;
        }
        CompoundTag fromTag = fromOpt.get().getTag();
        if (fromTag != null && fromTag.hasUUID(TAG_ORIGINAL_BODY)
                && !toInstance.getOrCreateTag().hasUUID(TAG_ORIGINAL_BODY)) {
            toInstance.getOrCreateTag().putUUID(TAG_ORIGINAL_BODY, fromTag.getUUID(TAG_ORIGINAL_BODY));
            toInstance.markDirty();
        }
    }

    public static boolean hasEnoughMagiculesForTarget(Player player, IExistence existence, LivingEntity target, boolean isUltimate) {
        boolean isOwnedClone = isOwnedCloneEntity(target, player);
        double baseMpCost = isOwnedClone
                ? 0.0D
                : (isUltimate ? AliAddonConfig.POSSESSION_EVO_MP_COST.get() : AliAddonConfig.USURPING_POSSESSION_MP_COST.get());
        double mpCost = isOwnedClone ? 0.0D : RelicEffectHandler.getAdjustedPossessionMpCost(player, baseMpCost);
        if (mpCost > 0.0D && !player.isCreative() && existence.getMagicule() < mpCost) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost)
                    .withStyle(ChatFormatting.RED));
            return false;
        }
        return true;
    }

    public static void handleCloneTick(ManasSkill skill, Object cloneObj, LivingEntity owner) {
        if (cloneObj == null || owner == null) {
            return;
        }
        int despawnSeconds = 0;
        if (AliAddonConfig.SPEC.isLoaded()) {
            despawnSeconds = skill.equals(ModSkills.USURPING_POSSESSION.get())
                    ? AliAddonConfig.USURPING_POSSESSION_BODY_DESPAWN_SECONDS.get()
                    : AliAddonConfig.POSSESSION_EVO_BODY_DESPAWN_SECONDS.get();
        }
        if (despawnSeconds <= 0) {
            // Permanent body: negative life prevents CloneEntity from ever counting down to removal
            if (invokeCloneGetLife(cloneObj) >= 0) {
                invokeCloneSetLife(cloneObj, -1);
            }
            return;
        }

        if (invokeCloneGetLife(cloneObj) > 0) {
            return;
        }
        int despawnTicks = despawnSeconds * 20;

        Optional<ManasSkillInstance> skillOpt = SkillAPI.getSkillsFrom(owner).getSkill(skill);
        if (skillOpt.isEmpty()) {
            invokeCloneSetLife(cloneObj, despawnTicks);
            return;
        }

        CompoundTag tag = skillOpt.get().getOrCreateTag();
        UUID cloneUuid = cloneObj instanceof LivingEntity living ? living.getUUID() : null;
        if (tag.hasUUID(TAG_ORIGINAL_BODY) && !Objects.equals(tag.getUUID(TAG_ORIGINAL_BODY), cloneUuid)) {
            invokeCloneSetLife(cloneObj, despawnTicks);
        }
    }

    /**
     * Checks whether an entity owns any unlocked Possession skill or magic
     * (Tensura Intrinsic Possession, Aspectual Possession Magic, Usurping Possession, or Lord of Possession).
     */
    public static boolean hasAnyPossessionSkill(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        return SkillUtils.hasSkillFully(entity, IntrinsicSkills.POSSESSION.get())
                || SkillUtils.hasSkillFully(entity, AspectualMagics.POSSESSION.get())
                || SkillUtils.hasSkillFully(entity, ModSkills.USURPING_POSSESSION.get())
                || SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_POSSESSION.get());
    }

    /**
     * Unique (Usurping Possession) eligibility check with optional player feedback on failure.
     * Follows Tensura's Possession rules (including 2-of-3 HP/SHP/EP checks on players) and verifies
     * that a target player owns a Possession skill when configured.
     */
    public static boolean canPossessUnique(LivingEntity target, Player player, ManasSkill skill) {
        return canPossessUnique(target, player, skill, false);
    }

    public static boolean canPossessUnique(LivingEntity target, Player player, ManasSkill skill, boolean notifyOnFail) {
        if (target == null || player == null || !target.isAlive() || target == player) {
            return false;
        }
        if (isOwnedCloneEntity(target, player)) {
            return true;
        }
        if (target instanceof Player targetPlayer) {
            return checkPlayerPossessionEligibility(targetPlayer, player, false, notifyOnFail);
        }

        // Usurper's Seal removes the HP/SHP weakening requirement; Crown of Gateways gives a milder threshold boost
        boolean sealEquipped = RelicEffectHandler.hasUsurperSeal(player);
        double crownBonus = RelicEffectHandler.getCrownPossessionThresholdBonus(player);
        double hpMult = sealEquipped ? 1.01D : Math.min(1.0D, PossessionSkill.CONFIG.hpMultiplier + crownBonus);
        double shpMult = sealEquipped ? 1.01D : Math.min(1.0D, PossessionSkill.CONFIG.shpMultiplier + crownBonus);
        boolean allowed = PossessionSkill.canPossess(
                target,
                player,
                skill,
                PossessionSkill.CONFIG.resistanceMultiplier,
                hpMult,
                shpMult,
                PossessionSkill.CONFIG.epMultiplier,
                true
        );
        if (!allowed && notifyOnFail) {
            player.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
        }
        return allowed;
    }

    /**
     * Ultimate (Lord of Possession) expanded eligibility check:
     * - Bypasses Tensura's NO_POSSESSION (bosses, Warden, Hinata, Shizu, Gazel, etc.)
     *   and SPIRITUAL entity tags (Daemons, Spirits, Elementals, etc.).
     * - Still safely blocks inanimate/non-living dummies (except Bone Golem), invulnerable entities,
     *   bat-swarm/disembodied spiritual forms, and Spectator players.
     * - On Player targets, checks whether the target owns a Possession skill (if configured) and
     *   enforces Tensura's 2-of-3 PvP threshold rules (1-of-3 with Usurper's Seal).
     * - Always permits returning to your own owned CloneEntity (original body).
     */
    public static boolean canPossessUltimate(LivingEntity target, Player player) {
        return canPossessUltimate(target, player, false);
    }

    public static boolean canPossessUltimate(LivingEntity target, Player player, boolean notifyOnFail) {
        if (target == null || player == null || !target.isAlive() || target == player) {
            return false;
        }

        if (isOwnedCloneEntity(target, player)) {
            return true;
        }

        if (target instanceof Player targetPlayer) {
            return checkPlayerPossessionEligibility(targetPlayer, player, true, notifyOnFail);
        }

        boolean isBoneGolem = target.getType().equals(HumanEntityTypes.BONE_GOLEM.get());
        if (!isBoneGolem && target.getType().is(TensuraEntityTags.NON_LIVING)) {
            if (notifyOnFail) {
                player.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
            }
            return false;
        }

        if (target.hasEffect(TensuraMobEffects.getReference(TensuraMobEffects.BATS_MODE))) {
            if (notifyOnFail) {
                player.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
            }
            return false;
        }

        IExistence targetExistence = TensuraStorages.getExistenceFrom(target);
        if (targetExistence.isSpiritualForm()) {
            if (notifyOnFail) {
                player.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
            }
            return false;
        }

        if (player.isCreative()) {
            return true;
        }

        if (target.isInvulnerable()) {
            if (notifyOnFail) {
                player.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
            }
            return false;
        }

        if (isBoneGolem) {
            double playerMaxEnergy = player.getAttributeValue(TensuraAttributes.MAX_AURA)
                    + player.getAttributeValue(TensuraAttributes.MAX_MAGICULE);
            boolean ok = EnergyHelper.getBaseMaxEP(target) <= playerMaxEnergy;
            if (!ok && notifyOnFail) {
                player.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
            }
            return ok;
        }

        double resistancePenalty = 1.0D;
        if (SkillUtils.isSkillToggled(target, ResistanceSkills.SPIRITUAL_ATTACK_NULLIFICATION.get())) {
            if (!AliAddonConfig.POSSESSION_EVO_BYPASS_SPIRITUAL_NULLIFICATION.get()) {
                if (notifyOnFail) {
                    player.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
                }
                return false;
            }
            resistancePenalty = AliAddonConfig.POSSESSION_EVO_NULLIFICATION_PENALTY.get();
        } else if (SkillUtils.isSkillToggled(target, ResistanceSkills.SPIRITUAL_ATTACK_RESISTANCE.get())) {
            resistancePenalty = PossessionSkill.CONFIG.resistanceMultiplier;
        }

        double crownBonus = RelicEffectHandler.getCrownPossessionThresholdBonus(player);
        double hpMult = Math.min(1.0D, (AliAddonConfig.POSSESSION_EVO_HP_MULTIPLIER.get() + crownBonus) * resistancePenalty);
        double shpMult = Math.min(1.0D, (AliAddonConfig.POSSESSION_EVO_SHP_MULTIPLIER.get() + crownBonus) * resistancePenalty);
        double epMult = AliAddonConfig.POSSESSION_EVO_EP_MULTIPLIER.get() * resistancePenalty;

        // Usurper's Seal removes the HP/SHP weakening threshold on non-player targets
        if (RelicEffectHandler.hasUsurperSeal(player)) {
            return true;
        }

        boolean lowHp = target.getHealth() <= target.getMaxHealth() * hpMult;
        boolean lowShp = targetExistence.getSpiritualHealth()
                <= target.getAttributeValue(TensuraAttributes.MAX_SPIRITUAL_HEALTH) * shpMult;
        boolean lowerEp = targetExistence.getEP() <= EnergyHelper.getMaxEP(player) * epMult;

        boolean allowed = lowHp || lowShp || lowerEp;
        if (!allowed && notifyOnFail) {
            player.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
        }
        return allowed;
    }

    /**
     * Evaluates PvP possession eligibility against another Player following Tensura's rules:
     * 1. Rejects Spectators, Bats Mode, or players already in Spiritual Form.
     * 2. Verifies target player owns a Possession skill/magic when requireTargetPlayerPossessionSkill is enabled.
     * 3. Creative casters bypass survival HP/SHP/EP and invulnerability checks; Survival casters cannot possess Creative/invulnerable targets.
     * 4. Applies Spiritual Attack Nullification / Spiritual Attack Resistance penalties.
     * 5. Requires 2 of 3 Tensura conditions (HP, SHP, EP) — eased to 1 of 3 for Ultimate + Usurper's Seal.
     */
    private static boolean checkPlayerPossessionEligibility(
            Player targetPlayer,
            Player caster,
            boolean isUltimate,
            boolean notifyOnFail
    ) {
        if (targetPlayer.isSpectator()
                || targetPlayer.hasEffect(TensuraMobEffects.getReference(TensuraMobEffects.BATS_MODE))) {
            if (notifyOnFail) {
                caster.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
            }
            return false;
        }

        IExistence targetExistence = TensuraStorages.getExistenceFrom(targetPlayer);
        if (targetExistence.isSpiritualForm()) {
            if (notifyOnFail) {
                caster.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
            }
            return false;
        }

        boolean requireTargetSkill = !AliAddonConfig.SPEC.isLoaded()
                || AliAddonConfig.POSSESSION_REQUIRE_TARGET_PLAYER_POSSESSION_SKILL.get();
        if (requireTargetSkill && !hasAnyPossessionSkill(targetPlayer)) {
            if (notifyOnFail) {
                caster.sendSystemMessage(Component.translatable(
                        "message.tensura_ali_addon.possession_target_no_skill",
                        targetPlayer.getDisplayName()
                ).withStyle(ChatFormatting.RED));
            }
            return false;
        }

        if (caster.isCreative()) {
            return true;
        }

        if (targetPlayer.isCreative() || targetPlayer.isInvulnerable()) {
            if (notifyOnFail) {
                caster.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
            }
            return false;
        }

        double resistanceMult = 1.0D;
        if (SkillUtils.isSkillToggled(targetPlayer, ResistanceSkills.SPIRITUAL_ATTACK_NULLIFICATION.get())) {
            if (!isUltimate || !AliAddonConfig.POSSESSION_EVO_BYPASS_SPIRITUAL_NULLIFICATION.get()) {
                if (notifyOnFail) {
                    caster.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
                }
                return false;
            }
            resistanceMult = AliAddonConfig.POSSESSION_EVO_NULLIFICATION_PENALTY.get();
        } else if (SkillUtils.isSkillToggled(targetPlayer, ResistanceSkills.SPIRITUAL_ATTACK_RESISTANCE.get())) {
            resistanceMult = PossessionSkill.CONFIG.resistanceMultiplier;
        }

        boolean sealEquipped = RelicEffectHandler.hasUsurperSeal(caster);
        double crownBonus = RelicEffectHandler.getCrownPossessionThresholdBonus(caster);
        double baseHpMult = isUltimate
                ? AliAddonConfig.POSSESSION_EVO_HP_MULTIPLIER.get()
                : PossessionSkill.CONFIG.hpMultiplier;
        double baseShpMult = isUltimate
                ? AliAddonConfig.POSSESSION_EVO_SHP_MULTIPLIER.get()
                : PossessionSkill.CONFIG.shpMultiplier;
        double baseEpMult = isUltimate
                ? AliAddonConfig.POSSESSION_EVO_EP_MULTIPLIER.get()
                : PossessionSkill.CONFIG.epMultiplier;

        double hpMult = (!isUltimate && sealEquipped) ? 1.0D : Math.min(1.0D, (baseHpMult + crownBonus) * resistanceMult);
        double shpMult = (!isUltimate && sealEquipped) ? 1.0D : Math.min(1.0D, (baseShpMult + crownBonus) * resistanceMult);
        double epMult = baseEpMult * resistanceMult;

        boolean lowHp = targetPlayer.getHealth() <= targetPlayer.getMaxHealth() * hpMult;
        boolean lowShp = targetExistence.getSpiritualHealth()
                <= targetPlayer.getAttributeValue(TensuraAttributes.MAX_SPIRITUAL_HEALTH) * shpMult;
        boolean lowerEp = targetExistence.getEP() <= EnergyHelper.getMaxEP(caster) * epMult;

        int met = (lowHp ? 1 : 0) + (lowShp ? 1 : 0) + (lowerEp ? 1 : 0);
        int required = (isUltimate && sealEquipped) ? 1 : 2;
        if (met >= required) {
            return true;
        }

        if (notifyOnFail) {
            caster.sendSystemMessage(Component.translatable(
                    "message.tensura_ali_addon.possession_player_conditions",
                    met,
                    required,
                    lowHp ? "✔" : "✘",
                    lowShp ? "✔" : "✘",
                    lowerEp ? "✔" : "✘"
            ).withStyle(ChatFormatting.RED));
        }
        return false;
    }

    public static boolean possess(
            ManasSkillInstance instance,
            Player player,
            IExistence playerExistence,
            LivingEntity target,
            boolean isUltimate
    ) {
        return possess(instance, player, playerExistence, target, isUltimate, false, -1);
    }

    public static boolean possess(
            ManasSkillInstance instance,
            Player player,
            IExistence playerExistence,
            LivingEntity target,
            boolean isUltimate,
            boolean leaveCurrentBody,
            int bodyDespawnSeconds
    ) {
        Level level = player.level();
        if (!(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return false;
        }

        boolean isOwnedClone = isOwnedCloneEntity(target, player);

        double baseMpCost = isOwnedClone
                ? 0.0D
                : (isUltimate ? AliAddonConfig.POSSESSION_EVO_MP_COST.get() : AliAddonConfig.USURPING_POSSESSION_MP_COST.get());
        double mpCost = isOwnedClone ? 0.0D : RelicEffectHandler.getAdjustedPossessionMpCost(player, baseMpCost);
        if (mpCost > 0.0D && !player.isCreative()) {
            if (playerExistence.getMagicule() < mpCost) {
                sendActionBar(player, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost)
                        .withStyle(ChatFormatting.RED));
                playFailSound(level, player);
                return false;
            }
        }

        if (TensuraEntityEvents.POSSESSION_EVENT.invoker().possess(target, player).isFalse()) {
            player.sendSystemMessage(Component.translatable("tensura.ability.activation_failed")
                    .withStyle(ChatFormatting.RED));
            playFailSound(level, target);
            return false;
        }

        // Leave current body ONLY after MP and POSSESSION_EVENT checks succeed so a cancelled event never strands the player
        if (leaveCurrentBody && !playerExistence.isSpiritualForm()) {
            PossessionSkill.turnSpiritual(instance, player, playerExistence, bodyDespawnSeconds);
        }

        if (mpCost > 0.0D && !player.isCreative()) {
            playerExistence.setMagicule(Math.max(0.0D, playerExistence.getMagicule() - mpCost));
            playerExistence.markDirty();
        }

        serverPlayer.teleportTo(
                serverLevel,
                target.position().x,
                target.position().y,
                target.position().z,
                target.getYRot(),
                target.getXRot()
        );
        player.hurtMarked = true;

        level.playSound(
                null,
                target.getX(),
                target.getY(),
                target.getZ(),
                TensuraSoundEvents.ENERGY_DRAIN.get(),
                TensuraSkill.ABILITY_SOUND,
                1.0F,
                1.0F
        );

        double auraScale = target.getAttributeValue(Attributes.SCALE) * 4.0D;
        TensuraParticleHelper.addServerAuraParticles(
                target,
                TensuraParticleUtils.getBlackAura(0.5F, (float) auraScale, -0.3F),
                isUltimate ? 12 : 10,
                0.01D
        );

        double maxAttack = isUltimate
                ? AliAddonConfig.POSSESSION_EVO_MAX_ATTACK_CAP.get()
                : AliAddonConfig.USURPING_POSSESSION_MAX_ATTACK_CAP.get();
        double maxHealth = isUltimate
                ? AliAddonConfig.POSSESSION_EVO_MAX_HEALTH_CAP.get()
                : AliAddonConfig.USURPING_POSSESSION_MAX_HEALTH_CAP.get();
        copyBodyStatsAndEffects(target, player, maxAttack, maxHealth);
        invokeCloneCopyEffects(target, player);

        if (isOwnedClone) {
            invokeCloneCopyInventoryOntoOwner(target, player, false);
            invokeCloneResetOwner(target, null);
        }

        // Permanently absorb eligible skills according to tier (Unique vs Ultimate)
        List<Component> absorbedNames = absorbTargetSkills(target, player, isOwnedClone, isUltimate);
        if (!isUltimate && !absorbedNames.isEmpty()) {
            CompoundTag instTag = instance.getOrCreateTag();
            instTag.putInt(TAG_ABSORBED_SKILLS_COUNT, instTag.getInt(TAG_ABSORBED_SKILLS_COUNT) + absorbedNames.size());
            instance.markDirty();
        }

        IExistence targetExistence = TensuraStorages.getExistenceFrom(target);
        if (target instanceof Player targetPlayer) {
            targetExistence.setSpiritualForm(true);
            targetExistence.markDirty();

            Optional<ManasRaceInstance> targetRace = RaceAPI.getRaceFrom(targetPlayer).getRace();
            targetRace.ifPresent(race -> applyRaceAttributesToPossessor(player, race));

            targetPlayer.getAbilities().mayfly = true;
            targetPlayer.getAbilities().flying = true;
            targetPlayer.onUpdateAbilities();

            SkillStorage targetSkills = SkillAPI.getSkillsFrom(targetPlayer);
            for (ManasSkillInstance inst : List.copyOf(targetSkills.getLearnedSkills())) {
                if (!inst.isTemporarySkill()) {
                    continue;
                }
                if (inst.getTag() != null) {
                    inst.getTag().remove("SpatialStorage");
                }
                targetSkills.forgetSkill(inst);
            }
        } else {
            target.skipDropExperience();
            DamageSource soulScatter = TensuraDamageTypes.getDamageSource(level, TensuraDamageTypes.SOUL_SCATTER);
            if ((Object) soulScatter instanceof TensuraDamageSource tds) {
                tds.tensura$setBarrierBypassLevel(3.0F);
            }
            if (!target.hurt(soulScatter, target.getMaxHealth() * 10.0F)) {
                target.die(soulScatter);
                target.discard();
            } else {
                target.deathTime = 19;
            }
        }

        instance.addMasteryPoint(player);
        instance.markDirty();

        playerExistence.setSpiritualForm(false);
        playerExistence.markDirty();

        if (!RaceUtils.canStillFly(player, false, true, true)) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }

        if (!absorbedNames.isEmpty()) {
            MutableComponent listComp = Component.empty();
            int shown = Math.min(5, absorbedNames.size());
            for (int i = 0; i < shown; i++) {
                if (i > 0) {
                    listComp.append(Component.literal(", ").withStyle(ChatFormatting.GRAY));
                }
                listComp.append(absorbedNames.get(i));
            }
            if (absorbedNames.size() > shown) {
                listComp.append(Component.literal(" (+" + (absorbedNames.size() - shown) + ")").withStyle(ChatFormatting.GRAY));
            }

            MutableComponent msg = Component.translatable(
                    "message.tensura_ali_addon.possession_absorbed_skills",
                    absorbedNames.size(),
                    listComp
            ).withStyle(isUltimate ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.AQUA);
            sendChat(player, msg);
            sendActionBar(player, msg);
        } else if (!isOwnedClone) {
            sendActionBar(player, Component.translatable(
                    "message.tensura_ali_addon.possession_success",
                    target.getDisplayName()
            ).withStyle(isUltimate ? ChatFormatting.GOLD : ChatFormatting.AQUA));
        }

        return true;
    }

    /**
     * Permanently absorbs unlocked skills from the target:
     * - Unique (Usurping Possession): absorbs non-Unique, non-Ultimate skills (Resistances excluded by default, configurable).
     * - Ultimate (Lord of Possession): absorbs ALL skills (including Unique skills), excluding Resistances and Ultimates.
     */
    private static List<Component> absorbTargetSkills(
            LivingEntity target,
            Player player,
            boolean isOwnedClone,
            boolean isUltimate
    ) {
        List<Component> absorbedNames = new ArrayList<>();
        if (isOwnedClone) {
            return absorbedNames;
        }
        if (CloneEntity.class.isInstance(target)
                || target.getType().is(TensuraEntityTags.CLONES)
                || target.getType().is(TensuraEntityTags.NON_LIVING)) {
            return absorbedNames;
        }

        SkillStorage targetStorage = SkillAPI.getSkillsFrom(target);
        SkillStorage playerStorage = SkillAPI.getSkillsFrom(player);
        boolean respectNoPlunder = AliAddonConfig.POSSESSION_EVO_RESPECT_NO_PLUNDERING_TAG.get();
        boolean preserveMastery = AliAddonConfig.POSSESSION_EVO_PRESERVE_TARGET_MASTERY.get();
        boolean allowUniqueSkills = isUltimate;
        boolean allowResistances = !isUltimate && AliAddonConfig.USURPING_POSSESSION_ABSORB_RESISTANCES.get();

        for (ManasSkillInstance targetInst : List.copyOf(targetStorage.getLearnedSkills())) {
            if (targetInst == null || targetInst.getMastery() < 0.0D) {
                continue;
            }
            ManasSkill rawSkill = targetInst.getSkill();
            if (rawSkill == null || !isSkillEligibleForAbsorption(rawSkill, targetInst, allowUniqueSkills, allowResistances, respectNoPlunder)) {
                continue;
            }

            Changeable<ManasSkill> changeableSkill = Changeable.of(rawSkill);
            if (TensuraSkillEvents.SKILL_PLUNDER.invoker().plunder(target, player, false, changeableSkill).isFalse()) {
                continue;
            }
            ManasSkill finalSkill = changeableSkill.get();
            if (finalSkill == null) {
                continue;
            }

            if (!isSkillEligibleForAbsorption(finalSkill, null, allowUniqueSkills, allowResistances, respectNoPlunder)) {
                continue;
            }

            Optional<ManasSkillInstance> existingOpt = playerStorage.getSkill(finalSkill);
            if (existingOpt.isPresent()) {
                ManasSkillInstance existing = existingOpt.get();
                if (!existing.isTemporarySkill() && existing.getMastery() >= 0.0D) {
                    continue;
                }
                existing.setRemoveTime(-1);
                if (existing.getMastery() < 0.0D) {
                    existing.setMastery(preserveMastery ? Math.max(0.0D, targetInst.getMastery()) : 0.0D);
                } else if (preserveMastery && targetInst.getMastery() > existing.getMastery()) {
                    existing.setMastery(targetInst.getMastery());
                }
                existing.markDirty();
                playerStorage.markDirty();
                absorbedNames.add(finalSkill.getName());
                continue;
            }

            ManasSkillInstance absorbedInst = finalSkill.createDefaultInstance();
            absorbedInst.setRemoveTime(-1);
            double mastery = preserveMastery ? Math.max(0.0D, targetInst.getMastery()) : 0.0D;
            absorbedInst.setMastery(mastery);
            absorbedInst.markDirty();

            boolean learned = SkillHelper.learnSkill(player, absorbedInst, -1, Component.empty());
            if (!learned && playerStorage.getSkill(finalSkill).isEmpty()) {
                learned = playerStorage.learnSkill(absorbedInst, Component.empty());
            }

            if (learned || playerStorage.getSkill(finalSkill).isPresent()) {
                playerStorage.getSkill(finalSkill).ifPresent(saved -> {
                    saved.setRemoveTime(-1);
                    if (saved.getMastery() < 0.0D) {
                        saved.setMastery(mastery);
                    }
                    saved.markDirty();
                });
                playerStorage.markDirty();
                absorbedNames.add(finalSkill.getName());
            }
        }

        return absorbedNames;
    }

    public static boolean isSkillEligibleForAbsorption(
            ManasSkill skill,
            ManasSkillInstance instance,
            boolean allowUniqueSkills,
            boolean allowResistances,
            boolean respectNoPlunderingTag
    ) {
        if (skill == null) {
            return false;
        }
        if (skill.equals(ModSkills.LORD_OF_POSSESSION.get()) || skill.equals(ModSkills.USURPING_POSSESSION.get())) {
            return false;
        }
        if (!allowResistances && skill instanceof ResistSkill) {
            return false;
        }
        if (skill instanceof Skill tensuraSkill) {
            Skill.SkillType type = tensuraSkill.getType();
            if (type == Skill.SkillType.ULTIMATE) {
                return false;
            }
            if (!allowResistances && type == Skill.SkillType.RESISTANCE) {
                return false;
            }
            if (!allowUniqueSkills && type == Skill.SkillType.UNIQUE) {
                return false;
            }
        }

        ManasSkillInstance checkInst = instance != null ? instance : skill.createDefaultInstance();
        if (checkInst.is(TensuraSkillTags.ULTIMATE_SKILLS)) {
            return false;
        }
        if (!allowResistances && checkInst.is(TensuraSkillTags.RESISTANCE_SKILLS)) {
            return false;
        }
        if (!allowUniqueSkills && checkInst.is(TensuraSkillTags.UNIQUE_SKILLS)) {
            return false;
        }
        if (respectNoPlunderingTag && checkInst.is(TensuraSkillTags.NO_PLUNDERING)) {
            return false;
        }
        return true;
    }

    private static void copyBodyStatsAndEffects(LivingEntity target, Player player, double maxAttack, double maxHealth) {
        boolean isBoneGolem = target.getType().equals(HumanEntityTypes.BONE_GOLEM.get());
        boolean isClone = target.getType().equals(HumanEntityTypes.CLONE.get());
        boolean ownedClone = isOwnedCloneEntity(target, player);

        if (isBoneGolem || isClone) {
            double armor = readAttributeWithRaceModifier(target, Attributes.ARMOR, 0.0D);
            AttributeHelper.addPermanentAttribute(
                    player,
                    Attributes.ARMOR,
                    TensuraRace.DEFAULT_RACE_ID,
                    armor - player.getAttributeBaseValue(Attributes.ARMOR),
                    AttributeModifier.Operation.ADD_VALUE
            );

            if (isBoneGolem) {
                RaceAPI.getRaceFrom(player).getRace().ifPresent(race -> {
                    race.getOrCreateTag().putBoolean("BoneGolem", true);
                    race.markDirty();
                });
                double golemHp = readAttributeWithRaceModifier(target, Attributes.MAX_HEALTH, 0.0D);
                maxHealth = Math.max(maxHealth, golemHp);
            }
        }

        for (Map.Entry<Holder<Attribute>, Double> entry : PossessionSkill.getStatMap().entrySet()) {
            Holder<Attribute> attr = entry.getKey();
            double value = readAttributeWithRaceModifier(target, attr, entry.getValue());

            if (attr.equals(Attributes.MOVEMENT_SPEED) && !(target instanceof Player)) {
                value = ICloning.getConvertedMovementSpeed(value, false);
            } else if (attr.equals(Attributes.ATTACK_DAMAGE) && !ownedClone) {
                value = Math.min(value, maxAttack);
            } else if (attr.equals(Attributes.MAX_HEALTH) && !ownedClone) {
                value = Math.min(value, maxHealth);
            } else if (attr.equals(Attributes.JUMP_STRENGTH) && !CloneEntity.class.isInstance(target)) {
                value = ICloning.getConvertedJumpStrength(value, false);
            }

            AttributeHelper.addPermanentAttribute(
                    player,
                    attr,
                    TensuraRace.DEFAULT_RACE_ID,
                    value - player.getAttributeBaseValue(attr),
                    AttributeModifier.Operation.ADD_VALUE
            );
        }

        player.setHealth(Math.max(1.0F, Math.min(player.getMaxHealth(), target.getHealth())));

        for (MobEffectInstance effect : target.getActiveEffects()) {
            player.addEffect(new MobEffectInstance(effect));
        }
    }

    private static double readAttributeWithRaceModifier(LivingEntity entity, Holder<Attribute> attribute, double fallback) {
        AttributeInstance inst = entity.getAttribute(attribute);
        if (inst == null) {
            return fallback;
        }
        double value = inst.getBaseValue();
        AttributeModifier mod = inst.getModifier(TensuraRace.DEFAULT_RACE_ID);
        if (mod != null) {
            value += mod.amount();
        }
        return value;
    }

    private static void applyRaceAttributesToPossessor(Player possessor, ManasRaceInstance targetRace) {
        for (Holder.Reference<Attribute> holder : BuiltInRegistries.ATTRIBUTE.holders().toList()) {
            AttributeInstance inst = possessor.getAttribute(holder);
            if (inst != null) {
                inst.removeModifier(TensuraRace.DEFAULT_RACE_ID);
            }
        }
        targetRace.addAttributeModifiers(possessor);

        CompoundTag tag = targetRace.getTag();
        if (tag != null && tag.getBoolean("BoneGolem")) {
            RaceAPI.getRaceFrom(possessor).getRace().ifPresent(race -> {
                race.getOrCreateTag().putBoolean("BoneGolem", true);
                race.markDirty();
            });
        }
    }

    private static synchronized void initCloneReflection() {
        if (cloneReflectionReady) {
            return;
        }
        try {
            Class<?> cloneClass = CloneEntity.class;
            cloneGetLifeMethod = cloneClass.getMethod("getLife");
            cloneSetLifeMethod = cloneClass.getMethod("setLife", int.class);
            cloneIsOwnedByMethod = cloneClass.getMethod("isOwnedBy", LivingEntity.class);
            cloneCopyInventoryMethod = cloneClass.getMethod("copyInventoryOntoOwner", Player.class, boolean.class);
            cloneResetOwnerMethod = cloneClass.getMethod("resetOwner", UUID.class);
            cloneCopyEffectsMethod = cloneClass.getMethod("copyEffects", LivingEntity.class, LivingEntity.class);
        } catch (ReflectiveOperationException e) {
            TensuraAliAddon.LOGGER.warn("Failed to initialize CloneEntity reflection handles: {}", e.getMessage());
        }
        cloneReflectionReady = true;
    }

    private static boolean isOwnedCloneEntity(LivingEntity target, Player player) {
        if (target == null || player == null || !CloneEntity.class.isInstance(target)) {
            return false;
        }
        initCloneReflection();
        Method method = cloneIsOwnedByMethod;
        if (method == null) {
            return false;
        }
        try {
            Object res = method.invoke(target, player);
            return res instanceof Boolean b && b;
        } catch (ReflectiveOperationException e) {
            TensuraAliAddon.LOGGER.warn("CloneEntity#isOwnedBy reflection failed", e);
            return false;
        }
    }

    private static int invokeCloneGetLife(Object clone) {
        initCloneReflection();
        Method method = cloneGetLifeMethod;
        if (method == null) {
            return 0;
        }
        try {
            Object res = method.invoke(clone);
            return res instanceof Integer i ? i : 0;
        } catch (ReflectiveOperationException e) {
            TensuraAliAddon.LOGGER.warn("CloneEntity#getLife reflection failed", e);
            return 0;
        }
    }

    private static void invokeCloneSetLife(Object clone, int life) {
        initCloneReflection();
        Method method = cloneSetLifeMethod;
        if (method == null) {
            return;
        }
        try {
            method.invoke(clone, life);
        } catch (ReflectiveOperationException e) {
            TensuraAliAddon.LOGGER.warn("CloneEntity#setLife reflection failed", e);
        }
    }

    private static void invokeCloneCopyInventoryOntoOwner(Object clone, Player owner, boolean clearArmor) {
        initCloneReflection();
        Method method = cloneCopyInventoryMethod;
        if (method == null) {
            return;
        }
        try {
            method.invoke(clone, owner, clearArmor);
        } catch (ReflectiveOperationException e) {
            TensuraAliAddon.LOGGER.warn("CloneEntity#copyInventoryOntoOwner reflection failed", e);
        }
    }

    private static void invokeCloneResetOwner(Object clone, UUID uuid) {
        initCloneReflection();
        Method method = cloneResetOwnerMethod;
        if (method == null) {
            return;
        }
        try {
            method.invoke(clone, uuid);
        } catch (ReflectiveOperationException e) {
            TensuraAliAddon.LOGGER.warn("CloneEntity#resetOwner reflection failed", e);
        }
    }

    private static void invokeCloneCopyEffects(LivingEntity from, LivingEntity to) {
        initCloneReflection();
        Method method = cloneCopyEffectsMethod;
        if (method == null) {
            return;
        }
        try {
            method.invoke(null, from, to);
        } catch (ReflectiveOperationException e) {
            TensuraAliAddon.LOGGER.warn("CloneEntity#copyEffects reflection failed", e);
        }
    }

    public static void playFailSound(Level level, LivingEntity at) {
        level.playSound(
                null,
                at.getX(),
                at.getY(),
                at.getZ(),
                TensuraSoundEvents.GENERIC_CAST_FAIL.get(),
                TensuraSkill.ABILITY_SOUND,
                1.0F,
                1.0F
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
