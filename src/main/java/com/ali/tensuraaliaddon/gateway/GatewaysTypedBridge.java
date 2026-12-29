package com.ali.tensuraaliaddon.gateway;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import dev.shadowsoffire.gateways.entity.GatewayEntity;
import dev.shadowsoffire.gateways.event.GateEvent;
import dev.shadowsoffire.gateways.gate.Gateway;
import dev.shadowsoffire.gateways.gate.GatewayRegistry;
import dev.shadowsoffire.gateways.item.GatePearlItem;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;

import java.util.function.BiConsumer;

/**
 * Typed compileOnly bridge to Gateways to Eternity 1.21.1 (optional at runtime).
 * Only loaded when ModList.get().isLoaded("gateways") is true, preventing any NoClassDefFoundError
 * when Gateways to Eternity is absent.
 */
public final class GatewaysTypedBridge {
    private static final ResourceLocation GATE_PEARL_ID =
            ResourceLocation.fromNamespaceAndPath("gateways", "gate_pearl");

    private GatewaysTypedBridge() {
    }

    public static void registerCompletedListener(IEventBus forgeBus, BiConsumer<Entity, ResourceLocation> callback) {
        forgeBus.addListener(EventPriority.NORMAL, false, GateEvent.Completed.class, event -> {
            Entity entity = event.getEntity();
            if (!(entity instanceof GatewayEntity gateEntity) || gateEntity.level().isClientSide()) {
                return;
            }
            Gateway gateway = gateEntity.getGateway();
            if (gateway == null) {
                return;
            }
            ResourceLocation gatewayId = GatewayRegistry.INSTANCE.getKey(gateway);
            if (gatewayId != null) {
                callback.accept(gateEntity, gatewayId);
            }
        });
        TensuraAliAddon.LOGGER.info("Registered typed Gateways to Eternity GateEvent.Completed hook.");
    }

    public static ResourceLocation extractGatewayId(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof GatePearlItem)) {
            return null;
        }
        DynamicHolder<Gateway> holder = GatePearlItem.getGate(stack);
        return holder != null ? holder.getId() : null;
    }

    public static ItemStack createPearlStack(ResourceLocation gatewayId) {
        if (gatewayId == null) {
            return ItemStack.EMPTY;
        }
        try {
            Item pearlItem = BuiltInRegistries.ITEM.get(GATE_PEARL_ID);
            if (pearlItem == Items.AIR) {
                return ItemStack.EMPTY;
            }
            DynamicHolder<Gateway> holder = GatewayRegistry.INSTANCE.holder(gatewayId);
            ItemStack pearl = new ItemStack(pearlItem);
            GatePearlItem.setGate(pearl, holder);
            return pearl;
        } catch (RuntimeException | LinkageError e) {
            TensuraAliAddon.LOGGER.warn("Failed to create Gate Pearl stack for {}", gatewayId, e);
            return ItemStack.EMPTY;
        }
    }
}
