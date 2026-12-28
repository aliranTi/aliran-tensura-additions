package com.ali.tensuraaliaddon.compat;

import com.ali.tensuraaliaddon.client.RelicVisualClientState;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.item.RelicItem;
import com.ali.tensuraaliaddon.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

/**
 * Facade for Curios API integration (NeoForge 1.21.1).
 * Delegates all Curios calls to {@link CuriosTypedBridge} (compileOnly typed API, zero reflection)
 * while maintaining an offhand fallback and safe classloading in unit tests.
 */
public final class CuriosCompat {
    public static final String CURIOS_MOD_ID = "curios";
    private static final String TAG_LAST_CONFLICT_MSG_TICK = "AliRelicConflictMsgTick";

    public record RelicScanResult(int equippedMask, int visibleMask) {
        public static final RelicScanResult EMPTY = new RelicScanResult(0, 0);
    }

    private CuriosCompat() {
    }

    public static boolean isCuriosLoaded() {
        return ModList.get().isLoaded(CURIOS_MOD_ID);
    }

    public static void registerEquipBlocker(IEventBus forgeBus) {
        if (!isCuriosLoaded()) {
            return;
        }
        CuriosTypedBridge.registerEquipBlocker(forgeBus, CuriosCompat::sendThrottledConflictMessage);
    }

    public static boolean hasTierConflictWith(LivingEntity entity, RelicItem.RelicTier candidateTier) {
        if (entity == null || candidateTier == null) {
            return false;
        }
        if (candidateTier == RelicItem.RelicTier.INTERMEDIATE) {
            return hasAnyRelicOfTier(entity, RelicItem.RelicTier.BASIC)
                    || hasAnyRelicOfTier(entity, RelicItem.RelicTier.ADVANCED);
        }
        return hasAnyRelicOfTier(entity, RelicItem.RelicTier.INTERMEDIATE);
    }

    public static boolean hasAnyRelicOfTier(LivingEntity entity, RelicItem.RelicTier tier) {
        if (entity == null || tier == null) {
            return false;
        }
        int mask = scanRelics(entity).equippedMask();
        return switch (tier) {
            case BASIC -> (mask & RelicVisualClientState.MASK_BASIC) != 0;
            case INTERMEDIATE -> (mask & RelicVisualClientState.MASK_INTERMEDIATE) != 0;
            case ADVANCED -> (mask & RelicVisualClientState.MASK_ADVANCED) != 0;
        };
    }

    /**
     * Maps any of this mod's 9 Relics to its corresponding RelicVisualClientState bitmask flag (0 if not a relic).
     */
    public static int relicBitFor(Item item) {
        if (item == null) {
            return 0;
        }
        if (item == ModItems.GATEWAY_SOVEREIGN_CROWN.get()) return RelicVisualClientState.BIT_CROWN;
        if (item == ModItems.UMBRAL_CLOAK.get()) return RelicVisualClientState.BIT_UMBRAL_CLOAK;
        if (item == ModItems.SOVEREIGN_INSIGNIA.get()) return RelicVisualClientState.BIT_SOVEREIGN_INSIGNIA;
        if (item == ModItems.USURPER_SEAL.get()) return RelicVisualClientState.BIT_USURPER_SEAL;
        if (item == ModItems.ADAPTATION_CHARM.get()) return RelicVisualClientState.BIT_ADAPTATION_CHARM;
        if (item == ModItems.CONDENSED_MAGICULE_CORE.get()) return RelicVisualClientState.BIT_MAGICULE_CORE;
        if (item == ModItems.ARTIFICE_GAUNTLETS.get()) return RelicVisualClientState.BIT_ARTIFICE_GAUNTLETS;
        if (item == ModItems.ECLIPSE_RELIQUARY.get()) return RelicVisualClientState.BIT_ECLIPSE_RELIQUARY;
        if (item == ModItems.SOVEREIGN_FORGE_RELIQUARY.get()) return RelicVisualClientState.BIT_SOVEREIGN_FORGE_RELIQUARY;
        return 0;
    }

    /**
     * Performs a single-pass scan of the entity's Curios inventory (or offhand fallback),
     * returning both the equipped bitmask and the slot-visibility bitmask in one lookup.
     */
    public static RelicScanResult scanRelics(LivingEntity entity) {
        if (entity == null) {
            return RelicScanResult.EMPTY;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.RELICS_ENABLED.get()) {
            return RelicScanResult.EMPTY;
        }
        if (isCuriosLoaded()) {
            return CuriosTypedBridge.scanRelics(entity);
        }
        boolean allowOffhand = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.RELICS_OFFHAND_FALLBACK.get();
        if (!allowOffhand) {
            return RelicScanResult.EMPTY;
        }
        ItemStack offhand = entity.getOffhandItem();
        int bit = offhand.isEmpty() ? 0 : relicBitFor(offhand.getItem());
        return bit != 0 ? new RelicScanResult(bit, bit) : RelicScanResult.EMPTY;
    }

    public static boolean unequipConflictingIntermediates(ServerPlayer player) {
        if (player == null || !isCuriosLoaded()) {
            return false;
        }
        return CuriosTypedBridge.unequipConflictingIntermediates(player, CuriosCompat::sendThrottledConflictMessage);
    }

    public static boolean isRelicEquipped(LivingEntity entity, Item relic) {
        if (entity == null || relic == null) {
            return false;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.RELICS_ENABLED.get()) {
            return false;
        }
        if (isCuriosLoaded()) {
            return CuriosTypedBridge.isEquipped(entity, relic);
        }
        boolean allowOffhand = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.RELICS_OFFHAND_FALLBACK.get();
        return allowOffhand && entity.getOffhandItem().is(relic);
    }

    public static boolean isRelicVisible(LivingEntity entity, Item relic) {
        if (entity == null || relic == null) {
            return false;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.RELICS_ENABLED.get()) {
            return false;
        }
        if (isCuriosLoaded()) {
            return CuriosTypedBridge.isVisible(entity, relic);
        }
        boolean allowOffhand = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.RELICS_OFFHAND_FALLBACK.get();
        return allowOffhand && entity.getOffhandItem().is(relic);
    }

    private static void sendThrottledConflictMessage(ServerPlayer player) {
        long now = player.level().getGameTime();
        long last = player.getPersistentData().getLong(TAG_LAST_CONFLICT_MSG_TICK);
        if ((now - last) >= 20L) {
            player.getPersistentData().putLong(TAG_LAST_CONFLICT_MSG_TICK, now);
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.relic_tier_conflict")
                            .withStyle(ChatFormatting.RED),
                    true
            );
        }
    }
}
