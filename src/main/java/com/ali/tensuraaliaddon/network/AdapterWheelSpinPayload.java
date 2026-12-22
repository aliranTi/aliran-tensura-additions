package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C payload that syncs an entity's Adaptation Wheel visual tier (0-4) and optionally
 * triggers N mechanical 45-degree clicks when they adapt or activate an Adaptation ability.
 */
public record AdapterWheelSpinPayload(int entityId, int clicks, boolean major, int tier) implements CustomPacketPayload {
    public static final Type<AdapterWheelSpinPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "adapter_wheel_spin")
    );

    public static final StreamCodec<ByteBuf, AdapterWheelSpinPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            AdapterWheelSpinPayload::entityId,
            ByteBufCodecs.VAR_INT,
            AdapterWheelSpinPayload::clicks,
            ByteBufCodecs.BOOL,
            AdapterWheelSpinPayload::major,
            ByteBufCodecs.VAR_INT,
            AdapterWheelSpinPayload::tier,
            AdapterWheelSpinPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
