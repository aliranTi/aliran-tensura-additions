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
    public static final int ACTION_EVOLVE_CHIMERIC_PREDATOR = 3;
    public static final int ACTION_TOGGLE_MIMIC_PIN = 4;
    public static final int ACTION_DISCARD_ACTIVE_MIMIC = 5;
    public static final int ACTION_REMANIFEST_MIMIC_SAMPLE = 6;
    public static final int ACTION_REMOVE_MIMIC_SAMPLE = 7;
    public static final int ACTION_TOGGLE_ORNAMENT = 8;
    public static final int ACTION_MORPH_WEAPON = 9;
    public static final int ACTION_RETRACT_WEAPON = 10;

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

    public static ChimeraActionPayload evolveChimericPredator() {
        return new ChimeraActionPayload(ACTION_EVOLVE_CHIMERIC_PREDATOR, "");
    }

    public static ChimeraActionPayload toggleMimicPin(String skillId) {
        return new ChimeraActionPayload(ACTION_TOGGLE_MIMIC_PIN, skillId);
    }

    public static ChimeraActionPayload discardActiveMimic(String skillId) {
        return new ChimeraActionPayload(ACTION_DISCARD_ACTIVE_MIMIC, skillId);
    }

    public static ChimeraActionPayload remanifestMimicSample(String skillId) {
        return new ChimeraActionPayload(ACTION_REMANIFEST_MIMIC_SAMPLE, skillId);
    }

    public static ChimeraActionPayload removeMimicSample(String skillId) {
        return new ChimeraActionPayload(ACTION_REMOVE_MIMIC_SAMPLE, skillId);
    }

    public static ChimeraActionPayload toggleOrnament() {
        return new ChimeraActionPayload(ACTION_TOGGLE_ORNAMENT, "");
    }

    public static ChimeraActionPayload morphWeapon(String formId) {
        return new ChimeraActionPayload(ACTION_MORPH_WEAPON, formId == null ? "" : formId);
    }

    public static ChimeraActionPayload retractWeapon() {
        return new ChimeraActionPayload(ACTION_RETRACT_WEAPON, "");
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
