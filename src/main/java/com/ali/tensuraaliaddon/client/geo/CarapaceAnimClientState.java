package com.ali.tensuraaliaddon.client.geo;

import com.ali.tensuraaliaddon.item.ChimericArmamentHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Pure client-side state machine and easing math for Living Carapace 3D armor equip/unequip animations.
 * Automatically tracks armor slot transitions for all visible players (local and remote) with zero
 * custom network packets, driving cascading organic growth on equip and smooth retraction on unequip.
 */
public final class CarapaceAnimClientState {
    public static final float EQUIP_DURATION_TICKS = 9.0F;
    public static final float UNEQUIP_DURATION_TICKS = 7.5F;

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    private static final DustParticleOptions CRIMSON_DUST = new DustParticleOptions(new Vector3f(0.68F, 0.08F, 0.14F), 0.9F);
    private static final DustParticleOptions BONE_DUST = new DustParticleOptions(new Vector3f(0.90F, 0.85F, 0.74F), 0.75F);

    public record LayerScales(
            float muscleScale,
            float plateScale,
            float hornScale,
            float hornFlareRad,
            float idleBreath
    ) {
        public static final LayerScales IDENTITY = new LayerScales(1.0F, 1.0F, 1.0F, 0.0F, 0.0F);
    }

    public record RetractingPiece(ItemStack stack, double startTick) {
    }

    private static final class PlayerSlotTracker {
        final EnumMap<EquipmentSlot, ItemStack> lastCarapaceStacks = new EnumMap<>(EquipmentSlot.class);
        final EnumMap<EquipmentSlot, Double> equipStartTicks = new EnumMap<>(EquipmentSlot.class);
        final EnumMap<EquipmentSlot, RetractingPiece> retractingPieces = new EnumMap<>(EquipmentSlot.class);
    }

    private static final Map<Integer, PlayerSlotTracker> TRACKERS = new HashMap<>();

    private CarapaceAnimClientState() {
    }

    /**
     * Polls all players in the client level once per client tick so equip and unequip transitions
     * trigger reliably whether caused by Flesh Morph, manual inventory changes, or remote player sync.
     */
    public static void tickClientLevel(ClientLevel level) {
        if (level == null) {
            return;
        }
        double now = level.getGameTime();
        for (Player player : level.players()) {
            observePlayerSlots(player, now, true);
        }
        // Expire completed retracting ghosts
        for (PlayerSlotTracker tracker : TRACKERS.values()) {
            Iterator<Map.Entry<EquipmentSlot, RetractingPiece>> it = tracker.retractingPieces.entrySet().iterator();
            while (it.hasNext()) {
                if ((now - it.next().getValue().startTick()) >= UNEQUIP_DURATION_TICKS) {
                    it.remove();
                }
            }
        }
    }

    private static void observePlayerSlots(Player player, double now, boolean spawnEffects) {
        PlayerSlotTracker tracker = TRACKERS.computeIfAbsent(player.getId(), id -> new PlayerSlotTracker());
        boolean anyEquippedThisTick = false;
        boolean anyUnequippedThisTick = false;
        int newlyEquippedCount = 0;

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack current = player.getItemBySlot(slot);
            boolean isNowCarapace = ChimericArmamentHelper.isCarapaceItem(current);
            ItemStack prev = tracker.lastCarapaceStacks.get(slot);
            boolean wasCarapace = prev != null && !prev.isEmpty();

            if (isNowCarapace && !wasCarapace) {
                tracker.retractingPieces.remove(slot);
                tracker.lastCarapaceStacks.put(slot, current.copy());
                // Stagger down the body slightly when multiple pieces manifest simultaneously
                double stagger = newlyEquippedCount * 0.65D;
                tracker.equipStartTicks.put(slot, now + stagger);
                newlyEquippedCount++;
                anyEquippedThisTick = true;
            } else if (!isNowCarapace && wasCarapace) {
                tracker.lastCarapaceStacks.remove(slot);
                tracker.equipStartTicks.remove(slot);
                tracker.retractingPieces.put(slot, new RetractingPiece(prev, now));
                anyUnequippedThisTick = true;
            } else if (isNowCarapace) {
                tracker.lastCarapaceStacks.put(slot, current.copy());
            }
        }

        if (spawnEffects && (anyEquippedThisTick || anyUnequippedThisTick)) {
            spawnTransitionEffects(player, anyEquippedThisTick);
        }
    }

    private static void spawnTransitionEffects(Player player, boolean equip) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        float pitch = equip ? 1.15F : 0.78F;
        level.playLocalSound(
                player.getX(), player.getY() + 1.0D, player.getZ(),
                equip ? SoundEvents.BONE_BLOCK_PLACE : SoundEvents.SLIME_SQUISH_SMALL,
                SoundSource.PLAYERS,
                0.55F, pitch, false
        );
        int count = equip ? 12 : 9;
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0D * i) / count;
            double radius = equip ? 0.35D : 0.55D;
            double px = player.getX() + Math.cos(angle) * radius;
            double py = player.getY() + 0.35D + (i % 4) * 0.38D;
            double pz = player.getZ() + Math.sin(angle) * radius;
            double vx = Math.cos(angle) * (equip ? 0.06D : -0.05D);
            double vz = Math.sin(angle) * (equip ? 0.06D : -0.05D);
            level.addParticle((i % 2 == 0) ? CRIMSON_DUST : BONE_DUST, px, py, pz, vx, 0.02D, vz);
        }
    }

    public static Map<EquipmentSlot, RetractingPiece> getRetractingPieces(int entityId) {
        PlayerSlotTracker tracker = TRACKERS.get(entityId);
        if (tracker == null || tracker.retractingPieces.isEmpty()) {
            return Map.of();
        }
        return tracker.retractingPieces;
    }

    public static LayerScales computeCurrentScales(
            int entityId,
            EquipmentSlot slot,
            double currentTimeTick,
            boolean retractPass
    ) {
        PlayerSlotTracker tracker = TRACKERS.get(entityId);
        if (tracker == null) {
            return computeIdleScales(currentTimeTick);
        }

        if (retractPass) {
            RetractingPiece piece = tracker.retractingPieces.get(slot);
            if (piece == null) {
                return new LayerScales(0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
            }
            float progress = (float) clamp01((currentTimeTick - piece.startTick()) / UNEQUIP_DURATION_TICKS);
            return computeRetractScales(progress);
        }

        Double equipStart = tracker.equipStartTicks.get(slot);
        if (equipStart != null) {
            double elapsed = currentTimeTick - equipStart;
            if (elapsed < EQUIP_DURATION_TICKS) {
                float progress = (float) clamp01(elapsed / EQUIP_DURATION_TICKS);
                return computeEquipScales(progress);
            }
            tracker.equipStartTicks.remove(slot);
        }

        return computeIdleScales(currentTimeTick);
    }

    // ==================== Pure Testable Animation Math ====================

    /**
     * Organic 3-phase equip cascade:
     * 1) Striated muscle undersuit wraps the limb first (0.00 -> 0.48)
     * 2) Ivory bone plates surge outward from beneath the muscle (0.20 -> 0.80)
     * 3) Curved horns, shoulder crests & boot claws snap into full sweep (0.42 -> 1.00)
     */
    public static LayerScales computeEquipScales(float progress) {
        float p = (float) clamp01(progress);
        float muscle = easeOutBack(remap01(p, 0.00F, 0.48F), 0.08F, 1.00F, 1.25F);
        float plates = easeOutBack(remap01(p, 0.20F, 0.80F), 0.04F, 1.00F, 1.55F);
        float horns = easeOutBack(remap01(p, 0.42F, 1.00F), 0.02F, 1.00F, 1.75F);
        float flareRad = (1.0F - remap01(p, 0.42F, 1.00F)) * 0.28F;
        return new LayerScales(muscle, plates, horns, flareRad, 0.0F);
    }

    /**
     * Reverse 3-phase unequip retraction:
     * 1) Horns & crests fold back first (0.00 -> 0.55)
     * 2) Bone plates draw inward (0.18 -> 0.78)
     * 3) Muscle sheath melts back into the host body (0.42 -> 1.00)
     */
    public static LayerScales computeRetractScales(float progress) {
        float p = (float) clamp01(progress);
        float horns = 1.0F - easeInQuad(remap01(p, 0.00F, 0.55F));
        float plates = 1.0F - easeInQuad(remap01(p, 0.18F, 0.78F));
        float muscle = 1.0F - easeInQuad(remap01(p, 0.42F, 1.00F));
        float flareRad = easeInQuad(remap01(p, 0.00F, 0.65F)) * -0.32F;
        return new LayerScales(
                Math.max(0.0F, muscle),
                Math.max(0.0F, plates),
                Math.max(0.0F, horns),
                flareRad,
                0.0F
        );
    }

    /**
     * Subtle living carapace breathing pulse while idle.
     */
    public static LayerScales computeIdleScales(double timeTick) {
        float breath = (float) Math.sin(timeTick * 0.09D) * 0.014F;
        return new LayerScales(1.0F, 1.0F + breath, 1.0F + breath * 1.25F, breath * 0.6F, breath);
    }

    private static float remap01(float value, float start, float end) {
        if (value <= start) return 0.0F;
        if (value >= end) return 1.0F;
        return (value - start) / (end - start);
    }

    private static float easeOutBack(float t, float from, float to, float overshoot) {
        if (t <= 0.0F) return from;
        if (t >= 1.0F) return to;
        float c3 = overshoot + 1.0F;
        float x = t - 1.0F;
        float eased = 1.0F + c3 * x * x * x + overshoot * x * x;
        return from + (to - from) * eased;
    }

    private static float easeInQuad(float t) {
        return t * t;
    }

    private static double clamp01(double v) {
        return Math.max(0.0D, Math.min(1.0D, v));
    }

    public static void remove(int entityId) {
        TRACKERS.remove(entityId);
    }

    public static void clear() {
        TRACKERS.clear();
    }
}
