package com.ali.tensuraaliaddon.gateway;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.advancement.AliAdvancementHelper;
import com.ali.tensuraaliaddon.network.ModNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Persistently tracks which Aliran Tensura Additions Gateways each player has completed.
 * Used by /aliran progress gateways, the Gateway Conqueror advancement, and Phase 3 optional
 * gateway evolution requirements. Active cleanly with zero hard dependency on Gateways to Eternity.
 */
public final class GatewayCompletionTracker {
    public static final String TAG_FINALE_PREFIX = "ali_gateway_finale:";
    public static final int CONQUEROR_ADVANCEMENT_COUNT = 5;

    private static final String NBT_ROOT = "TensuraAliAddonGateways";
    private static final String NBT_COMPLETED = "CompletedGateways";
    private static final double CREDIT_RADIUS = 48.0D;

    public static final List<String> BASE_GATEWAYS = List.of(
            "goblin_patrol",
            "orc_raiders",
            "forest_hunt",
            "spider_swarm",
            "barghest_pack",
            "direwolf_pack",
            "lizardman_warband",
            "creature_horde",
            "venom_nest",
            "chimera_trial",
            "slime_surge",
            "dwargon_trial",
            "colossus_forge_trial",
            "orc_disaster_trial",
            "otherworlder_gauntlet",
            "elemental_sanctum",
            "hinata_judgment"
    );

    public static final List<String> NEB_GATEWAYS = List.of(
            "carrion_hunt",
            "rimuru_challenge",
            "luminous_nightmare"
    );

    private GatewayCompletionTracker() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(GatewayCompletionTracker::onPlayerClone);
        forgeBus.addListener(GatewayCompletionTracker::onPlayerLoggedIn);
        if (isGatewaysModLoaded()) {
            forgeBus.addListener(GatewayCompletionTracker::onLivingDeath);
            registerNativeGatewaysCompletedHook(forgeBus);
        }
    }

    /**
     * Hooks Gateways to Eternity's native GateEvent.Completed via the isolated typed bridge
     * when Gateways is installed (optional at runtime). Guarantees completion credit even if a
     * modpack mob-capture or despawn tool ends the final wave without firing a normal LivingDeathEvent.
     */
    private static void registerNativeGatewaysCompletedHook(IEventBus forgeBus) {
        if (!isGatewaysModLoaded()) {
            return;
        }
        GatewaysTypedBridge.registerCompletedListener(forgeBus, GatewayCompletionTracker::onNativeGateCompleted);
    }

    private static void onNativeGateCompleted(Entity gateEntity, ResourceLocation gatewayRl) {
        String gatewayPath = extractAddonGatewayPath(gatewayRl);
        if (gatewayPath == null) {
            return;
        }
        List<ServerPlayer> nearby = gateEntity.level().getEntitiesOfClass(
                ServerPlayer.class,
                gateEntity.getBoundingBox().inflate(CREDIT_RADIUS),
                player -> player.isAlive() && !player.isSpectator()
        );
        for (ServerPlayer player : nearby) {
            recordCompletion(player, gatewayPath);
        }
    }

    /**
     * Validates that a Gateway ResourceLocation belongs to Aliran Tensura Additions and returns its path ID,
     * or null for gateways from other mods.
     */
    public static String extractAddonGatewayPath(ResourceLocation gatewayId) {
        if (gatewayId == null || !TensuraAliAddon.MOD_ID.equals(gatewayId.getNamespace())) {
            return null;
        }
        String path = gatewayId.getPath();
        if (path == null || path.isBlank()) {
            return null;
        }
        return path;
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetwork.syncGatewayProgress(player);
        }
    }

    public static boolean isGatewaysModLoaded() {
        return ModList.get().isLoaded("gateways");
    }

    public static List<String> getActiveGatewayIds() {
        List<String> ids = new ArrayList<>(BASE_GATEWAYS);
        if (ModList.get().isLoaded("tensura_neb")) {
            ids.addAll(NEB_GATEWAYS);
        }
        return Collections.unmodifiableList(ids);
    }

    public static Set<String> getCompletedGateways(Player player) {
        Set<String> result = new LinkedHashSet<>();
        if (player == null) {
            return result;
        }
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(NBT_ROOT)) {
            return result;
        }
        ListTag list = persistent.getCompound(NBT_ROOT).getList(NBT_COMPLETED, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            String id = list.getString(i);
            if (!id.isBlank()) {
                result.add(id);
            }
        }
        return result;
    }

    public static boolean hasCompletedGateway(Player player, String gatewayId) {
        if (player == null || gatewayId == null || gatewayId.isBlank()) {
            return false;
        }
        return getCompletedGateways(player).contains(gatewayId);
    }

    public static int getCompletedCount(Player player) {
        return getCompletedGateways(player).size();
    }

    public static boolean hasCompletedAllBaseGateways(Player player) {
        if (player == null) {
            return false;
        }
        Set<String> completed = getCompletedGateways(player);
        return completed.containsAll(BASE_GATEWAYS);
    }

    public static void clearCompletedGateways(ServerPlayer player) {
        if (player == null) {
            return;
        }
        CompoundTag persistent = player.getPersistentData();
        if (persistent.contains(NBT_ROOT, Tag.TAG_COMPOUND)) {
            persistent.getCompound(NBT_ROOT).remove(NBT_COMPLETED);
        }
        ModNetwork.syncGatewayProgress(player);
    }

    public static boolean recordCompletion(ServerPlayer player, String gatewayId) {
        if (player == null || gatewayId == null || gatewayId.isBlank()) {
            return false;
        }
        CompoundTag persistent = player.getPersistentData();
        CompoundTag root = persistent.getCompound(NBT_ROOT);
        ListTag list = root.getList(NBT_COMPLETED, Tag.TAG_STRING);

        Set<String> existing = new LinkedHashSet<>();
        for (int i = 0; i < list.size(); i++) {
            existing.add(list.getString(i));
        }

        boolean isNew = existing.add(gatewayId);
        if (isNew) {
            list.add(StringTag.valueOf(gatewayId));
            root.put(NBT_COMPLETED, list);
            persistent.put(NBT_ROOT, root);

            Component gatewayName = Component.translatable(TensuraAliAddon.MOD_ID + "." + gatewayId);
            player.sendSystemMessage(Component.translatable(
                    "message.tensura_ali_addon.gateway_completed",
                    gatewayName
            ).withStyle(ChatFormatting.GOLD));
            ModNetwork.syncGatewayProgress(player);
        }

        if (existing.size() >= CONQUEROR_ADVANCEMENT_COUNT) {
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_GATEWAY_CONQUEROR);
        }
        if (existing.containsAll(BASE_GATEWAYS)) {
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_GATEWAY_MASTER);
        }
        return isNew;
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead == null || dead.level().isClientSide()) {
            return;
        }
        String gatewayId = extractFinaleGatewayId(dead);
        if (gatewayId == null) {
            return;
        }

        Set<ServerPlayer> recipients = new LinkedHashSet<>();
        Entity killer = event.getSource() != null ? event.getSource().getEntity() : null;
        if (killer instanceof ServerPlayer sp) {
            recipients.add(sp);
        }
        LivingEntity lastHurtBy = dead.getKillCredit();
        if (lastHurtBy instanceof ServerPlayer sp) {
            recipients.add(sp);
        }

        List<ServerPlayer> nearby = dead.level().getEntitiesOfClass(
                ServerPlayer.class,
                dead.getBoundingBox().inflate(CREDIT_RADIUS),
                player -> player.isAlive() && !player.isSpectator()
        );
        recipients.addAll(nearby);

        for (ServerPlayer player : recipients) {
            recordCompletion(player, gatewayId);
        }
    }

    private static String extractFinaleGatewayId(LivingEntity entity) {
        for (String tag : entity.getTags()) {
            if (tag.startsWith(TAG_FINALE_PREFIX)) {
                String id = tag.substring(TAG_FINALE_PREFIX.length()).trim();
                if (!id.isEmpty()) {
                    return id;
                }
            }
        }
        return null;
    }

    private static void onPlayerClone(PlayerEvent.Clone event) {
        CompoundTag oldData = event.getOriginal().getPersistentData();
        if (oldData.contains(NBT_ROOT)) {
            event.getEntity().getPersistentData().put(NBT_ROOT, oldData.getCompound(NBT_ROOT).copy());
        }
    }
}
