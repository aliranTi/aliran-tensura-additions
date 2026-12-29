package com.ali.tensuraaliaddon.skill.command;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.ali.tensuraaliaddon.relic.RelicEffectHandler;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.network.api.util.Changeable;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.TensuraSkill;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.damage.TensuraDamageSource;
import io.github.manasmods.tensura.data.TensuraEntityTags;
import io.github.manasmods.tensura.data.TensuraSkillTags;
import io.github.manasmods.tensura.event.TensuraEntityEvents;
import io.github.manasmods.tensura.event.TensuraSkillEvents;
import io.github.manasmods.tensura.registry.effect.TensuraMobEffects;
import io.github.manasmods.tensura.registry.skill.UniqueSkills;
import io.github.manasmods.tensura.registry.sound.TensuraSoundEvents;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.effect.IEffect;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.SubordinateHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CommandEvolutionHelper {
    private static final int PERIODIC_CHECK_INTERVAL_TICKS = 40;
    private static final String TAG_COMMAND = "command";
    private static final Set<UUID> PENDING_CHECKS = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> IN_EVOLUTION = ConcurrentHashMap.newKeySet();

    private CommandEvolutionHelper() {
    }

    public static void registerEvents(IEventBus forgeBus) {
        // Trigger immediately when Commander reaches mastery
        SkillEvents.SKILL_MASTERY.register((instance, entity, newMastery) -> {
            if (entity instanceof ServerPlayer player && !player.level().isClientSide() && instance != null) {
                if (instance.getSkill().equals(UniqueSkills.COMMANDER.get())
                        && newMastery != null
                        && newMastery.get() != null
                        && newMastery.get() >= instance.getMaxMastery()) {
                    scheduleAcquisitionCheck(player);
                }
            }
            return EventResult.pass();
        });

        // Trigger immediately when Spearhead or Commander is unlocked
        SkillEvents.UNLOCK_SKILL.register((instance, entity, message) -> {
            if (entity instanceof ServerPlayer player && !player.level().isClientSide() && instance != null) {
                ManasSkill skill = instance.getSkill();
                if (skill.equals(UniqueSkills.SPEARHEAD.get()) || skill.equals(UniqueSkills.COMMANDER.get())) {
                    scheduleAcquisitionCheck(player);
                }
            }
            return EventResult.pass();
        });

        // Trigger immediately on Awakening
        TensuraEntityEvents.AWAKENING_EVENT.register((entity, canAwaken) -> {
            if (entity instanceof ServerPlayer player && !player.level().isClientSide()) {
                scheduleAcquisitionCheck(player);
            }
            return EventResult.pass();
        });

        // Safety net for commands or external skill modifications
        forgeBus.addListener(CommandEvolutionHelper::onPlayerTick);
        forgeBus.addListener(CommandEvolutionHelper::onPlayerLoggedOut);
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
        boolean pending = PENDING_CHECKS.remove(player.getUUID());
        if (!pending && (player.tickCount % PERIODIC_CHECK_INTERVAL_TICKS) != 0) {
            return;
        }
        if (meetsAcquisitionRequirements(player)) {
            tryAcquireLordOfCommand(player);
        }
    }

    private static void scheduleAcquisitionCheck(ServerPlayer player) {
        if (player != null) {
            PENDING_CHECKS.add(player.getUUID());
        }
    }

    /**
     * Requires:
     * - Commander MASTERED
     * - Spearhead UNLOCKED (mastery NOT required)
     * - True Demon Lord or True Hero Awakening (configurable)
     * - Minimum EP (configurable, default 1,000,000 EP)
     */
    public static boolean meetsAcquisitionRequirements(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        if (SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_COMMAND.get())) {
            return false;
        }
        if (!SkillUtils.isSkillMastered(entity, UniqueSkills.COMMANDER.get())
                || !SkillUtils.hasSkillFully(entity, UniqueSkills.SPEARHEAD.get())) {
            return false;
        }
        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        boolean requireAwakening = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.COMMAND_EVO_REQUIRE_AWAKENING.get();
        if (requireAwakening && !(existence.isTrueDemonLord() || existence.isTrueHero())) {
            return false;
        }
        double minEp = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.COMMAND_EVO_MIN_EP.get() : 1000000.0D;
        if (minEp > 0.0D && existence.getEP() < minEp) {
            return false;
        }
        return true;
    }

    public static boolean tryAcquireLordOfCommand(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return false;
        }
        UUID uuid = entity.getUUID();
        if (!IN_EVOLUTION.add(uuid)) {
            return false;
        }
        try {
            if (!meetsAcquisitionRequirements(entity)) {
                return false;
            }

            SkillStorage storage = SkillAPI.getSkillsFrom(entity);
            LordOfCommandSkill ultimateSkill = ModSkills.LORD_OF_COMMAND.get();

            boolean commanderWasToggled = storage.getSkill(UniqueSkills.COMMANDER.get())
                    .map(ManasSkillInstance::isToggled)
                    .orElse(false);

            TensuraSkillInstance ultimateInstance = new TensuraSkillInstance(ultimateSkill);
            ultimateInstance.setMastery(0.0D);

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

            syncFromBaseSkillsOnLearn(entity, inst, commanderWasToggled);
            inst.markDirty();
            storage.markDirty();

            MutableComponent announcement = Component.translatable(
                    "message.tensura_ali_addon.command_evolved",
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

    public static void syncFromBaseSkillsOnLearn(LivingEntity entity, ManasSkillInstance ultimateInstance, boolean forceToggleOn) {
        if (entity == null || ultimateInstance == null) {
            return;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);

        boolean shouldReplace = AliAddonConfig.SPEC.isLoaded() && AliAddonConfig.COMMAND_EVO_REPLACE_BASE_SKILLS.get();
        if (shouldReplace) {
            // Cleanly untoggle Commander first so its attribute modifiers are removed before forgetting
            storage.getSkill(UniqueSkills.COMMANDER.get()).ifPresent(cmdInst -> {
                if (cmdInst.isToggled()) {
                    cmdInst.setToggled(false);
                    cmdInst.onToggleOff(entity);
                }
            });
            storage.forgetSkill(UniqueSkills.COMMANDER.get());
            storage.forgetSkill(UniqueSkills.SPEARHEAD.get());
            storage.markDirty();
        }

        boolean autoToggle = forceToggleOn || (AliAddonConfig.SPEC.isLoaded() && AliAddonConfig.AUTO_TOGGLE_ON_LEARN.get());
        if (autoToggle && !ultimateInstance.isToggled()) {
            ultimateInstance.setToggled(true);
            ultimateInstance.onToggleOn(entity);
            ultimateInstance.markDirty();
        }
    }

    /**
     * Passive War Aura (onTick):
     * Grants both Spearhead and Inspiration to nearby allies/subordinates.
     * Unmastered Ultimate = Level II (amp 1), Mastered Ultimate = Level III (amp 2).
     */
    public static void tickWarAura(ManasSkillInstance instance, LivingEntity caster) {
        double radius = RelicEffectHandler.getAdjustedCommandAuraRadius(caster, AliAddonConfig.COMMAND_EVO_AURA_RADIUS.get());
        boolean inspireAllAllies = AliAddonConfig.COMMAND_EVO_INSPIRE_ALL_ALLIES.get();
        int amplifier = instance.isMastered(caster) ? 2 : 1;

        List<LivingEntity> nearbyAllies = caster.level().getEntitiesOfClass(
                LivingEntity.class,
                caster.getBoundingBox().inflate(radius),
                target -> !target.is(caster) && target.isAlive() && isAllyOrSubordinate(caster, target)
        );
        if (nearbyAllies.isEmpty()) {
            return;
        }

        Holder<MobEffect> spearheadEffect = TensuraMobEffects.getReference(TensuraMobEffects.SPEARHEAD);
        Holder<MobEffect> inspirationEffect = TensuraMobEffects.getReference(TensuraMobEffects.INSPIRATION);

        for (LivingEntity ally : nearbyAllies) {
            MobEffectInstance existingSpear = ally.getEffect(spearheadEffect);
            if (existingSpear == null || existingSpear.getAmplifier() < amplifier || existingSpear.getDuration() < 120) {
                ally.addEffect(new MobEffectInstance(spearheadEffect, 240, amplifier, false, false, false), caster);
            }

            boolean isDirectSubordinate = Objects.equals(SubordinateHelper.getSubordinateOwnerUUID(ally), caster.getUUID())
                    || SubordinateHelper.isSubordinate(caster, ally);
            if (inspireAllAllies || isDirectSubordinate) {
                MobEffectInstance existingInsp = ally.getEffect(inspirationEffect);
                if (existingInsp == null || existingInsp.getAmplifier() < amplifier || existingInsp.getDuration() < 120) {
                    ally.addEffect(new MobEffectInstance(inspirationEffect, 240, amplifier, false, false, false), caster);
                }
            }
        }
    }

    /**
     * Upgraded Spearhead formation command: cycles all subordinates in expanded radius
     * through Stay / Follow / Wander / Meat Shield.
     */
    public static void issueFormationOrder(ManasSkillInstance instance, Player player) {
        double radius = RelicEffectHandler.getAdjustedCommandAuraRadius(player, AliAddonConfig.COMMAND_EVO_AURA_RADIUS.get());
        List<Mob> subordinates = player.level().getEntitiesOfClass(
                Mob.class,
                player.getBoundingBox().inflate(radius),
                mob -> SubordinateHelper.isSubordinate(player, mob)
        );
        if (subordinates.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("tensura.telepathy.subordinate_all.not_found")
                            .setStyle(Style.EMPTY.withColor(ChatFormatting.AQUA)),
                    true
            );
            return;
        }

        CompoundTag tag = instance.getOrCreateTag();
        int command = tag.getInt(TAG_COMMAND);
        command = (command >= 4) ? 1 : command + 1;
        tag.putInt(TAG_COMMAND, command);
        instance.markDirty();

        MutableComponent message = Component.translatable("tensura.telepathy.subordinate_all.stay");
        for (Mob mob : subordinates) {
            switch (command) {
                case 2 -> {
                    SubordinateHelper.setFollow(mob);
                    message = Component.translatable("tensura.telepathy.subordinate_all.follow");
                }
                case 3 -> {
                    SubordinateHelper.setWander(mob);
                    message = Component.translatable("tensura.telepathy.subordinate_all.wander");
                }
                case 4 -> {
                    SubordinateHelper.setFollow(mob);
                    IEffect effect = TensuraStorages.getEffectFrom(mob);
                    effect.setMeatShield(true);
                    effect.markDirty();
                    message = Component.translatable("tensura.telepathy.subordinate_all.meat_shield");
                }
                default -> {
                    SubordinateHelper.setStay(mob);
                    IEffect effect = TensuraStorages.getEffectFrom(mob);
                    effect.setMeatShield(false);
                    effect.markDirty();
                    message = Component.translatable("tensura.telepathy.subordinate_all.stay");
                }
            }
        }

        player.swing(InteractionHand.MAIN_HAND, true);
        player.displayClientMessage(message.setStyle(Style.EMPTY.withColor(ChatFormatting.GOLD)), true);
        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                TensuraSoundEvents.GENERIC_CAST.get(),
                TensuraSkill.ABILITY_SOUND,
                1.0F,
                1.0F
        );
    }

    /**
     * Signature Ultimate Mode: Sovereign Rally
     * Heals, cleanses harmful effects, and empowers caster + all allies/subordinates in radius.
     */
    public static boolean triggerSovereignRally(ManasSkillInstance instance, LivingEntity caster) {
        double mpCost = RelicEffectHandler.getAdjustedRallyMpCost(caster, AliAddonConfig.COMMAND_EVO_RALLY_MP_COST.get());
        boolean isCreative = caster instanceof Player p && p.isCreative();

        if (mpCost > 0.0D && !isCreative) {
            IExistence existence = TensuraStorages.getExistenceFrom(caster);
            if (existence.getMagicule() < mpCost) {
                sendActionBar(caster, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost)
                        .withStyle(ChatFormatting.RED));
                caster.level().playSound(
                        null,
                        caster.getX(),
                        caster.getY(),
                        caster.getZ(),
                        TensuraSoundEvents.GENERIC_CAST_FAIL.get(),
                        TensuraSkill.ABILITY_SOUND,
                        1.0F,
                        1.0F
                );
                return false;
            }
            existence.setMagicule(Math.max(0.0D, existence.getMagicule() - mpCost));
            existence.markDirty();
        }

        double radius = RelicEffectHandler.getAdjustedCommandAuraRadius(caster, AliAddonConfig.COMMAND_EVO_AURA_RADIUS.get());
        float healPct = AliAddonConfig.COMMAND_EVO_RALLY_HEAL_PERCENT.get().floatValue();
        int durationTicks = AliAddonConfig.COMMAND_EVO_RALLY_DURATION_SECONDS.get() * 20;
        int surgeAmp = instance.isMastered(caster) ? 3 : 2; // Level III (unmastered) or IV (mastered)

        List<LivingEntity> targets = new ArrayList<>();
        targets.add(caster);
        targets.addAll(caster.level().getEntitiesOfClass(
                LivingEntity.class,
                caster.getBoundingBox().inflate(radius),
                entity -> !entity.is(caster) && entity.isAlive() && isAllyOrSubordinate(caster, entity)
        ));

        Holder<MobEffect> spearheadEffect = TensuraMobEffects.getReference(TensuraMobEffects.SPEARHEAD);
        Holder<MobEffect> inspirationEffect = TensuraMobEffects.getReference(TensuraMobEffects.INSPIRATION);

        for (LivingEntity ally : targets) {
            if (healPct > 0.0F) {
                ally.heal(ally.getMaxHealth() * healPct);
            }
            cleanseHarmfulEffects(ally);

            ally.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, durationTicks, 1, false, true, true), caster);
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, durationTicks, 1, false, true, true), caster);
            ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, durationTicks, 1, false, true, true), caster);

            if (!ally.is(caster)) {
                ally.addEffect(new MobEffectInstance(spearheadEffect, durationTicks, surgeAmp, false, false, true), caster);
                ally.addEffect(new MobEffectInstance(inspirationEffect, durationTicks, surgeAmp, false, false, true), caster);
            }

            if (caster.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.TOTEM_OF_UNDYING,
                        ally.getX(),
                        ally.getY() + ally.getBbHeight() * 0.6D,
                        ally.getZ(),
                        12,
                        0.45D,
                        0.5D,
                        0.45D,
                        0.15D
                );
            }
        }

        caster.level().playSound(
                null,
                caster.getX(),
                caster.getY(),
                caster.getZ(),
                SoundEvents.BEACON_ACTIVATE,
                TensuraSkill.ABILITY_SOUND,
                1.0F,
                1.15F
        );

        instance.addMasteryPoint(caster);
        instance.markDirty();

        int allyCount = Math.max(0, targets.size() - 1);
        MutableComponent msg = Component.translatable("message.tensura_ali_addon.rally_success", allyCount)
                .withStyle(ChatFormatting.GOLD);
        sendActionBar(caster, msg);
        return true;
    }

    /**
     * Upgraded Spearhead Fallen Inheritance:
     * Collects eligible skills from fallen subordinates within expanded range (or entire dimension if range == 0).
     */
    public static void handleSubordinateDeath(
            ManasSkillInstance instance,
            LivingEntity owner,
            LivingEntity subordinate,
            DamageSource source
    ) {
        if ((Object) source instanceof TensuraDamageSource tds && tds.tensura$isNotActualDeath()) {
            return;
        }
        if (subordinate.getType().is(TensuraEntityTags.NO_SKILL_PLUNDER)) {
            return;
        }
        if (subordinate instanceof Player && !subordinate.level().getLevelData().isHardcore()) {
            return;
        }

        double maxRange = AliAddonConfig.COMMAND_EVO_FALLEN_RANGE.get();
        if (maxRange > 0.0D && owner.distanceToSqr(subordinate) > maxRange * maxRange) {
            return;
        }

        List<ManasSkillInstance> collectible = List.copyOf(
                SkillAPI.getSkillsFrom(subordinate).getLearnedSkills().stream()
                        .filter(CommandEvolutionHelper::canCollectFallenSkill)
                        .toList()
        );
        if (collectible.isEmpty()) {
            return;
        }

        for (ManasSkillInstance skillInst : collectible) {
            if (skillInst.isTemporarySkill() || skillInst.getMastery() < 0.0D) {
                continue;
            }
            if (skillInst.getSkill().equals(instance.getSkill())) {
                continue;
            }

            Changeable<ManasSkill> plundered = Changeable.of(skillInst.getSkill());
            if (TensuraSkillEvents.SKILL_PLUNDER.invoker().plunder(subordinate, owner, true, plundered).isFalse()) {
                continue;
            }
            ManasSkill finalSkill = plundered.get();
            if (finalSkill == null) {
                continue;
            }

            ManasSkillInstance newInstance = finalSkill.createDefaultInstance();
            MutableComponent message = Component.translatable(
                    "tensura.skill.acquire_fallen",
                    newInstance.getChatDisplayName(true),
                    subordinate.getName()
            ).setStyle(Style.EMPTY.withColor(ChatFormatting.GOLD));

            if (!SkillHelper.learnSkill(owner, newInstance, instance.getRemoveTime(), message)) {
                continue;
            }

            subordinate.sendSystemMessage(Component.translatable(
                    "tensura.skill.forget.stolen",
                    finalSkill.getChatDisplayName(true),
                    owner.getName()
            ));
            SkillAPI.getSkillsFrom(subordinate).forgetSkill(finalSkill);
            instance.addMasteryPoint(owner);

            if (owner instanceof Player player) {
                player.playNotifySound(SoundEvents.PLAYER_LEVELUP, TensuraSkill.ABILITY_SOUND, 0.5F, 1.0F);
            }
        }
    }

    public static boolean canCollectFallenSkill(ManasSkillInstance skillInstance) {
        if (skillInstance == null) {
            return false;
        }
        if (skillInstance.is(TensuraSkillTags.NO_PLUNDERING)) {
            return false;
        }
        if (!skillInstance.is(TensuraSkillTags.SKILLS)) {
            return false;
        }
        return !skillInstance.is(TensuraSkillTags.ULTIMATE_SKILLS);
    }

    private static boolean isAllyOrSubordinate(LivingEntity caster, LivingEntity candidate) {
        return candidate.isAlliedTo(caster)
                || SubordinateHelper.isSubordinate(caster, candidate)
                || SubordinateHelper.isAlly(caster, candidate);
    }

    private static void cleanseHarmfulEffects(LivingEntity entity) {
        List<Holder<MobEffect>> toRemove = new ArrayList<>();
        for (MobEffectInstance effectInst : entity.getActiveEffects()) {
            if (effectInst.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                toRemove.add(effectInst.getEffect());
            }
        }
        for (Holder<MobEffect> effect : toRemove) {
            entity.removeEffect(effect);
        }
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
