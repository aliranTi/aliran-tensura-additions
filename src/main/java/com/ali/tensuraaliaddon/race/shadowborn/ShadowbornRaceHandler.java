package com.ali.tensuraaliaddon.race.shadowborn;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.advancement.AliAdvancementHelper;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.ReincarnationRaceInjector;
import com.ali.tensuraaliaddon.registry.ModRaces;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.skill.resist.ResistSkill;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.skill.ResistanceSkills;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Optional;

/**
 * Handles runtime gameplay mechanics for the Shadowborn race line:
 * 1) Injects shadowkin into Tensura's Reincarnation starting races.
 * 2) Runs the active Umbral Domain aura (blinds/slows enemies, negates sunlight penalties, boosts dodge & attack).
 * 3) Applies natural evasion, subtle darkness/domain shadow particles, Sunlight Photosensitivity (Stages 1-3),
 *    and Holy/Fire vulnerability (Stages 1-2 until resisted/evolved).
 * 4) Provides Space & Shadow skill synergy (MP/CD reduction and Shadow Ambush damage bonus).
 */
public final class ShadowbornRaceHandler {
    private static final String SHADOWBORN_RACE_ID = TensuraAliAddon.MOD_ID + ":shadowkin";

    private static final String TAG_DOMAIN_UNTIL = "AliUmbralDomainUntilTick";
    private static final String TAG_DOMAIN_STAGE = "AliUmbralDomainStage";
    private static final String TAG_DOMAIN_RADIUS = "AliUmbralDomainRadius";
    private static final String TAG_LAST_SYNCED_STAGE = "AliLastSyncedShadowbornStage";

    private static final ResourceLocation MOD_SUNLIGHT_SLOW =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "shadowborn_sunlight_slow");
    private static final ResourceLocation MOD_DOMAIN_ATTACK =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "umbral_domain_attack_bonus");
    private static final ResourceLocation MOD_SHADOWBORN_MELEE_DODGE =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "shadowborn_melee_dodge");
    private static final ResourceLocation MOD_SHADOWBORN_PROJ_DODGE =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "shadowborn_proj_dodge");

    private static volatile ManasSkillInstance cachedHolyInst;
    private static volatile ManasSkillInstance cachedLightInst;
    private static volatile ManasSkillInstance cachedFlameInst;
    private static volatile ManasSkillInstance cachedHeatInst;

    private ShadowbornRaceHandler() {
    }

    public static void register(IEventBus modBus, IEventBus forgeBus) {
        modBus.addListener(ShadowbornRaceHandler::onCommonSetup);
        forgeBus.addListener(ShadowbornRaceHandler::onServerAboutToStart);
        forgeBus.addListener(ShadowbornRaceHandler::onPlayerLoggedIn);
        forgeBus.addListener(ShadowbornRaceHandler::onPlayerTick);
        forgeBus.addListener(EventPriority.NORMAL, ShadowbornRaceHandler::onLivingIncomingDamage);
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ShadowbornRaceHandler::injectIntoStartingRaces);
    }

    private static void onServerAboutToStart(ServerAboutToStartEvent event) {
        injectIntoStartingRaces();
    }

    public static void injectIntoStartingRaces() {
        boolean addRace = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.SHADOWBORN_ADD_TO_STARTING_RACES.get();
        ReincarnationRaceInjector.injectStartingRace(SHADOWBORN_RACE_ID, addRace, "Shadowkin");
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        int stage = getShadowbornStage(player);
        if (stage > 0) {
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_SHADOWBORN_ORIGIN);
            if (stage >= 4) {
                AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_ABYSSAL_SOVEREIGN);
            }
        }
    }

    public static void activateUmbralDomain(LivingEntity entity, int stage, int durationSeconds, double radius) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        CompoundTag data = entity.getPersistentData();
        long untilTick = entity.level().getGameTime() + (durationSeconds * 20L);
        data.putLong(TAG_DOMAIN_UNTIL, untilTick);
        data.putInt(TAG_DOMAIN_STAGE, Math.max(1, Math.min(4, stage)));
        data.putDouble(TAG_DOMAIN_RADIUS, Math.max(4.0D, radius));
    }

    public static boolean isUmbralDomainActive(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        long until = entity.getPersistentData().getLong(TAG_DOMAIN_UNTIL);
        return until > entity.level().getGameTime();
    }

    public static int getUmbralDomainStage(LivingEntity entity) {
        if (!isUmbralDomainActive(entity)) {
            return 0;
        }
        return Math.max(1, entity.getPersistentData().getInt(TAG_DOMAIN_STAGE));
    }

    public static int getUmbralDomainRemainingTicks(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        long until = entity.getPersistentData().getLong(TAG_DOMAIN_UNTIL);
        long rem = until - entity.level().getGameTime();
        return rem > 0L ? (int) Math.min(Integer.MAX_VALUE, rem) : 0;
    }

    public static boolean isSunlightPenaltyActive(LivingEntity entity) {
        int stage = getShadowbornStage(entity);
        return stage >= 1 && stage <= 3 && !isUmbralDomainActive(entity) && isUnderDirectSunlight(entity);
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }

        int stage = getShadowbornStage(player);
        boolean domainActive = isUmbralDomainActive(player);
        int domainStage = domainActive ? getUmbralDomainStage(player) : 0;

        // 1) Sync Umbral Domain attack damage bonus
        double domainAtkBonus = switch (domainStage) {
            case 1 -> 0.15D;
            case 2 -> 0.22D;
            case 3 -> 0.30D;
            case 4 -> 0.40D;
            default -> 0.0D;
        };
        syncModifier(player, Attributes.ATTACK_DAMAGE, MOD_DOMAIN_ATTACK,
                domainActive && domainAtkBonus > 0.0D, domainAtkBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        // 2) Sunlight Photosensitivity movement slowness (Stages 1-3, negated inside Umbral Domain)
        boolean sunlightAffected = stage >= 1 && stage <= 3 && !domainActive && isUnderDirectSunlight(player);
        double sunSlow = sunlightAffected ? (stage >= 3 ? -0.05D : -0.10D) : 0.0D;
        syncModifier(player, Attributes.MOVEMENT_SPEED, MOD_SUNLIGHT_SLOW,
                sunlightAffected, sunSlow, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

        // 2B) Native Tensura Dodge Attributes (0..100 percentage scale — integrates with DODGE_NEGATE_CHANCE
        //     and avoids double-rolling with Shadow Sovereign / Lord of Shadows or Apothic Attributes)
        double dodgePercent = computeDodgeBonusPercent(stage, sunlightAffected, domainActive, domainStage);
        boolean dodgeActive = dodgePercent > 0.0D;
        syncModifier(player, TensuraAttributes.AUTO_MELEE_DODGE_CHANCE, MOD_SHADOWBORN_MELEE_DODGE,
                dodgeActive, dodgePercent, AttributeModifier.Operation.ADD_VALUE);
        syncModifier(player, TensuraAttributes.AUTO_PROJECTILE_DODGE_CHANCE, MOD_SHADOWBORN_PROJ_DODGE,
                dodgeActive, dodgePercent, AttributeModifier.Operation.ADD_VALUE);

        // 3) Active Umbral Domain pulse every 20 ticks: blind/slow nearby enemies + dark particles
        if (domainActive && (player.tickCount % 20) == 0 && player.level() instanceof ServerLevel serverLevel) {
            double radius = Math.max(6.0D, player.getPersistentData().getDouble(TAG_DOMAIN_RADIUS));
            AABB box = player.getBoundingBox().inflate(radius, 4.0D, radius);
            int slowAmp = domainStage >= 3 ? 1 : 0;
            for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, box)) {
                if (target == player || !target.isAlive() || isAlliedTo(player, target)) {
                    continue;
                }
                if (target.distanceToSqr(player) > radius * radius) {
                    continue;
                }
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0, false, true, true));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, slowAmp, false, true, true));
            }
            serverLevel.sendParticles(
                    ParticleTypes.SMOKE,
                    player.getX(),
                    player.getY() + 0.3D,
                    player.getZ(),
                    10 + domainStage * 3,
                    radius * 0.35D,
                    0.4D,
                    radius * 0.35D,
                    0.01D
            );
        }

        // 4) Subtle shadow-smoke footstep particles when moving in darkness (no 3D body layer)
        if (stage > 0 && (player.tickCount % 8) == 0 && player.level() instanceof ServerLevel serverLevel) {
            boolean moving = player.getDeltaMovement().horizontalDistanceSqr() > 0.0025D;
            boolean inDark = serverLevel.getMaxLocalRawBrightness(player.blockPosition()) <= 7;
            if (moving && (inDark || domainActive) && !player.isInvisible() && !player.isSpectator()) {
                serverLevel.sendParticles(
                        ParticleTypes.SMOKE,
                        player.getX(),
                        player.getY() + 0.12D,
                        player.getZ(),
                        2,
                        0.18D,
                        0.05D,
                        0.18D,
                        0.005D
                );
            }
        }

        // 5) Periodic advancement sync when evolving stages
        if ((player.tickCount % 20) == 0) {
            int prev = player.getPersistentData().getInt(TAG_LAST_SYNCED_STAGE);
            if (stage != prev) {
                player.getPersistentData().putInt(TAG_LAST_SYNCED_STAGE, stage);
                if (stage > 0) {
                    AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_SHADOWBORN_ORIGIN);
                }
                if (stage >= 4) {
                    AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_ABYSSAL_SOVEREIGN);
                }
            }
        }
    }

    private static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim == null || victim.level().isClientSide() || event.getAmount() <= 0.0F) {
            return;
        }
        int stage = getShadowbornStage(victim);
        if (stage <= 0) {
            return;
        }

        DamageSource source = event.getSource();
        if (source == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }

        boolean domainActive = isUmbralDomainActive(victim);
        boolean inDirectSun = stage >= 1 && stage <= 3 && !domainActive && isUnderDirectSunlight(victim);

        float amount = event.getAmount();
        double extraMult = 0.0D;

        // 1) Sunlight Photosensitivity extra damage (Stages 1-2 full, Stage 3 halved, Stage 4 immune, negated by Umbral Domain)
        if (inDirectSun) {
            double sunPen = AliAddonConfig.SPEC.isLoaded()
                    ? AliAddonConfig.SHADOWBORN_SUNLIGHT_DAMAGE_PENALTY.get() : 0.20D;
            extraMult += (stage >= 3) ? (sunPen * 0.5D) : sunPen;
        }

        // 2) Holy & Fire vulnerability at Stages 1-2 until resisted or evolved to Stage 3+
        if (stage <= 2) {
            double vulnBonus = AliAddonConfig.SPEC.isLoaded()
                    ? AliAddonConfig.SHADOWBORN_HOLY_FIRE_VULNERABILITY.get() : 0.25D;
            if (vulnBonus > 0.0D) {
                boolean holyHit = isHolyOrLightDamage(victim, source) && !hasHolyProtection(victim);
                boolean fireHit = isFireOrHeatDamage(victim, source) && !hasFireProtection(victim);
                if (holyHit || fireHit) {
                    extraMult += vulnBonus;
                }
            }
        }

        if (extraMult > 0.0D) {
            event.setAmount((float) (amount * (1.0D + extraMult)));
        }
    }

    // ==================== Query & Synergy Helpers ====================

    public static int getShadowbornStage(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        Optional<ManasRaceInstance> opt = RaceAPI.getRaceFrom(entity).getRace();
        if (opt.isEmpty()) {
            return 0;
        }
        ManasRace race = opt.get().getRace();
        if (race instanceof AbstractShadowbornRace shadowbornRace) {
            return shadowbornRace.getShadowbornStage();
        }
        return 0;
    }

    public static boolean isShadowbornRace(LivingEntity entity) {
        return getShadowbornStage(entity) > 0;
    }

    public static ManasRace getNextShadowbornStage(int currentStage) {
        return switch (currentStage) {
            case 1 -> ModRaces.PHANTOM_STALKER.get();
            case 2 -> ModRaces.UMBRAL_LORD.get();
            case 3 -> ModRaces.ABYSSAL_SOVEREIGN.get();
            default -> null;
        };
    }

    public static double getRacialDodgeChance(int stage) {
        return ShadowbornDodgeMath.getRacialDodgeChance(stage);
    }

    /**
     * Computes the total Shadowborn + Umbral Domain dodge bonus on Tensura's native 0..100 attribute scale.
     * Direct sunlight halves the racial portion at Stages 1-3 (negated when Umbral Domain is active).
     */
    public static double computeDodgeBonusPercent(int stage, boolean underDirectSunlight, boolean domainActive, int domainStage) {
        return ShadowbornDodgeMath.computeDodgeBonusPercent(stage, underDirectSunlight, domainActive, domainStage);
    }

    /**
     * Space & Shadow skill synergy: MP & Warp cooldown reduction (-10% / -16% / -22% / -30%).
     */
    public static double getShadowSynergyReduction(LivingEntity entity) {
        int stage = getShadowbornStage(entity);
        if (stage <= 0) {
            return 0.0D;
        }
        if (!AliAddonConfig.SPEC.isLoaded()) {
            return switch (stage) {
                case 1 -> 0.10D;
                case 2 -> 0.16D;
                case 3 -> 0.22D;
                default -> 0.30D;
            };
        }
        return switch (stage) {
            case 1 -> AliAddonConfig.SHADOWBORN_STAGE1_SHADOW_REDUCTION.get();
            case 2 -> AliAddonConfig.SHADOWBORN_STAGE2_SHADOW_REDUCTION.get();
            case 3 -> AliAddonConfig.SHADOWBORN_STAGE3_SHADOW_REDUCTION.get();
            default -> AliAddonConfig.SHADOWBORN_STAGE4_SHADOW_REDUCTION.get();
        };
    }

    /**
     * Space & Shadow skill synergy: extra Shadow Ambush damage (+10% / +15% / +20% / +25%).
     */
    public static double getShadowAmbushRacialBonus(LivingEntity entity) {
        int stage = getShadowbornStage(entity);
        return switch (stage) {
            case 1 -> 0.10D;
            case 2 -> 0.15D;
            case 3 -> 0.20D;
            case 4 -> 0.25D;
            default -> 0.0D;
        };
    }

    private static boolean isUnderDirectSunlight(LivingEntity entity) {
        return entity.level().isDay()
                && !entity.level().isRaining()
                && entity.level().canSeeSky(entity.blockPosition().above());
    }

    private static boolean isAlliedTo(ServerPlayer owner, LivingEntity candidate) {
        if (owner.isAlliedTo(candidate)) {
            return true;
        }
        if (candidate instanceof TamableAnimal tame && tame.isOwnedBy(owner)) {
            return true;
        }
        return false;
    }

    public static boolean hasHolyProtection(LivingEntity entity) {
        return SkillUtils.hasSkillFully(entity, ResistanceSkills.HOLY_ATTACK_RESISTANCE.get())
                || SkillUtils.hasSkillFully(entity, ResistanceSkills.HOLY_ATTACK_NULLIFICATION.get())
                || SkillUtils.hasSkillFully(entity, ResistanceSkills.LIGHT_ATTACK_RESISTANCE.get())
                || SkillUtils.hasSkillFully(entity, ResistanceSkills.LIGHT_ATTACK_NULLIFICATION.get());
    }

    public static boolean hasFireProtection(LivingEntity entity) {
        return SkillUtils.hasSkillFully(entity, ResistanceSkills.FLAME_ATTACK_RESISTANCE.get())
                || SkillUtils.hasSkillFully(entity, ResistanceSkills.FLAME_ATTACK_NULLIFICATION.get())
                || SkillUtils.hasSkillFully(entity, ResistanceSkills.HEAT_RESISTANCE.get())
                || SkillUtils.hasSkillFully(entity, ResistanceSkills.HEAT_NULLIFICATION.get())
                || SkillUtils.hasSkillFully(entity, ResistanceSkills.THERMAL_FLUCTUATION_RESISTANCE.get())
                || SkillUtils.hasSkillFully(entity, ResistanceSkills.THERMAL_FLUCTUATION_NULLIFICATION.get());
    }

    private static boolean isHolyOrLightDamage(LivingEntity victim, DamageSource source) {
        ResistSkill holy = ResistanceSkills.HOLY_ATTACK_RESISTANCE.get();
        if (cachedHolyInst == null) {
            cachedHolyInst = holy.createDefaultInstance();
        }
        if (holy.isDamageResisted(victim, source, cachedHolyInst)) {
            return true;
        }
        ResistSkill light = ResistanceSkills.LIGHT_ATTACK_RESISTANCE.get();
        if (cachedLightInst == null) {
            cachedLightInst = light.createDefaultInstance();
        }
        return light.isDamageResisted(victim, source, cachedLightInst);
    }

    private static boolean isFireOrHeatDamage(LivingEntity victim, DamageSource source) {
        if (source.is(DamageTypeTags.IS_FIRE)) {
            return true;
        }
        ResistSkill flame = ResistanceSkills.FLAME_ATTACK_RESISTANCE.get();
        if (cachedFlameInst == null) {
            cachedFlameInst = flame.createDefaultInstance();
        }
        if (flame.isDamageResisted(victim, source, cachedFlameInst)) {
            return true;
        }
        ResistSkill heat = ResistanceSkills.HEAT_RESISTANCE.get();
        if (cachedHeatInst == null) {
            cachedHeatInst = heat.createDefaultInstance();
        }
        return heat.isDamageResisted(victim, source, cachedHeatInst);
    }

    private static void syncModifier(
            LivingEntity entity,
            net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute,
            ResourceLocation id,
            boolean active,
            double amount,
            AttributeModifier.Operation op
    ) {
        AttributeInstance inst = entity.getAttribute(attribute);
        if (inst == null) {
            return;
        }
        AttributeModifier existing = inst.getModifier(id);
        if (active) {
            if (existing == null || Double.compare(existing.amount(), amount) != 0 || existing.operation() != op) {
                if (existing != null) {
                    inst.removeModifier(id);
                }
                inst.addTransientModifier(new AttributeModifier(id, amount, op));
            }
        } else if (existing != null) {
            inst.removeModifier(id);
        }
    }
}
