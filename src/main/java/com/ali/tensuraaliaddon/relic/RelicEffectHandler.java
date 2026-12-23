package com.ali.tensuraaliaddon.relic;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.advancement.AliAdvancementHelper;
import com.ali.tensuraaliaddon.client.RelicVisualClientState;
import com.ali.tensuraaliaddon.compat.CuriosCompat;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import com.ali.tensuraaliaddon.registry.ModItems;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.core.Holder;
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
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Applies attribute modifiers, incoming damage drawbacks, and skill adjustments
 * for all 5 Aliran Tensura Additions Gateway Relics.
 */
public final class RelicEffectHandler {
    private static final int SYNC_INTERVAL_TICKS = 10;

    // Sovereign's Insignia modifiers
    private static final ResourceLocation MOD_INSIGNIA_ATTACK = id("relic_insignia_attack_penalty");
    private static final ResourceLocation MOD_INSIGNIA_CHANT = id("relic_insignia_chant_bonus");

    // Condensed Magicule Core modifiers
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

    // Umbral Cloak modifiers
    private static final ResourceLocation MOD_UMBRAL_ARMOR_PENALTY = id("relic_umbral_armor_penalty");

    private RelicEffectHandler() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(RelicEffectHandler::onPlayerTick);
        forgeBus.addListener(RelicEffectHandler::onPlayerLoggedIn);
        forgeBus.addListener(RelicEffectHandler::onStartTracking);
        forgeBus.addListener(EventPriority.LOW, RelicEffectHandler::onLivingIncomingDamage);
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            int visibleMask = getVisibleRelicMask(player);
            player.getPersistentData().putInt("AliLastSyncedRelicMask", visibleMask);
            ModNetwork.syncRelicVisuals(player);
        }
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof LivingEntity target) {
            ModNetwork.syncRelicVisualsTo(target, viewer);
        }
    }

    public static int getEquippedRelicMask(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        int mask = 0;
        if (hasCrown(entity)) mask |= RelicVisualClientState.BIT_CROWN;
        if (hasUmbralCloak(entity)) mask |= RelicVisualClientState.BIT_UMBRAL_CLOAK;
        if (hasSovereignInsignia(entity)) mask |= RelicVisualClientState.BIT_SOVEREIGN_INSIGNIA;
        if (hasUsurperSeal(entity)) mask |= RelicVisualClientState.BIT_USURPER_SEAL;
        if (hasAdaptationCharm(entity)) mask |= RelicVisualClientState.BIT_ADAPTATION_CHARM;
        if (hasMagiculeCore(entity)) mask |= RelicVisualClientState.BIT_MAGICULE_CORE;
        return mask;
    }

    /**
     * Bitmask of equipped relics whose Curios slot visibility toggle is ON.
     */
    public static int getVisibleRelicMask(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        int mask = 0;
        if (CuriosCompat.isRelicVisible(entity, ModItems.GATEWAY_SOVEREIGN_CROWN.get())) mask |= RelicVisualClientState.BIT_CROWN;
        if (CuriosCompat.isRelicVisible(entity, ModItems.UMBRAL_CLOAK.get())) mask |= RelicVisualClientState.BIT_UMBRAL_CLOAK;
        if (CuriosCompat.isRelicVisible(entity, ModItems.SOVEREIGN_INSIGNIA.get())) mask |= RelicVisualClientState.BIT_SOVEREIGN_INSIGNIA;
        if (CuriosCompat.isRelicVisible(entity, ModItems.USURPER_SEAL.get())) mask |= RelicVisualClientState.BIT_USURPER_SEAL;
        if (CuriosCompat.isRelicVisible(entity, ModItems.ADAPTATION_CHARM.get())) mask |= RelicVisualClientState.BIT_ADAPTATION_CHARM;
        if (CuriosCompat.isRelicVisible(entity, ModItems.CONDENSED_MAGICULE_CORE.get())) mask |= RelicVisualClientState.BIT_MAGICULE_CORE;
        return mask;
    }

    public static boolean hasAdaptationCharm(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.ADAPTATION_CHARM.get());
    }

    public static boolean hasUsurperSeal(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.USURPER_SEAL.get());
    }

    public static boolean hasSovereignInsignia(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.SOVEREIGN_INSIGNIA.get());
    }

    public static boolean hasMagiculeCore(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.CONDENSED_MAGICULE_CORE.get());
    }

    public static boolean hasCrown(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.GATEWAY_SOVEREIGN_CROWN.get());
    }

    public static boolean hasUmbralCloak(LivingEntity entity) {
        return CuriosCompat.isRelicEquipped(entity, ModItems.UMBRAL_CLOAK.get());
    }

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
        if (reduction <= 0.0D) {
            return baseCost;
        }
        return Math.max(0.0D, baseCost * (1.0D - Math.min(0.75D, reduction)));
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
        return Math.max(0.0D, bonus);
    }

    public static int getShadowAmbushExtraTicks(LivingEntity entity) {
        int extra = 0;
        if (hasUmbralCloak(entity)) {
            extra = Math.max(extra, AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_AMBUSH_EXTRA_TICKS.get() : 20);
        }
        if (hasCrown(entity)) {
            extra = Math.max(extra, 10); // +0.5s mild window bonus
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
        if (baseMpCost <= 0.0D || !hasUsurperSeal(entity)) {
            return baseMpCost;
        }
        double penalty = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_USURPER_MP_COST_BONUS.get() : 0.50D;
        return baseMpCost * (1.0D + Math.max(0.0D, penalty));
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
        if (baseMpCost <= 0.0D || !hasSovereignInsignia(entity)) {
            return baseMpCost;
        }
        double penalty = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_RALLY_MP_PENALTY.get() : 0.35D;
        return baseMpCost * (1.0D + Math.max(0.0D, penalty));
    }

    private static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim instanceof Player) || victim.level().isClientSide() || event.getAmount() <= 0.0F) {
            return;
        }
        double extraMultiplier = 0.0D;
        if (hasAdaptationCharm(victim)) {
            extraMultiplier += AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ADAPTATION_DAMAGE_TAKEN_BONUS.get() : 1.00D;
        }
        if (hasUmbralCloak(victim) && isUnderDirectSunlight(victim)) {
            extraMultiplier += AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_SUNLIGHT_DAMAGE_PENALTY.get() : 0.20D;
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

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        if ((player.tickCount % SYNC_INTERVAL_TICKS) != 0) {
            return;
        }

        // Query equipped relics once per sync tick instead of repeated per-relic lookups
        int equippedMask = getEquippedRelicMask(player);

        // 1) Sovereign's Insignia (Chant Speed bonus, Melee Attack Damage penalty)
        boolean insignia = (equippedMask & RelicVisualClientState.BIT_SOVEREIGN_INSIGNIA) != 0;
        double insigniaAttackPenalty = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_ATTACK_PENALTY.get() : 0.35D;
        double insigniaChantBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_CHANT_SPEED_BONUS.get() : 0.15D;
        syncModifier(player, Attributes.ATTACK_DAMAGE, MOD_INSIGNIA_ATTACK,
                insignia && insigniaAttackPenalty > 0.0D, -insigniaAttackPenalty, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        syncModifier(player, TensuraAttributes.CHANT_SPEED, MOD_INSIGNIA_CHANT,
                insignia && insigniaChantBonus > 0.0D, insigniaChantBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        // 2) Condensed Magicule Core (+25% Max Magicule/Aura, +50% Regen, -50% Max Health drawback)
        boolean core = (equippedMask & RelicVisualClientState.BIT_MAGICULE_CORE) != 0;
        double coreHpPenalty = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_HP_PENALTY.get() : 0.50D;
        double coreEpBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_MAX_EP_BONUS.get() : 0.25D;
        double coreRegenBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_REGEN_BONUS.get() : 0.50D;
        syncModifier(player, Attributes.MAX_HEALTH, MOD_CORE_HP_PENALTY,
                core && coreHpPenalty > 0.0D, -coreHpPenalty, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        syncModifier(player, TensuraAttributes.MAX_MAGICULE, MOD_CORE_MAX_MAG,
                core && coreEpBonus > 0.0D, coreEpBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        syncModifier(player, TensuraAttributes.MAX_AURA, MOD_CORE_MAX_AURA,
                core && coreEpBonus > 0.0D, coreEpBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        syncModifier(player, TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, MOD_CORE_REGEN_MAG,
                core && coreRegenBonus > 0.0D, coreRegenBonus, AttributeModifier.Operation.ADD_VALUE);
        syncModifier(player, TensuraAttributes.AURA_REGENERATION_MULTIPLIER, MOD_CORE_REGEN_AURA,
                core && coreRegenBonus > 0.0D, coreRegenBonus, AttributeModifier.Operation.ADD_VALUE);

        // Clamp current health down cleanly when Max Health drops due to Condensed Magicule Core
        if (core && player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }

        // 3) Crown of Gateways (Final fused relic — mild blend of all 5 relics, zero drawbacks)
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

        // 4) Umbral Cloak (-15% Armor drawback)
        boolean umbral = (equippedMask & RelicVisualClientState.BIT_UMBRAL_CLOAK) != 0;
        double umbralArmorPen = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_ARMOR_PENALTY.get() : 0.15D;
        syncModifier(player, Attributes.ARMOR, MOD_UMBRAL_ARMOR_PENALTY,
                umbral && umbralArmorPen > 0.0D, -umbralArmorPen, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        // Sync 3D Relic visual bitmask cleanly whenever equipped relics or visibility toggles change
        int visibleMask = equippedMask == 0 ? 0 : getVisibleRelicMask(player);
        int prevMask = player.getPersistentData().getInt("AliLastSyncedRelicMask");
        if (visibleMask != prevMask) {
            player.getPersistentData().putInt("AliLastSyncedRelicMask", visibleMask);
            ModNetwork.syncRelicVisuals(player);
        }

        // Grant First Relic advancement if player owns or wears any relic
        if (equippedMask != 0 || hasAnyRelicInInventory(player)) {
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_FIRST_RELIC);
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
