package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C packet syncing a player's Astral Kin stage (0 = not Astral, 1-4 = stage)
 * and triggering a radiant starlight pulse on the 3D back-shoulder constellation halo.
 */
public record AstralHaloSyncPayload(int entityId, int stage, boolean pulse) implements CustomPacketPayload {
    public static final Type<AstralHaloSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "astral_halo_sync")
    );

    public static final StreamCodec<ByteBuf, AstralHaloSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AstralHaloSyncPayload::entityId,
            ByteBufCodecs.VAR_INT, AstralHaloSyncPayload::stage,
            ByteBufCodecs.BOOL, AstralHaloSyncPayload::pulse,
            AstralHaloSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
