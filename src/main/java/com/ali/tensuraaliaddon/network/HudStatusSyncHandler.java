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
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lightweight server-side coordinator that pushes HudStatusSyncPayload to clients
 * only when discrete HUD states change or active timer endpoints shift (zero redundant
 * packets while timers count down smoothly on the client).
 */
public final class HudStatusSyncHandler {
    private static final int ADAPT_HUD_DISPLAY_TICKS = 160; // 8 seconds after last adaptation hit
    private static final long TIMER_DRIFT_TOLERANCE_TICKS = 3L;

    private record AdaptSnapshot(
            String skillKey,
            int current,
            int required,
            boolean isNullification,
            long expiresAtTick
    ) {
    }

    private record SyncSnapshot(
            boolean umbralActive,
            int umbralStage,
            long umbralEndTick,
            boolean ambushActive,
            boolean ambushUlt,
            long ambushEndTick,
            int envState,
            boolean adaptActive,
            String adaptKey,
            int adaptCur,
            int adaptReq,
            boolean adaptNull,
            int absorbed
    ) {
        boolean matchesWithoutDrift(SyncSnapshot other) {
            if (other == null) {
                return false;
            }
            if (umbralActive != other.umbralActive
                    || umbralStage != other.umbralStage
                    || ambushActive != other.ambushActive
                    || ambushUlt != other.ambushUlt
                    || envState != other.envState
                    || adaptActive != other.adaptActive
                    || adaptCur != other.adaptCur
                    || adaptReq != other.adaptReq
                    || adaptNull != other.adaptNull
                    || absorbed != other.absorbed
                    || !Objects.equals(adaptKey, other.adaptKey)) {
                return false;
            }
            if (umbralActive && Math.abs(umbralEndTick - other.umbralEndTick) > TIMER_DRIFT_TOLERANCE_TICKS) {
                return false;
            }
            if (ambushActive && Math.abs(ambushEndTick - other.ambushEndTick) > TIMER_DRIFT_TOLERANCE_TICKS) {
                return false;
            }
            return true;
        }
    }

    private static final Map<UUID, AdaptSnapshot> LAST_ADAPT = new ConcurrentHashMap<>();
    private static final Map<UUID, SyncSnapshot> LAST_SYNC = new ConcurrentHashMap<>();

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

        int envState = ShadowbornRaceHandler.isSunlightPenaltyActive(player)
                ? HudStatusClientState.ENV_SHADOWBORN_SUNLIGHT
                : AstralRaceHandler.getEnvironmentalStateCode(player);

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

        SyncSnapshot current = new SyncSnapshot(
                umbralTicks > 0,
                umbralStage,
                umbralTicks > 0 ? gameTime + umbralTicks : 0L,
                ambushTicks > 0,
                ambushUlt,
                ambushTicks > 0 ? gameTime + ambushTicks : 0L,
                envState,
                adaptDisp > 0,
                adaptKey,
                adaptCur,
                adaptReq,
                adaptNull,
                absorbed
        );

        SyncSnapshot prev = LAST_SYNC.get(player.getUUID());
        if (!force && current.matchesWithoutDrift(prev)) {
            return;
        }
        LAST_SYNC.put(player.getUUID(), current);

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
            LAST_SYNC.remove(player.getUUID());
            pushNow(player, true);
        }
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            LAST_ADAPT.remove(player.getUUID());
            LAST_SYNC.remove(player.getUUID());
        }
    }
}
