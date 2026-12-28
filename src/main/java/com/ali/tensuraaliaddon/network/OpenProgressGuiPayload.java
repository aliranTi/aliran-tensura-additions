package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C signal sent by /aliran gui to open the Tensura-style Progress GUI on the client.
 */
public record OpenProgressGuiPayload(int initialTab) implements CustomPacketPayload {
    public static final Type<OpenProgressGuiPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "open_progress_gui"));

    public static final StreamCodec<ByteBuf, OpenProgressGuiPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, OpenProgressGuiPayload::initialTab,
            OpenProgressGuiPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
