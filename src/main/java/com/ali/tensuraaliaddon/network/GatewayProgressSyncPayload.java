package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * S2C payload synchronizing the local player's completed Gateways and earned Gateway-lock
 * Advancements so Gateway Pearl tooltips accurately show live [Unlocked]/[Locked] checklists
 * in both singleplayer and multiplayer.
 */
public record GatewayProgressSyncPayload(
        List<String> completedGateways,
        List<String> completedAdvancements
) implements CustomPacketPayload {
    public static final Type<GatewayProgressSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "gateway_progress_sync")
    );

    private static final StreamCodec<ByteBuf, List<String>> STRING_LIST_CODEC =
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list());

    public static final StreamCodec<ByteBuf, GatewayProgressSyncPayload> STREAM_CODEC = StreamCodec.composite(
            STRING_LIST_CODEC,
            GatewayProgressSyncPayload::completedGateways,
            STRING_LIST_CODEC,
            GatewayProgressSyncPayload::completedAdvancements,
            GatewayProgressSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
