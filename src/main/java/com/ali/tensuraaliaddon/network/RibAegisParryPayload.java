package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server-to-client broadcast sent to tracking players and self whenever a Chimera lands
 * a Perfect Parry with Rib Aegis, triggering the 0.35s 3D bone-spike burst animation.
 */
public record RibAegisParryPayload(int entityId) implements CustomPacketPayload {
    public static final Type<RibAegisParryPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "rib_aegis_parry")
    );

    public static final StreamCodec<FriendlyByteBuf, RibAegisParryPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public RibAegisParryPayload decode(FriendlyByteBuf buf) {
            return new RibAegisParryPayload(buf.readVarInt());
        }

        @Override
        public void encode(FriendlyByteBuf buf, RibAegisParryPayload payload) {
            buf.writeVarInt(payload.entityId);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
