package com.ali.tensuraaliaddon.relic;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.advancement.AliAdvancementHelper;
import com.ali.tensuraaliaddon.client.RelicVisualClientState;
import com.ali.tensuraaliaddon.compat.CuriosCompat;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import com.ali.tensuraaliaddon.race.construct.ConstructRaceHandler;
import com.ali.tensuraaliaddon.race.shadowborn.ShadowbornRaceHandler;
import com.ali.tensuraaliaddon.registry.ModItems;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Optional;

/**
 * Applies attribute modifiers, incoming damage drawbacks, XP gain bonuses, tier exclusivity,
 * and skill adjustments for all 9 Aliran Tensura Additions Gateway Relics:
 * - 6 Basic Relics (full bonus, full drawback)
 * - 2 Intermediate Relics (100% bonus of 3 fused basics, 50% drawbacks; exclusive from Basic & Advanced)
 * - 1 Advanced Relic (Crown of Gateways: mild blend of all 6 relics, zero drawbacks)
 */
public final class RelicEffectHandler {
    private static final int SYNC_INTERVAL_TICKS = 10;

    // Sovereign's Insignia / Sovereign Forge Reliquary modifiers
    private static final ResourceLocation MOD_INSIGNIA_ATTACK = id("relic_insignia_attack_penalty");
    private static final ResourceLocation MOD_INSIGNIA_CHANT = id("relic_insignia_chant_bonus");

    // Condensed Magicule Core / Eclipse Reliquary modifiers
    private static final ResourceLocation MOD_CORE_HP_PENALTY = id("relic_core_hp_penalty");
    private static final ResourceLocation MOD_CORE_MAX_MAG = id("relic_core_max_magicule");
    private static final ResourceLocation MOD_CORE_MAX_AURA = id("relic_core_max_aura");
    private static final ResourceLocation MOD_CORE_REGEN_MAG = id("relic_core_regen_magicule");
    private static final ResourceLocation MOD_CORE_REGEN_AURA = id("relic_core_regen_aura");

    // Crown of Gateways modifiers
    private static final ResourceLocation MOD_CROWN_MAX_MAG = id("relic_crown_max_magicule");
    private static final ResourceLocation MOD_CROWN_MAX_AURA = id("relic_crown_max_aura");
    private static final ResourceLocation MOD_CROWN_REGEN_MAG = id("relic_crown_regen_magicule");
    private static final ResourceLocation MOD_CROWN_REGEN_AURA = id("relic_crown_regen_aura");
    private static final ResourceLocation MOD_CROWN_ARMOR = id("relic_crown_armor");
    private static final ResourceLocation MOD_CROWN_TOUGHNESS = id("relic_crown_toughness");
    private static final ResourceLocation MOD_CROWN_CHANT = id("relic_crown_chant");

    // Umbral Cloak / Eclipse Reliquary modifiers
    private static final ResourceLocation MOD_UMBRAL_ARMOR_PENALTY = id("relic_umbral_armor_penalty");

    // Forge Gauntlets / Sovereign Forge Reliquary modifiers
    private static final ResourceLocation MOD_ARTIFICE_ATTACK_SPEED_PENALTY = id("relic_artifice_attack_speed_penalty");

    // Optional Apothic Attributes XP integration (avoids multiplicative double-stacking with experience_gained)
    private static final String APOTHIC_ATTRIBUTES_MOD_ID = "apothic_attributes";
    private static final ResourceLocation APOTHIC_XP_ATTR_ID =
            ResourceLocation.fromNamespaceAndPath(APOTHIC_ATTRIBUTES_MOD_ID, "experience_gained");
    private static final ResourceLocation MOD_RELIC_APOTHIC_XP = id("relic_apothic_xp_bonus");

    private RelicEffectHandler() {
    }

    public static void register(IEventBus forgeBus) {
        CuriosCompat.registerEquipBlocker(forgeBus);
        forgeBus.addListener(RelicEffectHandler::onPlayerTick);
        forgeBus.addListener(RelicEffectHandler::onPlayerLoggedIn);
        forgeBus.addListener(RelicEffectHandler::onStartTracking);
        forgeBus.addListener(RelicEffectHandler::onXpChange);
        forgeBus.addListener(EventPriority.LOW, RelicEffectHandler::onLivingIncomingDamage);
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        // When Curios is loaded, ICurioRenderer handles multiplayer visual sync natively.
        if (!CuriosCompat.isCuriosLoaded() && event.getEntity() instanceof ServerPlayer player) {
            int visibleMask = getVisibleRelicMask(player);
            player.getPersistentData().putInt("AliLastSyncedRelicMask", visibleMask);
            ModNetwork.syncRelicVisuals(player);
        }
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (!CuriosCompat.isCuriosLoaded()
                && event.getEntity() instanceof ServerPlayer viewer
                && event.getTarget() instanceof LivingEntity target) {
            ModNetwork.syncRelicVisualsTo(target, viewer);
        }
    }

    private static void onXpChange(PlayerXpEvent.XpChange event) {
        Player player = event.getEntity();
        if (player == null || player.level().isClientSide() || event.getAmount() <= 0) {
            return;
        }
        // When Apothic Attributes is loaded and its experience_gained attribute exists, the relic XP
        // bonus is applied natively as an attribute modifier instead (additive & shown on Apothic's sheet).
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
        if (!ModList.get().isLoaded(APOTHIC_ATTRIBUTES_MOD_ID)) {
            return Optional.empty();
        }
        return BuiltInRegistries.ATTRIBUTE.getHolder(APOTHIC_XP_ATTR_ID);
    }

    public static int getEquippedRelicMask(LivingEntity entity) {
        return CuriosCompat.scanRelics(entity).equippedMask();
    }

    /**
     * Bitmask of equipped relics whose Curios slot visibility toggle is ON.
     */
    public static int getVisibleRelicMask(LivingEntity entity) {
        return CuriosCompat.scanRelics(entity).visibleMask();
    }

    // ==================== Raw Presence Checks ====================

    private static boolean hasAdaptationCharmRaw(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.ADAPTATION_CHARM.get());
    }

    private static boolean hasUsurperSealRaw(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.USURPER_SEAL.get());
    }

    private static boolean hasSovereignInsigniaRaw(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.SOVEREIGN_INSIGNIA.get());
    }

    private static boolean hasMagiculeCoreRaw(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.CONDENSED_MAGICULE_CORE.get());
    }

    private static boolean hasUmbralCloakRaw(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.UMBRAL_CLOAK.get());
    }

    private static boolean hasArtificeGauntletsRaw(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.ARTIFICE_GAUNTLETS.get());
    }

    private static boolean hasEclipseReliquaryRaw(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.ECLIPSE_RELIQUARY.get());
    }

    private static boolean hasSovereignForgeReliquaryRaw(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.SOVEREIGN_FORGE_RELIQUARY.get());
    }

    public static boolean hasCrown(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.GATEWAY_SOVEREIGN_CROWN.get());
    }

    private static boolean canUseIntermediate(LivingEntity entity) {
        return !hasCrown(entity)
                && !hasAdaptationCharmRaw(entity)
                && !hasUsurperSealRaw(entity)
                && !hasSovereignInsigniaRaw(entity)
                && !hasMagiculeCoreRaw(entity)
                && !hasUmbralCloakRaw(entity)
                && !hasArtificeGauntletsRaw(entity);
    }

    public static boolean hasEclipseReliquary(LivingEntity entity) {
        return hasEclipseReliquaryRaw(entity) && canUseIntermediate(entity);
    }

    public static boolean hasSovereignForgeReliquary(LivingEntity entity) {
        return hasSovereignForgeReliquaryRaw(entity) && canUseIntermediate(entity);
    }

    // ==================== Effective Relic Capability Queries ====================

    public static boolean hasAdaptationCharm(LivingEntity entity) {
        return hasAdaptationCharmRaw(entity) || hasSovereignForgeReliquary(entity);
    }

    public static boolean hasUsurperSeal(LivingEntity entity) {
        return hasUsurperSealRaw(entity) || hasEclipseReliquary(entity);
    }

    public static boolean hasSovereignInsignia(LivingEntity entity) {
        return hasSovereignInsigniaRaw(entity) || hasSovereignForgeReliquary(entity);
    }

    public static boolean hasMagiculeCore(LivingEntity entity) {
        return hasMagiculeCoreRaw(entity) || hasEclipseReliquary(entity);
    }

    public static boolean hasUmbralCloak(LivingEntity entity) {
        return hasUmbralCloakRaw(entity) || hasEclipseReliquary(entity);
    }

    public static boolean hasArtificeGauntlets(LivingEntity entity) {
        return hasArtificeGauntletsRaw(entity) || hasSovereignForgeReliquary(entity);
    }

    // ==================== Non-Artifice MP Penalty Helper ====================

    private static double getOtherSkillsMpPenaltyMultiplier(LivingEntity entity) {
        double pen = 0.0D;
        double basePen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_OTHER_MP_PENALTY.get() : 0.25D;
        if (hasArtificeGauntletsRaw(entity)) {
            pen += basePen;
        } else if (hasSovereignForgeReliquary(entity)) {
            pen += basePen * 0.5D;
        }
        return 1.0D + Math.max(0.0D, pen);
    }

    public static double getAdjustedOtherSkillMpCost(LivingEntity entity, double baseCost) {
        if (baseCost <= 0.0D) {
            return baseCost;
        }
        return baseCost * getOtherSkillsMpPenaltyMultiplier(entity);
    }

    // ==================== Artifice (Forge & Creation) Adjustments ====================

    public static double getAdjustedArtificeMpCost(LivingEntity entity, double baseCost) {
        if (baseCost <= 0.0D) {
            return baseCost;
        }
        double reduction = 0.0D;
        if (hasArtificeGauntlets(entity)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_MP_REDUCTION.get() : 0.25D);
        }
        if (hasCrown(entity)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_ARTIFICE_MP_REDUCTION.get() : 0.12D);
        }
        reduction += ConstructRaceHandler.getForgeSynergyReduction(entity);
        if (reduction <= 0.0D) {
            return baseCost;
        }
        return Math.max(0.0D, baseCost * (1.0D - Math.min(0.75D, reduction)));
    }

    public static int getAdjustedArtificeCooldownSeconds(LivingEntity entity, int baseSeconds) {
        if (baseSeconds <= 1) {
            return Math.max(0, baseSeconds);
        }
        double reduction = 0.0D;
        if (hasArtificeGauntlets(entity)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_COOLDOWN_REDUCTION.get() : 0.30D);
        }
        if (hasCrown(entity)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_ARTIFICE_CD_REDUCTION.get() : 0.15D);
        }
        reduction += ConstructRaceHandler.getForgeSynergyReduction(entity);
        if (reduction <= 0.0D) {
            return baseSeconds;
        }
        return Math.max(1, (int) Math.round(baseSeconds * (1.0D - Math.min(0.75D, reduction))));
    }

    public static double getXpGainBonus(LivingEntity entity) {
        double bonus = 0.0D;
        if (hasArtificeGauntlets(entity)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_XP_BONUS.get() : 0.40D);
        }
        if (hasCrown(entity)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_XP_BONUS.get() : 0.20D);
        }
        return Math.max(0.0D, bonus);
    }

    // ==================== Space & Shadow Adjustments ====================

    public static double getAdjustedShadowStorageRange(LivingEntity entity, double baseRange) {
        double bonus = 0.0D;
        if (hasUmbralCloak(entity)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_STORAGE_RANGE_BONUS.get() : 8.0D);
        }
        if (hasCrown(entity)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_STORAGE_RANGE_BONUS.get() : 4.0D);
        }
        return baseRange + Math.max(0.0D, bonus);
    }

    public static double getAdjustedShadowMpCost(LivingEntity entity, double baseCost) {
        if (baseCost <= 0.0D) {
            return baseCost;
        }
        double reduction = 0.0D;
        if (hasUmbralCloak(entity)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_MP_COST_REDUCTION.get() : 0.15D);
        }
        if (hasCrown(entity)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_MP_REDUCTION.get() : 0.08D);
        }
        reduction += ShadowbornRaceHandler.getShadowSynergyReduction(entity);
        double cost = baseCost * (1.0D - Math.min(0.75D, reduction));
        cost *= getOtherSkillsMpPenaltyMultiplier(entity);
        return Math.max(0.0D, cost);
    }

    public static int getAdjustedShadowWarpCooldownSeconds(LivingEntity entity, int baseSeconds) {
        if (baseSeconds <= 0) {
            return Math.max(0, baseSeconds);
        }
        double reduction = 0.0D;
        if (hasUmbralCloak(entity)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_WARP_CD_REDUCTION.get() : 0.20D);
        }
        if (hasCrown(entity)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_WARP_CD_REDUCTION.get() : 0.10D);
        }
        reduction += ShadowbornRaceHandler.getShadowSynergyReduction(entity);
        if (reduction <= 0.0D) {
            return baseSeconds;
        }
        return Math.max(1, (int) Math.round(baseSeconds * (1.0D - Math.min(0.75D, reduction))));
    }

    public static double getShadowAmbushDamageBonus(LivingEntity entity) {
        double bonus = 0.0D;
        if (hasUmbralCloak(entity)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_AMBUSH_DAMAGE_BONUS.get() : 0.10D);
        }
        if (hasCrown(entity)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_AMBUSH_BONUS.get() : 0.05D);
        }
        bonus += ShadowbornRaceHandler.getShadowAmbushRacialBonus(entity);
        return Math.max(0.0D, bonus);
    }

    public static int getShadowAmbushExtraTicks(LivingEntity entity) {
        int extra = 0;
        if (hasUmbralCloak(entity)) {
            extra = Math.max(extra, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_AMBUSH_EXTRA_TICKS.get() : 20);
        }
        if (hasCrown(entity)) {
            extra = Math.max(extra, 10);
        }
        return extra;
    }

    public static double getShadowHealMultiplier(LivingEntity entity) {
        double bonus = 0.0D;
        if (hasUmbralCloak(entity)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_SHADOW_HEAL_BONUS.get() : 0.35D);
        }
        if (hasCrown(entity)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_HEAL_BONUS.get() : 0.18D);
        }
        return 1.0D + Math.max(0.0D, bonus);
    }

    // ==================== Adaptation, Possession & Command Adjustments ====================

    public static int getAdjustedAdaptationHits(LivingEntity entity, int baseHits) {
        if (baseHits <= 1) {
            return Math.max(1, baseHits);
        }
        double relicReduction = 0.0D;
        if (hasAdaptationCharm(entity)) {
            relicReduction = Math.max(relicReduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ADAPTATION_HIT_REDUCTION.get() : 0.10D);
        }
        if (hasCrown(entity)) {
            relicReduction = Math.max(relicReduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_ADAPTATION_HIT_REDUCTION.get() : 0.05D);
        }
        double racialReduction = AdapterRaceHandler.getRacialHitReduction(entity);
        double totalReduction = Math.min(0.85D, relicReduction + racialReduction);
        if (totalReduction <= 0.0D) {
            return baseHits;
        }
        return Math.max(1, (int) Math.round(baseHits * (1.0D - totalReduction)));
    }

    public static double getAdjustedPossessionRange(LivingEntity entity, double baseRange) {
        double bonus = 0.0D;
        if (hasUsurperSeal(entity)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_USURPER_RANGE_BONUS.get() : 4.0D);
        }
        if (hasCrown(entity)) {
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
        double penalty = 0.0D;
        double usurperPen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_USURPER_MP_COST_BONUS.get() : 0.50D;
        if (hasUsurperSealRaw(entity)) {
            penalty += usurperPen;
        } else if (hasEclipseReliquary(entity)) {
            penalty += usurperPen * 0.5D;
        }
        double cost = baseMpCost * (1.0D + Math.max(0.0D, penalty));
        return cost * getOtherSkillsMpPenaltyMultiplier(entity);
    }

    public static double getAdjustedCommandAuraRadius(LivingEntity entity, double baseRadius) {
        double bonus = 0.0D;
        if (hasSovereignInsignia(entity)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_AURA_RADIUS_BONUS.get() : 15.0D);
        }
        if (hasCrown(entity)) {
            bonus = Math.max(bonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_AURA_RADIUS_BONUS.get() : 8.0D);
        }
        return baseRadius + Math.max(0.0D, bonus);
    }

    public static int getAdjustedRallyCooldownSeconds(LivingEntity entity, int baseSeconds) {
        if (baseSeconds <= 1) {
            return Math.max(1, baseSeconds);
        }
        double reduction = 0.0D;
        if (hasSovereignInsignia(entity)) {
            reduction = Math.max(reduction, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_RALLY_COOLDOWN_REDUCTION.get() : 0.25D);
        }
        if (hasCrown(entity)) {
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
        double penalty = 0.0D;
        double insigniaPen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_RALLY_MP_PENALTY.get() : 0.35D;
        if (hasSovereignInsigniaRaw(entity)) {
            penalty += insigniaPen;
        } else if (hasSovereignForgeReliquary(entity)) {
            penalty += insigniaPen * 0.5D;
        }
        double cost = baseMpCost * (1.0D + Math.max(0.0D, penalty));
        return cost * getOtherSkillsMpPenaltyMultiplier(entity);
    }

    // ==================== Incoming Damage Drawbacks ====================

    private static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim instanceof Player) || victim.level().isClientSide() || event.getAmount() <= 0.0F) {
            return;
        }
        double extraMultiplier = 0.0D;
        double adaptDmgPen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ADAPTATION_DAMAGE_TAKEN_BONUS.get() : 1.00D;
        if (hasAdaptationCharmRaw(victim)) {
            extraMultiplier += adaptDmgPen;
        } else if (hasSovereignForgeReliquary(victim)) {
            extraMultiplier += adaptDmgPen * 0.5D;
        }

        double sunDmgPen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_SUNLIGHT_DAMAGE_PENALTY.get() : 0.20D;
        if (isUnderDirectSunlight(victim)) {
            if (hasUmbralCloakRaw(victim)) {
                extraMultiplier += sunDmgPen;
            } else if (hasEclipseReliquary(victim)) {
                extraMultiplier += sunDmgPen * 0.5D;
            }
        }

        if (extraMultiplier > 0.0D) {
            event.setAmount((float) (event.getAmount() * (1.0D + extraMultiplier)));
        }
    }

    private static boolean isUnderDirectSunlight(LivingEntity entity) {
        return entity.level().isDay()
                && !entity.level().isRaining()
                && entity.level().canSeeSky(entity.blockPosition().above());
    }

    // ==================== Periodic Sync & Attribute Modifiers ====================

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        if ((player.tickCount % SYNC_INTERVAL_TICKS) != 0) {
            return;
        }

        CuriosCompat.RelicScanResult scan = CuriosCompat.scanRelics(player);
        int equippedMask = scan.equippedMask();

        // Server-side safety net: if both Intermediate and Basic/Advanced are somehow worn simultaneously,
        // automatically return the conflicting Intermediate(s) to the player's inventory.
        boolean hasIntermediate = (equippedMask & RelicVisualClientState.MASK_INTERMEDIATE) != 0;
        boolean hasBasicOrAdvanced = (equippedMask & (RelicVisualClientState.MASK_BASIC | RelicVisualClientState.MASK_ADVANCED)) != 0;
        if (hasIntermediate && hasBasicOrAdvanced) {
            if (CuriosCompat.unequipConflictingIntermediates(player)) {
                scan = CuriosCompat.scanRelics(player);
                equippedMask = scan.equippedMask();
                hasIntermediate = (equippedMask & RelicVisualClientState.MASK_INTERMEDIATE) != 0;
                hasBasicOrAdvanced = (equippedMask & (RelicVisualClientState.MASK_BASIC | RelicVisualClientState.MASK_ADVANCED)) != 0;
            }
        }

        boolean eclipseEffective = !hasBasicOrAdvanced && (equippedMask & RelicVisualClientState.BIT_ECLIPSE_RELIQUARY) != 0;
        boolean sovForgeEffective = !hasBasicOrAdvanced && (equippedMask & RelicVisualClientState.BIT_SOVEREIGN_FORGE_RELIQUARY) != 0;

        // 1) Sovereign's Insignia / Sovereign Forge Reliquary (Chant Speed bonus, Melee Attack Damage penalty)
        boolean insigniaRaw = (equippedMask & RelicVisualClientState.BIT_SOVEREIGN_INSIGNIA) != 0;
        boolean insigniaBonusActive = insigniaRaw || sovForgeEffective;
        double insigniaAttackPenalty = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_ATTACK_PENALTY.get() : 0.35D;
        double appliedAttackPenalty = insigniaRaw ? insigniaAttackPenalty : (sovForgeEffective ? insigniaAttackPenalty * 0.5D : 0.0D);
        double insigniaChantBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_CHANT_SPEED_BONUS.get() : 0.15D;
        syncModifier(player, Attributes.ATTACK_DAMAGE, MOD_INSIGNIA_ATTACK,
                appliedAttackPenalty > 0.0D, -appliedAttackPenalty, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        syncModifier(player, TensuraAttributes.CHANT_SPEED, MOD_INSIGNIA_CHANT,
                insigniaBonusActive && insigniaChantBonus > 0.0D, insigniaChantBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        // 2) Condensed Magicule Core / Eclipse Reliquary (+25% Max EP/Aura, +50% Regen, -50% / -25% Max Health)
        boolean coreRaw = (equippedMask & RelicVisualClientState.BIT_MAGICULE_CORE) != 0;
        boolean coreBonusActive = coreRaw || eclipseEffective;
        double coreHpPenalty = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_HP_PENALTY.get() : 0.50D;
        double appliedHpPenalty = coreRaw ? coreHpPenalty : (eclipseEffective ? coreHpPenalty * 0.5D : 0.0D);
        double coreEpBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_MAX_EP_BONUS.get() : 0.25D;
        double coreRegenBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_REGEN_BONUS.get() : 0.50D;
        syncModifier(player, Attributes.MAX_HEALTH, MOD_CORE_HP_PENALTY,
                appliedHpPenalty > 0.0D, -appliedHpPenalty, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        syncModifier(player, TensuraAttributes.MAX_MAGICULE, MOD_CORE_MAX_MAG,
                coreBonusActive && coreEpBonus > 0.0D, coreEpBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        syncModifier(player, TensuraAttributes.MAX_AURA, MOD_CORE_MAX_AURA,
                coreBonusActive && coreEpBonus > 0.0D, coreEpBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        syncModifier(player, TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, MOD_CORE_REGEN_MAG,
                coreBonusActive && coreRegenBonus > 0.0D, coreRegenBonus, AttributeModifier.Operation.ADD_VALUE);
        syncModifier(player, TensuraAttributes.AURA_REGENERATION_MULTIPLIER, MOD_CORE_REGEN_AURA,
                coreBonusActive && coreRegenBonus > 0.0D, coreRegenBonus, AttributeModifier.Operation.ADD_VALUE);

        if (appliedHpPenalty > 0.0D && player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }

        // 3) Crown of Gateways (Advanced relic — mild blend of all 6 relics, zero drawbacks)
        boolean crown = (equippedMask & RelicVisualClientState.BIT_CROWN) != 0;
        double crownEpBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_MAX_EP_BONUS.get() : 0.12D;
        double crownRegenBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_REGEN_BONUS.get() : 0.25D;
        double crownArmor = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_ARMOR_BONUS.get() : 4.0D;
        double crownTough = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_TOUGHNESS_BONUS.get() : 3.0D;
        double crownChant = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_CHANT_SPEED_BONUS.get() : 0.10D;
        syncModifier(player, TensuraAttributes.MAX_MAGICULE, MOD_CROWN_MAX_MAG,
                crown && crownEpBonus > 0.0D, crownEpBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        syncModifier(player, TensuraAttributes.MAX_AURA, MOD_CROWN_MAX_AURA,
                crown && crownEpBonus > 0.0D, crownEpBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        syncModifier(player, TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, MOD_CROWN_REGEN_MAG,
                crown && crownRegenBonus > 0.0D, crownRegenBonus, AttributeModifier.Operation.ADD_VALUE);
        syncModifier(player, TensuraAttributes.AURA_REGENERATION_MULTIPLIER, MOD_CROWN_REGEN_AURA,
                crown && crownRegenBonus > 0.0D, crownRegenBonus, AttributeModifier.Operation.ADD_VALUE);
        syncModifier(player, Attributes.ARMOR, MOD_CROWN_ARMOR,
                crown && crownArmor > 0.0D, crownArmor, AttributeModifier.Operation.ADD_VALUE);
        syncModifier(player, Attributes.ARMOR_TOUGHNESS, MOD_CROWN_TOUGHNESS,
                crown && crownTough > 0.0D, crownTough, AttributeModifier.Operation.ADD_VALUE);
        syncModifier(player, TensuraAttributes.CHANT_SPEED, MOD_CROWN_CHANT,
                crown && crownChant > 0.0D, crownChant, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        // 4) Umbral Cloak / Eclipse Reliquary (-15% / -7.5% Armor drawback)
        boolean umbralRaw = (equippedMask & RelicVisualClientState.BIT_UMBRAL_CLOAK) != 0;
        double umbralArmorPen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_ARMOR_PENALTY.get() : 0.15D;
        double appliedArmorPen = umbralRaw ? umbralArmorPen : (eclipseEffective ? umbralArmorPen * 0.5D : 0.0D);
        syncModifier(player, Attributes.ARMOR, MOD_UMBRAL_ARMOR_PENALTY,
                appliedArmorPen > 0.0D, -appliedArmorPen, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        // 5) Forge Gauntlets / Sovereign Forge Reliquary (-20% / -10% Attack Speed drawback)
        boolean gauntletsRaw = (equippedMask & RelicVisualClientState.BIT_ARTIFICE_GAUNTLETS) != 0;
        double atkSpdPen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_ATTACK_SPEED_PENALTY.get() : 0.20D;
        double appliedAtkSpdPen = gauntletsRaw ? atkSpdPen : (sovForgeEffective ? atkSpdPen * 0.5D : 0.0D);
        syncModifier(player, Attributes.ATTACK_SPEED, MOD_ARTIFICE_ATTACK_SPEED_PENALTY,
                appliedAtkSpdPen > 0.0D, -appliedAtkSpdPen, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        // 6) Optional Apothic Attributes native experience_gained integration (additive, visible in stat sheet)
        Optional<Holder.Reference<Attribute>> apothicXpAttr = getApothicXpAttribute();
        if (apothicXpAttr.isPresent()) {
            double xpBonus = 0.0D;
            if (gauntletsRaw || sovForgeEffective) {
                xpBonus = Math.max(xpBonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_XP_BONUS.get() : 0.40D);
            }
            if (crown) {
                xpBonus = Math.max(xpBonus, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_XP_BONUS.get() : 0.20D);
            }
            syncModifier(player, apothicXpAttr.get(), MOD_RELIC_APOTHIC_XP,
                    xpBonus > 0.0D, xpBonus, AttributeModifier.Operation.ADD_VALUE);
        }

        // When Curios is absent (offhand fallback), keep manual relic visual sync active;
        // when Curios is loaded, ICurioRenderer syncs visuals & hide-button toggles natively with zero extra packets!
        if (!CuriosCompat.isCuriosLoaded()) {
            int visibleMask = scan.visibleMask();
            int prevMask = player.getPersistentData().getInt("AliLastSyncedRelicMask");
            if (visibleMask != prevMask) {
                player.getPersistentData().putInt("AliLastSyncedRelicMask", visibleMask);
                ModNetwork.syncRelicVisuals(player);
            }
        }

        // Grant Relic progression advancements cleanly (equipped or in inventory)
        if (equippedMask != 0 || hasAnyRelicInInventory(player)) {
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_FIRST_RELIC);
        }
        if ((equippedMask & RelicVisualClientState.MASK_INTERMEDIATE) != 0 || hasIntermediateRelicInInventory(player)) {
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_INTERMEDIATE_RELIQUARY);
        }
        if ((equippedMask & RelicVisualClientState.BIT_CROWN) != 0 || hasCrownInInventory(player)) {
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_FIRST_RELIC);
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_INTERMEDIATE_RELIQUARY);
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_CROWN_OF_GATEWAYS);
        }
    }

    private static boolean hasAnyRelicInInventory(ServerPlayer player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && ModItems.isAnyRelic(stack.getItem())) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasIntermediateRelicInInventory(ServerPlayer player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && (stack.is(ModItems.ECLIPSE_RELIQUARY.get()) || stack.is(ModItems.SOVEREIGN_FORGE_RELIQUARY.get()))) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasCrownInInventory(ServerPlayer player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.is(ModItems.GATEWAY_SOVEREIGN_CROWN.get())) {
                return true;
            }
        }
        return false;
    }

    private static void syncModifier(
            LivingEntity entity,
            Holder<Attribute> attribute,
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

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, path);
    }
}
