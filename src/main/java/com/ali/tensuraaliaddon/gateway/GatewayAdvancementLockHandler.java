package com.ali.tensuraaliaddon.gateway;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Enforces advancement & chained-gateway locks on Gateways to Eternity pearls when the player
 * attempts to open a locked Gateway, and syncs tracked advancement unlocks to the client.
 */
public final class GatewayAdvancementLockHandler {
    private static final Set<ResourceLocation> WARNED_MISSING_ADVANCEMENTS = ConcurrentHashMap.newKeySet();
    private static volatile Boolean cachedGatewaysLoaded;

    private GatewayAdvancementLockHandler() {
    }

    public static boolean isGatewaysLoaded() {
        Boolean cached = cachedGatewaysLoaded;
        if (cached != null) {
            return cached;
        }
        boolean loaded = ModList.get() != null && ModList.get().isLoaded("gateways");
        cachedGatewaysLoaded = loaded;
        return loaded;
    }

    public static void register(IEventBus forgeBus) {
        if (!isGatewaysLoaded()) {
            return;
        }
        forgeBus.addListener(EventPriority.HIGH, GatewayAdvancementLockHandler::onRightClickBlock);
        forgeBus.addListener(GatewayAdvancementLockHandler::onAdvancementEarned);
    }

    private static void onAdvancementEarned(AdvancementEvent.AdvancementEarnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer) || serverPlayer.level().isClientSide()) {
            return;
        }
        if (!GatewayAdvancementLockManager.isTrackedAdvancement(event.getAdvancement().id())) {
            return;
        }
        ModNetwork.syncGatewayProgress(serverPlayer);
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.GATEWAY_ADVANCEMENT_LOCK_ENABLED.get()) {
            return;
        }

        ItemStack stack = event.getItemStack();
        ResourceLocation gatewayId = extractGatewayId(stack);
        if (gatewayId == null) {
            return;
        }

        // Allow opening interactive blocks (chests, furnaces, crafting tables, doors) while holding a locked pearl
        if (!serverPlayer.isSecondaryUseActive()) {
            BlockState clickedState = event.getLevel().getBlockState(event.getPos());
            boolean interactiveBlock = clickedState.getMenuProvider(event.getLevel(), event.getPos()) != null
                    || event.getLevel().getBlockEntity(event.getPos()) instanceof MenuProvider;
            if (interactiveBlock) {
                event.setUseItem(TriState.FALSE);
                return;
            }
        }

        GatewayAdvancementLockManager.LockDecision decision = GatewayAdvancementLockManager.evaluateAccess(
                true,
                gatewayId,
                advId -> hasServerAdvancement(serverPlayer, advId),
                reqGwId -> GatewayCompletionTracker.hasCompletedGateway(serverPlayer, reqGwId)
        );

        if (!decision.allowed()) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);

            serverPlayer.playNotifySound(SoundEvents.CHEST_LOCKED, SoundSource.PLAYERS, 0.85F, 1.0F);

            Component gatewayName = Component.translatable(gatewayId.getNamespace() + "." + gatewayId.getPath());
            serverPlayer.sendSystemMessage(Component.translatable(
                    "message.tensura_ali_addon.gateway_locked_header",
                    gatewayName
            ).withStyle(ChatFormatting.RED, ChatFormatting.BOLD));

            for (String missingAdv : decision.missingAdvancements()) {
                ResourceLocation advId = ResourceLocation.tryParse(missingAdv);
                Component advTitle = resolveAdvancementTitle(serverPlayer.getServer(), advId, missingAdv);
                serverPlayer.sendSystemMessage(Component.translatable(
                        "message.tensura_ali_addon.gateway_locked_advancement",
                        advTitle
                ).withStyle(ChatFormatting.RED));
            }

            for (String missingGw : decision.missingGateways()) {
                Component reqGwName = Component.translatable(TensuraAliAddon.MOD_ID + "." + missingGw);
                serverPlayer.sendSystemMessage(Component.translatable(
                        "message.tensura_ali_addon.gateway_locked_prerequisite",
                        reqGwName
                ).withStyle(ChatFormatting.RED));
            }
        }
    }

    /**
     * Extracts the target Gateway ResourceLocation from a gateways:gate_pearl ItemStack
     * using the typed Gateways bridge (O(1) instanceof check, zero registry lookup on non-pearls).
     */
    public static ResourceLocation extractGatewayId(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !isGatewaysLoaded()) {
            return null;
        }
        return GatewaysTypedBridge.extractGatewayId(stack);
    }

    /**
     * Pure NBT tag extractor retained for unit testing and offline NBT inspection.
     */
    static ResourceLocation extractGatewayIdFromTag(Tag tag) {
        if (tag instanceof StringTag stringTag) {
            return ResourceLocation.tryParse(stringTag.getAsString());
        }
        if (tag instanceof CompoundTag compound && compound.contains("id", Tag.TAG_STRING)) {
            return ResourceLocation.tryParse(compound.getString("id"));
        }
        return null;
    }

    public static boolean hasServerAdvancement(ServerPlayer player, ResourceLocation advancementId) {
        if (player == null || advancementId == null || player.getServer() == null) {
            return false;
        }
        AdvancementHolder holder = player.getServer().getAdvancements().get(advancementId);
        if (holder == null) {
            if (WARNED_MISSING_ADVANCEMENTS.add(advancementId)) {
                TensuraAliAddon.LOGGER.warn("Configured Gateway lock advancement '{}' does not exist on server; treating as unmet.", advancementId);
            }
            return false;
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
        return progress.isDone();
    }

    public static Component resolveAdvancementTitle(MinecraftServer server, ResourceLocation advancementId, String fallbackId) {
        if (server != null && advancementId != null) {
            AdvancementHolder holder = server.getAdvancements().get(advancementId);
            if (holder != null && holder.value().display().isPresent()) {
                return holder.value().display().get().getTitle();
            }
        }
        return Component.literal(fallbackId);
    }
}
