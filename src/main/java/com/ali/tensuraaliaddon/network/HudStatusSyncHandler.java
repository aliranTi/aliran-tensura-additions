package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.client.HudStatusClientState;
import com.ali.tensuraaliaddon.race.astral.AstralRaceHandler;
import com.ali.tensuraaliaddon.race.shadowborn.ShadowbornRaceHandler;
import com.ali.tensuraaliaddon.skill.possession.PossessionEvolutionHelper;
import com.ali.tensuraaliaddon.skill.shadow.ShadowEvolutionHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lightweight server-side coordinator that pushes HudStatusSyncPayload to clients
 * only when HUD timers, environmental states, or adaptation progress actually change.
 */
public final class HudStatusSyncHandler {
    private static final int ADAPT_HUD_DISPLAY_TICKS = 160; // 8 seconds after last adaptation hit

    private record AdaptSnapshot(
            String skillKey,
            int current,
            int required,
            boolean isNullification,
            long expiresAtTick
    ) {
    }

    private static final Map<UUID, AdaptSnapshot> LAST_ADAPT = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> LAST_SYNC_SIGNATURE = new ConcurrentHashMap<>();

    private HudStatusSyncHandler() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(HudStatusSyncHandler::onPlayerTick);
        forgeBus.addListener(HudStatusSyncHandler::onPlayerLoggedIn);
        forgeBus.addListener(HudStatusSyncHandler::onPlayerLoggedOut);
    }

    public static void recordAdaptationProgress(
            ServerPlayer player,
            String skillNameKey,
            int current,
            int required,
            boolean isNullification
    ) {
        if (player == null || player.level().isClientSide() || skillNameKey == null || skillNameKey.isBlank()) {
            return;
        }
        long expiresAt = player.level().getGameTime() + ADAPT_HUD_DISPLAY_TICKS;
        LAST_ADAPT.put(player.getUUID(), new AdaptSnapshot(skillNameKey, current, required, isNullification, expiresAt));
        pushNow(player, true);
    }

    public static void pushNow(ServerPlayer player, boolean force) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        long gameTime = player.level().getGameTime();

        int umbralTicks = ShadowbornRaceHandler.getUmbralDomainRemainingTicks(player);
        int umbralStage = umbralTicks > 0 ? ShadowbornRaceHandler.getUmbralDomainStage(player) : 0;

        int ambushTicks = ShadowEvolutionHelper.getAmbushRemainingTicks(player);
        boolean ambushUlt = ambushTicks > 0 && ShadowEvolutionHelper.isAmbushUltimate(player);

        int envState = HudStatusClientState.ENV_NONE;
        if (ShadowbornRaceHandler.isSunlightPenaltyActive(player)) {
            envState = HudStatusClientState.ENV_SHADOWBORN_SUNLIGHT;
        } else {
            envState = AstralRaceHandler.getEnvironmentalStateCode(player);
        }

        String adaptKey = "";
        int adaptCur = 0;
        int adaptReq = 0;
        boolean adaptNull = false;
        int adaptDisp = 0;
        AdaptSnapshot snap = LAST_ADAPT.get(player.getUUID());
        if (snap != null) {
            long rem = snap.expiresAtTick() - gameTime;
            if (rem > 0L) {
                adaptKey = snap.skillKey();
                adaptCur = snap.current();
                adaptReq = snap.required();
                adaptNull = snap.isNullification();
                adaptDisp = (int) Math.min(Integer.MAX_VALUE, rem);
            } else {
                LAST_ADAPT.remove(player.getUUID());
            }
        }

        int absorbed = PossessionEvolutionHelper.getAbsorbedSkillsCount(player);

        // Coarse bucketed signature (buckets timers by 10 ticks) so idle players receive 0 packets
        int sig = (umbralTicks / 10) * 31
                + umbralStage * 7
                + (ambushTicks / 10) * 13
                + (ambushUlt ? 3 : 0)
                + envState * 97
                + adaptKey.hashCode()
                + adaptCur * 17
                + adaptReq * 19
                + (adaptNull ? 5 : 0)
                + (adaptDisp > 0 ? 1 : 0) * 23
                + absorbed * 29;

        Integer prevSig = LAST_SYNC_SIGNATURE.get(player.getUUID());
        if (!force && prevSig != null && prevSig == sig) {
            return;
        }
        LAST_SYNC_SIGNATURE.put(player.getUUID(), sig);

        ModNetwork.syncHudStatus(player, new HudStatusSyncPayload(
                umbralTicks, umbralStage, ambushTicks, ambushUlt, envState,
                adaptKey, adaptCur, adaptReq, adaptNull, adaptDisp, absorbed
        ));
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }
        if ((player.tickCount % 10) != 0) {
            return;
        }
        pushNow(player, false);
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            pushNow(player, true);
        }
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        LAST_ADAPT.remove(id);
        LAST_SYNC_SIGNATURE.remove(id);
    }
}
