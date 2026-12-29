package com.ali.tensuraaliaddon.compat;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.item.RelicItem;
import com.ali.tensuraaliaddon.registry.ModItems;
import com.ali.tensuraaliaddon.relic.RelicBitmasks;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

/**
 * Facade for Curios API integration (NeoForge 1.21.1).
 * Delegates all Curios calls to {@link CuriosTypedBridge} (compileOnly typed API, zero reflection).
 */
public final class CuriosCompat {
    public static final String CURIOS_MOD_ID = "curios";
    private static final String TAG_LAST_CONFLICT_MSG_TICK = "AliRelicConflictMsgTick";

    private CuriosCompat() {
    }

    public static boolean isCuriosLoaded() {
        return ModList.get() != null && ModList.get().isLoaded(CURIOS_MOD_ID);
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
        int mask = scanEquippedRelicMask(entity);
        if (candidateTier == RelicItem.RelicTier.INTERMEDIATE) {
            return (mask & (RelicBitmasks.MASK_BASIC | RelicBitmasks.MASK_ADVANCED)) != 0;
        }
        return (mask & RelicBitmasks.MASK_INTERMEDIATE) != 0;
    }

    /**
     * Maps any of this mod's 9 Relics to its corresponding {@link RelicBitmasks} flag (0 if not a relic).
     */
    public static int relicBitFor(Item item) {
        if (item == null) {
            return 0;
        }
        if (item == ModItems.GATEWAY_SOVEREIGN_CROWN.get()) return RelicBitmasks.BIT_CROWN;
        if (item == ModItems.UMBRAL_CLOAK.get()) return RelicBitmasks.BIT_UMBRAL_CLOAK;
        if (item == ModItems.SOVEREIGN_INSIGNIA.get()) return RelicBitmasks.BIT_SOVEREIGN_INSIGNIA;
        if (item == ModItems.USURPER_SEAL.get()) return RelicBitmasks.BIT_USURPER_SEAL;
        if (item == ModItems.ADAPTATION_CHARM.get()) return RelicBitmasks.BIT_ADAPTATION_CHARM;
        if (item == ModItems.CONDENSED_MAGICULE_CORE.get()) return RelicBitmasks.BIT_MAGICULE_CORE;
        if (item == ModItems.ARTIFICE_GAUNTLETS.get()) return RelicBitmasks.BIT_ARTIFICE_GAUNTLETS;
        if (item == ModItems.ECLIPSE_RELIQUARY.get()) return RelicBitmasks.BIT_ECLIPSE_RELIQUARY;
        if (item == ModItems.SOVEREIGN_FORGE_RELIQUARY.get()) return RelicBitmasks.BIT_SOVEREIGN_FORGE_RELIQUARY;
        return 0;
    }

    /**
     * Performs a single-pass scan of the entity's Curios inventory, returning the equipped relic bitmask.
     */
    public static int scanEquippedRelicMask(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.RELICS_ENABLED.get()) {
            return 0;
        }
        if (!isCuriosLoaded()) {
            return 0;
        }
        return CuriosTypedBridge.scanEquippedRelicMask(entity);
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
        return isCuriosLoaded() && CuriosTypedBridge.isEquipped(entity, relic);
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
