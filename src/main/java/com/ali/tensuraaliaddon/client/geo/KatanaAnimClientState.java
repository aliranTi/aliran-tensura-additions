package com.ali.tensuraaliaddon.client.geo;

import com.ali.tensuraaliaddon.item.ChimericArmamentHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Pure client-side animation state & easing math for the 3D Flesh Razor (Chimeric Katana).
 * Triggers a crisp ~0.40s cascading organic sprout animation whenever the player equips or
 * manifests Flesh Razor in their main hand, followed by a subtle living arterial heartbeat pulse.
 */
public final class KatanaAnimClientState {
    public static final float DRAW_DURATION_TICKS = 8.0F;

    public record KatanaPose(
            float guardScale,
            float bladeLengthScale,
            float bladeThicknessScale,
            float heartPulseScale,
            float veinPulseScale
    ) {
        public static final KatanaPose REST = new KatanaPose(1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static Item lastHeldWeaponItem = null;
    private static int lastSelectedSlot = -1;
    private static double drawStartTick = -1000.0D;

    private KatanaAnimClientState() {
    }

    public static void tickLocalPlayer(LocalPlayer player) {
        if (player == null || player.level() == null) {
            return;
        }
        ItemStack main = player.getMainHandItem();
        Item currentWeapon = ChimericArmamentHelper.isLivingOffensiveWeapon(main) ? main.getItem() : null;
        int currentSlot = player.getInventory().selected;

        if (currentWeapon != null && (currentWeapon != lastHeldWeaponItem || currentSlot != lastSelectedSlot)) {
            drawStartTick = player.level().getGameTime();
            player.level().playLocalSound(
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    SoundEvents.BONE_BLOCK_PLACE,
                    SoundSource.PLAYERS,
                    0.42F, 1.32F, false
            );
        }
        lastHeldWeaponItem = currentWeapon;
        lastSelectedSlot = currentSlot;
    }

    public static KatanaPose computeCurrentPose(double currentTimeTick, boolean isFirstOrThirdPerson) {
        if (!isFirstOrThirdPerson) {
            return KatanaPose.REST;
        }
        double elapsed = currentTimeTick - drawStartTick;
        if (elapsed >= 0.0D && elapsed < DRAW_DURATION_TICKS) {
            return computeDrawPose((float) (elapsed / DRAW_DURATION_TICKS), currentTimeTick);
        }
        return computeIdlePose(currentTimeTick);
    }

    // ==================== Pure Testable Animation Math ====================

    /**
     * Cascading organic unsheathe (~0.40s):
     * 1) Ribbed handguard unfurls first from the grip (0.00 -> 0.50)
     * 2) Serrated flesh-and-bone blade sprouts lengthwise out of the guard (0.16 -> 1.00)
     */
    public static KatanaPose computeDrawPose(float progress, double timeTick) {
        float p = clamp01(progress);
        float guard = easeOutBack(remap01(p, 0.00F, 0.50F), 0.14F, 1.00F, 1.45F);
        float bladeLen = easeOutBack(remap01(p, 0.16F, 1.00F), 0.06F, 1.00F, 1.25F);
        float bladeThick = easeOutQuad(remap01(p, 0.12F, 0.72F), 0.35F, 1.00F);
        float pulse = 1.0F + (float) Math.sin(timeTick * 0.16D) * 0.04F;
        return new KatanaPose(guard, bladeLen, bladeThick, pulse, 1.0F);
    }

    /**
     * Subtle living heartbeat pulse on the organic guard heart & arterial vein while held.
     */
    public static KatanaPose computeIdlePose(double timeTick) {
        float beat = (float) Math.sin(timeTick * 0.16D);
        float heartScale = 1.0F + beat * 0.055F;
        float veinScale = 1.0F + beat * 0.035F;
        return new KatanaPose(1.0F, 1.0F, 1.0F, heartScale, veinScale);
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

    private static float easeOutQuad(float t, float from, float to) {
        float inv = 1.0F - clamp01(t);
        return from + (to - from) * (1.0F - inv * inv);
    }

    private static float clamp01(float v) {
        return Math.max(0.0F, Math.min(1.0F, v));
    }

    public static void clear() {
        lastHeldWeaponItem = null;
        lastSelectedSlot = -1;
        drawStartTick = -1000.0D;
    }

    public static double getCurrentClientTimeTick(float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            return mc.level.getGameTime() + partialTick;
        }
        return 0.0D;
    }
}
