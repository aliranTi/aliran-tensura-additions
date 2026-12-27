package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C packet syncing a player's Construct of Magicule stage (0 = not Construct, 1-4 = stage)
 * and triggering a visual overload pulse on the 3D back-mounted core.
 */
public record ConstructCoreSyncPayload(int entityId, int stage, boolean pulse) implements CustomPacketPayload {
    public static final Type<ConstructCoreSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "construct_core_sync")
    );

    public static final StreamCodec<ByteBuf, ConstructCoreSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ConstructCoreSyncPayload::entityId,
            ByteBufCodecs.VAR_INT, ConstructCoreSyncPayload::stage,
            ByteBufCodecs.BOOL, ConstructCoreSyncPayload::pulse,
            ConstructCoreSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
