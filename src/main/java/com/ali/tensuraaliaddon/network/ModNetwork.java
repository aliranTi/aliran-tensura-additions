package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.client.AdapterWheelClientState;
import com.ali.tensuraaliaddon.client.RelicVisualClientState;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import com.ali.tensuraaliaddon.relic.RelicEffectHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
    private ModNetwork() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(ModNetwork::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(TensuraAliAddon.MOD_ID).versioned("3");
        registrar.playToClient(
                AdapterWheelSpinPayload.TYPE,
                AdapterWheelSpinPayload.STREAM_CODEC,
                ModNetwork::handleAdapterWheelSpin
        );
        registrar.playToClient(
                RelicVisualSyncPayload.TYPE,
                RelicVisualSyncPayload.STREAM_CODEC,
                ModNetwork::handleRelicVisualSync
        );
    }

    private static void handleRelicVisualSync(RelicVisualSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> RelicVisualClientState.setMask(payload.entityId(), payload.mask()));
    }

    private static void handleAdapterWheelSpin(AdapterWheelSpinPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> AdapterWheelClientState.handlePayload(
                payload.entityId(),
                payload.clicks(),
                payload.major(),
                payload.tier()
        ));
    }

    public static void sendWheelSpin(LivingEntity entity, int clicks, boolean major) {
        if (entity == null || entity.level().isClientSide() || clicks <= 0) {
            return;
        }
        int tier = AdapterRaceHandler.getWheelVisualTier(entity);
        if (tier <= 0) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                entity,
                new AdapterWheelSpinPayload(entity.getId(), clicks, major, tier)
        );
    }

    public static void syncWheelTier(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        int tier = AdapterRaceHandler.getWheelVisualTier(entity);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                entity,
                new AdapterWheelSpinPayload(entity.getId(), 0, false, tier)
        );
    }

    public static void syncWheelTierTo(LivingEntity target, ServerPlayer viewer) {
        if (target == null || viewer == null || target.level().isClientSide()) {
            return;
        }
        int tier = AdapterRaceHandler.getWheelVisualTier(target);
        if (tier > 0) {
            PacketDistributor.sendToPlayer(
                    viewer,
                    new AdapterWheelSpinPayload(target.getId(), 0, false, tier)
            );
        }
    }

    public static void syncRelicVisuals(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        int mask = RelicEffectHandler.getVisibleRelicMask(entity);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                entity,
                new RelicVisualSyncPayload(entity.getId(), mask)
        );
    }

    public static void syncRelicVisualsTo(LivingEntity target, ServerPlayer viewer) {
        if (target == null || viewer == null || target.level().isClientSide()) {
            return;
        }
        int mask = RelicEffectHandler.getVisibleRelicMask(target);
        if (mask > 0) {
            PacketDistributor.sendToPlayer(
                    viewer,
                    new RelicVisualSyncPayload(target.getId(), mask)
            );
        }
    }
}
