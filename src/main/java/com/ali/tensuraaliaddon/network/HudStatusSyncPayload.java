package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Lightweight S2C payload synchronizing active real-time HUD timers, racial environmental states,
 * latest adaptation hit progress, and absorbed-skill count for the dynamic HUD and Progress GUI.
 */
public record HudStatusSyncPayload(
        int umbralDomainTicks,
        int umbralDomainStage,
        int shadowAmbushTicks,
        boolean shadowAmbushUltimate,
        int envState,
        String adaptSkillKey,
        int adaptCurrent,
        int adaptRequired,
        boolean adaptIsNullification,
        int adaptDisplayTicks,
        int absorbedSkillsCount
) implements CustomPacketPayload {

    public static final Type<HudStatusSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "hud_status_sync"));

    public static final StreamCodec<ByteBuf, HudStatusSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public HudStatusSyncPayload decode(ByteBuf buf) {
            int umbralTicks = ByteBufCodecs.VAR_INT.decode(buf);
            int umbralStage = ByteBufCodecs.VAR_INT.decode(buf);
            int ambushTicks = ByteBufCodecs.VAR_INT.decode(buf);
            boolean ambushUlt = ByteBufCodecs.BOOL.decode(buf);
            int envState = ByteBufCodecs.VAR_INT.decode(buf);
            String adaptKey = ByteBufCodecs.STRING_UTF8.decode(buf);
            int adaptCur = ByteBufCodecs.VAR_INT.decode(buf);
            int adaptReq = ByteBufCodecs.VAR_INT.decode(buf);
            boolean adaptNull = ByteBufCodecs.BOOL.decode(buf);
            int adaptDisp = ByteBufCodecs.VAR_INT.decode(buf);
            int absorbed = ByteBufCodecs.VAR_INT.decode(buf);
            return new HudStatusSyncPayload(
                    umbralTicks, umbralStage, ambushTicks, ambushUlt, envState,
                    adaptKey, adaptCur, adaptReq, adaptNull, adaptDisp, absorbed
            );
        }

        @Override
        public void encode(ByteBuf buf, HudStatusSyncPayload value) {
            ByteBufCodecs.VAR_INT.encode(buf, value.umbralDomainTicks);
            ByteBufCodecs.VAR_INT.encode(buf, value.umbralDomainStage);
            ByteBufCodecs.VAR_INT.encode(buf, value.shadowAmbushTicks);
            ByteBufCodecs.BOOL.encode(buf, value.shadowAmbushUltimate);
            ByteBufCodecs.VAR_INT.encode(buf, value.envState);
            ByteBufCodecs.STRING_UTF8.encode(buf, value.adaptSkillKey != null ? value.adaptSkillKey : "");
            ByteBufCodecs.VAR_INT.encode(buf, value.adaptCurrent);
            ByteBufCodecs.VAR_INT.encode(buf, value.adaptRequired);
            ByteBufCodecs.BOOL.encode(buf, value.adaptIsNullification);
            ByteBufCodecs.VAR_INT.encode(buf, value.adaptDisplayTicks);
            ByteBufCodecs.VAR_INT.encode(buf, value.absorbedSkillsCount);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
