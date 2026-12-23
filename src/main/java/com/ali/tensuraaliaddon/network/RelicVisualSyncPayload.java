package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C payload synchronizing the bitmask of equipped Curios Relics for 3D player rendering.
 */
public record RelicVisualSyncPayload(int entityId, int mask) implements CustomPacketPayload {
    public static final Type<RelicVisualSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "relic_visual_sync")
    );

    public static final StreamCodec<ByteBuf, RelicVisualSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            RelicVisualSyncPayload::entityId,
            ByteBufCodecs.VAR_INT,
            RelicVisualSyncPayload::mask,
            RelicVisualSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
