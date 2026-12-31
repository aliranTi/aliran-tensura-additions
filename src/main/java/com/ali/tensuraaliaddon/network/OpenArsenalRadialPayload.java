package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-to-client payload sent when pressing Shifting Flesh (Mode 0: Living Arsenal)
 * to open LivingArsenalRadialScreen with authoritative stage, unlocked traits,
 * current weapon state, and exact MP cost / retract refund / morph cooldown figures.
 */
public record OpenArsenalRadialPayload(
        int stage,
        List<String> unlockedTraits,
        String currentFormId,
        boolean holdingLivingWeapon,
        long summonMpCost,
        long retractMpRefund,
        int morphCooldownTicks,
        double morphHpCostRatio
) implements CustomPacketPayload {

    public static final Type<OpenArsenalRadialPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "open_arsenal_radial")
    );

    public static final StreamCodec<FriendlyByteBuf, OpenArsenalRadialPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public OpenArsenalRadialPayload decode(FriendlyByteBuf buf) {
            int stage = Math.max(1, Math.min(5, buf.readVarInt()));
            int count = Math.min(64, buf.readVarInt());
            List<String> traits = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                traits.add(buf.readUtf(64));
            }
            String formId = buf.readUtf(32);
            boolean holding = buf.readBoolean();
            long summonCost = Math.max(0L, buf.readVarLong());
            long refund = Math.max(0L, buf.readVarLong());
            int morphCd = Math.max(0, buf.readVarInt());
            double hpRatio = Math.max(0.0D, Math.min(0.50D, buf.readDouble()));
            return new OpenArsenalRadialPayload(stage, traits, formId, holding, summonCost, refund, morphCd, hpRatio);
        }

        @Override
        public void encode(FriendlyByteBuf buf, OpenArsenalRadialPayload payload) {
            buf.writeVarInt(Math.max(1, Math.min(5, payload.stage)));
            List<String> traits = payload.unlockedTraits != null ? payload.unlockedTraits : List.of();
            buf.writeVarInt(traits.size());
            for (String trait : traits) {
                buf.writeUtf(trait == null ? "" : trait, 64);
            }
            buf.writeUtf(payload.currentFormId == null ? "" : payload.currentFormId, 32);
            buf.writeBoolean(payload.holdingLivingWeapon);
            buf.writeVarLong(Math.max(0L, payload.summonMpCost));
            buf.writeVarLong(Math.max(0L, payload.retractMpRefund));
            buf.writeVarInt(Math.max(0, payload.morphCooldownTicks));
            buf.writeDouble(Math.max(0.0D, Math.min(0.50D, payload.morphHpCostRatio)));
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
