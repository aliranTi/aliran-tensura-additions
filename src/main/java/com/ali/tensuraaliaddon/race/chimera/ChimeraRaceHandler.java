package com.ali.tensuraaliaddon.race.chimera;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.item.ChimeraCoreItem;
import com.ali.tensuraaliaddon.item.ChimericArmamentHelper;
import com.ali.tensuraaliaddon.item.ChimericGreatswordItem;
import com.ali.tensuraaliaddon.network.ChimeraActionPayload;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.ReincarnationRaceInjector;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import com.ali.tensuraaliaddon.registry.ModRaces;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.ali.tensuraaliaddon.skill.intrinsic.ShiftingFleshSkill;
import com.ali.tensuraaliaddon.util.AttributeModifierHelper;
import io.github.manasmods.manascore.attribute.api.ManasCoreAttributes;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.race.RaceUtils;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core runtime handler for the Spiritual Chimera lineage:
 * 1) Injects lesser_chimera into Tensura's Reincarnation starting races.
 * 2) Enforces zero passive Magicule regen in Stages 1-3 (50% at Stage 4, 100% at Stage 5).
 * 3) Runs Predatory Sustain: hit siphon (HP + MP) and Lethal Harvest on kills.
 * 4) Tracks entity trait absorption & weapon kills, syncing ChimeraData to clients.
 * 5) Applies the 5 permanent Mobility/Utility traits (Aquatic, Winged, Leaping, Nocturnal, Thermal)
 *    and retained Stage 3 branch heritage passives on Apex Chimera / Absolute Being.
 * 6) Dispatches Tensura's native Racial Ability keybind (R = selectable active, Shift + R = Genome GUI).
 */
public final class ChimeraRaceHandler {
    private static final String CHIMERA_RACE_ID = TensuraAliAddon.MOD_ID + ":lesser_chimera";

    private static final ResourceLocation MOD_MAGICULE_REGEN_LOCK = rl("chimera_magicule_regen_lock");
    private static final ResourceLocation MOD_AQUATIC_SWIM = rl("chimera_aquatic_swim");
    private static final ResourceLocation MOD_AQUATIC_MINING = rl("chimera_aquatic_mining");
    private static final ResourceLocation MOD_LEAPING_JUMP = rl("chimera_leaping_jump");
    private static final ResourceLocation MOD_LEAPING_FALL = rl("chimera_leaping_fall");
    private static final ResourceLocation MOD_LEAPING_STEP = rl("chimera_leaping_step");
    private static final ResourceLocation MOD_LEAPING_SPEED = rl("chimera_leaping_speed");
    private static final ResourceLocation MOD_HERITAGE_FERAL_DMG = rl("chimera_heritage_feral_dmg");
    private static final ResourceLocation MOD_HERITAGE_UMBRAL_DODGE = rl("chimera_heritage_umbral_dodge");
    private static final ResourceLocation MOD_HERITAGE_ARCANE_CHANT = rl("chimera_heritage_arcane_chant");
    private static final ResourceLocation MOD_MILESTONE_HP = rl("chimera_milestone_hp");
    private static final ResourceLocation MOD_MILESTONE_SHP = rl("chimera_milestone_shp");
    private static final ResourceLocation MOD_MILESTONE_TOUGHNESS = rl("chimera_milestone_toughness");
    private static final ResourceLocation MOD_MILESTONE_ATTACK = rl("chimera_milestone_attack");
    private static final ResourceLocation MOD_MILESTONE_MP = rl("chimera_milestone_mp");
    private static final ResourceLocation MOD_MILESTONE_AP = rl("chimera_milestone_ap");
    private static final ResourceLocation MOD_MILESTONE_KB = rl("chimera_milestone_kb");

    private record PendingGreatswordSwing(long gameTime, UUID targetUuid, float attackStrength, boolean isCrit) {
    }

    private static final Set<UUID> WINGED_FLIGHT_GRANTED = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Long> LAST_COMBAT_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, PendingGreatswordSwing> PENDING_GREATSWORD_SWING = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> RIB_AEGIS_RAISE_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> RIB_AEGIS_PARRY_CD_UNTIL = new ConcurrentHashMap<>();
    private static final ThreadLocal<Boolean> IN_HEAVY_SWEEP = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Boolean> IN_SHIELD_SPIKES = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private ChimeraRaceHandler() {
    }

    public static void register(IEventBus modBus, IEventBus forgeBus) {
        modBus.addListener(ChimeraRaceHandler::onCommonSetup);
        forgeBus.addListener(ChimeraRaceHandler::onServerAboutToStart);
        forgeBus.addListener(ChimeraRaceHandler::onPlayerLoggedIn);
        forgeBus.addListener(ChimeraRaceHandler::onPlayerRespawn);
        forgeBus.addListener(ChimeraRaceHandler::onPlayerLoggedOut);
        forgeBus.addListener(ChimeraRaceHandler::onStartTracking);
        forgeBus.addListener(ChimeraRaceHandler::onPlayerTick);
        forgeBus.addListener(EventPriority.HIGH, ChimeraRaceHandler::onAttackEntity);
        forgeBus.addListener(EventPriority.NORMAL, ChimeraRaceHandler::onLivingUseItemStart);
        forgeBus.addListener(EventPriority.NORMAL, ChimeraRaceHandler::onLivingUseItemStop);
        forgeBus.addListener(EventPriority.NORMAL, ChimeraRaceHandler::onLivingShieldBlock);
        forgeBus.addListener(EventPriority.NORMAL, ChimeraRaceHandler::onLivingIncomingDamage);
        forgeBus.addListener(EventPriority.NORMAL, ChimeraRaceHandler::onLivingDamagePost);
        forgeBus.addListener(EventPriority.HIGH, ChimeraRaceHandler::onPlayerDeathPurgeSymbiotic);
        forgeBus.addListener(EventPriority.NORMAL, ChimeraRaceHandler::onLivingDeath);
        forgeBus.addListener(EventPriority.LOWEST, ChimeraRaceHandler::onLivingDrops);
        forgeBus.addListener(EventPriority.HIGH, ChimeraRaceHandler::onItemToss);
        forgeBus.addListener(EventPriority.HIGH, ChimeraRaceHandler::onEntityJoinLevel);
        forgeBus.addListener(EventPriority.NORMAL, ChimeraRaceHandler::onMobEffectAdded);
    }

    private static void onMobEffectAdded(MobEffectEvent.Added event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            ChimeraGenomeEffects.onMobEffectAdded(player, event.getEffectInstance());
        }
    }

    private static void onItemToss(ItemTossEvent event) {
        ItemEntity entity = event.getEntity();
        if (entity != null && ChimericArmamentHelper.isSymbioticItem(entity.getItem())) {
            event.setCanceled(true);
            entity.discard();
            Player player = event.getPlayer();
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.tensura_ali_addon.chimeric_armament_vanished")
                                .withStyle(ChatFormatting.GRAY),
                        true
                );
            }
        }
    }

    private static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof ItemEntity itemEntity
                && ChimericArmamentHelper.isSymbioticItem(itemEntity.getItem())) {
            itemEntity.discard();
            event.setCanceled(true);
        }
    }

    private static void onPlayerDeathPurgeSymbiotic(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer dyingPlayer) {
            ChimericArmamentHelper.purgeAllSymbioticItems(dyingPlayer);
        }
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ChimeraRaceHandler::injectIntoStartingRaces);
    }

    private static void onServerAboutToStart(ServerAboutToStartEvent event) {
        injectIntoStartingRaces();
    }

    public static void injectIntoStartingRaces() {
        boolean addRace = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.CHIMERA_ADD_TO_STARTING_RACES.get();
        ReincarnationRaceInjector.injectStartingRace(CHIMERA_RACE_ID, addRace, "Lesser Chimera");
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            refreshPlayerState(player, true);
        }
    }

    private static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            refreshPlayerState(player, true);
        }
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() != null) {
            UUID id = event.getEntity().getUUID();
            WINGED_FLIGHT_GRANTED.remove(id);
            LAST_COMBAT_TICK.remove(id);
            PENDING_GREATSWORD_SWING.remove(id);
            RIB_AEGIS_RAISE_TICK.remove(id);
            RIB_AEGIS_PARRY_CD_UNTIL.remove(id);
            ChimeraGenomeEffects.clearPlayerState(id);
        }
    }

    private static void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player == null || player.level().isClientSide() || !(event.getTarget() instanceof LivingEntity target)) {
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof ChimericGreatswordItem)) {
            return;
        }
        float strength = player.getAttackStrengthScale(0.5F);
        boolean isCrit = strength > 0.9F
                && player.fallDistance > 0.0F
                && !player.onGround()
                && !player.onClimbable()
                && !player.isInWater()
                && !player.hasEffect(MobEffects.BLINDNESS)
                && !player.isPassenger()
                && !player.isSprinting();
        PENDING_GREATSWORD_SWING.put(
                player.getUUID(),
                new PendingGreatswordSwing(player.level().getGameTime(), target.getUUID(), strength, isCrit)
        );
    }

    private static void onLivingUseItemStart(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity() instanceof ServerPlayer player
                && !player.level().isClientSide()
                && ChimericArmamentHelper.isRibAegis(event.getItem())) {
            RIB_AEGIS_RAISE_TICK.put(player.getUUID(), player.level().getGameTime());
        }
    }

    private static void onLivingUseItemStop(LivingEntityUseItemEvent.Stop event) {
        if (event.getEntity() instanceof ServerPlayer player
                && !player.level().isClientSide()
                && ChimericArmamentHelper.isRibAegis(event.getItem())) {
            UUID uuid = player.getUUID();
            Long raised = RIB_AEGIS_RAISE_TICK.remove(uuid);
            if (raised != null && raised >= 0L) {
                long now = player.level().getGameTime();
                // Anti-spam cooldown (1.5s) whenever raising & lowering Rib Aegis without landing a Parry
                long missCdUntil = now + 30L;
                RIB_AEGIS_PARRY_CD_UNTIL.merge(uuid, missCdUntil, Math::max);
            }
        }
    }

    private static void onLivingShieldBlock(LivingShieldBlockEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer defender)
                || defender.level().isClientSide()
                || !event.getBlocked()
                || Boolean.TRUE.equals(IN_SHIELD_SPIKES.get())) {
            return;
        }
        ItemStack useItem = defender.getUseItem();
        if (!ChimericArmamentHelper.isRibAegis(useItem)) {
            return;
        }
        net.minecraft.world.InteractionHand otherHand = (defender.getUsedItemHand() == net.minecraft.world.InteractionHand.OFF_HAND)
                ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND;
        if (ChimericArmamentHelper.isTwoHandedLivingWeapon(defender.getItemInHand(otherHand))) {
            event.setBlocked(false);
            defender.stopUsingItem();
            return;
        }

        UUID uuid = defender.getUUID();
        long now = defender.level().getGameTime();
        long raiseTick = RIB_AEGIS_RAISE_TICK.getOrDefault(uuid, -1000L);
        long parryCdUntil = RIB_AEGIS_PARRY_CD_UNTIL.getOrDefault(uuid, 0L);
        int parryWindow = AliAddonConfig.SPEC.isLoaded()
                ? AliAddonConfig.CHIMERA_SHIELD_PARRY_WINDOW_TICKS.get() : 8;
        boolean isParry = ChimericArmamentHelper.isWithinParryWindow(now, raiseTick, parryWindow, parryCdUntil);

        float blockedDamage = event.getBlockedDamage();
        int stage = Math.max(1, getChimeraStage(defender));
        int tier = ChimericArmamentHelper.getStoredTier(useItem);
        DamageSource source = event.getDamageSource();
        LivingEntity meleeAttacker = (source != null && source.getDirectEntity() instanceof LivingEntity le && le != defender)
                ? le : null;
        ServerLevel level = defender.serverLevel();

        if (isParry) {
            event.setShieldDamage(0.0F);
            int parryCdTicks = AliAddonConfig.SPEC.isLoaded()
                    ? AliAddonConfig.CHIMERA_SHIELD_PARRY_COOLDOWN_TICKS.get() : 40;
            RIB_AEGIS_RAISE_TICK.put(uuid, -1000L);
            RIB_AEGIS_PARRY_CD_UNTIL.put(uuid, now + parryCdTicks);

            // Recover 2% Max MP & 2% Max AP on Perfect Parry
            double maxMp = defender.getAttributeValue(TensuraAttributes.MAX_MAGICULE);
            double maxAp = defender.getAttributeValue(TensuraAttributes.MAX_AURA);
            restoreMagicules(defender, maxMp * 0.02D);
            restoreAura(defender, maxAp * 0.02D);

            if (meleeAttacker != null && meleeAttacker.isAlive()) {
                double parryCap = AliAddonConfig.SPEC.isLoaded()
                        ? AliAddonConfig.CHIMERA_SHIELD_PARRY_SPIKE_CAP.get() : 65.0D;
                float spikeDmg = ChimericArmamentHelper.computeParrySpikeDamage(blockedDamage, stage, tier, parryCap);
                IN_SHIELD_SPIKES.set(Boolean.TRUE);
                try {
                    meleeAttacker.hurt(defender.damageSources().thorns(defender), spikeDmg);
                } finally {
                    IN_SHIELD_SPIKES.set(Boolean.FALSE);
                }
                Vec3 push = meleeAttacker.position().subtract(defender.position());
                double hLen = Math.hypot(push.x, push.z);
                if (hLen > 1.0e-4D) {
                    meleeAttacker.push((push.x / hLen) * 0.85D, 0.34D, (push.z / hLen) * 0.85D);
                    meleeAttacker.hurtMarked = true;
                }
                meleeAttacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3));
                meleeAttacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 1));
            }

            ModNetwork.sendRibAegisParry(defender);
            Vec3 look = defender.getLookAngle().normalize();
            level.sendParticles(ParticleTypes.CRIT,
                    defender.getX() + look.x * 0.9D, defender.getEyeY() - 0.3D, defender.getZ() + look.z * 0.9D,
                    18, 0.45D, 0.45D, 0.45D, 0.16D);
            level.sendParticles(ParticleTypes.CRIMSON_SPORE,
                    defender.getX() + look.x * 0.8D, defender.getEyeY() - 0.3D, defender.getZ() + look.z * 0.8D,
                    16, 0.35D, 0.40D, 0.35D, 0.08D);
            level.playSound(null, defender.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0F, 1.45F);
            level.playSound(null, defender.blockPosition(), SoundEvents.BONE_BLOCK_BREAK, SoundSource.PLAYERS, 1.0F, 0.72F);
            defender.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.rib_aegis_parry")
                            .withStyle(ChatFormatting.GOLD),
                    true
            );
            markInCombat(defender);
        } else {
            markInCombat(defender);
        }
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof LivingEntity target) {
            ModNetwork.syncChimeraVisualTo(target, viewer);
        }
    }

    public static void markInCombat(Player player) {
        if (player != null && !player.level().isClientSide()) {
            LAST_COMBAT_TICK.put(player.getUUID(), player.level().getGameTime());
        }
    }

    public static int getCombatLockRemainingTicks(Player player) {
        if (player == null || player.level().isClientSide() || player.isCreative()) {
            return 0;
        }
        int lockSec = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_GENOME_COMBAT_LOCK_SECONDS.get() : 10;
        if (lockSec <= 0) {
            return 0;
        }
        Long last = LAST_COMBAT_TICK.get(player.getUUID());
        if (last == null) {
            return 0;
        }
        long elapsed = player.level().getGameTime() - last;
        long lockTicks = lockSec * 20L;
        return elapsed >= lockTicks ? 0 : (int) Math.max(0L, lockTicks - elapsed);
    }

    public static boolean isGenomeSwapLocked(long nowTick, long lastCombatTick, int lockSeconds) {
        return ChimeraData.isGenomeSwapLocked(nowTick, lastCombatTick, lockSeconds);
    }

    /**
     * Authoritative server handler for ChimeraGenomeScreen C2S actions:
     * - TOGGLE_MOBILITY: instant anytime if unlocked.
     * - TOGGLE_GENOME_SLOT: requires out-of-combat (10s default) and respects stage slot limit.
     * - SELECT_RACIAL_ACTIVE: allowed anytime while R active is not on cooldown and active is unlocked.
     */
    public static void handleClientAction(ServerPlayer player, ChimeraActionPayload payload) {
        if (player == null || payload == null || !player.isAlive()) {
            return;
        }
        int stage = getChimeraStage(player);
        if (stage <= 0) {
            return;
        }
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);

        switch (payload.actionOrdinal()) {
            case ChimeraActionPayload.ACTION_TOGGLE_MOBILITY -> {
                ChimeraTrait trait = ChimeraTrait.fromId(payload.targetId());
                if (trait != null && trait.isMobility() && data.isTraitUnlocked(trait)) {
                    data.toggleMobilityTrait(trait);
                    refreshPlayerState(player, true);
                }
            }
            case ChimeraActionPayload.ACTION_TOGGLE_GENOME_SLOT -> {
                ChimeraTrait trait = ChimeraTrait.fromId(payload.targetId());
                if (trait == null || !trait.isGenome() || !data.isTraitUnlocked(trait)) {
                    ModNetwork.syncChimeraData(player, false);
                    return;
                }
                int combatRem = getCombatLockRemainingTicks(player);
                if (combatRem > 0) {
                    int sec = Math.max(1, (combatRem + 19) / 20);
                    player.displayClientMessage(
                            Component.translatable("message.tensura_ali_addon.chimera_genome_combat_locked", sec)
                                    .withStyle(ChatFormatting.RED),
                            true
                    );
                    ModNetwork.syncChimeraData(player, false);
                    return;
                }
                boolean wasEquipped = data.isGenomeTraitEquipped(trait);
                boolean ok = data.toggleGenomeTrait(trait, stage);
                if (!ok && !wasEquipped) {
                    player.displayClientMessage(
                            Component.translatable("message.tensura_ali_addon.chimera_genome_slots_full",
                                            ChimeraData.getGenomeSlotsForStage(stage))
                                    .withStyle(ChatFormatting.YELLOW),
                            true
                    );
                } else if (ok && wasEquipped) {
                    java.util.List<String> trimmed = data.clampEquippedSlots(stage);
                    if (!trimmed.isEmpty()) {
                        ChimeraTrait firstRemoved = ChimeraTrait.fromId(trimmed.get(0));
                        Component removedName = firstRemoved != null
                                ? Component.translatable(firstRemoved.getNameKey())
                                : Component.literal(trimmed.get(0));
                        player.displayClientMessage(
                                Component.translatable("message.tensura_ali_addon.chimera_genome_auto_trimmed",
                                                removedName, trimmed.size())
                                        .withStyle(ChatFormatting.YELLOW),
                                true
                        );
                    }
                }
                refreshPlayerState(player, true);
            }
            case ChimeraActionPayload.ACTION_SELECT_RACIAL_ACTIVE -> {
                ChimeraRacialActive active = ChimeraRacialActive.fromId(payload.targetId());
                long now = player.level().getGameTime();
                if (data.isRacialActiveOnCooldown(now)) {
                    long remSec = Math.max(1L, (data.getRacialActiveCooldownUntilTick() - now + 19L) / 20L);
                    player.displayClientMessage(
                            Component.translatable("message.tensura_ali_addon.chimera_active_switch_cooldown", remSec)
                                    .withStyle(ChatFormatting.RED),
                            true
                    );
                    ModNetwork.syncChimeraData(player, false);
                    return;
                }
                if (data.selectRacialActive(active)) {
                    ModNetwork.syncChimeraData(player, false);
                }
            }
            case ChimeraActionPayload.ACTION_EVOLVE_CHIMERIC_PREDATOR -> ChimeraPredationHelper.tryConvertToChimericPredator(player);
            case ChimeraActionPayload.ACTION_TOGGLE_MIMIC_PIN -> ChimeraPredationHelper.toggleMimicPin(player, payload.targetId());
            case ChimeraActionPayload.ACTION_DISCARD_ACTIVE_MIMIC -> ChimeraPredationHelper.discardActiveMimic(player, payload.targetId());
            case ChimeraActionPayload.ACTION_REMANIFEST_MIMIC_SAMPLE -> ChimeraPredationHelper.remanifestMimicSample(player, payload.targetId());
            case ChimeraActionPayload.ACTION_REMOVE_MIMIC_SAMPLE -> ChimeraPredationHelper.removeMimicSample(player, payload.targetId());
            case ChimeraActionPayload.ACTION_TOGGLE_ORNAMENT -> {
                data.toggleOrnamentVisible();
                ModNetwork.syncChimeraData(player, false);
                ModNetwork.syncChimeraVisual(player);
            }
            case ChimeraActionPayload.ACTION_MORPH_WEAPON ->
                    ShiftingFleshSkill.handleArsenalRadialSelect(player, payload.targetId());
            case ChimeraActionPayload.ACTION_RETRACT_WEAPON ->
                    ShiftingFleshSkill.handleArsenalRadialRetract(player);
            default -> {
            }
        }
    }

    /**
     * Intermediate Winged Membrane tier (Stages 2-3): grants authentic Elytra flight regardless of chestplate armor.
     * Stage 1 uses slow-fall air glide; Stages 4-5 upgrade to full creative/winged flight (mayfly).
     */
    public static boolean canUseChimeraElytraFlight(LivingEntity entity) {
        if (!(entity instanceof Player player) || !player.isAlive() || player.isSpectator()) {
            return false;
        }
        if (player.getAbilities().flying) {
            return false;
        }
        int stage = getChimeraStage(player);
        if (stage != 2 && stage != 3) {
            return false;
        }
        return player.level().isClientSide()
                ? com.ali.tensuraaliaddon.client.ChimeraGenomeClientState.isMobilityActive(ChimeraTrait.WINGED)
                : player.getData(ModAttachments.CHIMERA_DATA).isMobilityTraitActive(ChimeraTrait.WINGED);
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player == null || !player.isAlive()) {
            return;
        }
        int stage = getChimeraStage(player);

        // Stage 1 smooth slow-fall air glide for Winged trait (Stages 2-3 use true Elytra flight; Stages 4-5 use mayfly)
        if (stage == 1 && !player.onGround() && !player.isInWater() && !player.getAbilities().flying && !player.isFallFlying()) {
            boolean wingedOn = player.level().isClientSide()
                    ? com.ali.tensuraaliaddon.client.ChimeraGenomeClientState.isMobilityActive(ChimeraTrait.WINGED)
                    : player.getData(ModAttachments.CHIMERA_DATA).isMobilityTraitActive(ChimeraTrait.WINGED);
            if (wingedOn && player.getDeltaMovement().y < -0.14D && !player.isShiftKeyDown()) {
                Vec3 vel = player.getDeltaMovement();
                player.setDeltaMovement(vel.x * 1.015D, Math.max(vel.y, -0.14D), vel.z * 1.015D);
                player.fallDistance = 0.0F;
            }
        }

        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if ((serverPlayer.tickCount % 10) == 0) {
            syncModifiersAndFlight(serverPlayer, stage);
        }
        if ((serverPlayer.tickCount % 20) == 0) {
            ChimericArmamentHelper.syncAndPurgePlayerInventory(serverPlayer);
        }
    }

    /**
     * Immediately refreshes modifiers, flight flags, and client ChimeraData sync for a player.
     */
    public static void refreshPlayerState(LivingEntity entity, boolean syncPacket) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        int stage = getChimeraStage(player);
        if (stage > 0) {
            ensureChimeraIntrinsicSkills(player);
        }
        syncModifiersAndFlight(player, stage);
        ChimericArmamentHelper.syncAndPurgePlayerInventory(player);
        if (syncPacket) {
            ModNetwork.syncChimeraData(player, false);
            ModNetwork.syncChimeraVisual(player);
        }
    }

    private static void ensureChimeraIntrinsicSkills(ServerPlayer player) {
        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        boolean dirty = false;

        if (!SkillUtils.hasSkillFully(player, ModSkills.SHIFTING_FLESH.get())) {
            TensuraSkillInstance shiftingFlesh = new TensuraSkillInstance(ModSkills.SHIFTING_FLESH.get());
            shiftingFlesh.setMastery(0.0D);
            if (!SkillHelper.learnSkill(player, shiftingFlesh, -1, Component.empty())) {
                storage.learnSkill(shiftingFlesh, Component.empty());
            }
            dirty = true;
        }

        // Repair persisted cooldown lists on existing saves whenever a skill gains new modes
        dirty |= storage.getSkill(ModSkills.CHIMERIC_SYNTHESIS.get())
                .map(inst -> ChimeraPredationHelper.ensureCooldownListSize(inst, ModSkills.CHIMERIC_SYNTHESIS.get().getModes(inst)))
                .orElse(false);
        dirty |= storage.getSkill(ModSkills.SHIFTING_FLESH.get())
                .map(inst -> ChimeraPredationHelper.ensureCooldownListSize(inst, ModSkills.SHIFTING_FLESH.get().getModes(inst)))
                .orElse(false);
        dirty |= storage.getSkill(ModSkills.CHIMERIC_PREDATOR.get())
                .map(inst -> ChimeraPredationHelper.ensureCooldownListSize(inst, ModSkills.CHIMERIC_PREDATOR.get().getModes(inst)))
                .orElse(false);

        if (dirty) {
            storage.markDirty();
        }
    }

    private static void syncModifiersAndFlight(ServerPlayer player, int stage) {
        boolean isChimera = stage > 0;
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);

        // 1) Passive Magicule Regeneration suppression (0% Stages 1-3, 50% Stage 4, 100% Stage 5)
        boolean predatoryLock = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.CHIMERA_NO_PASSIVE_REGEN_EARLY.get();
        double regenFactor = ChimeraData.getPassiveRegenFactorForStage(stage);
        double magiculePenalty = (isChimera && predatoryLock) ? -(1.0D - regenFactor) : 0.0D;
        AttributeModifierHelper.syncTransientModifier(
                player,
                TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER,
                MOD_MAGICULE_REGEN_LOCK,
                magiculePenalty < -1.0e-5D,
                magiculePenalty,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );

        // 2) Permanent Mobility Traits
        boolean aquatic = isChimera && data.isMobilityTraitActive(ChimeraTrait.AQUATIC);
        double swimBonus = aquatic ? (0.75D + stage * 0.18D) : 0.0D;
        AttributeModifierHelper.syncTransientModifier(
                player,
                ManasCoreAttributes.SWIM_SPEED_MULTIPLIER,
                MOD_AQUATIC_SWIM,
                aquatic,
                swimBonus,
                AttributeModifier.Operation.ADD_VALUE
        );
        AttributeModifierHelper.syncTransientModifier(
                player,
                Attributes.SUBMERGED_MINING_SPEED,
                MOD_AQUATIC_MINING,
                aquatic,
                3.0D,
                AttributeModifier.Operation.ADD_VALUE
        );

        boolean leaping = isChimera && data.isMobilityTraitActive(ChimeraTrait.LEAPING);
        AttributeModifierHelper.syncTransientModifier(
                player,
                Attributes.JUMP_STRENGTH,
                MOD_LEAPING_JUMP,
                leaping,
                0.14D + stage * 0.02D,
                AttributeModifier.Operation.ADD_VALUE
        );
        AttributeModifierHelper.syncTransientModifier(
                player,
                Attributes.SAFE_FALL_DISTANCE,
                MOD_LEAPING_FALL,
                leaping,
                6.0D + stage * 2.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
        AttributeModifierHelper.syncTransientModifier(
                player,
                Attributes.STEP_HEIGHT,
                MOD_LEAPING_STEP,
                leaping,
                0.5D,
                AttributeModifier.Operation.ADD_VALUE
        );
        AttributeModifierHelper.syncTransientModifier(
                player,
                Attributes.MOVEMENT_SPEED,
                MOD_LEAPING_SPEED,
                leaping,
                0.08D + stage * 0.015D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );

        // 3) Winged true free flight (Stage 4+ Apex/Absolute Being while Winged mobility trait is active;
        //    Stages 2-3 use native Elytra flight, Stage 1 uses slow-fall glide)
        boolean wantsWingedFlight = isChimera && stage >= 4 && data.isMobilityTraitActive(ChimeraTrait.WINGED);
        UUID uuid = player.getUUID();
        if (wantsWingedFlight) {
            WINGED_FLIGHT_GRANTED.add(uuid);
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
            }
        } else if (WINGED_FLIGHT_GRANTED.remove(uuid)) {
            if (!player.isCreative() && !player.isSpectator() && !RaceUtils.canStillFly(player, false, true, true)) {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
        }

        // 4) Retained Stage 3 Branch Heritage Passives on Convergence (Apex Chimera / Absolute Being)
        boolean converged = stage >= 4;
        ChimeraBranch heritage = converged ? data.getInheritedBranch() : ChimeraBranch.NONE;
        AttributeModifierHelper.syncTransientModifier(
                player,
                Attributes.ATTACK_DAMAGE,
                MOD_HERITAGE_FERAL_DMG,
                heritage == ChimeraBranch.FERAL,
                0.15D,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE
        );
        AttributeModifierHelper.syncTransientModifier(
                player,
                TensuraAttributes.AUTO_MELEE_DODGE_CHANCE,
                MOD_HERITAGE_UMBRAL_DODGE,
                heritage == ChimeraBranch.UMBRAL,
                10.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
        AttributeModifierHelper.syncTransientModifier(
                player,
                TensuraAttributes.CHANT_SPEED,
                MOD_HERITAGE_ARCANE_CHANT,
                heritage == ChimeraBranch.ARCANE,
                0.30D,
                AttributeModifier.Operation.ADD_VALUE
        );

        // 5) Equippable Genome Traits (10) & Automatic Fusion Synergies (6)
        ChimeraGenomeEffects.syncGenomeAttributes(player, stage, data);

        // 6) Continuous Zero-Jump HP Curve, Ritual Bonuses & Racial Milestones
        boolean milestonesOn = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.CHIMERA_MILESTONES_ENABLED.get();
        double hpBonus = isChimera ? ChimeraData.computeTotalChimeraHpModifier(
                stage, data.getWeaponKills(), milestonesOn,
                data.isRitualMutated(), data.getRitualStartingHpBonus(), data.isRitualEmpowered()
        ) : 0.0D;
        int bossTier = (isChimera && milestonesOn) ? ChimeraData.computeBossMilestoneTier(data.getBossKills()) : 0;
        int traitTier = (isChimera && milestonesOn) ? ChimeraData.computeTraitMilestoneTier(data.getUnlockedTraitCount()) : 0;
        double shpBonus = (isChimera && milestonesOn)
                ? ChimeraData.computeKillMilestoneShpBonus(stage, data.getWeaponKills()) + bossTier * 15.0D
                : 0.0D;

        AttributeModifierHelper.syncTransientModifier(
                player, Attributes.MAX_HEALTH, MOD_MILESTONE_HP,
                isChimera && hpBonus > 1.0e-4D, hpBonus, AttributeModifier.Operation.ADD_VALUE
        );
        AttributeModifierHelper.syncTransientModifier(
                player, TensuraAttributes.MAX_SPIRITUAL_HEALTH, MOD_MILESTONE_SHP,
                isChimera && shpBonus > 1.0e-4D, shpBonus, AttributeModifier.Operation.ADD_VALUE
        );
        AttributeModifierHelper.syncTransientModifier(
                player, Attributes.ARMOR_TOUGHNESS, MOD_MILESTONE_TOUGHNESS,
                bossTier > 0, bossTier * 0.5D, AttributeModifier.Operation.ADD_VALUE
        );
        AttributeModifierHelper.syncTransientModifier(
                player, Attributes.ATTACK_DAMAGE, MOD_MILESTONE_ATTACK,
                bossTier > 0, bossTier * 0.02D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE
        );
        AttributeModifierHelper.syncTransientModifier(
                player, TensuraAttributes.MAX_MAGICULE, MOD_MILESTONE_MP,
                traitTier > 0, traitTier * 0.05D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE
        );
        AttributeModifierHelper.syncTransientModifier(
                player, TensuraAttributes.MAX_AURA, MOD_MILESTONE_AP,
                traitTier > 0, traitTier * 0.05D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE
        );
        AttributeModifierHelper.syncTransientModifier(
                player, Attributes.KNOCKBACK_RESISTANCE, MOD_MILESTONE_KB,
                traitTier > 0, traitTier * 0.05D, AttributeModifier.Operation.ADD_VALUE
        );
    }

    /**
     * Announces newly reached Chimera racial milestones once in chat and refreshes modifiers immediately.
     */
    public static void checkAndAnnounceMilestones(ServerPlayer player, int stage, ChimeraData data) {
        if (player == null || data == null || stage <= 0) {
            return;
        }
        boolean milestonesOn = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.CHIMERA_MILESTONES_ENABLED.get();
        if (!milestonesOn) {
            return;
        }
        boolean changed = false;

        int killSteps = ChimeraData.computeKillMilestoneCount(stage, data.getWeaponKills());
        if (killSteps > data.getAnnouncedKillMilestone()) {
            data.setAnnouncedKillMilestone(killSteps);
            double totalHp = ChimeraData.CHIMERA_BASE_HP + ChimeraData.computeTotalChimeraHpModifier(
                    stage, data.getWeaponKills(), true,
                    data.isRitualMutated(), data.getRitualStartingHpBonus(), data.isRitualEmpowered());
            player.sendSystemMessage(Component.translatable(
                    "message.tensura_ali_addon.chimera_milestone_kills",
                    killSteps * ChimeraData.KILLS_PER_MILESTONE,
                    (int) Math.round(totalHp)
            ).withStyle(ChatFormatting.GOLD));
            changed = true;
        }

        int bossTier = ChimeraData.computeBossMilestoneTier(data.getBossKills());
        if (bossTier > data.getAnnouncedBossTier()) {
            data.setAnnouncedBossTier(bossTier);
            player.sendSystemMessage(Component.translatable(
                    "message.tensura_ali_addon.chimera_milestone_bosses",
                    data.getBossKills(), bossTier
            ).withStyle(ChatFormatting.GOLD));
            changed = true;
        }

        int traitTier = ChimeraData.computeTraitMilestoneTier(data.getUnlockedTraitCount());
        if (traitTier > data.getAnnouncedTraitTier()) {
            data.setAnnouncedTraitTier(traitTier);
            player.sendSystemMessage(Component.translatable(
                    "message.tensura_ali_addon.chimera_milestone_traits",
                    data.getUnlockedTraitCount(), traitTier * 5
            ).withStyle(ChatFormatting.AQUA));
            changed = true;
        }

        int mimicTier = ChimeraData.computeMimicMilestoneTier(data.getMimickedSkillsCount());
        if (mimicTier > data.getAnnouncedMimicTier()) {
            data.setAnnouncedMimicTier(mimicTier);
            player.sendSystemMessage(Component.translatable(
                    "message.tensura_ali_addon.chimera_milestone_mimics",
                    data.getMimickedSkillsCount(), mimicTier * 5
            ).withStyle(ChatFormatting.LIGHT_PURPLE));
            changed = true;
        }

        if (changed) {
            syncModifiersAndFlight(player, stage);
            player.level().playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS, 0.85F, 1.25F);
        }
    }

    private static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim == null || victim.level().isClientSide() || event.getAmount() <= 0.0F) {
            return;
        }
        DamageSource source = event.getSource();
        if (source == null) {
            return;
        }

        // Defensive: Thermal Hide mobility trait + Genome/Fusion defensive mitigations
        if (victim instanceof Player victimPlayer) {
            int victimStage = getChimeraStage(victimPlayer);
            if (victimStage > 0) {
                ChimeraData victimData = victimPlayer.getData(ModAttachments.CHIMERA_DATA);
                float dmg = event.getAmount();
                if (victimData.isMobilityTraitActive(ChimeraTrait.THERMAL)
                        && (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_FREEZING))) {
                    dmg *= 0.65F;
                }
                dmg = ChimeraGenomeEffects.modifyIncomingDamage(victimPlayer, victimStage, source, dmg);
                event.setAmount(dmg);
            }
        }

        // Offensive: Aquatic/Nocturnal mobility bonuses + Genome/Fusion offensive multipliers
        if (source.getEntity() instanceof Player attacker) {
            int attackerStage = getChimeraStage(attacker);
            if (attackerStage > 0) {
                ChimeraData data = attacker.getData(ModAttachments.CHIMERA_DATA);
                float mult = 1.0F;
                if (data.isMobilityTraitActive(ChimeraTrait.AQUATIC) && attacker.isInWaterOrRain()) {
                    mult += 0.15F;
                }
                if (data.isMobilityTraitActive(ChimeraTrait.NOCTURNAL)
                        && attacker.level().getMaxLocalRawBrightness(attacker.blockPosition()) <= 7) {
                    mult += 0.10F;
                }
                float dmg = event.getAmount() * mult;
                dmg = ChimeraGenomeEffects.modifyOutgoingDamage(attacker, victim, attackerStage, source, dmg);

                // Bonebreaker Crush (+15% bonus impact damage on full-charged >= 0.95 or critical hits)
                if (!Boolean.TRUE.equals(IN_HEAVY_SWEEP.get())
                        && attacker.getMainHandItem().getItem() instanceof ChimericGreatswordItem) {
                    PendingGreatswordSwing swing = PENDING_GREATSWORD_SWING.get(attacker.getUUID());
                    if (swing != null
                            && victim.getUUID().equals(swing.targetUuid())
                            && (attacker.level().getGameTime() - swing.gameTime()) <= 2L
                            && (swing.attackStrength() >= 0.95F || swing.isCrit())) {
                        dmg += ChimericArmamentHelper.computeBonebreakerCrushBonus(dmg);
                    }
                }
                event.setAmount(dmg);
            }
        }
    }

    private static void onLivingDamagePost(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (victim == null || victim.level().isClientSide() || event.getNewDamage() <= 0.0F) {
            return;
        }
        DamageSource source = event.getSource();
        if (source == null) {
            return;
        }

        // Track combat lock + Living Fortress thorns when a Chimera player takes real damage
        if (victim instanceof ServerPlayer victimPlayer) {
            int victimStage = getChimeraStage(victimPlayer);
            if (victimStage > 0) {
                markInCombat(victimPlayer);
                ChimeraGenomeEffects.onPostDamageTaken(victimPlayer, victimStage, source, event.getNewDamage());
            }
        }

        if (!(source.getEntity() instanceof ServerPlayer attacker) || attacker == victim) {
            return;
        }
        int stage = getChimeraStage(attacker);
        if (stage <= 0) {
            return;
        }
        markInCombat(attacker);

        // Predatory Siphon on hits (primary early-game HP & Magicule recovery)
        ChimeraData data = attacker.getData(ModAttachments.CHIMERA_DATA);
        ChimeraBranch activeBranch = getEffectiveBranch(attacker);
        double baseHpPct = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_SIPHON_HP_RATIO.get() : 0.10D;
        double baseMpPerDmg = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_SIPHON_MP_PER_DAMAGE.get() : 6.0D;

        ItemStack heldWeapon = attacker.getMainHandItem();
        if (ChimericArmamentHelper.isLivingOffensiveWeapon(heldWeapon)) {
            double siphonPerTier = AliAddonConfig.SPEC.isLoaded()
                    ? AliAddonConfig.CHIMERA_WEAPON_SIPHON_BONUS_PER_TIER.get() : 0.03D;
            baseHpPct += ChimericArmamentHelper.computeBladeSiphonBonus(
                    ChimeraData.computeEffectiveWeaponTier(stage, data.getWeaponKills()), siphonPerTier);
        }

        double stageMult = 1.0D + (stage - 1) * 0.20D;
        if (activeBranch == ChimeraBranch.FERAL) {
            stageMult += 0.25D;
        }
        stageMult *= data.getOverclockMultiplier(attacker.level().getGameTime());
        double vampMult = ChimeraGenomeEffects.getVampiricSiphonMultiplier(attacker, stage);

        float dmg = event.getNewDamage();
        float hpGain = (float) Math.min(attacker.getMaxHealth() * 0.25D, dmg * baseHpPct * stageMult * vampMult);
        if (hpGain > 0.05F && attacker.getHealth() < attacker.getMaxHealth()) {
            attacker.heal(hpGain);
        }

        double mpGain = dmg * baseMpPerDmg * stageMult;
        restoreMagicules(attacker, mpGain);
        ChimeraGenomeEffects.onPostAttackHit(attacker, victim, stage, dmg);

        // Bonebreaker Heavy Sweep (>= 0.90F charge: 3.2b, 130° frontal cleave at 65% dmg) + Crush debuffs (>= 0.95F or crit)
        if (!Boolean.TRUE.equals(IN_HEAVY_SWEEP.get())
                && heldWeapon.getItem() instanceof ChimericGreatswordItem) {
            PendingGreatswordSwing swing = PENDING_GREATSWORD_SWING.remove(attacker.getUUID());
            if (swing != null
                    && victim.getUUID().equals(swing.targetUuid())
                    && (attacker.level().getGameTime() - swing.gameTime()) <= 2L) {
                if (swing.attackStrength() >= 0.95F || swing.isCrit()) {
                    victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                    victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0));
                }
                if (swing.attackStrength() >= 0.90F) {
                    performBonebreakerHeavySweep(attacker, victim, dmg);
                }
            }
        }
    }

    private static void performBonebreakerHeavySweep(ServerPlayer attacker, LivingEntity primaryVictim, float primaryDamage) {
        ServerLevel level = attacker.serverLevel();
        Vec3 forward = attacker.getLookAngle();
        Vec3 flatForward = new Vec3(forward.x, 0.0D, forward.z);
        if (flatForward.lengthSqr() < 1.0e-4D) {
            flatForward = new Vec3(0.0D, 0.0D, 1.0D);
        } else {
            flatForward = flatForward.normalize();
        }
        double minDot = Math.cos(Math.toRadians(65.0D)); // 130° total frontal cone
        float cleaveDmg = ChimericArmamentHelper.computeBonebreakerHeavySweepDamage(primaryDamage);
        AABB box = attacker.getBoundingBox().inflate(3.4D, 1.4D, 3.4D);

        IN_HEAVY_SWEEP.set(Boolean.TRUE);
        try {
            for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class, box,
                    e -> e != attacker && e != primaryVictim && e.isAlive() && !e.isAlliedTo(attacker))) {
                double distSq = nearby.distanceToSqr(attacker);
                if (distSq > 3.2D * 3.2D) {
                    continue;
                }
                Vec3 toTarget = nearby.position().subtract(attacker.position());
                Vec3 flatDir = new Vec3(toTarget.x, 0.0D, toTarget.z);
                if (flatDir.lengthSqr() > 1.0e-4D && flatDir.normalize().dot(flatForward) < minDot) {
                    continue;
                }
                nearby.hurt(attacker.damageSources().playerAttack(attacker), cleaveDmg);
                if (flatDir.lengthSqr() > 1.0e-4D) {
                    Vec3 kb = flatDir.normalize().scale(0.45D);
                    nearby.push(kb.x, 0.18D, kb.z);
                    nearby.hurtMarked = true;
                }
            }
        } finally {
            IN_HEAVY_SWEEP.set(Boolean.FALSE);
        }

        Vec3 fxPos = attacker.position().add(flatForward.scale(1.8D));
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, fxPos.x, attacker.getY() + 1.1D, fxPos.z, 3, 0.55D, 0.15D, 0.55D, 0.0D);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, fxPos.x, attacker.getY() + 1.0D, fxPos.z, 12, 0.70D, 0.30D, 0.70D, 0.05D);
        level.playSound(null, attacker.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.95F, 0.72F);
    }

    private static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim == null || victim.level().isClientSide()) {
            return;
        }
        UUID ownerId = ChimeraPredationHelper.consumeStomachLootOwner(victim);
        if (ownerId == null) {
            return;
        }
        if (victim.level() instanceof ServerLevel serverLevel
                && serverLevel.getServer().getPlayerList().getPlayer(ownerId) instanceof ServerPlayer killer) {
            ChimeraPredationHelper.storeDropsInChimericStomach(killer, event.getDrops());
        }
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim == null || victim.level().isClientSide()) {
            return;
        }
        DamageSource source = event.getSource();
        if (source == null || !(source.getEntity() instanceof ServerPlayer killer) || killer == victim) {
            return;
        }
        // Charge carried Chimera Core (0/5 -> 5/5 distinct species) for BOTH Chimera and non-Chimera players
        ChimeraCoreItem.chargeInventoryCores(killer, victim);

        int stage = getChimeraStage(killer);
        if (stage <= 0) {
            return;
        }

        // 1) Lethal Harvest: restore HP + percentage-based MP (and AP when slaying with the Living Blade)
        double harvestHpPct = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_KILL_HARVEST_HP_FRACTION.get() : 0.18D;
        double vampHarvestMult = ChimeraGenomeEffects.getVampiricHarvestMultiplier(killer, stage);
        float healAmount = (float) Math.max(2.0D, killer.getMaxHealth() * harvestHpPct * vampHarvestMult);
        if (killer.getHealth() < killer.getMaxHealth()) {
            killer.heal(healAmount);
        }
        if (ChimericArmamentHelper.isLivingOffensiveWeapon(killer.getMainHandItem())) {
            // Living Weapon kill: conservative progressive MP & AP recovery capped at 10% per kill
            int bladeTier = ChimeraData.computeEffectiveWeaponTier(stage,
                    killer.getData(ModAttachments.CHIMERA_DATA).getWeaponKills());
            restorePredatoryMpAndAp(killer, victim,
                    ChimeraData.computePredatoryPlayerPoolRatio(bladeTier),
                    ChimeraData.computePredatoryVictimEpRatioPerPool(bladeTier),
                    0.10D);
        } else {
            double maxMp = killer.getAttributeValue(TensuraAttributes.MAX_MAGICULE);
            double mpHarvest = ChimeraData.computePredatoryEnergyRecovery(
                    maxMp, EnergyHelper.getMaxEP(victim), victim.getMaxHealth(),
                    ChimeraData.computePredatoryPlayerPoolRatio(stage),
                    ChimeraData.computePredatoryVictimEpRatioPerPool(stage) * 0.60D,
                    0.08D);
            restoreMagicules(killer, mpHarvest);
        }

        // 2) Record kill & absorb matching biological/spiritual traits
        boolean isBoss = victim.getMaxHealth() >= 150.0F || EnergyHelper.getMaxEP(victim) >= 50000.0D;
        recordKillAndAbsorbTraits(killer, victim, isBoss ? 2 : 1, isBoss);
    }

    public static void recordKillAndAbsorbTraits(ServerPlayer player, LivingEntity victim, int traitProgressAmount, boolean isBoss) {
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        int stage = Math.max(1, getChimeraStage(player));
        int oldTier = ChimeraData.computeEffectiveWeaponTier(stage, data.getWeaponKills());
        data.addWeaponKill(isBoss);
        int newTier = ChimeraData.computeEffectiveWeaponTier(stage, data.getWeaponKills());

        if (newTier > oldTier) {
            ItemStack main = player.getMainHandItem();
            Component weaponLabel = ChimericArmamentHelper.isLivingOffensiveWeapon(main)
                    ? main.getHoverName().copy().withStyle(ChatFormatting.GOLD)
                    : Component.translatable("item.tensura_ali_addon.chimeric_blade").withStyle(ChatFormatting.GOLD);
            player.sendSystemMessage(Component.translatable(
                    "message.tensura_ali_addon.chimeric_blade_tier_up",
                    newTier,
                    weaponLabel
            ).withStyle(ChatFormatting.LIGHT_PURPLE));
            player.level().playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.8F, 1.15F);
        }

        // Grant Shifting Flesh mastery when scoring kills while wielding or wearing symbiotic gear
        if (ChimericArmamentHelper.isLivingOffensiveWeapon(player.getMainHandItem())
                || ChimericArmamentHelper.isWearingAnyCarapace(player)) {
            SkillStorage storage = SkillAPI.getSkillsFrom(player);
            Optional<ManasSkillInstance> armOpt = storage.getSkill(ModSkills.SHIFTING_FLESH.get());
            armOpt.ifPresent(inst -> {
                if (!inst.isMastered(player)) {
                    ModSkills.SHIFTING_FLESH.get().addMasteryPoint(inst, player, isBoss ? 4 : 2);
                    inst.markDirty();
                }
            });
        }

        // Immediately refresh live stats on carried/equipped symbiotic gear & announce any newly reached milestone
        ChimericArmamentHelper.syncAndPurgePlayerInventory(player);
        checkAndAnnounceMilestones(player, stage, data);

        addBonusTraitProgress(player, victim, traitProgressAmount);
    }

    /**
     * Adds extra Chimera trait absorption progress without double-counting weaponKills
     * (used when a predation cone kills a mob directly via damage so LivingDeathEvent already counted the kill).
     */
    public static void addBonusTraitProgress(ServerPlayer player, LivingEntity victim, int traitProgressAmount) {
        if (player == null || victim == null || traitProgressAmount <= 0) {
            return;
        }
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        Set<ChimeraTrait> matched = ChimeraTrait.classifyEntity(victim);
        boolean unlockedAny = false;
        for (ChimeraTrait trait : matched) {
            if (data.addAbsorptionProgress(trait, traitProgressAmount)) {
                unlockedAny = true;
                player.sendSystemMessage(Component.translatable(
                        "message.tensura_ali_addon.chimera_trait_unlocked",
                        Component.translatable(trait.getNameKey()).withStyle(ChatFormatting.GOLD)
                ).withStyle(ChatFormatting.AQUA));
                player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.75F, 1.3F);
            }
        }
        if (unlockedAny) {
            checkAndAnnounceMilestones(player, getChimeraStage(player), data);
            refreshPlayerState(player, true);
            ChimeraPredationHelper.tryUnlockNativePredator(player);
        } else {
            ModNetwork.syncChimeraData(player, false);
        }
    }

    public static void restoreMagicules(LivingEntity entity, double amount) {
        if (entity == null || amount <= 0.0D) {
            return;
        }
        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        double maxMp = entity.getAttributeValue(TensuraAttributes.MAX_MAGICULE);
        if (maxMp > 0.0D && existence.getMagicule() < maxMp) {
            existence.setMagicule(Math.min(maxMp, existence.getMagicule() + amount));
            existence.markDirty();
        }
    }

    public static void restoreAura(LivingEntity entity, double amount) {
        if (entity == null || amount <= 0.0D) {
            return;
        }
        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        double maxAp = entity.getAttributeValue(TensuraAttributes.MAX_AURA);
        if (maxAp > 0.0D && existence.getAura() < maxAp) {
            existence.setAura(Math.min(maxAp, existence.getAura() + amount));
            existence.markDirty();
        }
    }

    /**
     * Restores both Magicules (MP) and Aura (AP) using percentage of player's max pools
     * plus a split fraction of the victim's EP weight, bounded by maxCapRatio of each pool.
     */
    public static void restorePredatoryMpAndAp(
            LivingEntity player,
            LivingEntity victim,
            double playerPoolRatio,
            double victimEpRatioPerPool,
            double maxCapRatio
    ) {
        if (player == null || victim == null) {
            return;
        }
        double victimEp = EnergyHelper.getMaxEP(victim);
        float victimMaxHp = victim.getMaxHealth();
        double maxMp = player.getAttributeValue(TensuraAttributes.MAX_MAGICULE);
        double maxAp = player.getAttributeValue(TensuraAttributes.MAX_AURA);
        restoreMagicules(player, ChimeraData.computePredatoryEnergyRecovery(
                maxMp, victimEp, victimMaxHp, playerPoolRatio, victimEpRatioPerPool, maxCapRatio));
        restoreAura(player, ChimeraData.computePredatoryEnergyRecovery(
                maxAp, victimEp, victimMaxHp, playerPoolRatio, victimEpRatioPerPool, maxCapRatio));
    }

    // ==================== Racial Ability Keybind (R / Shift + R) ====================

    public static void handleRacialAbilityKey(ServerPlayer player) {
        int stage = getChimeraStage(player);
        if (stage <= 0) {
            return;
        }
        if (player.isShiftKeyDown()) {
            // Shift + R opens the dedicated Chimera Genome GUI (full interactive screen arrives in Entrega 3)
            ModNetwork.syncChimeraData(player, true);
            return;
        }

        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        long now = player.level().getGameTime();
        if (data.isRacialActiveOnCooldown(now)) {
            long remSec = Math.max(1L, (data.getRacialActiveCooldownUntilTick() - now + 19L) / 20L);
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_active_cooldown", remSec)
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        ChimeraRacialActive active = data.getSelectedRacialActive();
        double mpCost = active.getBaseMpCost() * (1.0D + (stage - 1) * 0.25D)
                * ChimeraGenomeEffects.getChimeraActiveMpMultiplier(player, stage);
        if (!player.isCreative() && mpCost > 0.0D) {
            IExistence existence = TensuraStorages.getExistenceFrom(player);
            if (existence.getMagicule() < mpCost) {
                player.displayClientMessage(
                        Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost)
                                .withStyle(ChatFormatting.RED),
                        true
                );
                return;
            }
            existence.setMagicule(Math.max(0.0D, existence.getMagicule() - mpCost));
            existence.markDirty();
        }

        executeRacialActive(player, active, stage);
        data.setRacialActiveCooldownUntilTick(now + active.getCooldownSeconds() * 20L);
        ModNetwork.syncChimeraData(player, false);
    }

    private static void executeRacialActive(ServerPlayer player, ChimeraRacialActive active, int stage) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle().normalize();

        switch (active) {
            case PREDATORY_LUNGE -> {
                Vec3 lunge = new Vec3(look.x * (1.15D + stage * 0.12D), Math.max(0.22D, look.y * 0.65D + 0.18D), look.z * (1.15D + stage * 0.12D));
                player.setDeltaMovement(lunge);
                player.hurtMarked = true;
                AABB box = player.getBoundingBox().expandTowards(look.scale(4.5D)).inflate(1.2D);
                float dmg = (float) (6.0D + stage * 4.5D);
                int hits = 0;
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
                    if (target.hurt(player.damageSources().mobAttack(player), dmg)) {
                        hits++;
                    }
                }
                if (hits > 0) {
                    player.heal((float) Math.min(player.getMaxHealth() * 0.25D, hits * (2.5D + stage)));
                }
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX() + look.x * 1.5D, player.getEyeY() - 0.3D, player.getZ() + look.z * 1.5D, 4, 0.35D, 0.2D, 0.35D, 0.0D);
                level.playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ATTACK, SoundSource.PLAYERS, 0.85F, 1.2F);
            }
            case ABYSSAL_SURGE -> {
                double speed = player.isInWater() ? 1.9D : 1.35D;
                player.setDeltaMovement(look.scale(speed));
                player.hurtMarked = true;
                level.sendParticles(ParticleTypes.BUBBLE_POP, player.getX(), player.getY() + 0.8D, player.getZ(), 18, 0.5D, 0.4D, 0.5D, 0.08D);
                level.playSound(null, player.blockPosition(), SoundEvents.DOLPHIN_SPLASH, SoundSource.PLAYERS, 0.9F, 1.1F);
            }
            case GALE_UPDRAFT -> {
                player.setDeltaMovement(player.getDeltaMovement().x, 0.95D + stage * 0.12D, player.getDeltaMovement().z);
                player.hurtMarked = true;
                AABB box = player.getBoundingBox().inflate(4.5D);
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
                    Vec3 push = target.position().subtract(player.position()).normalize().scale(0.9D);
                    target.push(push.x, 0.45D, push.z);
                }
                level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.4D, player.getZ(), 20, 0.8D, 0.2D, 0.8D, 0.08D);
                level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.8F, 1.25F);
            }
            case CORROSIVE_MIST -> {
                AABB box = player.getBoundingBox().expandTowards(look.scale(5.5D)).inflate(2.0D);
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
                    target.addEffect(new MobEffectInstance(MobEffects.POISON, 120 + stage * 20, Math.min(2, stage / 2)));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100 + stage * 20, 0));
                }
                level.sendParticles(ParticleTypes.SNEEZE, player.getX() + look.x * 2.0D, player.getEyeY() - 0.2D, player.getZ() + look.z * 2.0D, 24, 1.1D, 0.5D, 1.1D, 0.02D);
                level.playSound(null, player.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 0.85F, 0.8F);
            }
            case SYMBIOTIC_HARDEN -> {
                int dur = 120 + stage * 30;
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, dur, stage >= 4 ? 2 : 1));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, dur, stage));
                level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1.0D, player.getZ(), 18, 0.5D, 0.6D, 0.5D, 0.05D);
                level.playSound(null, player.blockPosition(), SoundEvents.IRON_GOLEM_REPAIR, SoundSource.PLAYERS, 0.85F, 0.9F);
            }
            case UMBRAL_BLINK -> {
                Vec3 dest = player.position().add(look.scale(6.0D + stage * 1.5D));
                player.teleportTo(dest.x, dest.y + 0.2D, dest.z);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1));
                level.sendParticles(ParticleTypes.SMOKE, dest.x, dest.y + 0.8D, dest.z, 20, 0.4D, 0.6D, 0.4D, 0.03D);
                level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.85F, 1.1F);
            }
            case CHIMERIC_BREATH -> {
                AABB box = player.getBoundingBox().expandTowards(look.scale(8.0D)).inflate(1.6D);
                float dmg = (float) (8.0D + stage * 6.0D);
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
                    target.hurt(player.damageSources().magic(), dmg);
                }
                level.sendParticles(ParticleTypes.DRAGON_BREATH, player.getX() + look.x * 2.5D, player.getEyeY() - 0.2D, player.getZ() + look.z * 2.5D, 28, 0.7D, 0.4D, 0.7D, 0.06D);
                level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_SHOOT, SoundSource.PLAYERS, 0.85F, 1.15F);
            }
        }
        player.displayClientMessage(
                Component.translatable("message.tensura_ali_addon.chimera_active_used", Component.translatable(active.getNameKey()))
                        .withStyle(ChatFormatting.GOLD),
                true
        );
    }

    // ==================== Query Helpers ====================

    public static int getChimeraStage(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        Optional<ManasRaceInstance> opt = RaceAPI.getRaceFrom(entity).getRace();
        if (opt.isEmpty()) {
            return 0;
        }
        ManasRace race = opt.get().getRace();
        if (race instanceof AbstractChimeraRace chimeraRace) {
            return chimeraRace.getChimeraStage();
        }
        return 0;
    }

    public static boolean isChimeraRace(LivingEntity entity) {
        return getChimeraStage(entity) > 0;
    }

    public static ChimeraBranch getEffectiveBranch(LivingEntity entity) {
        if (entity == null) {
            return ChimeraBranch.NONE;
        }
        Optional<ManasRaceInstance> opt = RaceAPI.getRaceFrom(entity).getRace();
        if (opt.isPresent() && opt.get().getRace() instanceof AbstractChimeraRace chimeraRace) {
            ChimeraBranch direct = chimeraRace.getChimeraBranch();
            if (direct != ChimeraBranch.NONE) {
                return direct;
            }
        }
        if (entity instanceof Player player) {
            return player.getData(ModAttachments.CHIMERA_DATA).getInheritedBranch();
        }
        return ChimeraBranch.NONE;
    }

    public static List<ManasRace> getNextChimeraEvolutions(int currentStage) {
        return switch (currentStage) {
            case 1 -> List.of(ModRaces.GREATER_CHIMERA.get());
            case 2 -> List.of(ModRaces.FERAL_CHIMERA.get(), ModRaces.UMBRAL_CHIMERA.get(), ModRaces.ARCANE_CHIMERA.get());
            case 3 -> List.of(ModRaces.APEX_CHIMERA.get());
            case 4 -> List.of(ModRaces.ABSOLUTE_BEING.get());
            default -> List.of();
        };
    }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, path);
    }
}
