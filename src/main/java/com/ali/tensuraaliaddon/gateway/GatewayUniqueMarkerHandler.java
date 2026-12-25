package com.ali.tensuraaliaddon.gateway;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.ability.skill.resist.ResistSkill;
import io.github.manasmods.tensura.entity.variant.DirewolfVariant;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.skill.CommonSkills;
import io.github.manasmods.tensura.registry.skill.ExtraSkills;
import io.github.manasmods.tensura.registry.skill.ResistanceSkills;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Guarantees real combat stats, full HP/SHP/EP refills, Tensura combat skills, and thematic
 * Resistances / Nullifications for all Aliran Tensura Additions Gateway mobs, Unique-monster
 * finales, and Mid/Late bosses. Also cleanly integrates with Tensura: Unique Monsters when installed.
 */
public final class GatewayUniqueMarkerHandler {
    public static final String TAG_GATEWAY_MOB = "ali_gateway_mob";
    public static final String TAG_COMMON_WAVE = "ali_gateway_common";
    public static final String TAG_MID_WAVE = "ali_gateway_mid";
    public static final String TAG_UNIQUE_FINALE = "ali_gateway_unique";
    public static final String TAG_BOSS_FINALE = "ali_gateway_boss";
    public static final String TAG_WAVE_PREFIX = "ali_gateway_wave_";

    public static final String TAG_THEME_VENOM = "ali_theme_venom";
    public static final String TAG_THEME_WARRIOR = "ali_theme_warrior";
    public static final String TAG_THEME_BEAST = "ali_theme_beast";
    public static final String TAG_THEME_SLIME = "ali_theme_slime";
    public static final String TAG_THEME_ELEMENTAL = "ali_theme_elemental";
    public static final String TAG_THEME_DAEMON = "ali_theme_daemon";
    public static final String TAG_THEME_OTHERWORLDER = "ali_theme_otherworlder";

    private static final String TAG_MARKED = "ali_unique_marked";
    private static final String TAG_SCALED = "ali_gateway_scaled";
    private static final String TAG_DIREWOLF_STAR = "ali_direwolf_star";
    private static final String TAG_DIREWOLF_TEMPEST = "ali_direwolf_tempest";
    private static final String TAG_DIREWOLF_BLACK_FANG = "ali_direwolf_black_fang";
    private static final String TAG_DIREWOLF_ALPHA = "ali_direwolf_alpha";

    private static final ResourceLocation UNIQUE_MARKER_ID =
            ResourceLocation.fromNamespaceAndPath("tr_unique_monsters", "unique_marker");

    private static final ResourceLocation MOD_HP = id("gateway_hp");
    private static final ResourceLocation MOD_ATK = id("gateway_atk");
    private static final ResourceLocation MOD_ARMOR = id("gateway_armor");
    private static final ResourceLocation MOD_TOUGHNESS = id("gateway_toughness");
    private static final ResourceLocation MOD_KB = id("gateway_kb");
    private static final ResourceLocation MOD_SPEED = id("gateway_speed");
    private static final ResourceLocation MOD_SHP = id("gateway_shp");
    private static final ResourceLocation MOD_MAGICULE = id("gateway_magicule");
    private static final ResourceLocation MOD_AURA = id("gateway_aura");

    private static final Queue<PendingGatewayMob> PENDING_QUEUE = new ConcurrentLinkedQueue<>();

    private record PendingGatewayMob(ResourceKey<Level> dimension, UUID entityUuid) {
    }

    private GatewayUniqueMarkerHandler() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(GatewayUniqueMarkerHandler::onEntityJoinLevel);
        forgeBus.addListener(GatewayUniqueMarkerHandler::onServerTick);
    }

    private static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(event.getEntity() instanceof LivingEntity living)) {
            return;
        }
        if (!isGatewayManaged(living) || living.getTags().contains(TAG_SCALED)) {
            return;
        }
        // Defer by 1 server tick so Gateways to Eternity finishes applying finalizeSpawn,
        // gear sets, and JSON wave modifiers before we apply scaling and refill HP/SHP/EP.
        PENDING_QUEUE.add(new PendingGatewayMob(serverLevel.dimension(), living.getUUID()));
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING_QUEUE.isEmpty()) {
            return;
        }
        PendingGatewayMob pending;
        while ((pending = PENDING_QUEUE.poll()) != null) {
            ServerLevel level = event.getServer().getLevel(pending.dimension());
            if (level == null) {
                continue;
            }
            Entity entity = level.getEntity(pending.entityUuid());
            if (entity instanceof LivingEntity living && living.isAlive() && !living.getTags().contains(TAG_SCALED)) {
                processGatewayMob(living);
            }
        }
    }

    private static boolean isGatewayManaged(LivingEntity living) {
        Set<String> tags = living.getTags();
        return tags.contains(TAG_GATEWAY_MOB)
                || tags.contains(TAG_UNIQUE_FINALE)
                || tags.contains(TAG_BOSS_FINALE)
                || tags.contains(TAG_COMMON_WAVE)
                || tags.contains(TAG_MID_WAVE);
    }

    private static void processGatewayMob(LivingEntity living) {
        Set<String> tags = living.getTags();
        boolean isUnique = tags.contains(TAG_UNIQUE_FINALE);
        boolean isBoss = tags.contains(TAG_BOSS_FINALE);
        boolean isMid = tags.contains(TAG_MID_WAVE);
        boolean isCommon = tags.contains(TAG_COMMON_WAVE);
        int wave = parseWaveIndex(tags);

        // Enforce Direwolf evolution variants cleanly after finalizeSpawn (via reflection to avoid GeckoLib compile dep)
        if ("io.github.manasmods.tensura.entity.monster.DirewolfEntity".equals(living.getClass().getName())) {
            applyDirewolfVariantTags(living, tags);
        }

        // Safeguard: Elemental Colossus finalizeSpawn sets Sleeping=true; ensure Gateway spawns wake up immediately
        ResourceLocation entityTypeId = BuiltInRegistries.ENTITY_TYPE.getKey(living.getType());
        if ("tensura".equals(entityTypeId.getNamespace()) && "elemental_colossus".equals(entityTypeId.getPath())) {
            clearElementalColossusSleeping(living);
        }

        // Apply Tensura: Unique Monsters marker cleanly when installed
        if (isUnique && !tags.contains(TAG_MARKED)) {
            if (ModList.get().isLoaded("tr_unique_monsters")) {
                applyPermanentModifier(living, Attributes.MAX_HEALTH, UNIQUE_MARKER_ID, 0.0D,
                        AttributeModifier.Operation.ADD_VALUE);
            }
            living.addTag(TAG_MARKED);
        }

        if (AliAddonConfig.SPEC.isLoaded() && AliAddonConfig.GATEWAY_SCALING_ENABLED.get()) {
            if (isUnique) {
                applyUniqueScaling(living);
            } else if (isBoss) {
                applyBossScaling(living);
            } else if (isMid) {
                applyMidWaveScaling(living, wave);
            } else if (isCommon) {
                applyCommonWaveScaling(living, wave);
            }

            if (AliAddonConfig.GATEWAY_GRANT_COMBAT_SKILLS.get()) {
                grantCombatSkills(living, isUnique, isBoss, isMid, wave);
            }

            if (AliAddonConfig.GATEWAY_GRANT_RESISTANCES.get()) {
                grantResistances(living, tags, isUnique, isBoss, isMid, wave);
            }
        }

        // Highlight unnamed Unique finales so players immediately recognize the threat
        if (isUnique && !living.hasCustomName()) {
            Component uniqueName = Component.literal("Unique ")
                    .append(living.getType().getDescription())
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
            living.setCustomName(uniqueName);
            living.setCustomNameVisible(true);
        }

        // Refill HP, Spiritual HP, Magicule, Aura, and EP to 100% of final scaled maxima
        refillVitalsAndExistence(living);

        living.addTag(TAG_SCALED);
    }

    private static void applyCommonWaveScaling(LivingEntity living, int wave) {
        int clampedWave = Math.max(1, Math.min(wave, 5));
        double hpBonus = AliAddonConfig.GATEWAY_COMMON_HP_BONUS_PER_WAVE.get() * clampedWave;
        double atkBonus = AliAddonConfig.GATEWAY_COMMON_ATK_BONUS_PER_WAVE.get() * clampedWave;
        double epBonus = AliAddonConfig.GATEWAY_COMMON_EP_BONUS_PER_WAVE.get() * clampedWave;
        double armorBonus = AliAddonConfig.GATEWAY_COMMON_ARMOR_PER_WAVE.get() * clampedWave;
        double toughnessBonus = clampedWave >= 3 ? (clampedWave - 1) * 1.5D : 0.0D;
        double kbResist = Math.min(0.45D, clampedWave * 0.08D);

        applyPermanentModifier(living, Attributes.MAX_HEALTH, MOD_HP, hpBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, Attributes.ATTACK_DAMAGE, MOD_ATK, atkBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, Attributes.ARMOR, MOD_ARMOR, armorBonus,
                AttributeModifier.Operation.ADD_VALUE);
        applyPermanentModifier(living, Attributes.ARMOR_TOUGHNESS, MOD_TOUGHNESS, toughnessBonus,
                AttributeModifier.Operation.ADD_VALUE);
        applyPermanentModifier(living, Attributes.KNOCKBACK_RESISTANCE, MOD_KB, kbResist,
                AttributeModifier.Operation.ADD_VALUE);
        applyPermanentModifier(living, TensuraAttributes.MAX_SPIRITUAL_HEALTH, MOD_SHP, epBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, TensuraAttributes.MAX_MAGICULE, MOD_MAGICULE, epBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, TensuraAttributes.MAX_AURA, MOD_AURA, epBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static void applyUniqueScaling(LivingEntity living) {
        double hpBonus = Math.max(0.0D, AliAddonConfig.GATEWAY_UNIQUE_HP_MULTIPLIER.get() - 1.0D);
        double atkBonus = Math.max(0.0D, AliAddonConfig.GATEWAY_UNIQUE_ATK_MULTIPLIER.get() - 1.0D);
        double epBonus = Math.max(0.0D, AliAddonConfig.GATEWAY_UNIQUE_EP_MULTIPLIER.get() - 1.0D);
        double armorBonus = AliAddonConfig.GATEWAY_UNIQUE_ARMOR_BONUS.get();
        double toughnessBonus = AliAddonConfig.GATEWAY_UNIQUE_TOUGHNESS_BONUS.get();
        double kbResist = AliAddonConfig.GATEWAY_UNIQUE_KNOCKBACK_RESIST.get();
        double speedBonus = AliAddonConfig.GATEWAY_UNIQUE_SPEED_BONUS.get();

        applyPermanentModifier(living, Attributes.MAX_HEALTH, MOD_HP, hpBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, Attributes.ATTACK_DAMAGE, MOD_ATK, atkBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, Attributes.ARMOR, MOD_ARMOR, armorBonus,
                AttributeModifier.Operation.ADD_VALUE);
        applyPermanentModifier(living, Attributes.ARMOR_TOUGHNESS, MOD_TOUGHNESS, toughnessBonus,
                AttributeModifier.Operation.ADD_VALUE);
        applyPermanentModifier(living, Attributes.KNOCKBACK_RESISTANCE, MOD_KB, kbResist,
                AttributeModifier.Operation.ADD_VALUE);
        applyPermanentModifier(living, Attributes.MOVEMENT_SPEED, MOD_SPEED, speedBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, TensuraAttributes.MAX_SPIRITUAL_HEALTH, MOD_SHP, epBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, TensuraAttributes.MAX_MAGICULE, MOD_MAGICULE, epBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, TensuraAttributes.MAX_AURA, MOD_AURA, epBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static void applyMidWaveScaling(LivingEntity living, int wave) {
        int clampedWave = Math.max(1, Math.min(wave, 6));
        double hpBonus = AliAddonConfig.GATEWAY_MID_HP_BONUS_PER_WAVE.get() * clampedWave;
        double atkBonus = AliAddonConfig.GATEWAY_MID_ATK_BONUS_PER_WAVE.get() * clampedWave;
        double epBonus = AliAddonConfig.GATEWAY_MID_EP_BONUS_PER_WAVE.get() * clampedWave;
        double armorBonus = Math.min(10.0D, 2.0D * clampedWave);
        double toughnessBonus = Math.min(5.0D, 1.0D * clampedWave);
        double kbResist = Math.min(0.40D, 0.08D * clampedWave);

        applyPermanentModifier(living, Attributes.MAX_HEALTH, MOD_HP, hpBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, Attributes.ATTACK_DAMAGE, MOD_ATK, atkBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, Attributes.ARMOR, MOD_ARMOR, armorBonus,
                AttributeModifier.Operation.ADD_VALUE);
        applyPermanentModifier(living, Attributes.ARMOR_TOUGHNESS, MOD_TOUGHNESS, toughnessBonus,
                AttributeModifier.Operation.ADD_VALUE);
        applyPermanentModifier(living, Attributes.KNOCKBACK_RESISTANCE, MOD_KB, kbResist,
                AttributeModifier.Operation.ADD_VALUE);
        applyPermanentModifier(living, TensuraAttributes.MAX_SPIRITUAL_HEALTH, MOD_SHP, epBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, TensuraAttributes.MAX_MAGICULE, MOD_MAGICULE, epBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, TensuraAttributes.MAX_AURA, MOD_AURA, epBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static void applyBossScaling(LivingEntity living) {
        double hpBonus = Math.max(0.0D, AliAddonConfig.GATEWAY_BOSS_HP_MULTIPLIER.get() - 1.0D);
        double atkBonus = Math.max(0.0D, AliAddonConfig.GATEWAY_BOSS_ATK_MULTIPLIER.get() - 1.0D);
        double epBonus = Math.max(0.0D, AliAddonConfig.GATEWAY_BOSS_EP_MULTIPLIER.get() - 1.0D);
        double armorBonus = AliAddonConfig.GATEWAY_BOSS_ARMOR_BONUS.get();
        double toughnessBonus = AliAddonConfig.GATEWAY_BOSS_TOUGHNESS_BONUS.get();

        applyPermanentModifier(living, Attributes.MAX_HEALTH, MOD_HP, hpBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, Attributes.ATTACK_DAMAGE, MOD_ATK, atkBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, Attributes.ARMOR, MOD_ARMOR, armorBonus,
                AttributeModifier.Operation.ADD_VALUE);
        applyPermanentModifier(living, Attributes.ARMOR_TOUGHNESS, MOD_TOUGHNESS, toughnessBonus,
                AttributeModifier.Operation.ADD_VALUE);
        applyPermanentModifier(living, Attributes.KNOCKBACK_RESISTANCE, MOD_KB, 0.55D,
                AttributeModifier.Operation.ADD_VALUE);
        applyPermanentModifier(living, TensuraAttributes.MAX_SPIRITUAL_HEALTH, MOD_SHP, epBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, TensuraAttributes.MAX_MAGICULE, MOD_MAGICULE, epBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        applyPermanentModifier(living, TensuraAttributes.MAX_AURA, MOD_AURA, epBonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static void grantCombatSkills(LivingEntity living, boolean isUnique, boolean isBoss, boolean isMid, int wave) {
        if (isUnique) {
            grantSkillToggled(living, ExtraSkills.STEEL_STRENGTH.get(), 100.0D);
            grantSkillToggled(living, ExtraSkills.STRENGTHEN_BODY.get(), 100.0D);
            grantSkillToggled(living, CommonSkills.SELF_REGENERATION.get(), 100.0D);
        } else if (isBoss) {
            grantSkillToggled(living, ExtraSkills.STEEL_STRENGTH.get(), 100.0D);
            grantSkillToggled(living, ExtraSkills.STRENGTHEN_BODY.get(), 100.0D);
            grantSkillToggled(living, ExtraSkills.ULTRASPEED_REGENERATION.get(), 100.0D);
        } else if (isMid || wave >= 3) {
            grantSkillToggled(living, ExtraSkills.STEEL_STRENGTH.get(), 100.0D);
            if (isMid && wave >= 3) {
                grantSkillToggled(living, CommonSkills.SELF_REGENERATION.get(), 50.0D);
            }
        } else if (wave >= 2) {
            grantSkillToggled(living, CommonSkills.STRENGTH.get(), 100.0D);
        }
    }

    private static void grantResistances(
            LivingEntity living,
            Set<String> tags,
            boolean isUnique,
            boolean isBoss,
            boolean isMid,
            int wave
    ) {
        if (isUnique) {
            // Core Unique protections: Pain Nullification + Physical/Magic/Abnormal Resistances
            grantResistOrNull(living, ResistanceSkills.PAIN_NULLIFICATION.get(), ResistanceSkills.PAIN_RESISTANCE.get());
            grantResist(living, ResistanceSkills.PHYSICAL_ATTACK_RESISTANCE.get(), ResistanceSkills.PHYSICAL_ATTACK_NULLIFICATION.get());
            grantResist(living, ResistanceSkills.ABNORMAL_CONDITION_RESISTANCE.get(), ResistanceSkills.ABNORMAL_CONDITION_NULLIFICATION.get());
            grantResist(living, ResistanceSkills.MAGIC_RESISTANCE.get(), ResistanceSkills.MAGIC_NULLIFICATION.get());
            grantThematicProtections(living, tags, true);
        } else if (isBoss) {
            // Core Mid/Late Boss protections: Pain & Abnormal Nullifications + Physical/Magic/Spiritual Resistances
            grantResistOrNull(living, ResistanceSkills.PAIN_NULLIFICATION.get(), ResistanceSkills.PAIN_RESISTANCE.get());
            grantResistOrNull(living, ResistanceSkills.ABNORMAL_CONDITION_NULLIFICATION.get(), ResistanceSkills.ABNORMAL_CONDITION_RESISTANCE.get());
            grantResist(living, ResistanceSkills.PHYSICAL_ATTACK_RESISTANCE.get(), ResistanceSkills.PHYSICAL_ATTACK_NULLIFICATION.get());
            grantResist(living, ResistanceSkills.MAGIC_RESISTANCE.get(), ResistanceSkills.MAGIC_NULLIFICATION.get());
            grantResist(living, ResistanceSkills.SPIRITUAL_ATTACK_RESISTANCE.get(), ResistanceSkills.SPIRITUAL_ATTACK_NULLIFICATION.get());
            grantThematicProtections(living, tags, true);
        } else if (isMid) {
            grantResist(living, ResistanceSkills.PAIN_RESISTANCE.get(), ResistanceSkills.PAIN_NULLIFICATION.get());
            grantResist(living, ResistanceSkills.PHYSICAL_ATTACK_RESISTANCE.get(), ResistanceSkills.PHYSICAL_ATTACK_NULLIFICATION.get());
            if (wave >= 3) {
                grantResist(living, ResistanceSkills.ABNORMAL_CONDITION_RESISTANCE.get(), ResistanceSkills.ABNORMAL_CONDITION_NULLIFICATION.get());
                grantResist(living, ResistanceSkills.MAGIC_RESISTANCE.get(), ResistanceSkills.MAGIC_NULLIFICATION.get());
            }
            grantThematicProtections(living, tags, false);
        } else if (wave >= 2) {
            // Common waves 2+: progressive resistances so early waves feel meaningful
            grantResist(living, ResistanceSkills.PAIN_RESISTANCE.get(), ResistanceSkills.PAIN_NULLIFICATION.get());
            if (wave >= 3) {
                grantResist(living, ResistanceSkills.PHYSICAL_ATTACK_RESISTANCE.get(), ResistanceSkills.PHYSICAL_ATTACK_NULLIFICATION.get());
                grantResist(living, ResistanceSkills.ABNORMAL_CONDITION_RESISTANCE.get(), ResistanceSkills.ABNORMAL_CONDITION_NULLIFICATION.get());
            }
            grantThematicProtections(living, tags, false);
        }
    }

    private static void grantThematicProtections(LivingEntity living, Set<String> tags, boolean grantNullification) {
        if (tags.contains(TAG_THEME_VENOM)) {
            if (grantNullification) {
                grantResistOrNull(living, ResistanceSkills.POISON_NULLIFICATION.get(), ResistanceSkills.POISON_RESISTANCE.get());
                grantResist(living, ResistanceSkills.PARALYSIS_RESISTANCE.get(), ResistanceSkills.PARALYSIS_NULLIFICATION.get());
            } else {
                grantResist(living, ResistanceSkills.POISON_RESISTANCE.get(), ResistanceSkills.POISON_NULLIFICATION.get());
            }
        }
        if (tags.contains(TAG_THEME_WARRIOR)) {
            if (grantNullification) {
                grantResistOrNull(living, ResistanceSkills.PIERCE_NULLIFICATION.get(), ResistanceSkills.PIERCE_RESISTANCE.get());
                grantResist(living, ResistanceSkills.THERMAL_FLUCTUATION_RESISTANCE.get(), ResistanceSkills.THERMAL_FLUCTUATION_NULLIFICATION.get());
            } else {
                grantResist(living, ResistanceSkills.PIERCE_RESISTANCE.get(), ResistanceSkills.PIERCE_NULLIFICATION.get());
            }
        }
        if (tags.contains(TAG_THEME_BEAST)) {
            if (grantNullification) {
                grantResistOrNull(living, ResistanceSkills.THERMAL_FLUCTUATION_NULLIFICATION.get(), ResistanceSkills.THERMAL_FLUCTUATION_RESISTANCE.get());
                grantResist(living, ResistanceSkills.PIERCE_RESISTANCE.get(), ResistanceSkills.PIERCE_NULLIFICATION.get());
            } else {
                grantResist(living, ResistanceSkills.THERMAL_FLUCTUATION_RESISTANCE.get(), ResistanceSkills.THERMAL_FLUCTUATION_NULLIFICATION.get());
            }
        }
        if (tags.contains(TAG_THEME_SLIME)) {
            if (grantNullification) {
                grantResistOrNull(living, ResistanceSkills.CORROSION_NULLIFICATION.get(), ResistanceSkills.CORROSION_RESISTANCE.get());
                grantResist(living, ResistanceSkills.POISON_RESISTANCE.get(), ResistanceSkills.POISON_NULLIFICATION.get());
            } else {
                grantResist(living, ResistanceSkills.CORROSION_RESISTANCE.get(), ResistanceSkills.CORROSION_NULLIFICATION.get());
            }
        }
        if (tags.contains(TAG_THEME_ELEMENTAL)) {
            if (grantNullification) {
                grantResistOrNull(living, ResistanceSkills.THERMAL_FLUCTUATION_NULLIFICATION.get(), ResistanceSkills.THERMAL_FLUCTUATION_RESISTANCE.get());
                grantResist(living, ResistanceSkills.FLAME_ATTACK_RESISTANCE.get(), ResistanceSkills.FLAME_ATTACK_NULLIFICATION.get());
            } else {
                grantResist(living, ResistanceSkills.THERMAL_FLUCTUATION_RESISTANCE.get(), ResistanceSkills.THERMAL_FLUCTUATION_NULLIFICATION.get());
            }
        }
        if (tags.contains(TAG_THEME_DAEMON)) {
            if (grantNullification) {
                grantResistOrNull(living, ResistanceSkills.DARKNESS_ATTACK_NULLIFICATION.get(), ResistanceSkills.DARKNESS_ATTACK_RESISTANCE.get());
                grantResist(living, ResistanceSkills.FLAME_ATTACK_RESISTANCE.get(), ResistanceSkills.FLAME_ATTACK_NULLIFICATION.get());
            } else {
                grantResist(living, ResistanceSkills.DARKNESS_ATTACK_RESISTANCE.get(), ResistanceSkills.DARKNESS_ATTACK_NULLIFICATION.get());
            }
        }
        if (tags.contains(TAG_THEME_OTHERWORLDER)) {
            if (grantNullification) {
                grantResistOrNull(living, ResistanceSkills.PIERCE_NULLIFICATION.get(), ResistanceSkills.PIERCE_RESISTANCE.get());
                grantResist(living, ResistanceSkills.THERMAL_FLUCTUATION_RESISTANCE.get(), ResistanceSkills.THERMAL_FLUCTUATION_NULLIFICATION.get());
            } else {
                grantResist(living, ResistanceSkills.PIERCE_RESISTANCE.get(), ResistanceSkills.PIERCE_NULLIFICATION.get());
            }
        }
    }

    private static void grantResist(LivingEntity living, ManasSkill resistanceSkill, ManasSkill higherNullification) {
        if (higherNullification != null && SkillUtils.hasSkillFully(living, higherNullification)) {
            return;
        }
        grantSkillToggled(living, resistanceSkill, 0.0D);
    }

    private static void grantResistOrNull(LivingEntity living, ManasSkill nullificationSkill, ManasSkill lowerResistance) {
        SkillStorage storage = SkillAPI.getSkillsFrom(living);
        if (lowerResistance != null && storage.getSkill(lowerResistance).isPresent()) {
            storage.forgetSkill(lowerResistance);
        }
        grantSkillToggled(living, nullificationSkill, 0.0D);
    }

    private static void grantSkillToggled(LivingEntity living, ManasSkill skill, double minMastery) {
        if (skill == null) {
            return;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(living);
        Optional<ManasSkillInstance> existingOpt = storage.getSkill(skill);
        ManasSkillInstance inst;
        if (existingOpt.isPresent()) {
            inst = existingOpt.get();
            if (inst.getMastery() < minMastery) {
                inst.setMastery(minMastery);
            }
        } else {
            TensuraSkillInstance created = new TensuraSkillInstance(skill);
            created.setMastery(minMastery);
            storage.learnSkill(created, Component.empty());
            inst = storage.getSkill(skill).orElse(created);
        }
        if (!inst.isToggled() && (skill instanceof ResistSkill || inst.canBeToggled(living))) {
            inst.setToggled(true);
            inst.onToggleOn(living);
        }
        inst.markDirty();
        storage.markDirty();
    }

    private static void applyDirewolfVariantTags(LivingEntity living, Set<String> tags) {
        try {
            Class<?> cls = living.getClass();
            if (tags.contains(TAG_DIREWOLF_STAR)) {
                cls.getMethod("setVariant", DirewolfVariant.class).invoke(living, DirewolfVariant.TEMPEST_STAR_WOLF);
                cls.getMethod("setStar", boolean.class).invoke(living, true);
                cls.getMethod("setAlpha", boolean.class).invoke(living, true);
                grantSkillToggled(living, ExtraSkills.BLACK_LIGHTNING.get(), 100.0D);
                grantSkillToggled(living, ExtraSkills.SHADOW_MOTION.get(), 100.0D);
            } else if (tags.contains(TAG_DIREWOLF_TEMPEST)) {
                cls.getMethod("setVariant", DirewolfVariant.class).invoke(living, DirewolfVariant.TEMPEST_WOLF);
            } else if (tags.contains(TAG_DIREWOLF_BLACK_FANG)) {
                cls.getMethod("setVariant", DirewolfVariant.class).invoke(living, DirewolfVariant.BLACK_FANG);
            }
            if (tags.contains(TAG_DIREWOLF_ALPHA)) {
                cls.getMethod("setAlpha", boolean.class).invoke(living, true);
            }
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Could not apply Direwolf variant tags via reflection.", t);
        }
    }

    private static void clearElementalColossusSleeping(LivingEntity living) {
        try {
            living.getClass().getMethod("setSleeping", boolean.class).invoke(living, false);
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Could not clear sleeping state on Elemental Colossus via reflection.", t);
        }
    }

    private static void refillVitalsAndExistence(LivingEntity living) {
        float maxHp = living.getMaxHealth();
        if (maxHp > 0.0F) {
            living.setHealth(maxHp);
        }

        IExistence existence = TensuraStorages.getExistenceFrom(living);
        double maxShp = living.getAttributeValue(TensuraAttributes.MAX_SPIRITUAL_HEALTH);
        double maxMag = living.getAttributeValue(TensuraAttributes.MAX_MAGICULE);
        double maxAura = living.getAttributeValue(TensuraAttributes.MAX_AURA);

        if (maxShp > 0.0D) {
            existence.setSpiritualHealth(maxShp);
        }
        if (maxMag > 0.0D) {
            existence.setMagicule(maxMag);
        }
        if (maxAura > 0.0D) {
            existence.setAura(maxAura);
        }
        double totalEp = Math.max(0.0D, maxMag) + Math.max(0.0D, maxAura);
        if (totalEp > existence.getEP()) {
            existence.setEP(totalEp);
        }
        existence.markDirty();
    }

    private static void applyPermanentModifier(
            LivingEntity living,
            Holder<Attribute> attribute,
            ResourceLocation modifierId,
            double amount,
            AttributeModifier.Operation operation
    ) {
        if (amount <= 0.0D && !modifierId.equals(UNIQUE_MARKER_ID)) {
            return;
        }
        AttributeInstance instance = living.getAttribute(attribute);
        if (instance != null && !instance.hasModifier(modifierId)) {
            instance.addPermanentModifier(new AttributeModifier(modifierId, amount, operation));
        }
    }

    private static int parseWaveIndex(Set<String> tags) {
        for (String tag : tags) {
            if (tag.startsWith(TAG_WAVE_PREFIX)) {
                try {
                    return Integer.parseInt(tag.substring(TAG_WAVE_PREFIX.length()));
                } catch (NumberFormatException ignored) {
                    return 1;
                }
            }
        }
        return 1;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, path);
    }
}
