package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client-to-server action payload sent from ChimeraGenomeScreen.
 * Every action is authoritatively validated on the server (unlock state, slot cap,
 * out-of-combat lock for Genome swaps, and R cooldown check for active switching).
 */
public record ChimeraActionPayload(int actionOrdinal, String targetId) implements CustomPacketPayload {
    public static final int ACTION_TOGGLE_MOBILITY = 0;
    public static final int ACTION_TOGGLE_GENOME_SLOT = 1;
    public static final int ACTION_SELECT_RACIAL_ACTIVE = 2;

    public static final Type<ChimeraActionPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "chimera_action")
    );

    public static final StreamCodec<FriendlyByteBuf, ChimeraActionPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public ChimeraActionPayload decode(FriendlyByteBuf buf) {
            int ordinal = buf.readVarInt();
            String id = buf.readUtf(64);
            return new ChimeraActionPayload(ordinal, id);
        }

        @Override
        public void encode(FriendlyByteBuf buf, ChimeraActionPayload payload) {
            buf.writeVarInt(payload.actionOrdinal);
            buf.writeUtf(payload.targetId == null ? "" : payload.targetId, 64);
        }
    };

    public static ChimeraActionPayload toggleMobility(String traitId) {
        return new ChimeraActionPayload(ACTION_TOGGLE_MOBILITY, traitId);
    }

    public static ChimeraActionPayload toggleGenomeSlot(String traitId) {
        return new ChimeraActionPayload(ACTION_TOGGLE_GENOME_SLOT, traitId);
    }

    public static ChimeraActionPayload selectRacialActive(String activeId) {
        return new ChimeraActionPayload(ACTION_SELECT_RACIAL_ACTIVE, activeId);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
