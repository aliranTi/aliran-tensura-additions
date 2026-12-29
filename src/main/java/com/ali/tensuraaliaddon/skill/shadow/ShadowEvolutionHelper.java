package com.ali.tensuraaliaddon.skill.shadow;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.ali.tensuraaliaddon.relic.RelicEffectHandler;
import com.ali.tensuraaliaddon.util.AttributeModifierHelper;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.TensuraSkill;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.ability.subclass.ISpatialMovement;
import io.github.manasmods.tensura.data.TensuraBlockTags;
import io.github.manasmods.tensura.data.TensuraEntityTags;
import io.github.manasmods.tensura.event.TensuraEntityEvents;
import io.github.manasmods.tensura.particle.TensuraParticleHelper;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.effect.TensuraMobEffects;
import io.github.manasmods.tensura.registry.item.TensuraMaterialItems;
import io.github.manasmods.tensura.registry.skill.ExtraSkills;
import io.github.manasmods.tensura.registry.sound.TensuraSoundEvents;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.EnergyHelper;
import io.github.manasmods.tensura.util.ItemHelper;
import io.github.manasmods.tensura.util.ObjectSelectionHelper;
import io.github.manasmods.tensura.util.SubordinateHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core logic for the Space & Shadow evolution line:
 * Shadow Motion + Spatial Motion + Black Flame -> Shadow Sovereign (Unique) -> Lord of Shadows (Ultimate).
 */
public final class ShadowEvolutionHelper {
    private static final int PERIODIC_CHECK_INTERVAL_TICKS = 40;
    private static final int BASE_AMBUSH_WINDOW_TICKS = 60; // 3 seconds

    private static final String TAG_AMBUSH_UNTIL = "AliShadowAmbushUntil";
    private static final String TAG_AMBUSH_ULTIMATE = "AliShadowAmbushUltimate";
    private static final String TAG_SHADOW_MAX_HP = "AliShadowMaxHP";
    private static final String TAG_SHADOW_MAX_SHP = "AliShadowMaxSHP";

    private static final ResourceLocation MOD_SHADOW_SPEED = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "shadow_veil_speed");
    private static final ResourceLocation MOD_SHADOW_MELEE_DODGE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "shadow_veil_melee_dodge");
    private static final ResourceLocation MOD_SHADOW_PROJ_DODGE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "shadow_veil_proj_dodge");

    private static final Set<UUID> PENDING_CHECKS = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> IN_EVOLUTION = ConcurrentHashMap.newKeySet();

    private ShadowEvolutionHelper() {
    }

    public static void registerEvents(IEventBus forgeBus) {
        SkillEvents.SKILL_MASTERY.register((instance, entity, newMastery) -> {
            if (entity instanceof ServerPlayer player && !player.level().isClientSide() && instance != null) {
                ManasSkill skill = instance.getSkill();
                if (skill.equals(ExtraSkills.SHADOW_MOTION.get())
                        || skill.equals(ExtraSkills.SPATIAL_MOTION.get())
                        || skill.equals(ExtraSkills.SPATIAL_DOMINATION.get())
                        || skill.equals(ModSkills.SHADOW_SOVEREIGN.get())) {
                    if (newMastery != null && newMastery.get() != null && newMastery.get() >= instance.getMaxMastery()) {
                        PENDING_CHECKS.add(player.getUUID());
                    }
                }
            }
            return EventResult.pass();
        });

        SkillEvents.UNLOCK_SKILL.register((instance, entity, message) -> {
            if (entity instanceof ServerPlayer player && !player.level().isClientSide() && instance != null) {
                ManasSkill skill = instance.getSkill();
                if (skill.equals(ExtraSkills.BLACK_FLAME.get())
                        || skill.equals(ExtraSkills.SPATIAL_MOTION.get())
                        || skill.equals(ExtraSkills.SPATIAL_DOMINATION.get())
                        || skill.equals(ExtraSkills.SHADOW_MOTION.get())) {
                    PENDING_CHECKS.add(player.getUUID());
                }
            }
            return EventResult.pass();
        });

        TensuraEntityEvents.AWAKENING_EVENT.register((entity, canAwaken) -> {
            if (entity instanceof ServerPlayer player && !player.level().isClientSide()) {
                PENDING_CHECKS.add(player.getUUID());
            }
            return EventResult.pass();
        });

        forgeBus.addListener(ShadowEvolutionHelper::onPlayerTick);
        forgeBus.addListener(ShadowEvolutionHelper::onLivingIncomingDamage);
        forgeBus.addListener(ShadowEvolutionHelper::onPlayerLoggedOut);
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() != null) {
            PENDING_CHECKS.remove(event.getEntity().getUUID());
            IN_EVOLUTION.remove(event.getEntity().getUUID());
        }
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }

        // Refresh Shadow Ambush window every 10 ticks while inside Shadow Step (window lasts 60+ ticks)
        if ((player.tickCount % 10) == 0
                && player.hasEffect(TensuraMobEffects.getReference(TensuraMobEffects.SHADOW_STEP))) {
            boolean hasUlt = hasToggledOrUnlocked(player, ModSkills.LORD_OF_SHADOWS.get(), false);
            boolean hasUnique = !hasUlt && hasToggledOrUnlocked(player, ModSkills.SHADOW_SOVEREIGN.get(), false);
            if (hasUlt || hasUnique) {
                primeAmbushWindow(player, hasUlt);
            }
        }

        // Passive Shadow Veil buffs & Lord of Shadows stored army healing
        if ((player.tickCount % 20) == 0) {
            tickShadowVeil(player);
        }
        if ((player.tickCount % 40) == 0 && hasToggledOrUnlocked(player, ModSkills.LORD_OF_SHADOWS.get(), false)) {
            healStoredShadowArmy(player);
        }

        boolean pending = PENDING_CHECKS.remove(player.getUUID());
        if (!pending && (player.tickCount % PERIODIC_CHECK_INTERVAL_TICKS) != 0) {
            return;
        }
        if (meetsUniqueRequirements(player)) {
            tryAcquireShadowSovereign(player);
        } else if (meetsUltimateRequirements(player)) {
            tryAcquireLordOfShadows(player);
        }
    }

    private static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim == null || victim.level().isClientSide() || event.getAmount() <= 0.0F) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker) || attacker == victim) {
            return;
        }
        CompoundTag data = attacker.getPersistentData();
        long until = data.getLong(TAG_AMBUSH_UNTIL);
        if (until <= 0L || attacker.level().getGameTime() > until) {
            return;
        }

        // Consume ambush window on first strike after leaving Shadow Step
        data.remove(TAG_AMBUSH_UNTIL);
        boolean isUltimate = data.getBoolean(TAG_AMBUSH_ULTIMATE);
        data.remove(TAG_AMBUSH_ULTIMATE);

        double baseBonus = isUltimate
                ? AliAddonConfig.SHADOW_ULTIMATE_AMBUSH_BONUS.get()
                : AliAddonConfig.SHADOW_UNIQUE_AMBUSH_BONUS.get();
        double relicBonus = RelicEffectHandler.getShadowAmbushDamageBonus(attacker);
        double totalBonus = baseBonus + relicBonus;

        if (totalBonus > 0.0D) {
            event.setAmount((float) (event.getAmount() * (1.0D + totalBonus)));
        }

        if (isUltimate) {
            victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0, false, true, true), attacker);
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1, false, true, true), attacker);
        }

        if (victim.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.SQUID_INK,
                    victim.getX(),
                    victim.getY() + victim.getBbHeight() * 0.5D,
                    victim.getZ(),
                    16,
                    0.45D,
                    0.5D,
                    0.45D,
                    0.12D
            );
        }
        attacker.level().playSound(
                null,
                victim.getX(),
                victim.getY(),
                victim.getZ(),
                SoundEvents.PHANTOM_BITE,
                SoundSource.PLAYERS,
                0.9F,
                isUltimate ? 0.75F : 1.0F
        );
        if (attacker instanceof ServerPlayer sp) {
            sp.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.shadow_ambush",
                            (int) Math.round(totalBonus * 100.0D))
                            .withStyle(isUltimate ? ChatFormatting.DARK_PURPLE : ChatFormatting.LIGHT_PURPLE),
                    true
            );
        }
    }

    public static void primeAmbushWindow(LivingEntity entity, boolean isUltimate) {
        int extraTicks = RelicEffectHandler.getShadowAmbushExtraTicks(entity);
        long until = entity.level().getGameTime() + BASE_AMBUSH_WINDOW_TICKS + extraTicks;
        CompoundTag data = entity.getPersistentData();
        data.putLong(TAG_AMBUSH_UNTIL, until);
        data.putBoolean(TAG_AMBUSH_ULTIMATE, isUltimate);
    }

    public static int getAmbushRemainingTicks(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        long until = entity.getPersistentData().getLong(TAG_AMBUSH_UNTIL);
        long rem = until - entity.level().getGameTime();
        return rem > 0L ? (int) Math.min(Integer.MAX_VALUE, rem) : 0;
    }

    public static boolean isAmbushUltimate(LivingEntity entity) {
        return entity != null && entity.getPersistentData().getBoolean(TAG_AMBUSH_ULTIMATE);
    }

    // ==================== Evolution Requirements ====================

    public static boolean meetsUniqueRequirements(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        if (SkillUtils.hasSkillFully(entity, ModSkills.SHADOW_SOVEREIGN.get())
                || SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_SHADOWS.get())) {
            return false;
        }
        if (!SkillUtils.isSkillMastered(entity, ExtraSkills.SHADOW_MOTION.get())
                || !SkillUtils.isSkillMastered(entity, ExtraSkills.SPATIAL_MOTION.get())) {
            return false;
        }
        if (AliAddonConfig.SHADOW_UNIQUE_REQUIRE_BLACK_FLAME.get()
                && !SkillUtils.hasSkillFully(entity, ExtraSkills.BLACK_FLAME.get())) {
            return false;
        }
        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        if (AliAddonConfig.SHADOW_UNIQUE_REQUIRE_SEED_OR_EGG.get()) {
            boolean hasSeedOrEgg = existence.isDemonLordSeed()
                    || existence.isHeroEgg()
                    || existence.isTrueDemonLord()
                    || existence.isTrueHero();
            if (!hasSeedOrEgg) {
                return false;
            }
        }
        double minEp = AliAddonConfig.SHADOW_UNIQUE_MIN_EP.get();
        return !(minEp > 0.0D && existence.getEP() < minEp);
    }

    public static boolean meetsUltimateRequirements(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        if (SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_SHADOWS.get())) {
            return false;
        }
        if (!SkillUtils.isSkillMastered(entity, ModSkills.SHADOW_SOVEREIGN.get())) {
            return false;
        }
        boolean requireSpatialDomMastered = AliAddonConfig.SHADOW_ULTIMATE_REQUIRE_SPATIAL_DOMINATION_MASTERED.get();
        if (requireSpatialDomMastered) {
            if (!SkillUtils.isSkillMastered(entity, ExtraSkills.SPATIAL_DOMINATION.get())) {
                return false;
            }
        } else if (!SkillUtils.hasSkillFully(entity, ExtraSkills.SPATIAL_DOMINATION.get())) {
            return false;
        }
        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        if (!(existence.isTrueDemonLord() || existence.isTrueHero())) {
            return false;
        }
        double minEp = AliAddonConfig.SHADOW_ULTIMATE_MIN_EP.get();
        return !(minEp > 0.0D && existence.getEP() < minEp);
    }

    public static boolean tryAcquireShadowSovereign(LivingEntity entity) {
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
            ShadowSovereignSkill uniqueSkill = ModSkills.SHADOW_SOVEREIGN.get();
            TensuraSkillInstance inst = new TensuraSkillInstance(uniqueSkill);
            inst.setMastery(0.0D);

            boolean learned = SkillHelper.learnSkill(entity, inst, -1, Component.empty());
            if (!learned && !SkillUtils.hasSkillFully(entity, uniqueSkill)) {
                storage.learnSkill(inst, Component.empty());
            }
            Optional<ManasSkillInstance> finalOpt = storage.getSkill(uniqueSkill);
            if (finalOpt.isEmpty()) {
                return false;
            }
            ManasSkillInstance learnedInst = finalOpt.get();
            if (learnedInst.getMastery() < 0.0D) {
                learnedInst.setMastery(0.0D);
            }
            if (AliAddonConfig.SHADOW_UNIQUE_REPLACE_BASE.get()) {
                storage.forgetSkill(ExtraSkills.SHADOW_MOTION.get());
                storage.forgetSkill(ExtraSkills.SPATIAL_MOTION.get());
            }
            if (AliAddonConfig.AUTO_TOGGLE_ON_LEARN.get() && !learnedInst.isToggled()) {
                learnedInst.setToggled(true);
                learnedInst.onToggleOn(entity);
            }
            learnedInst.markDirty();
            storage.markDirty();

            MutableComponent msg = Component.translatable("message.tensura_ali_addon.shadow_unique_evolved", uniqueSkill.getName())
                    .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD);
            sendChat(entity, msg);
            sendActionBar(entity, msg);
            playEvolutionSound(entity);
            return true;
        } finally {
            IN_EVOLUTION.remove(uuid);
        }
    }

    public static boolean tryAcquireLordOfShadows(LivingEntity entity) {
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
            LordOfShadowsSkill ultimateSkill = ModSkills.LORD_OF_SHADOWS.get();
            TensuraSkillInstance inst = new TensuraSkillInstance(ultimateSkill);
            inst.setMastery(0.0D);

            boolean learned = SkillHelper.learnSkill(entity, inst, -1, Component.empty());
            if (!learned && !SkillUtils.hasSkillFully(entity, ultimateSkill)) {
                storage.learnSkill(inst, Component.empty());
            }
            Optional<ManasSkillInstance> finalOpt = storage.getSkill(ultimateSkill);
            if (finalOpt.isEmpty()) {
                return false;
            }
            ManasSkillInstance learnedInst = finalOpt.get();
            if (learnedInst.getMastery() < 0.0D) {
                learnedInst.setMastery(0.0D);
            }
            if (AliAddonConfig.SHADOW_ULTIMATE_REPLACE_UNIQUE.get()) {
                storage.forgetSkill(ModSkills.SHADOW_SOVEREIGN.get());
            }
            if (AliAddonConfig.AUTO_TOGGLE_ON_LEARN.get() && !learnedInst.isToggled()) {
                learnedInst.setToggled(true);
                learnedInst.onToggleOn(entity);
            }
            learnedInst.markDirty();
            storage.markDirty();

            MutableComponent msg = Component.translatable("message.tensura_ali_addon.shadow_ultimate_evolved", ultimateSkill.getName())
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD);
            sendChat(entity, msg);
            sendActionBar(entity, msg);
            playEvolutionSound(entity);
            return true;
        } finally {
            IN_EVOLUTION.remove(uuid);
        }
    }

    public static void tryManualEvolveToUltimate(LivingEntity entity) {
        if (SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_SHADOWS.get())) {
            sendActionBar(entity, Component.translatable("message.tensura_ali_addon.already_ultimate")
                    .withStyle(ChatFormatting.YELLOW));
            return;
        }
        if (tryAcquireLordOfShadows(entity)) {
            return;
        }
        if (entity instanceof ServerPlayer player) {
            IExistence existence = TensuraStorages.getExistenceFrom(player);
            boolean masteredUnique = SkillUtils.isSkillMastered(player, ModSkills.SHADOW_SOVEREIGN.get());
            boolean spatialDomOk = AliAddonConfig.SHADOW_ULTIMATE_REQUIRE_SPATIAL_DOMINATION_MASTERED.get()
                    ? SkillUtils.isSkillMastered(player, ExtraSkills.SPATIAL_DOMINATION.get())
                    : SkillUtils.hasSkillFully(player, ExtraSkills.SPATIAL_DOMINATION.get());
            boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
            double minEp = AliAddonConfig.SHADOW_ULTIMATE_MIN_EP.get();

            player.sendSystemMessage(Component.translatable("message.tensura_ali_addon.shadow_evolve_missing_header")
                    .withStyle(ChatFormatting.RED));
            if (!masteredUnique) {
                player.sendSystemMessage(Component.literal(" - ").append(ModSkills.SHADOW_SOVEREIGN.get().getName())
                        .append(" (100%)").withStyle(ChatFormatting.RED));
            }
            if (!spatialDomOk) {
                player.sendSystemMessage(Component.literal(" - ").append(ExtraSkills.SPATIAL_DOMINATION.get().getName())
                        .append(AliAddonConfig.SHADOW_ULTIMATE_REQUIRE_SPATIAL_DOMINATION_MASTERED.get() ? " (100%)" : "")
                        .withStyle(ChatFormatting.RED));
            }
            if (!awakened) {
                player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.req.awakened")
                        .withStyle(ChatFormatting.RED));
            }
            if (minEp > 0.0D && existence.getEP() < minEp) {
                player.sendSystemMessage(Component.translatable(
                        "message.tensura_ali_addon.possession_req_ep",
                        (long) existence.getEP(),
                        (long) minEp
                ).withStyle(ChatFormatting.RED));
            }
        }
    }

    // ==================== Shadow Walk & Shadow Step ====================

    public static boolean handleShadowWalkHeld(ManasSkillInstance instance, LivingEntity entity, int heldTicks, int mode, boolean isUltimate) {
        if (entity.level().isClientSide()) {
            return true;
        }
        if (SkillUtils.shouldCancelTeleportation(entity)) {
            if (entity instanceof Player p) {
                p.displayClientMessage(Component.translatable("tensura.skill.spatial_blockade")
                        .withStyle(ChatFormatting.RED), true);
            }
            return false;
        }

        if (heldTicks <= 2) {
            TensuraParticleHelper.addServerParticlesAroundSelf(entity, ParticleTypes.SQUID_INK, 1.0D);
            if (heldTicks == 0) {
                entity.level().playSound(
                        null,
                        entity.getX(),
                        entity.getY(),
                        entity.getZ(),
                        TensuraSoundEvents.PRESENCE_CONCEALMENT.get(),
                        TensuraSkill.ABILITY_SOUND,
                        1.0F,
                        isUltimate ? 0.85F : 1.0F
                );
            }
        }

        if ((heldTicks % 20) == 0) {
            double baseMp = isUltimate
                    ? AliAddonConfig.SHADOW_ULTIMATE_STEP_MP_COST.get()
                    : AliAddonConfig.SHADOW_UNIQUE_STEP_MP_COST.get();
            double mpCost = RelicEffectHandler.getAdjustedShadowMpCost(entity, baseMp);
            if (!consumeMagicules(entity, mpCost)) {
                sendActionBar(entity, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost)
                        .withStyle(ChatFormatting.RED));
                return false;
            }
        }

        if (heldTicks > 0 && (heldTicks % 100) == 0) {
            instance.addMasteryPoint(entity);
            instance.markDirty();
        }

        // No air drain, no light-level restriction — refresh effect only when missing or low duration
        var shadowStepRef = TensuraMobEffects.getReference(TensuraMobEffects.SHADOW_STEP);
        int amp = isUltimate ? 1 : 0;
        MobEffectInstance existingStep = entity.getEffect(shadowStepRef);
        if (existingStep == null || existingStep.getAmplifier() < amp || existingStep.getDuration() <= 5) {
            entity.addEffect(new MobEffectInstance(shadowStepRef, 12, amp, false, false, false));
        }
        if (heldTicks == 0 || (heldTicks % 10) == 0) {
            primeAmbushWindow(entity, isUltimate);
        }
        return true;
    }

    public static void handleShadowStepTarget(ManasSkillInstance instance, LivingEntity caster, int modeIndex, boolean isUltimate) {
        if (caster.level().isClientSide()) {
            return;
        }
        if (SkillUtils.shouldCancelTeleportation(caster)) {
            sendActionBar(caster, Component.translatable("tensura.skill.spatial_blockade").withStyle(ChatFormatting.RED));
            return;
        }
        double range = isUltimate
                ? AliAddonConfig.SHADOW_ULTIMATE_STEP_RANGE.get()
                : AliAddonConfig.SHADOW_UNIQUE_STEP_RANGE.get();
        LivingEntity target = ObjectSelectionHelper.getTargetingEntity(caster, range, false);
        if (target == null || !target.isAlive()) {
            sendActionBar(caster, Component.translatable("tensura.targeting.not_targeted").withStyle(ChatFormatting.RED));
            return;
        }

        double baseMp = (isUltimate ? AliAddonConfig.SHADOW_ULTIMATE_STEP_MP_COST.get() : AliAddonConfig.SHADOW_UNIQUE_STEP_MP_COST.get()) * 2.0D;
        double mpCost = RelicEffectHandler.getAdjustedShadowMpCost(caster, baseMp);
        if (!consumeMagicules(caster, mpCost)) {
            sendActionBar(caster, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost)
                    .withStyle(ChatFormatting.RED));
            return;
        }

        Level level = caster.level();
        float yawRad = target.yHeadRot * ((float) Math.PI / 180.0F);
        double backX = target.getX() + (double) (Mth.sin(yawRad) * 1.5F);
        double backZ = target.getZ() - (double) (Mth.cos(yawRad) * 1.5F);
        BlockPos destPos = BlockPos.containing(backX, target.getY(), backZ);
        if (level.getBlockState(destPos).isSolidRender(level, destPos)
                || level.getBlockState(destPos.above()).isSolidRender(level, destPos.above())) {
            destPos = target.blockPosition();
        }

        TensuraParticleHelper.addServerParticlesAroundSelf(caster, ParticleTypes.SQUID_INK, 1.0D, 12);
        caster.unRide();
        caster.teleportTo(destPos.getX() + 0.5D, destPos.getY(), destPos.getZ() + 0.5D);
        TensuraParticleHelper.addServerParticlesAroundSelf(caster, ParticleTypes.SQUID_INK, 1.0D, 12);
        level.playSound(
                null,
                caster.getX(),
                caster.getY(),
                caster.getZ(),
                TensuraSoundEvents.PRESENCE_CONCEALMENT.get(),
                TensuraSkill.ABILITY_SOUND,
                1.0F,
                isUltimate ? 0.85F : 1.05F
        );

        primeAmbushWindow(caster, isUltimate);
        instance.addMasteryPoint(caster);
        instance.setCoolDown(isUltimate ? 2 : 4, modeIndex);
        instance.markDirty();
    }

    // ==================== Army-Focused Shadow Storage & Area Recall/Deploy ====================

    /**
     * Army-focused Shadow Storage eligibility:
     * Allows subordinates, allies, human-like/air-breathing allies, and summons.
     * Never captures players, clones, or non-allied hostile enemies.
     */
    public static boolean canShadowStoreArmyMember(LivingEntity target, LivingEntity caster) {
        if (target == null || caster == null || !target.isAlive() || target == caster) {
            return false;
        }
        if (target instanceof Player) {
            return false;
        }
        if (target.getType().is(TensuraEntityTags.CLONES)) {
            return false;
        }
        return SubordinateHelper.isSubordinate(caster, target)
                || SubordinateHelper.isAlly(caster, target)
                || caster.isAlliedTo(target);
    }

    public static void handleSingleShadowStorage(ManasSkillInstance instance, LivingEntity caster, boolean isUltimate) {
        if (caster.level().isClientSide()) {
            return;
        }
        if (SkillUtils.shouldCancelTeleportation(caster)) {
            sendActionBar(caster, Component.translatable("tensura.skill.spatial_blockade").withStyle(ChatFormatting.RED));
            return;
        }
        double baseRange = isUltimate
                ? AliAddonConfig.SHADOW_ULTIMATE_STORAGE_RANGE.get()
                : AliAddonConfig.SHADOW_UNIQUE_STORAGE_RANGE.get();
        double range = RelicEffectHandler.getAdjustedShadowStorageRange(caster, baseRange);

        LivingEntity target = ObjectSelectionHelper.getTargetingEntity(caster, range, false);
        if (target == null) {
            sendActionBar(caster, Component.translatable("tensura.targeting.not_targeted").withStyle(ChatFormatting.RED));
            return;
        }
        if (!canShadowStoreArmyMember(target, caster)) {
            sendActionBar(caster, Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
            return;
        }

        storeEntityIntoShadowItem(caster, target);
        caster.level().playSound(
                null,
                caster.getX(),
                caster.getY(),
                caster.getZ(),
                SoundEvents.ILLUSIONER_MIRROR_MOVE,
                TensuraSkill.ABILITY_SOUND,
                1.0F,
                1.0F
        );
        instance.addMasteryPoint(caster);
        instance.markDirty();
    }

    public static void handleAreaShadowArmy(ManasSkillInstance instance, LivingEntity caster, int modeIndex) {
        if (caster.level().isClientSide() || !(caster instanceof ServerPlayer player)) {
            return;
        }
        if (SkillUtils.shouldCancelTeleportation(player)) {
            sendActionBar(player, Component.translatable("tensura.skill.spatial_blockade").withStyle(ChatFormatting.RED));
            return;
        }

        if (player.isShiftKeyDown()) {
            // Sneak + Press: Deploy ALL stored Shadow Storage items around the player!
            int deployed = deployAllShadowArmy(player);
            if (deployed > 0) {
                player.level().playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.ILLUSIONER_MIRROR_MOVE,
                        TensuraSkill.ABILITY_SOUND,
                        1.0F,
                        0.85F
                );
                sendActionBar(player, Component.translatable("message.tensura_ali_addon.shadow_army_deployed", deployed)
                        .withStyle(ChatFormatting.DARK_PURPLE));
                instance.addMasteryPoint(player);
                instance.setCoolDown(3, modeIndex);
                instance.markDirty();
            } else {
                sendActionBar(player, Component.translatable("message.tensura_ali_addon.shadow_army_none_stored")
                        .withStyle(ChatFormatting.GRAY));
            }
            return;
        }

        // Normal Press: Recall all nearby subordinates/allies into Shadow Storage!
        double radius = RelicEffectHandler.getAdjustedShadowStorageRange(
                player,
                AliAddonConfig.SHADOW_ULTIMATE_ARMY_AREA_RANGE.get()
        );
        List<LivingEntity> candidates = player.level().getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(radius),
                target -> canShadowStoreArmyMember(target, player)
        );
        if (candidates.isEmpty()) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.shadow_army_none_nearby")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        int stored = 0;
        for (LivingEntity member : candidates) {
            storeEntityIntoShadowItem(player, member);
            stored++;
        }

        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ILLUSIONER_MIRROR_MOVE,
                TensuraSkill.ABILITY_SOUND,
                1.0F,
                1.15F
        );
        sendActionBar(player, Component.translatable("message.tensura_ali_addon.shadow_army_recalled", stored)
                .withStyle(ChatFormatting.DARK_PURPLE));
        instance.addMasteryPoint(player);
        instance.setCoolDown(3, modeIndex);
        instance.markDirty();
    }

    private static void storeEntityIntoShadowItem(LivingEntity owner, LivingEntity target) {
        ItemStack stack = new ItemStack(TensuraMaterialItems.SHADOW_STORAGE.get());
        stack.set(
                DataComponents.ITEM_NAME,
                Component.translatable("tooltip.tensura.shadow_storage.name", target.getName())
                        .setStyle(Style.EMPTY.withColor(ChatFormatting.GOLD))
        );

        CompoundTag entityTag = target.saveWithoutId(new CompoundTag());
        stack.set(DataComponents.BUCKET_ENTITY_DATA, CustomData.of(entityTag));

        IExistence targetExistence = TensuraStorages.getExistenceFrom(target);
        CompoundTag customTag = new CompoundTag();
        customTag.putDouble("ShadowEP", EnergyHelper.getMaxEP(target));
        customTag.putDouble("ShadowHP", target.getHealth());
        customTag.putDouble("ShadowSHP", targetExistence.getSpiritualHealth());
        customTag.putDouble(TAG_SHADOW_MAX_HP, target.getMaxHealth());
        customTag.putDouble(TAG_SHADOW_MAX_SHP, target.getAttributeValue(TensuraAttributes.MAX_SPIRITUAL_HEALTH));
        customTag.putString("EntityType", String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(target.getType())));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(customTag));

        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.SQUID_INK,
                    target.getX(),
                    target.getY() + target.getBbHeight() * 0.5D,
                    target.getZ(),
                    10,
                    0.35D,
                    0.4D,
                    0.35D,
                    0.05D
            );
        }

        if (!(owner instanceof Player player) || !player.addItem(stack)) {
            ItemHelper.dropItem(owner, owner.getRandom(), stack, 10, 0.5F);
        }
        target.discard();
    }

    private static int deployAllShadowArmy(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return 0;
        }
        int deployed = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.isEmpty() || !stack.is(TensuraMaterialItems.SHADOW_STORAGE.get())) {
                continue;
            }
            CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
            CustomData bucketData = stack.get(DataComponents.BUCKET_ENTITY_DATA);
            if (customData == null || bucketData == null) {
                continue;
            }
            CompoundTag customTag = customData.copyTag();
            String typeKey = customTag.getString("EntityType");
            Optional<EntityType<?>> typeOpt = EntityType.byString(typeKey);
            if (typeOpt.isEmpty()) {
                continue;
            }
            Entity entity = typeOpt.get().create(serverLevel);
            if (entity == null) {
                continue;
            }
            CompoundTag entityTag = bucketData.copyTag();
            entity.load(entityTag);

            // Spread deployed subordinates cleanly in a ring around the caster
            double angle = (deployed * (Math.PI * 2.0D / 8.0D)) + (player.yRotO * Math.PI / 180.0D);
            double radius = 2.0D + (deployed / 8) * 1.5D;
            double spawnX = player.getX() + Math.cos(angle) * radius;
            double spawnZ = player.getZ() + Math.sin(angle) * radius;
            entity.moveTo(spawnX, player.getY() + 0.1D, spawnZ, player.getYRot(), 0.0F);

            // Sync healed SHP if stored
            if (entity instanceof LivingEntity living && customTag.contains("ShadowSHP")) {
                IExistence ex = TensuraStorages.getExistenceFrom(living);
                double storedShp = customTag.getDouble("ShadowSHP");
                if (storedShp > ex.getSpiritualHealth()) {
                    ex.setSpiritualHealth(storedShp);
                    ex.markDirty();
                }
            }

            if (serverLevel.addFreshEntity(entity)) {
                serverLevel.sendParticles(
                        ParticleTypes.SQUID_INK,
                        entity.getX(),
                        entity.getY() + entity.getBbHeight() * 0.5D,
                        entity.getZ(),
                        10,
                        0.35D,
                        0.4D,
                        0.35D,
                        0.06D
                );
                stack.shrink(1);
                deployed++;
            }
        }
        if (deployed > 0) {
            player.getInventory().setChanged();
        }
        return deployed;
    }

    /**
     * Lord of Shadows passive: heals subordinates resting inside Shadow Storage items in inventory.
     */
    private static void healStoredShadowArmy(ServerPlayer player) {
        double basePct = AliAddonConfig.SHADOW_ULTIMATE_SHADOW_HEAL_PERCENT.get();
        if (basePct <= 0.0D) {
            return;
        }
        double healPct = basePct * RelicEffectHandler.getShadowHealMultiplier(player);
        boolean anyChanged = false;

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.isEmpty() || !stack.is(TensuraMaterialItems.SHADOW_STORAGE.get())) {
                continue;
            }
            CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
            CustomData bucketData = stack.get(DataComponents.BUCKET_ENTITY_DATA);
            if (customData == null || bucketData == null) {
                continue;
            }
            // Read-only fast-path via getUnsafe() to avoid deep-copying full entity NBT for healthy subordinates
            @SuppressWarnings("deprecation")
            CompoundTag roCustom = customData.getUnsafe();
            @SuppressWarnings("deprecation")
            CompoundTag roEntity = bucketData.getUnsafe();

            double maxHp = roCustom.getDouble(TAG_SHADOW_MAX_HP);
            double curHp = roEntity.contains("Health") ? roEntity.getFloat("Health") : roCustom.getDouble("ShadowHP");
            double maxShp = roCustom.getDouble(TAG_SHADOW_MAX_SHP);
            double curShp = roCustom.getDouble("ShadowSHP");

            boolean needsHp = maxHp > 0.0D && curHp < maxHp;
            boolean needsShp = maxShp > 0.0D && curShp < maxShp;
            if (!needsHp && !needsShp) {
                continue;
            }

            CompoundTag customTag = customData.copyTag();
            CompoundTag entityTag = bucketData.copyTag();

            if (needsHp) {
                double newHp = Math.min(maxHp, curHp + maxHp * healPct);
                entityTag.putFloat("Health", (float) newHp);
                customTag.putDouble("ShadowHP", newHp);
            }
            if (needsShp) {
                double newShp = Math.min(maxShp, curShp + maxShp * healPct);
                customTag.putDouble("ShadowSHP", newShp);
            }

            stack.set(DataComponents.BUCKET_ENTITY_DATA, CustomData.of(entityTag));
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(customTag));
            anyChanged = true;
        }
        if (anyChanged) {
            player.getInventory().setChanged();
        }
    }

    // ==================== Spatial Blink ====================

    public static void handleSpatialBlink(ManasSkillInstance instance, LivingEntity caster, int modeIndex, boolean isUltimate) {
        if (caster.level().isClientSide()) {
            return;
        }
        if (SkillUtils.shouldCancelTeleportation(caster)) {
            sendActionBar(caster, Component.translatable("tensura.skill.spatial_blockade").withStyle(ChatFormatting.RED));
            return;
        }
        Level level = caster.level();
        double baseRange = isUltimate
                ? AliAddonConfig.SHADOW_ULTIMATE_BLINK_RANGE.get()
                : AliAddonConfig.SHADOW_UNIQUE_BLINK_RANGE.get();
        double range = instance.isMastered(caster) ? baseRange * 1.5D : baseRange;

        BlockHitResult hit = ObjectSelectionHelper.getPlayerPOVHitResult(level, caster, ClipContext.Fluid.NONE, range);
        BlockPos dest = hit.getBlockPos().relative(hit.getDirection());
        if (level.getBlockState(dest).is(TensuraBlockTags.LABYRINTH_BLOCKS)) {
            level.playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                    TensuraSoundEvents.GENERIC_CAST_FAIL.get(), TensuraSkill.ABILITY_SOUND, 1.0F, 1.0F);
            return;
        }

        double dist = Math.sqrt(caster.distanceToSqr(dest.getX() + 0.5D, dest.getY(), dest.getZ() + 0.5D));
        double costMult = isUltimate
                ? AliAddonConfig.SHADOW_ULTIMATE_WARP_COST_MULTIPLIER.get()
                : AliAddonConfig.SHADOW_UNIQUE_WARP_COST_MULTIPLIER.get();
        double mpCost = RelicEffectHandler.getAdjustedShadowMpCost(caster, dist * 6.0D * costMult);
        if (!consumeMagicules(caster, mpCost)) {
            sendActionBar(caster, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost)
                    .withStyle(ChatFormatting.RED));
            return;
        }

        ISpatialMovement.warp(caster, dest.getX() + 0.5D, dest.getY(), dest.getZ() + 0.5D);
        instance.addMasteryPoint(caster);
        instance.setCoolDown(isUltimate ? (instance.isMastered(caster) ? 1 : 2) : (instance.isMastered(caster) ? 3 : 5), modeIndex);
        instance.markDirty();
    }

    // ==================== Passive Shadow Veil ====================

    private static void tickShadowVeil(ServerPlayer player) {
        boolean ultActive = hasToggledOrUnlocked(player, ModSkills.LORD_OF_SHADOWS.get(), true);
        boolean uniqueActive = !ultActive && hasToggledOrUnlocked(player, ModSkills.SHADOW_SOVEREIGN.get(), true);
        boolean active = ultActive || uniqueActive;

        if (!active) {
            AttributeModifierHelper.syncTransientModifier(player, Attributes.MOVEMENT_SPEED, MOD_SHADOW_SPEED, false, 0.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.AUTO_MELEE_DODGE_CHANCE, MOD_SHADOW_MELEE_DODGE, false, 0.0D, AttributeModifier.Operation.ADD_VALUE);
            AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.AUTO_PROJECTILE_DODGE_CHANCE, MOD_SHADOW_PROJ_DODGE, false, 0.0D, AttributeModifier.Operation.ADD_VALUE);
            return;
        }

        // Night Vision while Shadow Veil is toggled ON (20s refreshed at 12s to avoid vanilla's 10s blink)
        MobEffectInstance existingNv = player.getEffect(MobEffects.NIGHT_VISION);
        if (existingNv == null || existingNv.getDuration() <= 240) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
        }

        boolean inDarkOrShadow = player.hasEffect(TensuraMobEffects.getReference(TensuraMobEffects.SHADOW_STEP))
                || player.level().getMaxLocalRawBrightness(player.blockPosition()) <= 9;

        double speedBonus = ultActive ? (inDarkOrShadow ? 0.22D : 0.12D) : (inDarkOrShadow ? 0.14D : 0.06D);
        double dodgeBonus = ultActive ? (inDarkOrShadow ? 18.0D : 10.0D) : (inDarkOrShadow ? 10.0D : 5.0D);

        AttributeModifierHelper.syncTransientModifier(player, Attributes.MOVEMENT_SPEED, MOD_SHADOW_SPEED, true, speedBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.AUTO_MELEE_DODGE_CHANCE, MOD_SHADOW_MELEE_DODGE, true, dodgeBonus, AttributeModifier.Operation.ADD_VALUE);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.AUTO_PROJECTILE_DODGE_CHANCE, MOD_SHADOW_PROJ_DODGE, true, dodgeBonus, AttributeModifier.Operation.ADD_VALUE);
    }

    private static boolean hasToggledOrUnlocked(LivingEntity entity, ManasSkill skill, boolean requireToggled) {
        Optional<ManasSkillInstance> opt = SkillAPI.getSkillsFrom(entity).getSkill(skill);
        if (opt.isEmpty() || opt.get().getMastery() < 0.0D) {
            return false;
        }
        return !requireToggled || opt.get().isToggled();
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

    private static void playEvolutionSound(LivingEntity entity) {
        entity.level().playSound(
                null,
                entity.blockPosition(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                SoundSource.PLAYERS,
                0.95F,
                0.95F
        );
    }

    private static void sendActionBar(LivingEntity entity, Component msg) {
        if (entity instanceof ServerPlayer player) {
            player.displayClientMessage(msg, true);
        }
    }

    private static void sendChat(LivingEntity entity, Component msg) {
        if (entity instanceof ServerPlayer player) {
            player.sendSystemMessage(msg);
        }
    }
}
