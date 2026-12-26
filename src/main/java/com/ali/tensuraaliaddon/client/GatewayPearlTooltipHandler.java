package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.gateway.GatewayAdvancementLockHandler;
import com.ali.tensuraaliaddon.gateway.GatewayAdvancementLockManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;
import java.util.Optional;

/**
 * Client-side ItemTooltipEvent handler appending live lock status ([Unlocked] / [Locked])
 * and requirement checklists to gateways:gate_pearl tooltips when the global lock toggle is ON.
 */
public final class GatewayPearlTooltipHandler {
    private GatewayPearlTooltipHandler() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(GatewayPearlTooltipHandler::onItemTooltip);
    }

    private static void onItemTooltip(ItemTooltipEvent event) {
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.GATEWAY_ADVANCEMENT_LOCK_ENABLED.get()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        ResourceLocation gatewayId = GatewayAdvancementLockHandler.extractGatewayId(stack);
        if (gatewayId == null) {
            return;
        }

        Optional<GatewayAdvancementLockManager.GatewayLockRule> ruleOpt =
                GatewayAdvancementLockManager.getLockRule(gatewayId);
        if (ruleOpt.isEmpty() || ruleOpt.get().isEmpty()) {
            return;
        }

        GatewayAdvancementLockManager.GatewayLockRule rule = ruleOpt.get();
        List<Component> tooltip = event.getToolTip();
        boolean synced = GatewayProgressClientState.isSynced();

        if (!synced) {
            tooltip.add(Component.translatable("tooltip.tensura_ali_addon.gateway.requirements_header")
                    .withStyle(ChatFormatting.GOLD));
            for (String advId : rule.requiredAdvancements()) {
                tooltip.add(Component.literal(" - ")
                        .append(Component.translatable("tooltip.tensura_ali_addon.gateway.req_advancement",
                                resolveClientAdvancementTitle(advId)))
                        .withStyle(ChatFormatting.GRAY));
            }
            for (String reqGw : rule.requiredGateways()) {
                tooltip.add(Component.literal(" - ")
                        .append(Component.translatable("tooltip.tensura_ali_addon.gateway.req_gateway",
                                Component.translatable(TensuraAliAddon.MOD_ID + "." + reqGw)))
                        .withStyle(ChatFormatting.GRAY));
            }
            return;
        }

        GatewayAdvancementLockManager.LockDecision decision = GatewayAdvancementLockManager.evaluateAccess(
                true,
                gatewayId.toString(),
                GatewayProgressClientState::hasCompletedAdvancement,
                GatewayProgressClientState::hasCompletedGateway
        );

        tooltip.add(Component.translatable(
                decision.allowed()
                        ? "tooltip.tensura_ali_addon.gateway.status_unlocked"
                        : "tooltip.tensura_ali_addon.gateway.status_locked"
        ).withStyle(decision.allowed() ? ChatFormatting.GREEN : ChatFormatting.RED));

        for (String advId : rule.requiredAdvancements()) {
            boolean done = GatewayProgressClientState.hasCompletedAdvancement(advId);
            MutableComponent line = Component.literal(done ? " [✔] " : " [✘] ")
                    .withStyle(done ? ChatFormatting.GREEN : ChatFormatting.RED)
                    .append(Component.translatable(
                            "tooltip.tensura_ali_addon.gateway.req_advancement",
                            resolveClientAdvancementTitle(advId)
                    ).withStyle(done ? ChatFormatting.GREEN : ChatFormatting.GRAY));
            tooltip.add(line);
        }

        for (String reqGw : rule.requiredGateways()) {
            boolean done = GatewayProgressClientState.hasCompletedGateway(reqGw);
            MutableComponent line = Component.literal(done ? " [✔] " : " [✘] ")
                    .withStyle(done ? ChatFormatting.GREEN : ChatFormatting.RED)
                    .append(Component.translatable(
                            "tooltip.tensura_ali_addon.gateway.req_gateway",
                            Component.translatable(TensuraAliAddon.MOD_ID + "." + reqGw)
                    ).withStyle(done ? ChatFormatting.GREEN : ChatFormatting.GRAY));
            tooltip.add(line);
        }
    }

    private static Component resolveClientAdvancementTitle(String advId) {
        ResourceLocation rl = ResourceLocation.tryParse(advId);
        if (rl != null && "tensura".equals(rl.getNamespace())) {
            return Component.translatable("tensura.advancements." + rl.getPath() + ".title");
        }
        return Component.literal(advId);
    }
}
