package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C packet syncing the local player's Adaptation trigger milestones so Tensura's client-side
 * Race Evolution screen displays live progress for distinct damage types, near-death survivals,
 * and simultaneous harmful debuffs.
 */
public record AdaptationTriggerSyncPayload(int survivedDamageTypes, int nearDeathCount, int peakDebuffs)
        implements CustomPacketPayload {
    public static final Type<AdaptationTriggerSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "adaptation_trigger_sync")
    );

    public static final StreamCodec<ByteBuf, AdaptationTriggerSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AdaptationTriggerSyncPayload::survivedDamageTypes,
            ByteBufCodecs.VAR_INT, AdaptationTriggerSyncPayload::nearDeathCount,
            ByteBufCodecs.VAR_INT, AdaptationTriggerSyncPayload::peakDebuffs,
            AdaptationTriggerSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
