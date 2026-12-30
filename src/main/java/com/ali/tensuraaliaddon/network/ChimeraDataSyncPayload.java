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
        List<ActiveMimicEntry> activeMimics,
        List<String> mimicLibrary,
        int maxSimultaneousMimics,
        String inheritedBranchId,
        String selectedRacialActiveId,
        int weaponKills,
        int bossKills,
        int mimickedSkillsCount,
        int surgeRemainingTicks,
        int activeCooldownRemainingTicks,
        int combatLockRemainingTicks,
        boolean canConvertChimericPredator,
        boolean hasChimericPredator,
        boolean ritualMutated,
        double ritualStartingHpBonus,
        boolean ritualEmpowered,
        boolean ornamentVisible,
        boolean openGenomeScreen
) implements CustomPacketPayload {

    public record ActiveMimicEntry(String skillId, int remainingSeconds, boolean pinned) {
    }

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
            int activeCount = Math.min(16, buf.readVarInt());
            List<ActiveMimicEntry> activeMimics = new ArrayList<>(activeCount);
            for (int i = 0; i < activeCount; i++) {
                activeMimics.add(new ActiveMimicEntry(buf.readUtf(96), Math.max(0, buf.readVarInt()), buf.readBoolean()));
            }
            List<String> mimicLibrary = readStringList(buf, 32);
            int maxSimultaneousMimics = Math.max(1, buf.readVarInt());
            String branchId = buf.readUtf(32);
            String activeId = buf.readUtf(32);
            int weaponKills = buf.readVarInt();
            int bossKills = buf.readVarInt();
            int mimickedCount = buf.readVarInt();
            int surgeTicks = buf.readVarInt();
            int activeCdTicks = buf.readVarInt();
            int combatLockTicks = buf.readVarInt();
            boolean canConvertPredator = buf.readBoolean();
            boolean hasChimericPredator = buf.readBoolean();
            boolean ritualMutated = buf.readBoolean();
            double ritualStartingHpBonus = buf.readDouble();
            boolean ritualEmpowered = buf.readBoolean();
            boolean ornamentVisible = buf.readBoolean();
            boolean openScreen = buf.readBoolean();
            return new ChimeraDataSyncPayload(
                    progress, unlocked, disabledMob, equippedGenome,
                    activeMimics, mimicLibrary, maxSimultaneousMimics,
                    branchId, activeId, weaponKills, bossKills, mimickedCount,
                    surgeTicks, activeCdTicks, combatLockTicks,
                    canConvertPredator, hasChimericPredator,
                    ritualMutated, ritualStartingHpBonus, ritualEmpowered, ornamentVisible,
                    openScreen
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
            buf.writeVarInt(payload.activeMimics.size());
            for (ActiveMimicEntry entry : payload.activeMimics) {
                buf.writeUtf(entry.skillId(), 96);
                buf.writeVarInt(Math.max(0, entry.remainingSeconds()));
                buf.writeBoolean(entry.pinned());
            }
            writeStringList(buf, payload.mimicLibrary);
            buf.writeVarInt(payload.maxSimultaneousMimics);
            buf.writeUtf(payload.inheritedBranchId, 32);
            buf.writeUtf(payload.selectedRacialActiveId, 32);
            buf.writeVarInt(payload.weaponKills);
            buf.writeVarInt(payload.bossKills);
            buf.writeVarInt(payload.mimickedSkillsCount);
            buf.writeVarInt(payload.surgeRemainingTicks);
            buf.writeVarInt(payload.activeCooldownRemainingTicks);
            buf.writeVarInt(payload.combatLockRemainingTicks);
            buf.writeBoolean(payload.canConvertChimericPredator);
            buf.writeBoolean(payload.hasChimericPredator);
            buf.writeBoolean(payload.ritualMutated);
            buf.writeDouble(payload.ritualStartingHpBonus);
            buf.writeBoolean(payload.ritualEmpowered);
            buf.writeBoolean(payload.ornamentVisible);
            buf.writeBoolean(payload.openGenomeScreen);
        }

        private List<String> readStringList(FriendlyByteBuf buf, int max) {
            int size = Math.min(max, buf.readVarInt());
            List<String> list = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                list.add(buf.readUtf(96));
            }
            return list;
        }

        private void writeStringList(FriendlyByteBuf buf, List<String> list) {
            buf.writeVarInt(list.size());
            for (String s : list) {
                buf.writeUtf(s, 96);
            }
        }
    };

    public static ChimeraDataSyncPayload fromData(
            ChimeraData data,
            List<ActiveMimicEntry> activeMimics,
            int maxSimultaneousMimics,
            int surgeRemainingTicks,
            int activeCooldownRemainingTicks,
            int combatLockRemainingTicks,
            boolean canConvertChimericPredator,
            boolean hasChimericPredator,
            boolean openGenomeScreen
    ) {
        return new ChimeraDataSyncPayload(
                Map.copyOf(data.getAbsorptionProgressView()),
                List.copyOf(data.getUnlockedTraitsView()),
                List.copyOf(data.getDisabledMobilityTraitsView()),
                List.copyOf(data.getEquippedGenomeTraitsView()),
                activeMimics != null ? List.copyOf(activeMimics) : List.of(),
                List.copyOf(data.getMimicLibraryView()),
                Math.max(1, maxSimultaneousMimics),
                data.getInheritedBranch().getId(),
                data.getSelectedRacialActive().getId(),
                data.getWeaponKills(),
                data.getBossKills(),
                data.getMimickedSkillsCount(),
                Math.max(0, surgeRemainingTicks),
                Math.max(0, activeCooldownRemainingTicks),
                Math.max(0, combatLockRemainingTicks),
                canConvertChimericPredator,
                hasChimericPredator,
                data.isRitualMutated(),
                data.getRitualStartingHpBonus(),
                data.isRitualEmpowered(),
                data.isOrnamentVisible(),
                openGenomeScreen
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
