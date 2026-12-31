package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.item.ChimericArmamentHelper;
import com.ali.tensuraaliaddon.item.ChimericWeaponForm;
import com.ali.tensuraaliaddon.network.ChimeraActionPayload;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.network.OpenArsenalRadialPayload;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Native Hybrid Radial Menu for the Spiritual Chimera Living Arsenal (Shifting Flesh Mode 0).
 * - Quick tap on the skill key: wheel stays open -> left-click any slice or center (ESC / right-click cancels).
 * - Hold the skill key (>= 180ms): aim cursor at a slice or center and release the key to confirm immediately.
 * Automatically adapts its geometry to the number of implemented ChimericWeaponForm entries
 * (2 slices in Delivery 1: Flesh Razor & Bonebreaker; 5 slices in Delivery 2).
 */
public class LivingArsenalRadialScreen extends Screen {
    public static final long HOLD_RELEASE_THRESHOLD_MS = 180L;
    private static final float OPEN_ANIM_MS = 150.0F;

    private static final float INNER_RADIUS = 38.0F;
    private static final float OUTER_RADIUS = 104.0F;
    private static final float HOVER_EXPAND = 7.0F;
    private static final int ARC_SEGMENTS = 36;

    // Oxblood / deep obsidian / bone ivory Chimera palette
    private static final int COL_CENTER_BG = 0xDE0E0A10;
    private static final int COL_CENTER_HOVER = 0xEC3D1119;
    private static final int COL_SLICE_BG = 0xD612141E;
    private static final int COL_SLICE_LOCKED = 0xC80C0D12;
    private static final int COL_SLICE_EQUIPPED = 0xE22B1218;
    private static final int COL_SLICE_HOVER = 0xEC4F1622;
    private static final int COL_RIM_DEFAULT = 0xCC5A222C;
    private static final int COL_RIM_LOCKED = 0x88353944;
    private static final int COL_RIM_EQUIPPED = 0xFFD99A4E;
    private static final int COL_RIM_HOVER = 0xFFE84858;
    private static final int COL_TEXT_BONE = 0xFFEAE0CA;
    private static final int COL_TEXT_MUTED = 0xFF9EA6B5;
    private static final int COL_TEXT_LOCKED = 0xFF7A808D;
    private static final int COL_TEXT_GOLD = 0xFFFFCA62;
    private static final int COL_TEXT_CRIMSON = 0xFFFF7A7A;

    private final OpenArsenalRadialPayload payload;
    private final List<ChimericWeaponForm> forms;
    private final Set<String> unlockedTraits;
    private final List<ItemStack> formIcons;
    private final Set<Integer> heldTriggerKeys = new HashSet<>();
    private final Set<Integer> heldTriggerMouseButtons = new HashSet<>();

    private long openTimeMs;
    private int hoveredTarget = -1; // >=0 slice index, -2 center, -1 outside
    private int lastHoveredTarget = -1;
    private boolean confirmed = false;

    public LivingArsenalRadialScreen(OpenArsenalRadialPayload payload) {
        super(Component.translatable("gui.tensura_ali_addon.arsenal_radial.title"));
        this.payload = payload;
        this.forms = ChimericWeaponForm.getImplementedForms();
        this.unlockedTraits = new HashSet<>(payload.unlockedTraits() != null ? payload.unlockedTraits() : List.of());
        this.formIcons = new ArrayList<>(this.forms.size());
        for (ChimericWeaponForm form : this.forms) {
            Item item = ChimericArmamentHelper.getWeaponItem(form);
            this.formIcons.add(item != null ? new ItemStack(item) : ItemStack.EMPTY);
        }
    }

    @Override
    protected void init() {
        super.init();
        this.openTimeMs = Util.getMillis();
        this.heldTriggerKeys.clear();
        this.heldTriggerMouseButtons.clear();
        captureCurrentlyHeldTriggerInputs();
    }

    private void captureCurrentlyHeldTriggerInputs() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null) {
            return;
        }
        long window = mc.getWindow().getWindow();
        for (int key = GLFW.GLFW_KEY_SPACE; key <= GLFW.GLFW_KEY_LAST; key++) {
            if (isIgnoredNavigationKey(key)) {
                continue;
            }
            if (GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS) {
                heldTriggerKeys.add(key);
            }
        }
        for (int btn = GLFW.GLFW_MOUSE_BUTTON_1; btn <= GLFW.GLFW_MOUSE_BUTTON_8; btn++) {
            if (GLFW.glfwGetMouseButton(window, btn) == GLFW.GLFW_PRESS) {
                heldTriggerMouseButtons.add(btn);
            }
        }
    }

    private static boolean isIgnoredNavigationKey(int key) {
        return key == GLFW.GLFW_KEY_W
                || key == GLFW.GLFW_KEY_A
                || key == GLFW.GLFW_KEY_S
                || key == GLFW.GLFW_KEY_D
                || key == GLFW.GLFW_KEY_SPACE
                || key == GLFW.GLFW_KEY_ESCAPE
                || key == GLFW.GLFW_KEY_LEFT_SHIFT
                || key == GLFW.GLFW_KEY_RIGHT_SHIFT
                || key == GLFW.GLFW_KEY_LEFT_CONTROL
                || key == GLFW.GLFW_KEY_RIGHT_CONTROL
                || key == GLFW.GLFW_KEY_LEFT_ALT
                || key == GLFW.GLFW_KEY_RIGHT_ALT;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Keep the live world visible with only a very subtle vignette tint
        guiGraphics.fill(0, 0, this.width, this.height, 0x38050308);
    }

    @Override
    public void tick() {
        super.tick();
        if (confirmed) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null) {
            return;
        }
        long window = mc.getWindow().getWindow();
        boolean anyReleased = false;
        if (!heldTriggerKeys.isEmpty()) {
            var it = heldTriggerKeys.iterator();
            while (it.hasNext()) {
                int key = it.next();
                if (GLFW.glfwGetKey(window, key) != GLFW.GLFW_PRESS) {
                    it.remove();
                    anyReleased = true;
                }
            }
        }
        if (!heldTriggerMouseButtons.isEmpty()) {
            var it = heldTriggerMouseButtons.iterator();
            while (it.hasNext()) {
                int btn = it.next();
                if (GLFW.glfwGetMouseButton(window, btn) != GLFW.GLFW_PRESS) {
                    it.remove();
                    anyReleased = true;
                }
            }
        }
        if (anyReleased && (Util.getMillis() - openTimeMs) >= HOLD_RELEASE_THRESHOLD_MS) {
            confirmTarget(hoveredTarget);
        }
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (heldTriggerKeys.remove(keyCode) && !confirmed
                && (Util.getMillis() - openTimeMs) >= HOLD_RELEASE_THRESHOLD_MS) {
            confirmTarget(hoveredTarget);
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            onClose();
            return true;
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            int cx = this.width / 2;
            int cy = this.height / 2;
            int target = computeSliceIndex(mouseX - cx, mouseY - cy, INNER_RADIUS, OUTER_RADIUS, forms.size());
            if (target == -1) {
                onClose();
            } else {
                confirmTarget(target);
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void confirmTarget(int target) {
        if (confirmed) {
            return;
        }
        if (target == -2) {
            confirmed = true;
            if (payload.holdingLivingWeapon()) {
                playClickSound(0.85F);
                ModNetwork.sendChimeraAction(ChimeraActionPayload.retractWeapon());
            }
            onClose();
            return;
        }
        if (target >= 0 && target < forms.size()) {
            ChimericWeaponForm form = forms.get(target);
            if (!form.isUnlocked(payload.stage(), unlockedTraits)) {
                playClickSound(0.55F);
                return;
            }
            confirmed = true;
            playClickSound(1.20F);
            ModNetwork.sendChimeraAction(ChimeraActionPayload.morphWeapon(form.getId()));
            onClose();
            return;
        }
        // Released outside -> simply close cleanly
        confirmed = true;
        onClose();
    }

    private void playClickSound(float pitch) {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), pitch, 0.7F)
        );
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        float cx = this.width / 2.0F;
        float cy = this.height / 2.0F;
        float rawOpen = Mth.clamp((Util.getMillis() - openTimeMs) / OPEN_ANIM_MS, 0.0F, 1.0F);
        float openEase = 1.0F - (1.0F - rawOpen) * (1.0F - rawOpen) * (1.0F - rawOpen);
        float scale = 0.72F + 0.28F * openEase;

        int sliceCount = forms.size();
        hoveredTarget = computeSliceIndex(mouseX - cx, mouseY - cy, INNER_RADIUS * scale, OUTER_RADIUS * scale, sliceCount);
        if (hoveredTarget != lastHoveredTarget && hoveredTarget != -1) {
            Minecraft.getInstance().getSoundManager().play(
                    SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.55F, 0.22F)
            );
        }
        lastHoveredTarget = hoveredTarget;

        float innerR = INNER_RADIUS * scale;
        float outerR = OUTER_RADIUS * scale;
        Matrix4f matrix = guiGraphics.pose().last().pose();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        // 1) Draw each weapon form slice
        double step = (Math.PI * 2.0D) / Math.max(1, sliceCount);
        double gap = 0.045D;
        for (int i = 0; i < sliceCount; i++) {
            ChimericWeaponForm form = forms.get(i);
            boolean unlocked = form.isUnlocked(payload.stage(), unlockedTraits);
            boolean equipped = payload.holdingLivingWeapon() && form.getId().equals(payload.currentFormId());
            boolean hovered = (hoveredTarget == i);

            double a0 = getSliceStartAngle(i, sliceCount) + gap * 0.5D;
            double a1 = getSliceStartAngle(i, sliceCount) + step - gap * 0.5D;
            float rIn = innerR + 3.0F;
            float rOut = outerR + (hovered ? HOVER_EXPAND * scale : 0.0F);

            int fillCol;
            int rimCol;
            if (!unlocked) {
                fillCol = COL_SLICE_LOCKED;
                rimCol = COL_RIM_LOCKED;
            } else if (hovered) {
                fillCol = COL_SLICE_HOVER;
                rimCol = equipped ? COL_RIM_EQUIPPED : COL_RIM_HOVER;
            } else if (equipped) {
                fillCol = COL_SLICE_EQUIPPED;
                rimCol = COL_RIM_EQUIPPED;
            } else {
                fillCol = COL_SLICE_BG;
                rimCol = COL_RIM_DEFAULT;
            }

            drawAnnularArc(matrix, cx, cy, rIn, rOut, a0, a1, ARC_SEGMENTS, fillCol);
            drawAnnularArc(matrix, cx, cy, rOut - 3.0F, rOut, a0, a1, ARC_SEGMENTS, rimCol);
            drawAnnularArc(matrix, cx, cy, rIn, rIn + 1.5F, a0, a1, ARC_SEGMENTS, rimCol);
        }

        // 2) Draw center hub (Retract Weapon / Close)
        boolean centerHovered = (hoveredTarget == -2);
        int centerCol = (centerHovered && payload.holdingLivingWeapon()) ? COL_CENTER_HOVER : COL_CENTER_BG;
        int centerRim = centerHovered ? COL_RIM_HOVER : (payload.holdingLivingWeapon() ? COL_RIM_EQUIPPED : COL_RIM_DEFAULT);
        drawDisc(matrix, cx, cy, innerR - 2.0F, 40, centerCol);
        drawAnnularArc(matrix, cx, cy, innerR - 4.0F, innerR - 1.5F, 0.0D, Math.PI * 2.0D, 40, centerRim);

        RenderSystem.disableBlend();

        // 3) Header title above ring
        Component titleComp = Component.translatable("gui.tensura_ali_addon.arsenal_radial.title");
        guiGraphics.drawCenteredString(this.font, titleComp, (int) cx, (int) (cy - outerR - 22.0F), COL_TEXT_BONE);

        // 4) Slice icons & labels
        for (int i = 0; i < sliceCount; i++) {
            ChimericWeaponForm form = forms.get(i);
            boolean unlocked = form.isUnlocked(payload.stage(), unlockedTraits);
            boolean equipped = payload.holdingLivingWeapon() && form.getId().equals(payload.currentFormId());
            boolean hovered = (hoveredTarget == i);

            double midAngle = getSliceCenterAngle(i, sliceCount);
            float midR = (innerR + outerR) * 0.50F + (hovered ? 3.5F : 0.0F);
            int ix = Math.round(cx + (float) Math.cos(midAngle) * midR);
            int iy = Math.round(cy + (float) Math.sin(midAngle) * midR);

            ItemStack icon = formIcons.get(i);
            if (!icon.isEmpty()) {
                guiGraphics.renderFakeItem(icon, ix - 8, iy - 13);
            }

            Component nameComp = Component.translatable(form.getNameKey());
            int nameColor = !unlocked ? COL_TEXT_LOCKED : (equipped ? COL_TEXT_GOLD : COL_TEXT_BONE);
            guiGraphics.drawCenteredString(this.font, nameComp, ix, iy + 6, nameColor);

            Component badge;
            int badgeCol;
            if (!unlocked) {
                badge = Component.translatable("gui.tensura_ali_addon.arsenal_radial.locked_badge");
                badgeCol = COL_TEXT_CRIMSON;
            } else if (equipped) {
                badge = Component.translatable("gui.tensura_ali_addon.arsenal_radial.equipped_badge");
                badgeCol = COL_TEXT_GOLD;
            } else if (payload.holdingLivingWeapon()) {
                int hpPct = (int) Math.round(payload.morphHpCostRatio() * 100.0D);
                badge = Component.translatable("gui.tensura_ali_addon.arsenal_radial.morph_cost_short", hpPct);
                badgeCol = COL_TEXT_CRIMSON;
            } else {
                badge = Component.translatable("gui.tensura_ali_addon.arsenal_radial.mp_cost_short", payload.summonMpCost());
                badgeCol = COL_TEXT_MUTED;
            }
            guiGraphics.drawCenteredString(this.font, badge, ix, iy + 16, badgeCol);
        }

        // 5) Center hub text (contextual summary or Retract button)
        renderCenterText(guiGraphics, (int) cx, (int) cy);

        // 6) Footer detail bar (unlock requirement, style, or controls hint)
        renderFooterInfo(guiGraphics, (int) cx, (int) (cy + outerR + 12.0F));
    }

    private void renderCenterText(GuiGraphics guiGraphics, int cx, int cy) {
        if (hoveredTarget >= 0 && hoveredTarget < forms.size()) {
            ChimericWeaponForm form = forms.get(hoveredTarget);
            boolean unlocked = form.isUnlocked(payload.stage(), unlockedTraits);
            boolean equipped = payload.holdingLivingWeapon() && form.getId().equals(payload.currentFormId());
            if (!unlocked) {
                guiGraphics.drawCenteredString(this.font,
                        Component.translatable("gui.tensura_ali_addon.arsenal_radial.locked_badge"),
                        cx, cy - 4, COL_TEXT_CRIMSON);
            } else if (equipped) {
                guiGraphics.drawCenteredString(this.font,
                        Component.translatable("gui.tensura_ali_addon.arsenal_radial.equipped_badge"),
                        cx, cy - 4, COL_TEXT_GOLD);
            } else if (payload.holdingLivingWeapon()) {
                if (payload.morphCooldownTicks() > 0) {
                    double sec = Math.ceil(payload.morphCooldownTicks() / 2.0D) / 10.0D;
                    guiGraphics.drawCenteredString(this.font,
                            Component.translatable("gui.tensura_ali_addon.arsenal_radial.cd_short", String.format("%.1f", sec)),
                            cx, cy - 4, COL_TEXT_GOLD);
                } else {
                    int hpPct = (int) Math.round(payload.morphHpCostRatio() * 100.0D);
                    guiGraphics.drawCenteredString(this.font,
                            Component.translatable("gui.tensura_ali_addon.arsenal_radial.morph_label"),
                            cx, cy - 9, COL_TEXT_BONE);
                    guiGraphics.drawCenteredString(this.font,
                            Component.translatable("gui.tensura_ali_addon.arsenal_radial.morph_cost_short", hpPct),
                            cx, cy + 2, COL_TEXT_CRIMSON);
                }
            } else {
                guiGraphics.drawCenteredString(this.font,
                        Component.translatable("gui.tensura_ali_addon.arsenal_radial.summon_label"),
                        cx, cy - 9, COL_TEXT_BONE);
                guiGraphics.drawCenteredString(this.font,
                        Component.translatable("gui.tensura_ali_addon.arsenal_radial.mp_cost_short", payload.summonMpCost()),
                        cx, cy + 2, COL_TEXT_GOLD);
            }
            return;
        }

        if (payload.holdingLivingWeapon()) {
            guiGraphics.drawCenteredString(this.font,
                    Component.translatable("gui.tensura_ali_addon.arsenal_radial.retract"),
                    cx, cy - 9, hoveredTarget == -2 ? COL_TEXT_GOLD : COL_TEXT_BONE);
            if (payload.retractMpRefund() > 0L) {
                guiGraphics.drawCenteredString(this.font,
                        Component.translatable("gui.tensura_ali_addon.arsenal_radial.refund_short", payload.retractMpRefund()),
                        cx, cy + 2, 0xFF6BE8A5);
            }
        } else {
            guiGraphics.drawCenteredString(this.font,
                    Component.translatable("gui.tensura_ali_addon.arsenal_radial.close"),
                    cx, cy - 4, COL_TEXT_MUTED);
        }
    }

    private void renderFooterInfo(GuiGraphics guiGraphics, int cx, int y) {
        if (hoveredTarget >= 0 && hoveredTarget < forms.size()) {
            ChimericWeaponForm form = forms.get(hoveredTarget);
            if (!form.isUnlocked(payload.stage(), unlockedTraits)) {
                guiGraphics.drawCenteredString(this.font,
                        Component.translatable("gui.tensura_ali_addon.arsenal_radial.requires",
                                Component.translatable(form.getUnlockReqKey())),
                        cx, y, COL_TEXT_CRIMSON);
                return;
            }
            guiGraphics.drawCenteredString(this.font,
                    Component.translatable(form.getStyleKey()),
                    cx, y, COL_TEXT_BONE);
            return;
        }
        guiGraphics.drawCenteredString(this.font,
                Component.translatable("gui.tensura_ali_addon.arsenal_radial.hint"),
                cx, y, COL_TEXT_MUTED);
    }

    // ==================== Native TRIANGLE_STRIP Drawing ====================

    private static void drawAnnularArc(
            Matrix4f matrix,
            float cx,
            float cy,
            float rIn,
            float rOut,
            double startAngle,
            double endAngle,
            int segments,
            int argb
    ) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;

        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i <= segments; i++) {
            double frac = i / (double) segments;
            double angle = startAngle + (endAngle - startAngle) * frac;
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            buf.addVertex(matrix, cx + cos * rOut, cy + sin * rOut, 0.0F).setColor(r, g, b, a);
            buf.addVertex(matrix, cx + cos * rIn, cy + sin * rIn, 0.0F).setColor(r, g, b, a);
        }
        BufferUploader.drawWithShader(buf.buildOrThrow());
    }

    private static void drawDisc(Matrix4f matrix, float cx, float cy, float radius, int segments, int argb) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;

        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        buf.addVertex(matrix, cx, cy, 0.0F).setColor(r, g, b, a);
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 2.0D) * (i / (double) segments);
            buf.addVertex(matrix, cx + (float) Math.cos(angle) * radius, cy + (float) Math.sin(angle) * radius, 0.0F)
                    .setColor(r, g, b, a);
        }
        BufferUploader.drawWithShader(buf.buildOrThrow());
    }

    // ==================== Pure Testable Radial Geometry Math ====================

    /**
     * Returns the starting angle (in radians) for slice {@code sliceIndex} out of {@code sliceCount}:
     * - For 2 slices (Delivery 1): Slice 0 is the LEFT half (90°..270°, centered at 180°),
     *   Slice 1 is the RIGHT half (270°..450°, centered at 0°) to avoid colliding with header/footer text.
     * - For 3+ slices (Delivery 2): Slice 0 is centered at 12 o'clock (-90°), proceeding clockwise.
     */
    public static double getSliceStartAngle(int sliceIndex, int sliceCount) {
        int count = Math.max(1, sliceCount);
        double step = (Math.PI * 2.0D) / count;
        double base = (count == 2) ? (Math.PI * 0.5D) : (-Math.PI * 0.5D - step * 0.5D);
        return base + sliceIndex * step;
    }

    public static double getSliceCenterAngle(int sliceIndex, int sliceCount) {
        int count = Math.max(1, sliceCount);
        double step = (Math.PI * 2.0D) / count;
        return getSliceStartAngle(sliceIndex, count) + step * 0.5D;
    }

    /**
     * Resolves pointer offset (dx, dy) from wheel center into:
     * - {@code -2}: inside center button (Retract / Close)
     * - {@code 0..sliceCount-1}: matching weapon form slice (generous outer flick margin 2.0x outerRadius)
     * - {@code -1}: outside wheel
     */
    public static int computeSliceIndex(double dx, double dy, double innerRadius, double outerRadius, int sliceCount) {
        if (sliceCount <= 0 || outerRadius <= innerRadius) {
            return -1;
        }
        double dist = Math.hypot(dx, dy);
        if (dist < innerRadius) {
            return -2;
        }
        if (dist > outerRadius * 2.0D) {
            return -1;
        }
        double angle = Math.atan2(dy, dx);
        double base = getSliceStartAngle(0, sliceCount);
        double rel = normalizeRadians(angle - base);
        double step = (Math.PI * 2.0D) / sliceCount;
        int idx = (int) Math.floor(rel / step);
        return Math.max(0, Math.min(sliceCount - 1, idx));
    }

    private static double normalizeRadians(double rad) {
        double twoPi = Math.PI * 2.0D;
        double r = rad % twoPi;
        return r < 0.0D ? r + twoPi : r;
    }
}
