package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C notification triggering vanilla's Totem-style full-screen item activation animation
 * with the glowing Chimera Core when the ritual completes.
 */
public record ChimeraCoreEffectPayload() implements CustomPacketPayload {
    public static final ChimeraCoreEffectPayload INSTANCE = new ChimeraCoreEffectPayload();

    public static final Type<ChimeraCoreEffectPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "chimera_core_effect")
    );

    public static final StreamCodec<FriendlyByteBuf, ChimeraCoreEffectPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
