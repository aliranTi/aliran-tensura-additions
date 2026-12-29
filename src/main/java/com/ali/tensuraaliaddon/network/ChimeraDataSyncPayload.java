package com.ali.tensuraaliaddon.network;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Server-to-client synchronization of the owning player's Spiritual Chimera state
 * (absorbed traits, mobility toggles, equipped Genome Slots, weapon kills, and selected R active).
 * Optionally requests opening the Chimera Genome GUI when triggered via Shift + R or /aliran chimera.
 */
public record ChimeraDataSyncPayload(
        Map<String, Integer> absorptionProgress,
        List<String> unlockedTraits,
        List<String> disabledMobilityTraits,
        List<String> equippedGenomeTraits,
        String inheritedBranchId,
        String selectedRacialActiveId,
        int weaponKills,
        int bossKills,
        int surgeRemainingTicks,
        int activeCooldownRemainingTicks,
        int combatLockRemainingTicks,
        boolean openGenomeScreen
) implements CustomPacketPayload {

    public static final Type<ChimeraDataSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "chimera_data_sync")
    );

    public static final StreamCodec<FriendlyByteBuf, ChimeraDataSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public ChimeraDataSyncPayload decode(FriendlyByteBuf buf) {
            int progSize = Math.min(64, buf.readVarInt());
            Map<String, Integer> progress = new LinkedHashMap<>(progSize);
            for (int i = 0; i < progSize; i++) {
                progress.put(buf.readUtf(64), buf.readVarInt());
            }
            List<String> unlocked = readStringList(buf, 64);
            List<String> disabledMob = readStringList(buf, 32);
            List<String> equippedGenome = readStringList(buf, 32);
            String branchId = buf.readUtf(32);
            String activeId = buf.readUtf(32);
            int weaponKills = buf.readVarInt();
            int bossKills = buf.readVarInt();
            int surgeTicks = buf.readVarInt();
            int activeCdTicks = buf.readVarInt();
            int combatLockTicks = buf.readVarInt();
            boolean openScreen = buf.readBoolean();
            return new ChimeraDataSyncPayload(
                    progress, unlocked, disabledMob, equippedGenome,
                    branchId, activeId, weaponKills, bossKills,
                    surgeTicks, activeCdTicks, combatLockTicks, openScreen
            );
        }

        @Override
        public void encode(FriendlyByteBuf buf, ChimeraDataSyncPayload payload) {
            buf.writeVarInt(payload.absorptionProgress.size());
            payload.absorptionProgress.forEach((k, v) -> {
                buf.writeUtf(k, 64);
                buf.writeVarInt(v);
            });
            writeStringList(buf, payload.unlockedTraits);
            writeStringList(buf, payload.disabledMobilityTraits);
            writeStringList(buf, payload.equippedGenomeTraits);
            buf.writeUtf(payload.inheritedBranchId, 32);
            buf.writeUtf(payload.selectedRacialActiveId, 32);
            buf.writeVarInt(payload.weaponKills);
            buf.writeVarInt(payload.bossKills);
            buf.writeVarInt(payload.surgeRemainingTicks);
            buf.writeVarInt(payload.activeCooldownRemainingTicks);
            buf.writeVarInt(payload.combatLockRemainingTicks);
            buf.writeBoolean(payload.openGenomeScreen);
        }

        private List<String> readStringList(FriendlyByteBuf buf, int max) {
            int size = Math.min(max, buf.readVarInt());
            List<String> list = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                list.add(buf.readUtf(64));
            }
            return list;
        }

        private void writeStringList(FriendlyByteBuf buf, List<String> list) {
            buf.writeVarInt(list.size());
            for (String s : list) {
                buf.writeUtf(s, 64);
            }
        }
    };

    public static ChimeraDataSyncPayload fromData(
            ChimeraData data,
            int surgeRemainingTicks,
            int activeCooldownRemainingTicks,
            int combatLockRemainingTicks,
            boolean openGenomeScreen
    ) {
        return new ChimeraDataSyncPayload(
                Map.copyOf(data.getAbsorptionProgressView()),
                List.copyOf(data.getUnlockedTraitsView()),
                List.copyOf(data.getDisabledMobilityTraitsView()),
                List.copyOf(data.getEquippedGenomeTraitsView()),
                data.getInheritedBranch().getId(),
                data.getSelectedRacialActive().getId(),
                data.getWeaponKills(),
                data.getBossKills(),
                Math.max(0, surgeRemainingTicks),
                Math.max(0, activeCooldownRemainingTicks),
                Math.max(0, combatLockRemainingTicks),
                openGenomeScreen
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
