package com.ali.tensuraaliaddon.gateway;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Intercepts Gateways to Eternity pearl activation at HIGH priority on the server and blocks
 * opening locked Gateways until the player completes all required advancements and prerequisite
 * Gateways (when the global toggle is enabled).
 * Inspects gateways:gate_pearl and gateways:gateway without hard-linking Gateways classes.
 */
public final class GatewayAdvancementLockHandler {
    public static final ResourceLocation GATE_PEARL_ID =
            ResourceLocation.fromNamespaceAndPath("gateways", "gate_pearl");
    public static final ResourceLocation GATEWAY_COMPONENT_ID =
            ResourceLocation.fromNamespaceAndPath("gateways", "gateway");

    private static final Set<ResourceLocation> WARNED_MISSING_ADVANCEMENTS = ConcurrentHashMap.newKeySet();

    private static final ClassValue<Optional<Method>> GET_ID_METHOD_CACHE = new ClassValue<>() {
        @Override
        protected Optional<Method> computeValue(Class<?> type) {
            try {
                Method method = type.getMethod("getId");
                if (ResourceLocation.class.isAssignableFrom(method.getReturnType())) {
                    return Optional.of(method);
                }
            } catch (NoSuchMethodException ignored) {
            }
            return Optional.empty();
        }
    };

    private GatewayAdvancementLockHandler() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(EventPriority.HIGH, GatewayAdvancementLockHandler::onRightClickBlock);
        forgeBus.addListener(GatewayAdvancementLockHandler::onAdvancementEarned);
    }

    private static void onAdvancementEarned(AdvancementEvent.AdvancementEarnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer && !serverPlayer.level().isClientSide()) {
            ModNetwork.syncGatewayProgress(serverPlayer);
        }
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
     * Extracts the target Gateway ResourceLocation from a gateways:gate_pearl ItemStack.
     * Uses the typed Gateways bridge when Gateways to Eternity is installed, falling back to
     * DataComponent NBT inspection cleanly in unit tests or standalone environments.
     */
    public static ResourceLocation extractGatewayId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        if (ModList.get().isLoaded("gateways")) {
            ResourceLocation typedId = GatewaysTypedBridge.extractGatewayId(stack);
            if (typedId != null) {
                return typedId;
            }
        }
        if (!GATE_PEARL_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
            return null;
        }
        DataComponentType<?> gatewayComponent = BuiltInRegistries.DATA_COMPONENT_TYPE.get(GATEWAY_COMPONENT_ID);
        if (gatewayComponent == null || !stack.has(gatewayComponent)) {
            return null;
        }
        return extractGatewayId(stack, gatewayComponent);
    }

    private static ResourceLocation extractGatewayId(ItemStack stack, DataComponentType<?> gatewayComponent) {
        TypedDataComponent<?> typed = stack.getComponents().getTyped(gatewayComponent);
        if (typed == null) {
            return null;
        }

        Optional<Tag> encoded = typed.encodeValue(NbtOps.INSTANCE).result();
        if (encoded.isPresent()) {
            ResourceLocation fromTag = extractGatewayIdFromTag(encoded.get());
            if (fromTag != null) {
                return fromTag;
            }
        }

        return extractGatewayIdReflective(typed.value());
    }

    static ResourceLocation extractGatewayIdFromTag(Tag tag) {
        if (tag instanceof StringTag stringTag) {
            return ResourceLocation.tryParse(stringTag.getAsString());
        }
        if (tag instanceof CompoundTag compound && compound.contains("id", Tag.TAG_STRING)) {
            return ResourceLocation.tryParse(compound.getString("id"));
        }
        return null;
    }

    private static ResourceLocation extractGatewayIdReflective(Object value) {
        if (value == null) {
            return null;
        }
        Optional<Method> getIdMethod = GET_ID_METHOD_CACHE.get(value.getClass());
        if (getIdMethod.isEmpty()) {
            return null;
        }
        try {
            Object result = getIdMethod.get().invoke(value);
            if (result instanceof ResourceLocation id) {
                return id;
            }
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.debug("Failed reflective gateway ID lookup on {}", value.getClass().getName(), t);
        }
        return null;
    }

    public static boolean hasServerAdvancement(ServerPlayer player, ResourceLocation advId) {
        if (player == null || advId == null) {
            return true;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return true;
        }
        AdvancementHolder holder = server.getAdvancements().get(advId);
        if (holder == null) {
            if (WARNED_MISSING_ADVANCEMENTS.add(advId)) {
                TensuraAliAddon.LOGGER.warn(
                        "Configured gateway lock advancement '{}' was not found on server; allowing access.",
                        advId
                );
            }
            return true;
        }
        return player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    public static Component resolveAdvancementTitle(
            MinecraftServer server,
            ResourceLocation advId,
            String fallbackId
    ) {
        if (server != null && advId != null) {
            AdvancementHolder holder = server.getAdvancements().get(advId);
            if (holder != null) {
                return holder.value().display()
                        .map(DisplayInfo::getTitle)
                        .orElseGet(() -> Component.literal(advId.toString()));
            }
        }
        if (advId != null && "tensura".equals(advId.getNamespace())) {
            return Component.translatable("tensura.advancements." + advId.getPath() + ".title");
        }
        return Component.literal(fallbackId != null ? fallbackId : "");
    }
}
