package com.ali.tensuraaliaddon.relic;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.advancement.AliAdvancementHelper;
import com.ali.tensuraaliaddon.compat.CuriosCompat;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraGenomeEffects;
import com.ali.tensuraaliaddon.race.construct.ConstructRaceHandler;
import com.ali.tensuraaliaddon.race.shadowborn.ShadowbornRaceHandler;
import com.ali.tensuraaliaddon.registry.ModItems;
import com.ali.tensuraaliaddon.util.AttributeModifierHelper;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Optional;

/**
 * Applies all passive bonuses and drawbacks of the 9 Gateway Relics via single-pass Curios
 * bitmask scans (zero redundant Curios traversals on hot paths).
 */
public final class RelicEffectHandler {
    private static final int SYNC_INTERVAL_TICKS = 10;
    private static final int ADVANCEMENT_SCAN_INTERVAL_TICKS = 40;

    private static final ResourceLocation MOD_INSIGNIA_ATTACK = id("relic_sovereign_insignia_attack");
    private static final ResourceLocation MOD_INSIGNIA_CHANT = id("relic_sovereign_insignia_chant");
    private static final ResourceLocation MOD_CORE_HP_PENALTY = id("relic_magicule_core_hp_penalty");
    private static final ResourceLocation MOD_CORE_MAX_MAG = id("relic_magicule_core_max_magicule");
    private static final ResourceLocation MOD_CORE_MAX_AURA = id("relic_magicule_core_max_aura");
    private static final ResourceLocation MOD_CORE_REGEN_MAG = id("relic_magicule_core_regen_magicule");
    private static final ResourceLocation MOD_CORE_REGEN_AURA = id("relic_magicule_core_regen_aura");
    private static final ResourceLocation MOD_CROWN_MAX_MAG = id("relic_crown_max_magicule");
    private static final ResourceLocation MOD_CROWN_MAX_AURA = id("relic_crown_max_aura");
    private static final ResourceLocation MOD_CROWN_REGEN_MAG = id("relic_crown_regen_magicule");
    private static final ResourceLocation MOD_CROWN_REGEN_AURA = id("relic_crown_regen_aura");
    private static final ResourceLocation MOD_CROWN_ARMOR = id("relic_crown_armor");
    private static final ResourceLocation MOD_CROWN_TOUGHNESS = id("relic_crown_toughness");
    private static final ResourceLocation MOD_CROWN_CHANT = id("relic_crown_chant");
    private static final ResourceLocation MOD_UMBRAL_ARMOR_PENALTY = id("relic_umbral_armor_penalty");
    private static final ResourceLocation MOD_ARTIFICE_ATTACK_SPEED_PENALTY = id("relic_artifice_attack_speed_penalty");

    private static final String APOTHIC_ATTRIBUTES_MOD_ID = "apothic_attributes";
    private static final ResourceLocation APOTHIC_XP_ATTR_ID =
            ResourceLocation.fromNamespaceAndPath(APOTHIC_ATTRIBUTES_MOD_ID, "experience_gained");
    private static final ResourceLocation MOD_RELIC_APOTHIC_XP = id("relic_apothic_xp_bonus");

    private static volatile Optional<Holder.Reference<Attribute>> cachedApothicXpAttr;

    private RelicEffectHandler() {
    }

    public static void register(IEventBus forgeBus) {
        CuriosCompat.registerEquipBlocker(forgeBus);
        forgeBus.addListener(RelicEffectHandler::onPlayerTick);
        forgeBus.addListener(RelicEffectHandler::onXpChange);
        forgeBus.addListener(EventPriority.LOW, RelicEffectHandler::onLivingIncomingDamage);
    }

    private static void onXpChange(PlayerXpEvent.XpChange event) {
        Player player = event.getEntity();
        if (player == null || player.level().isClientSide() || event.getAmount() <= 0) {
            return;
        }
        if (getApothicXpAttribute().isPresent()) {
            return;
        }
        double bonus = getXpGainBonus(player);
        if (bonus > 0.0D) {
            int extra = (int) Math.round(event.getAmount() * bonus);
            if (extra > 0) {
                event.setAmount(event.getAmount() + extra);
            }
        }
    }

    private static Optional<Holder.Reference<Attribute>> getApothicXpAttribute() {
        Optional<Holder.Reference<Attribute>> cached = cachedApothicXpAttr;
        if (cached != null) {
            return cached;
        }
        Optional<Holder.Reference<Attribute>> resolved = (ModList.get() != null && ModList.get().isLoaded(APOTHIC_ATTRIBUTES_MOD_ID))
                ? BuiltInRegistries.ATTRIBUTE.getHolder(APOTHIC_XP_ATTR_ID)
                : Optional.empty();
        cachedApothicXpAttr = resolved;
        return resolved;
    }

    // ==================== Pure Bitmask Helpers ====================

    private static boolean hasBasicOrAdvanced(int mask) {
        return (mask & (RelicBitmasks.MASK_BASIC | RelicBitmasks.MASK_ADVANCED)) != 0;
    }

    private static boolean isEclipseEffective(int mask) {
        return (mask & RelicBitmasks.BIT_ECLIPSE_RELIQUARY) != 0 && !hasBasicOrAdvanced(mask);
    }

    private static boolean isSovereignForgeEffective(int mask) {
        return (mask & RelicBitmasks.BIT_SOVEREIGN_FORGE_RELIQUARY) != 0 && !hasBasicOrAdvanced(mask);
    }

    private static double otherSkillsMpPenaltyMultiplier(int mask) {
        if (mask == 0) {
            return 1.0D;
        }
        double basePen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_OTHER_MP_PENALTY.get() : 0.25D;
        double pen = 0.0D;
        if ((mask & RelicBitmasks.BIT_ARTIFICE_GAUNTLETS) != 0) {
            pen += basePen;
        } else if (isSovereignForgeEffective(mask)) {
            pen += basePen * 0.5D;
        }
        return 1.0D + Math.max(0.0D, pen);
    }

    // ==================== Effective Public Capability Queries ====================

    public static boolean hasCrown(LivingEntity entity) {
        return (CuriosCompat.scanEquippedRelicMask(entity) & RelicBitmasks.BIT_CROWN) != 0;
    }

    public static boolean hasEclipseReliquary(LivingEntity entity) {
        return isEclipseEffective(CuriosCompat.scanEquippedRelicMask(entity));
    }

    public static boolean hasSovereignForgeReliquary(LivingEntity entity) {
        return isSovereignForgeEffective(CuriosCompat.scanEquippedRelicMask(entity));
    }

    public static boolean hasAdaptationCharm(LivingEntity entity) {
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        return (mask & RelicBitmasks.BIT_ADAPTATION_CHARM) != 0 || isSovereignForgeEffective(mask);
    }

    public static boolean hasUsurperSeal(LivingEntity entity) {
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        return (mask & RelicBitmasks.BIT_USURPER_SEAL) != 0 || isEclipseEffective(mask);
    }

    public static boolean hasSovereignInsignia(LivingEntity entity) {
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        return (mask & RelicBitmasks.BIT_SOVEREIGN_INSIGNIA) != 0 || isSovereignForgeEffective(mask);
    }

    public static boolean hasUmbralCloak(LivingEntity entity) {
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        return (mask & RelicBitmasks.BIT_UMBRAL_CLOAK) != 0 || isEclipseEffective(mask);
    }

    public static boolean hasArtificeGauntlets(LivingEntity entity) {
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        return (mask & RelicBitmasks.BIT_ARTIFICE_GAUNTLETS) != 0 || isSovereignForgeEffective(mask);
    }

    public static double getAdjustedOtherSkillMpCost(LivingEntity entity, double baseCost) {
        if (baseCost <= 0.0D) {
            return baseCost;
        }
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        return mask == 0 ? baseCost : baseCost * otherSkillsMpPenaltyMultiplier(mask);
    }

    // ==================== Artifice (Forge & Creation) Adjustments ====================

    public static double getAdjustedArtificeMpCost(LivingEntity entity, double baseCost) {
        if (baseCost <= 0.0D) {
            return baseCost;
        }
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        double reduction = 0.0D;
        if ((mask & RelicBitmasks.BIT_ARTIFICE_GAUNTLETS) != 0 || isSovereignForgeEffective(mask)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_MP_REDUCTION.get() : 0.25D);
        }
        if ((mask & RelicBitmasks.BIT_CROWN) != 0) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_ARTIFICE_MP_REDUCTION.get() : 0.12D);
        }
        reduction += ConstructRaceHandler.getForgeSynergyReduction(entity);
        reduction += ChimeraGenomeEffects.getForgeEchoReduction(entity);
        if (reduction <= 0.0D) {
            return baseCost;
        }
        return Math.max(0.0D, baseCost * (1.0D - Math.min(0.75D, reduction)));
    }

    public static int getAdjustedArtificeCooldownSeconds(LivingEntity entity, int baseSeconds) {
        if (baseSeconds <= 1) {
            return Math.max(0, baseSeconds);
        }
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        double reduction = 0.0D;
        if ((mask & RelicBitmasks.BIT_ARTIFICE_GAUNTLETS) != 0 || isSovereignForgeEffective(mask)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_COOLDOWN_REDUCTION.get() : 0.30D);
        }
        if ((mask & RelicBitmasks.BIT_CROWN) != 0) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_ARTIFICE_CD_REDUCTION.get() : 0.15D);
        }
        reduction += ConstructRaceHandler.getForgeSynergyReduction(entity);
        reduction += ChimeraGenomeEffects.getForgeEchoReduction(entity);
        if (reduction <= 0.0D) {
            return baseSeconds;
        }
        return Math.max(1, (int) Math.round(baseSeconds * (1.0D - Math.min(0.75D, reduction))));
    }

    public static double getXpGainBonus(LivingEntity entity) {
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        if (mask == 0) {
            return 0.0D;
        }
        double bonus = 0.0D;
        if ((mask & RelicBitmasks.BIT_ARTIFICE_GAUNTLETS) != 0 || isSovereignForgeEffective(mask)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_XP_BONUS.get() : 0.40D);
        }
        if ((mask & RelicBitmasks.BIT_CROWN) != 0) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_XP_BONUS.get() : 0.20D);
        }
        return Math.max(0.0D, bonus);
    }

    // ==================== Space & Shadow Adjustments ====================

    public static double getAdjustedShadowStorageRange(LivingEntity entity, double baseRange) {
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        if (mask == 0) {
            return baseRange;
        }
        double bonus = 0.0D;
        if ((mask & RelicBitmasks.BIT_UMBRAL_CLOAK) != 0 || isEclipseEffective(mask)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_STORAGE_RANGE_BONUS.get() : 8.0D);
        }
        if ((mask & RelicBitmasks.BIT_CROWN) != 0) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_STORAGE_RANGE_BONUS.get() : 4.0D);
        }
        return baseRange + Math.max(0.0D, bonus);
    }

    public static double getAdjustedShadowMpCost(LivingEntity entity, double baseCost) {
        if (baseCost <= 0.0D) {
            return baseCost;
        }
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        double reduction = 0.0D;
        if ((mask & RelicBitmasks.BIT_UMBRAL_CLOAK) != 0 || isEclipseEffective(mask)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_MP_COST_REDUCTION.get() : 0.15D);
        }
        if ((mask & RelicBitmasks.BIT_CROWN) != 0) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_MP_REDUCTION.get() : 0.08D);
        }
        reduction += ShadowbornRaceHandler.getShadowSynergyReduction(entity);
        reduction += ChimeraGenomeEffects.getShadowEchoReduction(entity);
        double cost = baseCost * (1.0D - Math.min(0.75D, reduction));
        cost *= otherSkillsMpPenaltyMultiplier(mask);
        return Math.max(0.0D, cost);
    }

    public static int getAdjustedShadowWarpCooldownSeconds(LivingEntity entity, int baseSeconds) {
        if (baseSeconds <= 0) {
            return Math.max(0, baseSeconds);
        }
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        double reduction = 0.0D;
        if ((mask & RelicBitmasks.BIT_UMBRAL_CLOAK) != 0 || isEclipseEffective(mask)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_WARP_CD_REDUCTION.get() : 0.20D);
        }
        if ((mask & RelicBitmasks.BIT_CROWN) != 0) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_WARP_CD_REDUCTION.get() : 0.10D);
        }
        reduction += ShadowbornRaceHandler.getShadowSynergyReduction(entity);
        reduction += ChimeraGenomeEffects.getShadowEchoReduction(entity);
        if (reduction <= 0.0D) {
            return baseSeconds;
        }
        return Math.max(1, (int) Math.round(baseSeconds * (1.0D - Math.min(0.75D, reduction))));
    }

    public static double getShadowAmbushDamageBonus(LivingEntity entity) {
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        double bonus = 0.0D;
        if ((mask & RelicBitmasks.BIT_UMBRAL_CLOAK) != 0 || isEclipseEffective(mask)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_AMBUSH_DAMAGE_BONUS.get() : 0.10D);
        }
        if ((mask & RelicBitmasks.BIT_CROWN) != 0) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_AMBUSH_BONUS.get() : 0.05D);
        }
        bonus += ShadowbornRaceHandler.getShadowAmbushRacialBonus(entity);
        bonus += ChimeraGenomeEffects.getEclipseAmbushBonus(entity);
        return Math.max(0.0D, bonus);
    }

    public static int getShadowAmbushExtraTicks(LivingEntity entity) {
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        if (mask == 0) {
            return 0;
        }
        int extra = 0;
        if ((mask & RelicBitmasks.BIT_UMBRAL_CLOAK) != 0 || isEclipseEffective(mask)) {
            extra = Math.max(extra, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_AMBUSH_EXTRA_TICKS.get() : 20);
        }
        if ((mask & RelicBitmasks.BIT_CROWN) != 0) {
            extra = Math.max(extra, 10);
        }
        return extra;
    }

    public static double getShadowHealMultiplier(LivingEntity entity) {
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        if (mask == 0) {
            return 1.0D;
        }
        double bonus = 0.0D;
        if ((mask & RelicBitmasks.BIT_UMBRAL_CLOAK) != 0 || isEclipseEffective(mask)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_SHADOW_HEAL_BONUS.get() : 0.35D);
        }
        if ((mask & RelicBitmasks.BIT_CROWN) != 0) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_HEAL_BONUS.get() : 0.18D);
        }
        return 1.0D + Math.max(0.0D, bonus);
    }

    // ==================== Adaptation, Possession & Command Adjustments ====================

    public static int getAdjustedAdaptationHits(LivingEntity entity, int baseHits) {
        if (baseHits <= 1) {
            return Math.max(1, baseHits);
        }
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        double relicReduction = 0.0D;
        if ((mask & RelicBitmasks.BIT_ADAPTATION_CHARM) != 0 || isSovereignForgeEffective(mask)) {
            relicReduction = Math.max(relicReduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ADAPTATION_HIT_REDUCTION.get() : 0.10D);
        }
        if ((mask & RelicBitmasks.BIT_CROWN) != 0) {
            relicReduction = Math.max(relicReduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_ADAPTATION_HIT_REDUCTION.get() : 0.05D);
        }
        double racialReduction = AdapterRaceHandler.getRacialHitReduction(entity)
                + ChimeraGenomeEffects.getAdaptiveEchoHitReduction(entity);
        double totalReduction = Math.min(0.85D, relicReduction + racialReduction);
        if (totalReduction <= 0.0D) {
            return baseHits;
        }
        return Math.max(1, (int) Math.round(baseHits * (1.0D - totalReduction)));
    }

    public static double getAdjustedPossessionRange(LivingEntity entity, double baseRange) {
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        if (mask == 0) {
            return baseRange;
        }
        double bonus = 0.0D;
        if ((mask & RelicBitmasks.BIT_USURPER_SEAL) != 0 || isEclipseEffective(mask)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_USURPER_RANGE_BONUS.get() : 4.0D);
        }
        if ((mask & RelicBitmasks.BIT_CROWN) != 0) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_POSSESSION_RANGE_BONUS.get() : 2.0D);
        }
        return baseRange + Math.max(0.0D, bonus);
    }

    public static double getCrownPossessionThresholdBonus(LivingEntity entity) {
        if (!hasCrown(entity)) {
            return 0.0D;
        }
        return AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_POSSESSION_THRESHOLD_BONUS.get() : 0.25D;
    }

    public static double getAdjustedPossessionMpCost(LivingEntity entity, double baseMpCost) {
        if (baseMpCost <= 0.0D) {
            return baseMpCost;
        }
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        if (mask == 0) {
            return baseMpCost;
        }
        double penalty = 0.0D;
        double usurperPen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_USURPER_MP_COST_BONUS.get() : 0.50D;
        if ((mask & RelicBitmasks.BIT_USURPER_SEAL) != 0) {
            penalty += usurperPen;
        } else if (isEclipseEffective(mask)) {
            penalty += usurperPen * 0.5D;
        }
        double cost = baseMpCost * (1.0D + Math.max(0.0D, penalty));
        return cost * otherSkillsMpPenaltyMultiplier(mask);
    }

    public static double getAdjustedCommandAuraRadius(LivingEntity entity, double baseRadius) {
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        if (mask == 0) {
            return baseRadius;
        }
        double bonus = 0.0D;
        if ((mask & RelicBitmasks.BIT_SOVEREIGN_INSIGNIA) != 0 || isSovereignForgeEffective(mask)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_AURA_RADIUS_BONUS.get() : 15.0D);
        }
        if ((mask & RelicBitmasks.BIT_CROWN) != 0) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_AURA_RADIUS_BONUS.get() : 8.0D);
        }
        return baseRadius + Math.max(0.0D, bonus);
    }

    public static int getAdjustedRallyCooldownSeconds(LivingEntity entity, int baseSeconds) {
        if (baseSeconds <= 1) {
            return Math.max(1, baseSeconds);
        }
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        if (mask == 0) {
            return baseSeconds;
        }
        double reduction = 0.0D;
        if ((mask & RelicBitmasks.BIT_SOVEREIGN_INSIGNIA) != 0 || isSovereignForgeEffective(mask)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_RALLY_COOLDOWN_REDUCTION.get() : 0.25D);
        }
        if ((mask & RelicBitmasks.BIT_CROWN) != 0) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_RALLY_COOLDOWN_REDUCTION.get() : 0.12D);
        }
        if (reduction <= 0.0D) {
            return baseSeconds;
        }
        return Math.max(1, (int) Math.round(baseSeconds * (1.0D - reduction)));
    }

    public static double getAdjustedRallyMpCost(LivingEntity entity, double baseMpCost) {
        if (baseMpCost <= 0.0D) {
            return baseMpCost;
        }
        int mask = CuriosCompat.scanEquippedRelicMask(entity);
        if (mask == 0) {
            return baseMpCost;
        }
        double penalty = 0.0D;
        double insigniaPen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_RALLY_MP_PENALTY.get() : 0.35D;
        if ((mask & RelicBitmasks.BIT_SOVEREIGN_INSIGNIA) != 0) {
            penalty += insigniaPen;
        } else if (isSovereignForgeEffective(mask)) {
            penalty += insigniaPen * 0.5D;
        }
        double cost = baseMpCost * (1.0D + Math.max(0.0D, penalty));
        return cost * otherSkillsMpPenaltyMultiplier(mask);
    }

    // ==================== Incoming Damage Drawbacks ====================

    private static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim instanceof Player) || victim.level().isClientSide() || event.getAmount() <= 0.0F) {
            return;
        }
        int mask = CuriosCompat.scanEquippedRelicMask(victim);
        if (mask == 0) {
            return;
        }
        double extraMultiplier = 0.0D;
        double adaptDmgPen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ADAPTATION_DAMAGE_TAKEN_BONUS.get() : 1.00D;
        if ((mask & RelicBitmasks.BIT_ADAPTATION_CHARM) != 0) {
            extraMultiplier += adaptDmgPen;
        } else if (isSovereignForgeEffective(mask)) {
            extraMultiplier += adaptDmgPen * 0.5D;
        }

        boolean hasSunRelic = (mask & RelicBitmasks.BIT_UMBRAL_CLOAK) != 0 || isEclipseEffective(mask);
        if (hasSunRelic && AttributeModifierHelper.isUnderDirectSunlight(victim)) {
            double sunDmgPen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_SUNLIGHT_DAMAGE_PENALTY.get() : 0.20D;
            extraMultiplier += ((mask & RelicBitmasks.BIT_UMBRAL_CLOAK) != 0) ? sunDmgPen : (sunDmgPen * 0.5D);
        }

        if (extraMultiplier > 0.0D) {
            event.setAmount((float) (event.getAmount() * (1.0D + extraMultiplier)));
        }
    }

    // ==================== Periodic Sync & Attribute Modifiers ====================

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        if ((player.tickCount % SYNC_INTERVAL_TICKS) != 0) {
            return;
        }

        int equippedMask = CuriosCompat.scanEquippedRelicMask(player);

        // Server-side safety net: if both Intermediate and Basic/Advanced are somehow worn simultaneously,
        // automatically return the conflicting Intermediate(s) to the player's inventory.
        boolean hasIntermediate = (equippedMask & RelicBitmasks.MASK_INTERMEDIATE) != 0;
        boolean hasBasicOrAdvanced = hasBasicOrAdvanced(equippedMask);
        if (hasIntermediate && hasBasicOrAdvanced) {
            if (CuriosCompat.unequipConflictingIntermediates(player)) {
                equippedMask = CuriosCompat.scanEquippedRelicMask(player);
                hasBasicOrAdvanced = hasBasicOrAdvanced(equippedMask);
            }
        }

        boolean eclipseEffective = !hasBasicOrAdvanced && (equippedMask & RelicBitmasks.BIT_ECLIPSE_RELIQUARY) != 0;
        boolean sovForgeEffective = !hasBasicOrAdvanced && (equippedMask & RelicBitmasks.BIT_SOVEREIGN_FORGE_RELIQUARY) != 0;

        // 1) Sovereign's Insignia / Sovereign Forge Reliquary
        boolean insigniaRaw = (equippedMask & RelicBitmasks.BIT_SOVEREIGN_INSIGNIA) != 0;
        boolean insigniaBonusActive = insigniaRaw || sovForgeEffective;
        double insigniaAttackPenalty = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_ATTACK_PENALTY.get() : 0.35D;
        double appliedAttackPenalty = insigniaRaw ? insigniaAttackPenalty : (sovForgeEffective ? insigniaAttackPenalty * 0.5D : 0.0D);
        double insigniaChantBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_CHANT_SPEED_BONUS.get() : 0.15D;
        AttributeModifierHelper.syncTransientModifier(player, Attributes.ATTACK_DAMAGE, MOD_INSIGNIA_ATTACK,
                appliedAttackPenalty > 0.0D, -appliedAttackPenalty, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.CHANT_SPEED, MOD_INSIGNIA_CHANT,
                insigniaBonusActive && insigniaChantBonus > 0.0D, insigniaChantBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        // 2) Condensed Magicule Core / Eclipse Reliquary
        boolean coreRaw = (equippedMask & RelicBitmasks.BIT_MAGICULE_CORE) != 0;
        boolean coreBonusActive = coreRaw || eclipseEffective;
        double coreHpPenalty = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_HP_PENALTY.get() : 0.50D;
        double appliedHpPenalty = coreRaw ? coreHpPenalty : (eclipseEffective ? coreHpPenalty * 0.5D : 0.0D);
        double coreEpBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_MAX_EP_BONUS.get() : 0.25D;
        double coreRegenBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_REGEN_BONUS.get() : 0.50D;
        AttributeModifierHelper.syncTransientModifier(player, Attributes.MAX_HEALTH, MOD_CORE_HP_PENALTY,
                appliedHpPenalty > 0.0D, -appliedHpPenalty, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.MAX_MAGICULE, MOD_CORE_MAX_MAG,
                coreBonusActive && coreEpBonus > 0.0D, coreEpBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.MAX_AURA, MOD_CORE_MAX_AURA,
                coreBonusActive && coreEpBonus > 0.0D, coreEpBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, MOD_CORE_REGEN_MAG,
                coreBonusActive && coreRegenBonus > 0.0D, coreRegenBonus, AttributeModifier.Operation.ADD_VALUE);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.AURA_REGENERATION_MULTIPLIER, MOD_CORE_REGEN_AURA,
                coreBonusActive && coreRegenBonus > 0.0D, coreRegenBonus, AttributeModifier.Operation.ADD_VALUE);

        if (appliedHpPenalty > 0.0D && player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }

        // 3) Crown of Gateways
        boolean crown = (equippedMask & RelicBitmasks.BIT_CROWN) != 0;
        double crownEpBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_MAX_EP_BONUS.get() : 0.12D;
        double crownRegenBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_REGEN_BONUS.get() : 0.25D;
        double crownArmor = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_ARMOR_BONUS.get() : 4.0D;
        double crownTough = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_TOUGHNESS_BONUS.get() : 3.0D;
        double crownChant = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_CHANT_SPEED_BONUS.get() : 0.10D;
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.MAX_MAGICULE, MOD_CROWN_MAX_MAG,
                crown && crownEpBonus > 0.0D, crownEpBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.MAX_AURA, MOD_CROWN_MAX_AURA,
                crown && crownEpBonus > 0.0D, crownEpBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, MOD_CROWN_REGEN_MAG,
                crown && crownRegenBonus > 0.0D, crownRegenBonus, AttributeModifier.Operation.ADD_VALUE);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.AURA_REGENERATION_MULTIPLIER, MOD_CROWN_REGEN_AURA,
                crown && crownRegenBonus > 0.0D, crownRegenBonus, AttributeModifier.Operation.ADD_VALUE);
        AttributeModifierHelper.syncTransientModifier(player, Attributes.ARMOR, MOD_CROWN_ARMOR,
                crown && crownArmor > 0.0D, crownArmor, AttributeModifier.Operation.ADD_VALUE);
        AttributeModifierHelper.syncTransientModifier(player, Attributes.ARMOR_TOUGHNESS, MOD_CROWN_TOUGHNESS,
                crown && crownTough > 0.0D, crownTough, AttributeModifier.Operation.ADD_VALUE);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.CHANT_SPEED, MOD_CROWN_CHANT,
                crown && crownChant > 0.0D, crownChant, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        // 4) Umbral Cloak / Eclipse Reliquary
        boolean umbralRaw = (equippedMask & RelicBitmasks.BIT_UMBRAL_CLOAK) != 0;
        double umbralArmorPen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_ARMOR_PENALTY.get() : 0.15D;
        double appliedArmorPen = umbralRaw ? umbralArmorPen : (eclipseEffective ? umbralArmorPen * 0.5D : 0.0D);
        AttributeModifierHelper.syncTransientModifier(player, Attributes.ARMOR, MOD_UMBRAL_ARMOR_PENALTY,
                appliedArmorPen > 0.0D, -appliedArmorPen, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        // 5) Forge Gauntlets / Sovereign Forge Reliquary
        boolean gauntletsRaw = (equippedMask & RelicBitmasks.BIT_ARTIFICE_GAUNTLETS) != 0;
        double atkSpdPen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_ATTACK_SPEED_PENALTY.get() : 0.20D;
        double appliedAtkSpdPen = gauntletsRaw ? atkSpdPen : (sovForgeEffective ? atkSpdPen * 0.5D : 0.0D);
        AttributeModifierHelper.syncTransientModifier(player, Attributes.ATTACK_SPEED, MOD_ARTIFICE_ATTACK_SPEED_PENALTY,
                appliedAtkSpdPen > 0.0D, -appliedAtkSpdPen, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        // 6) Optional Apothic Attributes native experience_gained integration
        Optional<Holder.Reference<Attribute>> apothicXpAttr = getApothicXpAttribute();
        if (apothicXpAttr.isPresent()) {
            double xpBonus = 0.0D;
            if (gauntletsRaw || sovForgeEffective) {
                xpBonus = Math.max(xpBonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_XP_BONUS.get() : 0.40D);
            }
            if (crown) {
                xpBonus = Math.max(xpBonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_XP_BONUS.get() : 0.20D);
            }
            AttributeModifierHelper.syncTransientModifier(player, apothicXpAttr.get(), MOD_RELIC_APOTHIC_XP,
                    xpBonus > 0.0D, xpBonus, AttributeModifier.Operation.ADD_VALUE);
        }

        // 7) Relic progression advancements: only scan inventory every 40 ticks & only while at least one advancement is missing
        if ((player.tickCount % ADVANCEMENT_SCAN_INTERVAL_TICKS) == 0) {
            boolean needFirst = !AliAdvancementHelper.isDone(player, AliAdvancementHelper.ADV_FIRST_RELIC);
            boolean needInter = !AliAdvancementHelper.isDone(player, AliAdvancementHelper.ADV_INTERMEDIATE_RELIQUARY);
            boolean needCrown = !AliAdvancementHelper.isDone(player, AliAdvancementHelper.ADV_CROWN_OF_GATEWAYS);
            if (needFirst || needInter || needCrown) {
                int combinedMask = equippedMask | scanInventoryRelicMask(player);
                if (needFirst && combinedMask != 0) {
                    AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_FIRST_RELIC);
                }
                if (needInter && (combinedMask & (RelicBitmasks.MASK_INTERMEDIATE | RelicBitmasks.BIT_CROWN)) != 0) {
                    AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_INTERMEDIATE_RELIQUARY);
                }
                if (needCrown && (combinedMask & RelicBitmasks.BIT_CROWN) != 0) {
                    AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_FIRST_RELIC);
                    AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_INTERMEDIATE_RELIQUARY);
                    AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_CROWN_OF_GATEWAYS);
                }
            }
        }
    }

    private static int scanInventoryRelicMask(ServerPlayer player) {
        int mask = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty()) {
                mask |= CuriosCompat.relicBitFor(stack.getItem());
            }
        }
        return mask;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, path);
    }
}
