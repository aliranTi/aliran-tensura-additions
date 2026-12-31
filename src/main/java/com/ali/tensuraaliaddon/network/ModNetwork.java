package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.client.AdaptationTriggerClientState;
import com.ali.tensuraaliaddon.client.AdapterWheelClientState;
import com.ali.tensuraaliaddon.client.AstralHaloClientState;
import com.ali.tensuraaliaddon.client.ChimeraGenomeClientState;
import com.ali.tensuraaliaddon.client.ChimeraVisualClientState;
import com.ali.tensuraaliaddon.client.ConstructCoreClientState;
import com.ali.tensuraaliaddon.client.GatewayProgressClientState;
import com.ali.tensuraaliaddon.client.HudStatusClientState;
import com.ali.tensuraaliaddon.client.geo.ShieldAnimClientState;
import com.ali.tensuraaliaddon.gateway.GatewayAdvancementLockHandler;
import com.ali.tensuraaliaddon.gateway.GatewayAdvancementLockManager;
import com.ali.tensuraaliaddon.gateway.GatewayCompletionTracker;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import com.ali.tensuraaliaddon.race.astral.AstralRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraBranch;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraPredationHelper;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraTrait;
import com.ali.tensuraaliaddon.race.construct.ConstructRaceHandler;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import com.ali.tensuraaliaddon.skill.adaptation.AdaptationTriggerHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public final class ModNetwork {
    private static volatile IntConsumer clientOpenGuiCallback;
    private static volatile Runnable clientOpenChimeraGuiCallback;
    private static volatile Runnable clientCoreEffectCallback;
    private static volatile Consumer<OpenArsenalRadialPayload> clientOpenArsenalRadialCallback;

    private ModNetwork() {
    }

    public static void setClientOpenGuiCallback(IntConsumer callback) {
        clientOpenGuiCallback = callback;
    }

    public static void setClientOpenChimeraGuiCallback(Runnable callback) {
        clientOpenChimeraGuiCallback = callback;
    }

    public static void setClientCoreEffectCallback(Runnable callback) {
        clientCoreEffectCallback = callback;
    }

    public static void setClientOpenArsenalRadialCallback(Consumer<OpenArsenalRadialPayload> callback) {
        clientOpenArsenalRadialCallback = callback;
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(ModNetwork::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(TensuraAliAddon.MOD_ID).versioned("15");
        registrar.playToClient(
                AdapterWheelSpinPayload.TYPE,
                AdapterWheelSpinPayload.STREAM_CODEC,
                ModNetwork::handleAdapterWheelSpin
        );
        registrar.playToClient(
                GatewayProgressSyncPayload.TYPE,
                GatewayProgressSyncPayload.STREAM_CODEC,
                ModNetwork::handleGatewayProgressSync
        );
        registrar.playToClient(
                ConstructCoreSyncPayload.TYPE,
                ConstructCoreSyncPayload.STREAM_CODEC,
                ModNetwork::handleConstructCoreSync
        );
        registrar.playToClient(
                AdaptationTriggerSyncPayload.TYPE,
                AdaptationTriggerSyncPayload.STREAM_CODEC,
                ModNetwork::handleAdaptationTriggerSync
        );
        registrar.playToClient(
                AstralHaloSyncPayload.TYPE,
                AstralHaloSyncPayload.STREAM_CODEC,
                ModNetwork::handleAstralHaloSync
        );
        registrar.playToClient(
                HudStatusSyncPayload.TYPE,
                HudStatusSyncPayload.STREAM_CODEC,
                ModNetwork::handleHudStatusSync
        );
        registrar.playToClient(
                OpenProgressGuiPayload.TYPE,
                OpenProgressGuiPayload.STREAM_CODEC,
                ModNetwork::handleOpenProgressGui
        );
        registrar.playToClient(
                ChimeraDataSyncPayload.TYPE,
                ChimeraDataSyncPayload.STREAM_CODEC,
                ModNetwork::handleChimeraDataSync
        );
        registrar.playToServer(
                ChimeraActionPayload.TYPE,
                ChimeraActionPayload.STREAM_CODEC,
                ModNetwork::handleChimeraAction
        );
        registrar.playToClient(
                ChimeraVisualSyncPayload.TYPE,
                ChimeraVisualSyncPayload.STREAM_CODEC,
                ModNetwork::handleChimeraVisualSync
        );
        registrar.playToClient(
                ChimeraCoreEffectPayload.TYPE,
                ChimeraCoreEffectPayload.STREAM_CODEC,
                ModNetwork::handleChimeraCoreEffect
        );
        registrar.playToClient(
                OpenArsenalRadialPayload.TYPE,
                OpenArsenalRadialPayload.STREAM_CODEC,
                ModNetwork::handleOpenArsenalRadial
        );
        registrar.playToClient(
                RibAegisParryPayload.TYPE,
                RibAegisParryPayload.STREAM_CODEC,
                ModNetwork::handleRibAegisParry
        );
    }

    private static void handleOpenArsenalRadial(OpenArsenalRadialPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Consumer<OpenArsenalRadialPayload> cb = clientOpenArsenalRadialCallback;
            if (cb != null) {
                cb.accept(payload);
            }
        });
    }

    private static void handleRibAegisParry(RibAegisParryPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ShieldAnimClientState.triggerParry(payload.entityId()));
    }

    private static void handleChimeraCoreEffect(ChimeraCoreEffectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Runnable cb = clientCoreEffectCallback;
            if (cb != null) {
                cb.run();
            }
        });
    }

    private static void handleChimeraVisualSync(ChimeraVisualSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ChimeraVisualClientState.handlePayload(
                payload.entityId(),
                payload.stage(),
                payload.branchOrdinal(),
                payload.wingedActive(),
                payload.ornamentVisible()
        ));
    }

    private static void handleChimeraAction(ChimeraActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                ChimeraRaceHandler.handleClientAction(serverPlayer, payload);
            }
        });
    }

    private static void handleChimeraDataSync(ChimeraDataSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ChimeraGenomeClientState.update(payload);
            if (payload.openGenomeScreen()) {
                Runnable cb = clientOpenChimeraGuiCallback;
                if (cb != null) {
                    cb.run();
                }
            }
        });
    }

    private static void handleHudStatusSync(HudStatusSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> HudStatusClientState.update(
                payload.umbralDomainTicks(),
                payload.umbralDomainStage(),
                payload.shadowAmbushTicks(),
                payload.shadowAmbushUltimate(),
                payload.envState(),
                payload.adaptSkillKey(),
                payload.adaptCurrent(),
                payload.adaptRequired(),
                payload.adaptIsNullification(),
                payload.adaptDisplayTicks(),
                payload.absorbedSkillsCount()
        ));
    }

    private static void handleOpenProgressGui(OpenProgressGuiPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            IntConsumer cb = clientOpenGuiCallback;
            if (cb != null) {
                cb.accept(payload.initialTab());
            }
        });
    }

    private static void handleAstralHaloSync(AstralHaloSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> AstralHaloClientState.handlePayload(
                payload.entityId(),
                payload.stage(),
                payload.pulse()
        ));
    }

    private static void handleAdaptationTriggerSync(AdaptationTriggerSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> AdaptationTriggerClientState.update(
                payload.survivedDamageTypes(),
                payload.nearDeathCount(),
                payload.peakDebuffs()
        ));
    }

    private static void handleConstructCoreSync(ConstructCoreSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ConstructCoreClientState.handlePayload(
                payload.entityId(),
                payload.stage(),
                payload.pulse()
        ));
    }

    private static void handleGatewayProgressSync(GatewayProgressSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> GatewayProgressClientState.update(
                payload.completedGateways(),
                payload.completedAdvancements()
        ));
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

    public static void syncGatewayProgress(ServerPlayer player) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        List<String> completedGateways = new ArrayList<>(GatewayCompletionTracker.getCompletedGateways(player));
        List<String> earnedAdvs = new ArrayList<>();
        for (String advStr : GatewayAdvancementLockManager.getTrackedAdvancementStrings()) {
            ResourceLocation advId = ResourceLocation.tryParse(advStr);
            if (advId != null && GatewayAdvancementLockHandler.hasServerAdvancement(player, advId)) {
                earnedAdvs.add(advStr);
            }
        }
        PacketDistributor.sendToPlayer(player, new GatewayProgressSyncPayload(completedGateways, earnedAdvs));
    }

    public static void syncConstructCore(LivingEntity entity, boolean pulse) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        int stage = ConstructRaceHandler.getConstructStage(entity);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                entity,
                new ConstructCoreSyncPayload(entity.getId(), stage, pulse)
        );
    }

    public static void syncConstructCoreTo(LivingEntity target, ServerPlayer viewer) {
        if (target == null || viewer == null || target.level().isClientSide()) {
            return;
        }
        int stage = ConstructRaceHandler.getConstructStage(target);
        if (stage > 0) {
            PacketDistributor.sendToPlayer(
                    viewer,
                    new ConstructCoreSyncPayload(target.getId(), stage, false)
            );
        }
    }

    public static void syncAdaptationTriggers(ServerPlayer player) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayer(
                player,
                new AdaptationTriggerSyncPayload(
                        AdaptationTriggerHandler.getSurvivedDamageTypeCount(player),
                        AdaptationTriggerHandler.getNearDeathCount(player),
                        AdaptationTriggerHandler.getPeakHarmfulDebuffCount(player)
                )
        );
    }

    public static void syncAstralHalo(LivingEntity entity, boolean pulse) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        int stage = AstralRaceHandler.getAstralStage(entity);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                entity,
                new AstralHaloSyncPayload(entity.getId(), stage, pulse)
        );
    }

    public static void syncAstralHaloTo(LivingEntity target, ServerPlayer viewer) {
        if (target == null || viewer == null || target.level().isClientSide()) {
            return;
        }
        int stage = AstralRaceHandler.getAstralStage(target);
        if (stage > 0) {
            PacketDistributor.sendToPlayer(
                    viewer,
                    new AstralHaloSyncPayload(target.getId(), stage, false)
            );
        }
    }

    public static void syncHudStatus(ServerPlayer player, HudStatusSyncPayload payload) {
        if (player == null || payload == null || player.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendOpenProgressGui(ServerPlayer player, int initialTab) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayer(player, new OpenProgressGuiPayload(initialTab));
    }

    public static void syncChimeraData(ServerPlayer player, boolean openGenomeScreen) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        long now = player.level().getGameTime();
        int surgeRem = data.getRemainingOverclockTicks(now);
        int activeCdRem = (int) Math.max(0L, data.getRacialActiveCooldownUntilTick() - now);
        int combatLockRem = ChimeraRaceHandler.getCombatLockRemainingTicks(player);
        boolean canConvertPredator = ChimeraPredationHelper.canConvertToChimericPredator(player);
        boolean hasChimericPredator = ChimeraPredationHelper.hasChimericPredator(player);
        List<ChimeraDataSyncPayload.ActiveMimicEntry> activeMimics = ChimeraPredationHelper.collectActiveMimicEntries(player);
        int maxMimics = ChimeraPredationHelper.getMaxSimultaneousMimics(player);
        PacketDistributor.sendToPlayer(
                player,
                ChimeraDataSyncPayload.fromData(
                        data, activeMimics, maxMimics, surgeRem, activeCdRem, combatLockRem,
                        canConvertPredator, hasChimericPredator, openGenomeScreen
                )
        );
    }

    public static void sendChimeraAction(ChimeraActionPayload payload) {
        if (payload == null) {
            return;
        }
        PacketDistributor.sendToServer(payload);
    }

    public static void sendChimeraCoreEffect(ServerPlayer player) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayer(player, ChimeraCoreEffectPayload.INSTANCE);
    }

    public static void sendOpenArsenalRadial(ServerPlayer player, OpenArsenalRadialPayload payload) {
        if (player == null || payload == null || player.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendRibAegisParry(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                entity,
                new RibAegisParryPayload(entity.getId())
        );
    }

    public static void syncChimeraVisual(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        int stage = ChimeraRaceHandler.getChimeraStage(entity);
        int branchOrd = ChimeraBranch.NONE.ordinal();
        boolean winged = false;
        boolean visible = true;
        if (stage > 0 && entity instanceof ServerPlayer sp) {
            ChimeraData data = sp.getData(ModAttachments.CHIMERA_DATA);
            branchOrd = ChimeraRaceHandler.getEffectiveBranch(sp).ordinal();
            winged = data.isMobilityTraitActive(ChimeraTrait.WINGED);
            visible = data.isOrnamentVisible();
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                entity,
                new ChimeraVisualSyncPayload(entity.getId(), stage, branchOrd, winged, visible)
        );
    }

    public static void syncChimeraVisualTo(LivingEntity target, ServerPlayer viewer) {
        if (target == null || viewer == null || target.level().isClientSide()) {
            return;
        }
        int stage = ChimeraRaceHandler.getChimeraStage(target);
        if (stage <= 0) {
            return;
        }
        int branchOrd = ChimeraBranch.NONE.ordinal();
        boolean winged = false;
        boolean visible = true;
        if (target instanceof ServerPlayer sp) {
            ChimeraData data = sp.getData(ModAttachments.CHIMERA_DATA);
            branchOrd = ChimeraRaceHandler.getEffectiveBranch(sp).ordinal();
            winged = data.isMobilityTraitActive(ChimeraTrait.WINGED);
            visible = data.isOrnamentVisible();
        }
        PacketDistributor.sendToPlayer(
                viewer,
                new ChimeraVisualSyncPayload(target.getId(), stage, branchOrd, winged, visible)
        );
    }
}
