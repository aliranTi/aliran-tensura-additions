package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C multiplayer sync payload for Spiritual Chimera 3D bone exoskeleton & dynamic wings.
 */
public record ChimeraVisualSyncPayload(
        int entityId,
        int stage,
        int branchOrdinal,
        boolean wingedActive,
        boolean ornamentVisible
) implements CustomPacketPayload {
    public static final Type<ChimeraVisualSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "chimera_visual_sync")
    );

    public static final StreamCodec<FriendlyByteBuf, ChimeraVisualSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public ChimeraVisualSyncPayload decode(FriendlyByteBuf buf) {
            return new ChimeraVisualSyncPayload(
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readBoolean(),
                    buf.readBoolean()
            );
        }

        @Override
        public void encode(FriendlyByteBuf buf, ChimeraVisualSyncPayload payload) {
            buf.writeVarInt(payload.entityId);
            buf.writeVarInt(payload.stage);
            buf.writeVarInt(payload.branchOrdinal);
            buf.writeBoolean(payload.wingedActive);
            buf.writeBoolean(payload.ornamentVisible);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
