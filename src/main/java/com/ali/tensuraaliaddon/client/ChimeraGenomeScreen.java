package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.compat.PatchouliCompat;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ChimeraActionPayload;
import com.ali.tensuraaliaddon.network.ChimeraDataSyncPayload;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.chimera.ChimeraBranch;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraFusion;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRacialActive;
import com.ali.tensuraaliaddon.race.chimera.ChimeraTrait;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Dedicated 2-tab Spiritual Chimera Genome GUI opened via Shift + R, /aliran chimera,
 * or the quick-access button inside AliranProgressScreen.
 * - Tab 0 (Genome & Fusions): Active Genome Slots (1..5), 10 clickable Genome traits, and 6 Fusions (hidden as ??? until discovered).
 * - Tab 1 (Mobility & R Active): 5 instant Mobility toggles (ON/OFF) and selector for all 7 R racial actives.
 */
public class ChimeraGenomeScreen extends Screen {
    private static final ResourceLocation ICON_SYNTHESIS =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/intrinsic/chimeric_synthesis.png");
    private static final ResourceLocation ICON_SHIFTING_FLESH =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/intrinsic/shifting_flesh.png");

    private static final int WIN_W = 316;
    private static final int WIN_H = 234;
    private static final int GUIDE_BTN_SIZE = 24;
    private static final int TAB_W = 98;
    private static final int TAB_GAP = 5;
    private static final int TAB_H = 16;

    // Shared layout constants so render() and mouseClicked() can never drift out of sync
    private static final int SLOTS_Y_OFF = 63;
    private static final int SLOT_W = 58;
    private static final int SLOT_H = 16;
    private static final int SLOT_GAP = 3;

    private static final int TRAIT_GRID_Y_OFF = 84;
    private static final int TRAIT_VISIBLE_ROWS = 5;
    private static final int TRAIT_CARD_W = 146;
    private static final int TRAIT_CARD_H = 17;
    private static final int TRAIT_GAP_X = 4;
    private static final int TRAIT_GAP_Y = 2;

    private static final int EVOLVE_BTN_W = 114;
    private static final int EVOLVE_BTN_H = 10;
    private static final int VISUAL_BTN_W = 42;
    private static final int VISUAL_BTN_H = 14;

    // Tab 2 (Mimicry Manager) layout constants
    private static final int MIMIC_ACTIVE_Y_OFF = 64;
    private static final int MIMIC_ACTIVE_W = 304;
    private static final int MIMIC_ACTIVE_H = 16;
    private static final int MIMIC_ACTIVE_GAP = 2;
    private static final int MIMIC_ACTIVE_MAX_VISIBLE = 3;
    private static final int MIMIC_PIN_W = 24;
    private static final int MIMIC_DISCARD_W = 14;
    private static final int MIMIC_LIB_HEADER_Y_OFF = 121;
    private static final int MIMIC_LIB_Y_OFF = 132;
    private static final int MIMIC_LIB_VISIBLE_ROWS = 5;
    private static final int MIMIC_LIB_CARD_W = 146;
    private static final int MIMIC_LIB_CARD_H = 17;
    private static final int MIMIC_LIB_DEL_W = 13;

    private static final int MOB_COL_X_OFF = 6;
    private static final int MOB_LIST_Y_OFF = 64;
    private static final int MOB_CARD_W = 148;
    private static final int MOB_CARD_H = 29;
    private static final int MOB_GAP_Y = 3;

    private static final int ACT_COL_X_OFF = 160;
    private static final int ACT_LIST_Y_OFF = 64;
    private static final int ACT_CARD_W = 150;
    private static final int ACT_CARD_H = 20;
    private static final int ACT_GAP_Y = 3;

    // Dark Tensura slate + oxblood/bone Chimera accents
    private static final int COL_BG = 0xF208111D;
    private static final int COL_PANEL = 0xFF0E1B2B;
    private static final int COL_CARD = 0xFF132236;
    private static final int COL_CARD_HOVER = 0xFF1B304A;
    private static final int COL_CARD_EQUIPPED = 0xFF2B1218;
    private static final int COL_BORDER_OUTER = 0xFF5A1620;
    private static final int COL_BORDER_INNER = 0xFF27425E;
    private static final int COL_BORDER_ACTIVE = 0xFFD99A4E;
    private static final int COL_BONE = 0xFFE2D6BC;

    private static final List<ChimeraTrait> MOBILITY_TRAITS;
    private static final List<ChimeraTrait> GENOME_TRAITS;

    static {
        List<ChimeraTrait> mob = new ArrayList<>();
        List<ChimeraTrait> gen = new ArrayList<>();
        for (ChimeraTrait trait : ChimeraTrait.values()) {
            if (trait.isMobility()) {
                mob.add(trait);
            } else {
                gen.add(trait);
            }
        }
        MOBILITY_TRAITS = List.copyOf(mob);
        GENOME_TRAITS = List.copyOf(gen);
    }

    private int activeTab = 0;
    private int genomeScrollRow = 0;
    private int mimicLibScrollRow = 0;
    private int leftPos;
    private int topPos;
    private ItemStack cachedGuideBookStack = ItemStack.EMPTY;

    private static int getTotalGenomeRows() {
        return (GENOME_TRAITS.size() + 1) / 2;
    }

    private static int getMaxGenomeScrollRow() {
        return Math.max(0, getTotalGenomeRows() - TRAIT_VISIBLE_ROWS);
    }

    private static int getTotalMimicLibRows() {
        return (ChimeraGenomeClientState.getMimicLibrary().size() + 1) / 2;
    }

    private static int getMaxMimicLibScrollRow() {
        return Math.max(0, getTotalMimicLibRows() - MIMIC_LIB_VISIBLE_ROWS);
    }

    public ChimeraGenomeScreen() {
        super(Component.translatable("gui.tensura_ali_addon.chimera.title"));
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = (this.width - WIN_W) / 2;
        this.topPos = (this.height - WIN_H) / 2;
        if (this.cachedGuideBookStack.isEmpty() && PatchouliCompat.isPatchouliLoaded()) {
            ItemStack book = PatchouliCompat.createGuideBookStack();
            this.cachedGuideBookStack = book.isEmpty() ? new ItemStack(Items.BOOK) : book;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_E) {
            this.onClose();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_TAB) {
            activeTab = (activeTab + 1) % 3;
            playClick();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Render blur/dimming first, then crisp GUI panel above it (MC 1.21.1 Screen pattern)
        this.renderBackground(g, mouseX, mouseY, partialTick);

        Minecraft mc = Minecraft.getInstance();
        int stage = mc.player != null ? Math.max(1, ChimeraRaceHandler.getChimeraStage(mc.player)) : 1;

        // Window chrome
        g.fill(leftPos - 1, topPos - 1, leftPos + WIN_W + 1, topPos + WIN_H + 1, COL_BORDER_OUTER);
        g.fill(leftPos, topPos, leftPos + WIN_W, topPos + WIN_H, COL_BG);
        drawBorder(g, leftPos + 2, topPos + 2, WIN_W - 4, WIN_H - 4, COL_BORDER_INNER);

        List<Component> hoveredTooltip = renderHeader(g, stage, mouseX, mouseY);
        renderTabs(g, mouseX, mouseY);

        List<Component> tabTooltip;
        if (activeTab == 0) {
            tabTooltip = renderGenomeTab(g, stage, mouseX, mouseY);
        } else if (activeTab == 1) {
            tabTooltip = renderMobilityAndActiveTab(g, stage, mouseX, mouseY);
        } else {
            tabTooltip = renderMimicryTab(g, stage, mouseX, mouseY);
        }
        if (tabTooltip != null && !tabTooltip.isEmpty()) {
            hoveredTooltip = tabTooltip;
        }

        if (PatchouliCompat.isPatchouliLoaded()) {
            int gx = leftPos + WIN_W + 3;
            int gy = topPos + 6;
            boolean gHover = isInside(mouseX, mouseY, gx, gy, GUIDE_BTN_SIZE, GUIDE_BTN_SIZE);
            g.fill(gx - 1, gy - 1, gx + GUIDE_BTN_SIZE + 1, gy + GUIDE_BTN_SIZE + 1, gHover ? COL_BORDER_ACTIVE : COL_BORDER_OUTER);
            g.fill(gx, gy, gx + GUIDE_BTN_SIZE, gy + GUIDE_BTN_SIZE, gHover ? COL_CARD_HOVER : COL_BG);
            drawBorder(g, gx + 1, gy + 1, GUIDE_BTN_SIZE - 2, GUIDE_BTN_SIZE - 2, gHover ? 0xFFFFE28A : COL_BORDER_INNER);
            if (!this.cachedGuideBookStack.isEmpty()) {
                g.renderItem(this.cachedGuideBookStack, gx + 4, gy + 4);
            }
            if (gHover) {
                hoveredTooltip = List.of(
                        Component.translatable("gui.tensura_ali_addon.open_guide").withStyle(ChatFormatting.GOLD),
                        Component.translatable("gui.tensura_ali_addon.open_chimera_guide.hint").withStyle(ChatFormatting.GRAY)
                );
            }
        }

        if (hoveredTooltip != null && !hoveredTooltip.isEmpty()) {
            g.renderComponentTooltip(this.font, hoveredTooltip, mouseX, mouseY);
        }
    }

    private int getCombatBadgeWidth() {
        int combatTicks = ChimeraGenomeClientState.getCombatLockRemainingTicks();
        Component badge = combatTicks > 0
                ? Component.translatable("gui.tensura_ali_addon.chimera.combat_lock", Math.max(1, (combatTicks + 19) / 20))
                : Component.translatable("gui.tensura_ali_addon.chimera.ready_swap");
        return Math.min(64, this.font.width(badge) + 8);
    }

    private List<Component> renderHeader(GuiGraphics g, int stage, int mouseX, int mouseY) {
        int hx = leftPos + 6;
        int hy = topPos + 6;
        int hw = WIN_W - 12;
        g.fill(hx, hy, hx + hw, hy + 24, COL_PANEL);
        drawBorder(g, hx, hy, hw, 24, COL_BORDER_INNER);

        g.blit(ICON_SYNTHESIS, hx + 4, hy + 4, 0, 0, 16, 16, 16, 16);

        g.drawString(this.font, Component.translatable("gui.tensura_ali_addon.chimera.title"),
                hx + 24, hy + 3, COL_BONE, true);

        ChimeraBranch branch = ChimeraGenomeClientState.getInheritedBranch();
        int regenPct = (int) Math.round(ChimeraData.getPassiveRegenFactorForStage(stage) * 100.0D);
        Component sub = Component.translatable(
                "gui.tensura_ali_addon.chimera.subtitle",
                stage,
                Component.translatable(branch.getTranslationKey()),
                ChimeraGenomeClientState.getWeaponKills(),
                regenPct
        );
        g.drawString(this.font, trimText(sub.getString(), 162), hx + 24, hy + 13, 0xFF9BB4CC, false);

        // Live Combat Lock badge on top-right
        int combatTicks = ChimeraGenomeClientState.getCombatLockRemainingTicks();
        Component badge;
        int badgeBg;
        int badgeText;
        if (combatTicks > 0) {
            int sec = Math.max(1, (combatTicks + 19) / 20);
            badge = Component.translatable("gui.tensura_ali_addon.chimera.combat_lock", sec);
            badgeBg = 0xFF4A1219;
            badgeText = 0xFFFF8888;
        } else {
            badge = Component.translatable("gui.tensura_ali_addon.chimera.ready_swap");
            badgeBg = 0xFF103126;
            badgeText = 0xFF7BE8A6;
        }
        int bw = getCombatBadgeWidth();
        int bx = hx + hw - bw - 4;
        g.fill(bx, hy + 5, bx + bw, hy + 19, badgeBg);
        drawBorder(g, bx, hy + 5, bw, 14, combatTicks > 0 ? 0xFFA62A34 : 0xFF287552);
        g.drawCenteredString(this.font, trimText(badge.getString(), bw - 4), bx + bw / 2, hy + 8, badgeText);

        // 3D Exoskeleton Visual toggle button left of the Combat Lock badge
        boolean visOn = ChimeraGenomeClientState.isOrnamentVisible();
        int vx = bx - VISUAL_BTN_W - 3;
        int vy = hy + 5;
        boolean visHover = isInside(mouseX, mouseY, vx, vy, VISUAL_BTN_W, VISUAL_BTN_H);
        int visBg = visOn ? (visHover ? 0xFF3E1B24 : 0xFF2B1218) : (visHover ? 0xFF233245 : 0xFF141E2B);
        int visBorder = visOn ? COL_BORDER_ACTIVE : 0xFF4A5F75;
        g.fill(vx, vy, vx + VISUAL_BTN_W, vy + VISUAL_BTN_H, visBg);
        drawBorder(g, vx, vy, VISUAL_BTN_W, VISUAL_BTN_H, visBorder);
        Component visLabel = Component.translatable(visOn
                ? "gui.tensura_ali_addon.chimera.visual_on"
                : "gui.tensura_ali_addon.chimera.visual_off");
        g.drawCenteredString(this.font, trimText(visLabel.getString(), VISUAL_BTN_W - 4),
                vx + VISUAL_BTN_W / 2, vy + 3, visOn ? COL_BONE : 0xFF8899AA);

        if (visHover) {
            return List.of(
                    Component.translatable("gui.tensura_ali_addon.chimera.visual_tooltip_title").withStyle(ChatFormatting.GOLD),
                    Component.translatable("gui.tensura_ali_addon.chimera.visual_tooltip_desc").withStyle(ChatFormatting.GRAY)
            );
        }
        if (isInside(mouseX, mouseY, hx, hy, hw, 24)) {
            return buildMilestonesTooltip(stage);
        }
        return null;
    }

    private List<Component> buildMilestonesTooltip(int stage) {
        boolean milestonesOn = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.CHIMERA_MILESTONES_ENABLED.get();
        int kills = ChimeraGenomeClientState.getWeaponKills();
        int bosses = ChimeraGenomeClientState.getBossKills();
        int traits = ChimeraGenomeClientState.getUnlockedTraitCount();
        int mimics = ChimeraGenomeClientState.getMimickedSkillsCount();

        int killSteps = ChimeraData.computeKillMilestoneCount(stage, kills);
        int killCap = ChimeraData.getMilestoneKillCapForStage(stage);
        double totalHp = ChimeraData.CHIMERA_BASE_HP + ChimeraData.computeTotalChimeraHpModifier(
                stage, kills, milestonesOn,
                ChimeraGenomeClientState.isRitualMutated(),
                ChimeraGenomeClientState.getRitualStartingHpBonus(),
                ChimeraGenomeClientState.isRitualEmpowered());
        double shpBonus = milestonesOn ? ChimeraData.computeKillMilestoneShpBonus(stage, kills) : 0.0D;
        int bossTier = milestonesOn ? ChimeraData.computeBossMilestoneTier(bosses) : 0;
        int traitTier = milestonesOn ? ChimeraData.computeTraitMilestoneTier(traits) : 0;
        int mimicTier = milestonesOn ? ChimeraData.computeMimicMilestoneTier(mimics) : 0;

        List<Component> tip = new ArrayList<>();
        tip.add(Component.translatable("gui.tensura_ali_addon.chimera.milestones.title").withStyle(ChatFormatting.GOLD));
        String capStr = killCap == Integer.MAX_VALUE ? "∞" : String.valueOf(killCap);
        tip.add(Component.translatable("gui.tensura_ali_addon.chimera.milestones.kills",
                kills, capStr, killSteps, (int) Math.round(totalHp), (int) Math.round(shpBonus + bossTier * 15.0D))
                .withStyle(ChatFormatting.WHITE));
        tip.add(Component.translatable("gui.tensura_ali_addon.chimera.milestones.bosses",
                bosses, bossTier, bossTier * 2).withStyle(ChatFormatting.RED));
        tip.add(Component.translatable("gui.tensura_ali_addon.chimera.milestones.traits",
                traits, traitTier, traitTier * 5).withStyle(ChatFormatting.AQUA));
        tip.add(Component.translatable("gui.tensura_ali_addon.chimera.milestones.mimics",
                mimics, mimicTier, mimicTier * 5).withStyle(ChatFormatting.LIGHT_PURPLE));
        if (ChimeraGenomeClientState.isRitualEmpowered()) {
            tip.add(Component.translatable("gui.tensura_ali_addon.chimera.milestones.ritual_2x").withStyle(ChatFormatting.GOLD));
        } else if (ChimeraGenomeClientState.isRitualMutated()) {
            tip.add(Component.translatable("gui.tensura_ali_addon.chimera.milestones.ritual_mutated",
                    (int) Math.round(ChimeraData.CHIMERA_BASE_HP + ChimeraGenomeClientState.getRitualStartingHpBonus()))
                    .withStyle(ChatFormatting.YELLOW));
        }
        return tip;
    }

    private void renderTabs(GuiGraphics g, int mouseX, int mouseY) {
        int ty = topPos + 33;
        int t0x = leftPos + 6;
        int t1x = t0x + TAB_W + TAB_GAP;
        int t2x = t1x + TAB_W + TAB_GAP;

        drawTabButton(g, t0x, ty, TAB_W, TAB_H,
                Component.translatable("gui.tensura_ali_addon.chimera.tab.genome"),
                activeTab == 0, isInside(mouseX, mouseY, t0x, ty, TAB_W, TAB_H));
        drawTabButton(g, t1x, ty, TAB_W, TAB_H,
                Component.translatable("gui.tensura_ali_addon.chimera.tab.mobility_active"),
                activeTab == 1, isInside(mouseX, mouseY, t1x, ty, TAB_W, TAB_H));
        drawTabButton(g, t2x, ty, TAB_W, TAB_H,
                Component.translatable("gui.tensura_ali_addon.chimera.tab.mimicry"),
                activeTab == 2, isInside(mouseX, mouseY, t2x, ty, TAB_W, TAB_H));
    }

    private void drawTabButton(GuiGraphics g, int x, int y, int w, int h, Component label, boolean selected, boolean hovered) {
        int fill = selected ? COL_CARD_EQUIPPED : (hovered ? COL_CARD_HOVER : COL_PANEL);
        int border = selected ? COL_BORDER_ACTIVE : COL_BORDER_INNER;
        g.fill(x, y, x + w, y + h, fill);
        drawBorder(g, x, y, w, h, border);
        g.drawCenteredString(this.font, label, x + w / 2, y + 4, selected ? COL_BONE : 0xFF9BB4CC);
    }

    // ==================== Tab 0: Genome Slots (1..5), 10 Traits & 6 Fusions ====================

    private List<Component> renderGenomeTab(GuiGraphics g, int stage, int mouseX, int mouseY) {
        List<Component> tooltip = null;
        int x0 = leftPos + 6;
        int y0 = topPos + 53;
        int slotCount = ChimeraData.getGenomeSlotsForStage(stage);
        List<String> equipped = ChimeraGenomeClientState.getEquippedGenome();

        // 1) Active Genome Slots bar (5+ clickable squares; expands cleanly if shared-genome discount allows >5 equipped)
        int effUsage = ChimeraGenomeClientState.getEffectiveSlotUsage(stage);
        int fusionDiscount = ChimeraGenomeClientState.getSharedFusionSlotDiscount(stage);
        Component slotsHeader = fusionDiscount > 0
                ? Component.translatable("gui.tensura_ali_addon.chimera.slots_header_discount", effUsage, slotCount, fusionDiscount)
                : Component.translatable("gui.tensura_ali_addon.chimera.slots_header", effUsage, slotCount);
        g.drawString(this.font, slotsHeader, x0 + 2, y0, fusionDiscount > 0 ? 0xFFFFD884 : 0xFFB8CCE0, false);

        int boxCount = Math.max(5, equipped.size());
        int totalSlotsW = 302;
        int dynSlotW = (totalSlotsW - (boxCount - 1) * SLOT_GAP) / boxCount;
        int slotsStartX = leftPos + (WIN_W - (boxCount * dynSlotW + (boxCount - 1) * SLOT_GAP)) / 2;
        int slotY = topPos + SLOTS_Y_OFF;
        for (int i = 0; i < boxCount; i++) {
            int sx = slotsStartX + i * (dynSlotW + SLOT_GAP);
            boolean unlockedSlot = i < slotCount;
            ChimeraTrait slotted = (i < equipped.size()) ? ChimeraTrait.fromId(equipped.get(i)) : null;
            boolean slotHovered = isInside(mouseX, mouseY, sx, slotY, dynSlotW, SLOT_H);
            int bg = slotted != null
                    ? (slotHovered ? 0xFF421A22 : COL_CARD_EQUIPPED)
                    : (unlockedSlot ? COL_PANEL : 0xFF0A1018);
            int br = slotted != null
                    ? (slotHovered ? 0xFFFF8888 : slotted.getAccentColor())
                    : (unlockedSlot ? COL_BORDER_INNER : 0xFF202A36);
            g.fill(sx, slotY, sx + dynSlotW, slotY + SLOT_H, bg);
            drawBorder(g, sx, slotY, dynSlotW, SLOT_H, br);

            if (slotted != null) {
                String name = Component.translatable(slotted.getNameKey()).getString();
                g.drawCenteredString(this.font, trimText(name, Math.max(18, dynSlotW - 4)), sx + dynSlotW / 2, slotY + 4, 0xFFF5ECE0);
                if (slotHovered) {
                    tooltip = buildTraitTooltip(slotted, true, true);
                }
            } else if (unlockedSlot) {
                g.drawCenteredString(this.font, Component.translatable("gui.tensura_ali_addon.chimera.slot_empty"),
                        sx + dynSlotW / 2, slotY + 4, 0xFF5D748C);
            } else {
                g.drawCenteredString(this.font, Component.translatable("gui.tensura_ali_addon.chimera.slot_locked", i + 1),
                        sx + dynSlotW / 2, slotY + 4, 0xFF455363);
            }
        }

        // 2) Scrollable Genome Traits grid (2 columns x 5 visible rows + slim scrollbar for 11+ traits)
        int gridY = topPos + TRAIT_GRID_Y_OFF;
        int totalRows = getTotalGenomeRows();
        int maxScroll = getMaxGenomeScrollRow();
        genomeScrollRow = Math.max(0, Math.min(maxScroll, genomeScrollRow));
        int startIndex = genomeScrollRow * 2;
        int endIndex = Math.min(GENOME_TRAITS.size(), startIndex + TRAIT_VISIBLE_ROWS * 2);

        for (int i = startIndex; i < endIndex; i++) {
            ChimeraTrait trait = GENOME_TRAITS.get(i);
            int rel = i - startIndex;
            int col = rel % 2;
            int row = rel / 2;
            int cx = x0 + col * (TRAIT_CARD_W + TRAIT_GAP_X);
            int cy = gridY + row * (TRAIT_CARD_H + TRAIT_GAP_Y);

            boolean unlocked = ChimeraGenomeClientState.isTraitUnlocked(trait);
            boolean eq = ChimeraGenomeClientState.isGenomeEquipped(trait);
            boolean hovered = isInside(mouseX, mouseY, cx, cy, TRAIT_CARD_W, TRAIT_CARD_H);

            int bg = eq ? (hovered ? 0xFF3E1820 : COL_CARD_EQUIPPED)
                    : (hovered && unlocked ? COL_CARD_HOVER : (unlocked ? COL_CARD : COL_PANEL));
            int br = eq ? (hovered ? 0xFFFF8888 : COL_BORDER_ACTIVE)
                    : (hovered ? 0xFF5A8BB8 : COL_BORDER_INNER);
            g.fill(cx, cy, cx + TRAIT_CARD_W, cy + TRAIT_CARD_H, bg);
            drawBorder(g, cx, cy, TRAIT_CARD_W, TRAIT_CARD_H, br);

            // Color square indicator on left
            g.fill(cx + 3, cy + 3, cx + 8, cy + TRAIT_CARD_H - 3, unlocked ? trait.getAccentColor() : 0xFF344150);

            String name = Component.translatable(trait.getNameKey()).getString();
            int nameColor = eq ? 0xFFFFE6B8 : (unlocked ? 0xFFE3EEF8 : 0xFF6B7E91);
            g.drawString(this.font, trimText(name, 100), cx + 11, cy + 5, nameColor, false);

            if (eq) {
                g.drawString(this.font, "ON", cx + TRAIT_CARD_W - 18, cy + 5, 0xFF7BE8A6, false);
            } else if (unlocked) {
                g.drawString(this.font, "+", cx + TRAIT_CARD_W - 10, cy + 5, 0xFF5CF2FF, false);
            } else {
                int cur = ChimeraGenomeClientState.getAbsorptionProgress(trait);
                int req = trait.getRequiredAbsorptions();
                String prog = cur + "/" + req;
                g.drawString(this.font, prog, cx + TRAIT_CARD_W - this.font.width(prog) - 4, cy + 5, 0xFF6B7E91, false);
                int barW = TRAIT_CARD_W - 6;
                int fillW = Math.min(barW, (int) Math.round(barW * (cur / (double) Math.max(1, req))));
                if (fillW > 0) {
                    g.fill(cx + 3, cy + TRAIT_CARD_H - 2, cx + 3 + fillW, cy + TRAIT_CARD_H - 1, trait.getAccentColor());
                }
            }

            if (hovered) {
                tooltip = buildTraitTooltip(trait, unlocked, eq);
            }
        }

        // Compact scrollbar track & thumb when Genome traits exceed 5 rows
        if (maxScroll > 0) {
            int trackX = leftPos + WIN_W - 10;
            int trackH = TRAIT_VISIBLE_ROWS * (TRAIT_CARD_H + TRAIT_GAP_Y) - TRAIT_GAP_Y;
            g.fill(trackX, gridY, trackX + 4, gridY + trackH, 0xFF0A1420);
            drawBorder(g, trackX, gridY, 4, trackH, 0xFF22364C);
            int thumbH = Math.max(16, (trackH * TRAIT_VISIBLE_ROWS) / Math.max(1, totalRows));
            int thumbY = gridY + (int) Math.round((trackH - thumbH) * (genomeScrollRow / (double) maxScroll));
            g.fill(trackX + 1, thumbY + 1, trackX + 3, thumbY + thumbH - 1, 0xFFD99A4E);
        }

        // 3) 6 Automatic Fusions footer (3 columns x 2 rows) — hidden as "???" until BOTH component traits are unlocked
        int fusHeaderY = gridY + TRAIT_VISIBLE_ROWS * (TRAIT_CARD_H + TRAIT_GAP_Y) + 2;
        List<ChimeraFusion> activeFusions = ChimeraGenomeClientState.getActiveFusions(stage);
        int maxFus = ChimeraData.getMaxFusionsForStage(stage);
        g.drawString(this.font, Component.translatable("gui.tensura_ali_addon.chimera.fusions_header", activeFusions.size(), maxFus),
                x0 + 2, fusHeaderY, 0xFFD9B26F, false);

        // Optional voluntary conversion button: Native Predator -> Chimeric Predator
        if (ChimeraGenomeClientState.canConvertChimericPredator()) {
            int bx = leftPos + WIN_W - 6 - EVOLVE_BTN_W;
            int by = fusHeaderY - 1;
            boolean bHover = isInside(mouseX, mouseY, bx, by, EVOLVE_BTN_W, EVOLVE_BTN_H);
            g.fill(bx, by, bx + EVOLVE_BTN_W, by + EVOLVE_BTN_H, bHover ? 0xFF5A1E34 : 0xFF3A1224);
            drawBorder(g, bx, by, EVOLVE_BTN_W, EVOLVE_BTN_H, bHover ? 0xFFFFE07A : 0xFFD99A4E);
            Component btnLabel = Component.translatable("gui.tensura_ali_addon.chimera.evolve_predator_btn");
            g.drawCenteredString(this.font, trimText(btnLabel.getString(), EVOLVE_BTN_W - 4),
                    bx + EVOLVE_BTN_W / 2, by + 1, 0xFFFFE899);
            if (bHover) {
                tooltip = List.of(
                        Component.translatable("gui.tensura_ali_addon.chimera.evolve_predator_title").withStyle(ChatFormatting.GOLD),
                        Component.translatable("gui.tensura_ali_addon.chimera.evolve_predator_desc").withStyle(ChatFormatting.WHITE),
                        Component.translatable("gui.tensura_ali_addon.chimera.evolve_predator_warn").withStyle(ChatFormatting.AQUA)
                );
            }
        }

        int fusY = fusHeaderY + 10;
        int fw = 99;
        int fh = 16;
        int fGapX = 3;
        int fGapY = 3;
        ChimeraFusion[] allFusions = ChimeraFusion.values();
        for (int i = 0; i < allFusions.length; i++) {
            ChimeraFusion fus = allFusions[i];
            int col = i % 3;
            int row = i / 3;
            int fx = x0 + col * (fw + fGapX);
            int fy = fusY + row * (fh + fGapY);

            boolean discovered = ChimeraGenomeClientState.isFusionDiscovered(fus);
            boolean active = activeFusions.contains(fus);
            boolean hovered = isInside(mouseX, mouseY, fx, fy, fw, fh);

            int bg = active ? 0xFF3A1822 : (discovered ? COL_CARD : 0xFF0A111A);
            int br = active ? COL_BORDER_ACTIVE : (discovered ? 0xFF3E5A78 : 0xFF1C2938);
            g.fill(fx, fy, fx + fw, fy + fh, bg);
            drawBorder(g, fx, fy, fw, fh, br);

            if (!discovered) {
                g.drawCenteredString(this.font, "???", fx + fw / 2, fy + 4, 0xFF56687A);
            } else {
                String fname = Component.translatable(fus.getNameKey()).getString();
                g.drawCenteredString(this.font, trimText(fname, fw - 6), fx + fw / 2, fy + 4,
                        active ? 0xFFFFE599 : 0xFFB8CCE0);
            }

            if (hovered) {
                tooltip = buildFusionTooltip(fus, discovered, active, maxFus);
            }
        }

        return tooltip;
    }

    // ==================== Tab 1: 5 Mobility Toggles & 7 R Racial Actives ====================

    private List<Component> renderMobilityAndActiveTab(GuiGraphics g, int stage, int mouseX, int mouseY) {
        List<Component> tooltip = null;
        int leftX = leftPos + MOB_COL_X_OFF;
        int rightX = leftPos + ACT_COL_X_OFF;
        int y0 = topPos + 53;

        // Left column: 5 Permanent Mobility Traits (instant ON/OFF)
        g.drawString(this.font, Component.translatable("gui.tensura_ali_addon.chimera.mobility_header"),
                leftX + 2, y0, 0xFF7BE8C0, false);

        int mY = topPos + MOB_LIST_Y_OFF;
        for (int i = 0; i < MOBILITY_TRAITS.size(); i++) {
            ChimeraTrait trait = MOBILITY_TRAITS.get(i);
            int cy = mY + i * (MOB_CARD_H + MOB_GAP_Y);
            boolean unlocked = ChimeraGenomeClientState.isTraitUnlocked(trait);
            boolean active = ChimeraGenomeClientState.isMobilityActive(trait);
            boolean hovered = isInside(mouseX, mouseY, leftX, cy, MOB_CARD_W, MOB_CARD_H);

            int bg = active ? 0xFF122C27 : (hovered && unlocked ? COL_CARD_HOVER : (unlocked ? COL_CARD : COL_PANEL));
            int br = active ? 0xFF3EC498 : (hovered ? 0xFF5A8BB8 : COL_BORDER_INNER);
            g.fill(leftX, cy, leftX + MOB_CARD_W, cy + MOB_CARD_H, bg);
            drawBorder(g, leftX, cy, MOB_CARD_W, MOB_CARD_H, br);

            g.fill(leftX + 3, cy + 3, leftX + 7, cy + MOB_CARD_H - 3, unlocked ? trait.getAccentColor() : 0xFF344150);

            String name = Component.translatable(trait.getNameKey()).getString();
            g.drawString(this.font, trimText(name, 96), leftX + 10, cy + 9, unlocked ? 0xFFE6F2FC : 0xFF6B7E91, false);

            if (unlocked) {
                int pillX = leftX + MOB_CARD_W - 31;
                int pillBg = active ? 0xFF1A5A42 : 0xFF4A1820;
                g.fill(pillX, cy + 8, pillX + 26, cy + 20, pillBg);
                drawBorder(g, pillX, cy + 8, 26, 12, active ? 0xFF55E0A6 : 0xFFB83D4A);
                g.drawCenteredString(this.font, active ? "ON" : "OFF", pillX + 13, cy + 10,
                        active ? 0xFF9EFFCC : 0xFFFF9EA6);
            } else {
                int cur = ChimeraGenomeClientState.getAbsorptionProgress(trait);
                int req = trait.getRequiredAbsorptions();
                String prog = cur + "/" + req;
                g.drawString(this.font, prog, leftX + MOB_CARD_W - this.font.width(prog) - 5, cy + 6, 0xFF6B7E91, false);
                int barW = MOB_CARD_W - 14;
                g.fill(leftX + 10, cy + MOB_CARD_H - 6, leftX + 10 + barW, cy + MOB_CARD_H - 4, 0xFF1C2938);
                int fillW = Math.min(barW, (int) Math.round(barW * (cur / (double) Math.max(1, req))));
                if (fillW > 0) {
                    g.fill(leftX + 10, cy + MOB_CARD_H - 6, leftX + 10 + fillW, cy + MOB_CARD_H - 4, trait.getAccentColor());
                }
            }

            if (hovered) {
                tooltip = buildTraitTooltip(trait, unlocked, active);
            }
        }

        // Right column: 7 Selectable R Racial Actives
        int cdTicks = ChimeraGenomeClientState.getActiveCooldownRemainingTicks();
        Component activeHeader = cdTicks > 0
                ? Component.translatable("gui.tensura_ali_addon.chimera.actives_header_cd", Math.max(1, (cdTicks + 19) / 20))
                : Component.translatable("gui.tensura_ali_addon.chimera.actives_header");
        g.drawString(this.font, trimText(activeHeader.getString(), ACT_CARD_W), rightX + 2, y0,
                cdTicks > 0 ? 0xFFFFA066 : 0xFFFFD67A, false);

        int aY = topPos + ACT_LIST_Y_OFF;
        ChimeraRacialActive selected = ChimeraGenomeClientState.getSelectedRacialActive();
        ChimeraRacialActive[] allActives = ChimeraRacialActive.values();
        for (int i = 0; i < allActives.length; i++) {
            ChimeraRacialActive act = allActives[i];
            int cy = aY + i * (ACT_CARD_H + ACT_GAP_Y);
            ChimeraTrait reqTrait = act.getRequiredTrait();
            boolean unlocked = reqTrait == null || ChimeraGenomeClientState.isTraitUnlocked(reqTrait);
            boolean isSel = act == selected;
            boolean hovered = isInside(mouseX, mouseY, rightX, cy, ACT_CARD_W, ACT_CARD_H);

            int bg = isSel ? COL_CARD_EQUIPPED : (hovered && unlocked ? COL_CARD_HOVER : (unlocked ? COL_CARD : COL_PANEL));
            int br = isSel ? COL_BORDER_ACTIVE : (hovered ? 0xFF5A8BB8 : COL_BORDER_INNER);
            g.fill(rightX, cy, rightX + ACT_CARD_W, cy + ACT_CARD_H, bg);
            drawBorder(g, rightX, cy, ACT_CARD_W, ACT_CARD_H, br);

            if (isSel) {
                g.blit(ICON_SHIFTING_FLESH, rightX + 3, cy + 3, 0, 0, 14, 14, 14, 14);
            } else {
                g.fill(rightX + 4, cy + 4, rightX + 10, cy + ACT_CARD_H - 4,
                        unlocked ? (reqTrait != null ? reqTrait.getAccentColor() : 0xFFE2D6BC) : 0xFF344150);
            }

            String name = Component.translatable(act.getNameKey()).getString();
            int textX = isSel ? (rightX + 20) : (rightX + 14);
            g.drawString(this.font, trimText(name, isSel ? 98 : 110), textX, cy + 6,
                    isSel ? 0xFFFFE599 : (unlocked ? 0xFFE3EEF8 : 0xFF6B7E91), false);

            if (isSel) {
                g.drawString(this.font, "[R]", rightX + ACT_CARD_W - 20, cy + 6, 0xFFFFD066, false);
            } else if (!unlocked) {
                g.drawString(this.font, "X", rightX + ACT_CARD_W - 11, cy + 6, 0xFF7A444C, false);
            }

            if (hovered) {
                tooltip = buildActiveTooltip(act, stage, unlocked, isSel, cdTicks > 0);
            }
        }

        return tooltip;
    }

    // ==================== Tab 2: Mimicry Manager (Active Temp Skills + Sample Library) ====================

    private List<Component> renderMimicryTab(GuiGraphics g, int stage, int mouseX, int mouseY) {
        List<Component> tooltip = null;
        int x0 = leftPos + 6;
        int y0 = topPos + 53;

        List<ChimeraDataSyncPayload.ActiveMimicEntry> actives = ChimeraGenomeClientState.getActiveMimics();
        int cap = ChimeraGenomeClientState.getMaxSimultaneousMimics();
        g.drawString(this.font,
                Component.translatable("gui.tensura_ali_addon.chimera.mimic.active_header", actives.size(), cap),
                x0 + 2, y0, 0xFFE6A6FF, false);

        Component totalLabel = Component.translatable("gui.tensura_ali_addon.chimera.mimic.total_count",
                ChimeraGenomeClientState.getMimickedSkillsCount());
        g.drawString(this.font, totalLabel,
                leftPos + WIN_W - 8 - this.font.width(totalLabel), y0, 0xFF9BB4CC, false);

        int ay = topPos + MIMIC_ACTIVE_Y_OFF;
        if (actives.isEmpty()) {
            int emptyH = 38;
            g.fill(x0, ay, x0 + MIMIC_ACTIVE_W, ay + emptyH, COL_PANEL);
            drawBorder(g, x0, ay, MIMIC_ACTIVE_W, emptyH, COL_BORDER_INNER);
            g.drawCenteredString(this.font,
                    Component.translatable("gui.tensura_ali_addon.chimera.mimic.empty_active"),
                    x0 + MIMIC_ACTIVE_W / 2, ay + 10, 0xFF7A8FA6);
            g.drawCenteredString(this.font,
                    Component.translatable("gui.tensura_ali_addon.chimera.mimic.empty_hint"),
                    x0 + MIMIC_ACTIVE_W / 2, ay + 21, 0xFF5D748C);
        } else {
            int shown = Math.min(MIMIC_ACTIVE_MAX_VISIBLE, actives.size());
            for (int i = 0; i < shown; i++) {
                ChimeraDataSyncPayload.ActiveMimicEntry entry = actives.get(i);
                int cy = ay + i * (MIMIC_ACTIVE_H + MIMIC_ACTIVE_GAP);
                boolean pinned = entry.pinned();

                int discX = x0 + MIMIC_ACTIVE_W - MIMIC_DISCARD_W - 2;
                int pinX = discX - MIMIC_PIN_W - 3;
                int btnY = cy + 2;
                int btnH = MIMIC_ACTIVE_H - 4;

                boolean pinHover = isInside(mouseX, mouseY, pinX, btnY, MIMIC_PIN_W, btnH);
                boolean discHover = isInside(mouseX, mouseY, discX, btnY, MIMIC_DISCARD_W, btnH);
                boolean cardHover = isInside(mouseX, mouseY, x0, cy, MIMIC_ACTIVE_W, MIMIC_ACTIVE_H);

                g.fill(x0, cy, x0 + MIMIC_ACTIVE_W, cy + MIMIC_ACTIVE_H, pinned ? 0xFF28192C : COL_CARD);
                drawBorder(g, x0, cy, MIMIC_ACTIVE_W, MIMIC_ACTIVE_H, pinned ? COL_BORDER_ACTIVE : 0xFF6B3E8C);
                g.fill(x0 + 2, cy + 2, x0 + 6, cy + MIMIC_ACTIVE_H - 2, pinned ? 0xFFFFD86B : 0xFFD966FF);

                String skillName = resolveSkillDisplayName(entry.skillId());
                g.drawString(this.font, trimText(skillName, 195), x0 + 10, cy + 4,
                        pinned ? 0xFFFFE899 : 0xFFE8F2FC, false);

                String timer = entry.remainingSeconds() + "s";
                g.drawString(this.font, timer, pinX - this.font.width(timer) - 5, cy + 4, 0xFF7BE8F5, false);

                // [PIN] button
                int pinBg = pinned ? (pinHover ? 0xFF6B4C18 : 0xFF4C3510) : (pinHover ? COL_CARD_HOVER : COL_PANEL);
                int pinBr = pinned ? 0xFFFFD86B : (pinHover ? 0xFF7A9CC0 : COL_BORDER_INNER);
                g.fill(pinX, btnY, pinX + MIMIC_PIN_W, btnY + btnH, pinBg);
                drawBorder(g, pinX, btnY, MIMIC_PIN_W, btnH, pinBr);
                g.drawCenteredString(this.font, "PIN", pinX + MIMIC_PIN_W / 2, btnY + 2,
                        pinned ? 0xFFFFE899 : 0xFF8AA2B8);

                // [X] discard button
                int discBg = discHover ? 0xFF6A1A26 : 0xFF3A1219;
                g.fill(discX, btnY, discX + MIMIC_DISCARD_W, btnY + btnH, discBg);
                drawBorder(g, discX, btnY, MIMIC_DISCARD_W, btnH, discHover ? 0xFFFF8088 : 0xFF8A2B36);
                g.drawCenteredString(this.font, "X", discX + MIMIC_DISCARD_W / 2, btnY + 2, 0xFFFFB0B6);

                if (pinHover) {
                    tooltip = List.of(
                            Component.translatable(pinned
                                    ? "gui.tensura_ali_addon.chimera.mimic.unpin_tip"
                                    : "gui.tensura_ali_addon.chimera.mimic.pin_tip").withStyle(ChatFormatting.GOLD),
                            Component.translatable("gui.tensura_ali_addon.chimera.mimic.pin_desc").withStyle(ChatFormatting.GRAY)
                    );
                } else if (discHover) {
                    tooltip = List.of(
                            Component.translatable("gui.tensura_ali_addon.chimera.mimic.discard_tip").withStyle(ChatFormatting.RED)
                    );
                } else if (cardHover) {
                    tooltip = List.of(
                            Component.literal(skillName).withStyle(pinned ? ChatFormatting.GOLD : ChatFormatting.LIGHT_PURPLE),
                            Component.translatable("gui.tensura_ali_addon.chimera.mimic.remaining_tip", entry.remainingSeconds())
                                    .withStyle(ChatFormatting.AQUA)
                    );
                }
            }
        }

        // Bottom section: Scrollable Mimic Sample Library
        int libHeaderY = topPos + MIMIC_LIB_HEADER_Y_OFF;
        List<String> library = ChimeraGenomeClientState.getMimicLibrary();
        int maxLib = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_MIMIC_LIBRARY_MAX_SIZE.get() : 12;
        g.drawString(this.font,
                Component.translatable("gui.tensura_ali_addon.chimera.mimic.library_header", library.size(), maxLib),
                x0 + 2, libHeaderY, 0xFFD9B26F, false);

        long mpCost = computeClientRemanifestCost();
        Component costLabel = Component.translatable("gui.tensura_ali_addon.chimera.mimic.cost_label", mpCost);
        g.drawString(this.font, costLabel,
                leftPos + WIN_W - 8 - this.font.width(costLabel), libHeaderY, 0xFF7BE8F5, false);

        int libY = topPos + MIMIC_LIB_Y_OFF;
        if (library.isEmpty()) {
            int emptyH = 38;
            g.fill(x0, libY, x0 + MIMIC_ACTIVE_W, libY + emptyH, COL_PANEL);
            drawBorder(g, x0, libY, MIMIC_ACTIVE_W, emptyH, COL_BORDER_INNER);
            g.drawCenteredString(this.font,
                    Component.translatable("gui.tensura_ali_addon.chimera.mimic.empty_library"),
                    x0 + MIMIC_ACTIVE_W / 2, libY + 15, 0xFF7A8FA6);
            return tooltip;
        }

        int totalRows = getTotalMimicLibRows();
        int maxScroll = getMaxMimicLibScrollRow();
        mimicLibScrollRow = Math.max(0, Math.min(maxScroll, mimicLibScrollRow));
        int startIndex = mimicLibScrollRow * 2;
        int endIndex = Math.min(library.size(), startIndex + MIMIC_LIB_VISIBLE_ROWS * 2);

        for (int i = startIndex; i < endIndex; i++) {
            String skillId = library.get(i);
            int rel = i - startIndex;
            int col = rel % 2;
            int row = rel / 2;
            int cx = x0 + col * (MIMIC_LIB_CARD_W + TRAIT_GAP_X);
            int cy = libY + row * (MIMIC_LIB_CARD_H + TRAIT_GAP_Y);

            boolean active = ChimeraGenomeClientState.isSkillActivelyMimicked(skillId);
            int delX = cx + MIMIC_LIB_CARD_W - MIMIC_LIB_DEL_W - 2;
            int delY = cy + 2;
            int delH = MIMIC_LIB_CARD_H - 4;
            boolean delHover = isInside(mouseX, mouseY, delX, delY, MIMIC_LIB_DEL_W, delH);
            boolean cardHover = isInside(mouseX, mouseY, cx, cy, MIMIC_LIB_CARD_W, MIMIC_LIB_CARD_H);

            int bg = active ? 0xFF28192C : (cardHover && !delHover ? COL_CARD_HOVER : COL_CARD);
            int br = active ? COL_BORDER_ACTIVE : (cardHover ? 0xFF8C5AD6 : COL_BORDER_INNER);
            g.fill(cx, cy, cx + MIMIC_LIB_CARD_W, cy + MIMIC_LIB_CARD_H, bg);
            drawBorder(g, cx, cy, MIMIC_LIB_CARD_W, MIMIC_LIB_CARD_H, br);

            g.fill(cx + 3, cy + 3, cx + 7, cy + MIMIC_LIB_CARD_H - 3, active ? 0xFF7BE8A6 : 0xFFD966FF);

            String name = resolveSkillDisplayName(skillId);
            g.drawString(this.font, trimText(name, 98), cx + 10, cy + 5,
                    active ? 0xFFFFE6B8 : 0xFFE3EEF8, false);

            if (active) {
                g.drawString(this.font, "ON", delX - 15, cy + 5, 0xFF7BE8A6, false);
            } else {
                g.drawString(this.font, "+", delX - 9, cy + 5, 0xFF5CF2FF, false);
            }

            // Tiny [x] remove sample button
            g.fill(delX, delY, delX + MIMIC_LIB_DEL_W, delY + delH, delHover ? 0xFF6A1A26 : 0xFF1A2230);
            drawBorder(g, delX, delY, MIMIC_LIB_DEL_W, delH, delHover ? 0xFFFF8088 : 0xFF334254);
            g.drawCenteredString(this.font, "x", delX + MIMIC_LIB_DEL_W / 2, delY + 2,
                    delHover ? 0xFFFFB0B6 : 0xFF7A8FA6);

            if (delHover) {
                tooltip = List.of(
                        Component.translatable("gui.tensura_ali_addon.chimera.mimic.remove_sample_tip").withStyle(ChatFormatting.RED)
                );
            } else if (cardHover) {
                List<Component> lines = new ArrayList<>();
                lines.add(Component.literal(name).withStyle(active ? ChatFormatting.GOLD : ChatFormatting.AQUA));
                if (ChimeraGenomeClientState.getCombatLockRemainingTicks() > 0) {
                    int sec = Math.max(1, (ChimeraGenomeClientState.getCombatLockRemainingTicks() + 19) / 20);
                    lines.add(Component.translatable("gui.tensura_ali_addon.chimera.tooltip.combat_locked", sec)
                            .withStyle(ChatFormatting.RED));
                } else {
                    lines.add(Component.translatable(active
                                    ? "gui.tensura_ali_addon.chimera.mimic.click_refresh"
                                    : "gui.tensura_ali_addon.chimera.mimic.click_remanifest", mpCost)
                            .withStyle(ChatFormatting.GREEN));
                }
                tooltip = lines;
            }
        }

        if (maxScroll > 0) {
            int trackX = leftPos + WIN_W - 10;
            int trackH = MIMIC_LIB_VISIBLE_ROWS * (MIMIC_LIB_CARD_H + TRAIT_GAP_Y) - TRAIT_GAP_Y;
            g.fill(trackX, libY, trackX + 4, libY + trackH, 0xFF0A1420);
            drawBorder(g, trackX, libY, 4, trackH, 0xFF22364C);
            int thumbH = Math.max(16, (trackH * MIMIC_LIB_VISIBLE_ROWS) / Math.max(1, totalRows));
            int thumbY = libY + (int) Math.round((trackH - thumbH) * (mimicLibScrollRow / (double) maxScroll));
            g.fill(trackX + 1, thumbY + 1, trackX + 3, thumbY + thumbH - 1, 0xFFD966FF);
        }

        return tooltip;
    }

    private long computeClientRemanifestCost() {
        Minecraft mc = Minecraft.getInstance();
        double maxMp = mc.player != null ? Math.max(0.0D, mc.player.getAttributeValue(TensuraAttributes.MAX_MAGICULE)) : 0.0D;
        double ratio = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_MIMIC_REMANIFEST_MP_RATIO.get() : 0.15D;
        return (long) Math.ceil(ChimeraData.computeMimicRemanifestMpCost(
                maxMp, ChimeraGenomeClientState.hasChimericPredator(), ratio, 150.0D));
    }

    private static String resolveSkillDisplayName(String skillId) {
        if (skillId == null || skillId.isBlank()) {
            return "Unknown";
        }
        ResourceLocation rl = ResourceLocation.tryParse(skillId);
        if (rl != null) {
            ManasSkill skill = SkillAPI.getSkillRegistry().get(rl);
            if (skill != null && skill.getName() != null) {
                return skill.getName().getString();
            }
            return rl.getPath().replace('_', ' ');
        }
        return skillId;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int delta = scrollY < 0 ? 1 : (scrollY > 0 ? -1 : 0);
        if (delta != 0) {
            if (activeTab == 0 && getMaxGenomeScrollRow() > 0) {
                int next = Math.max(0, Math.min(getMaxGenomeScrollRow(), genomeScrollRow + delta));
                if (next != genomeScrollRow) {
                    genomeScrollRow = next;
                    return true;
                }
            } else if (activeTab == 2 && getMaxMimicLibScrollRow() > 0) {
                int next = Math.max(0, Math.min(getMaxMimicLibScrollRow(), mimicLibScrollRow + delta));
                if (next != mimicLibScrollRow) {
                    mimicLibScrollRow = next;
                    return true;
                }
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        int mx = (int) mouseX;
        int my = (int) mouseY;

        if (PatchouliCompat.isPatchouliLoaded() && isInside(mx, my, leftPos + WIN_W + 3, topPos + 6, GUIDE_BTN_SIZE, GUIDE_BTN_SIZE)) {
            playClick();
            if (!PatchouliCompat.openGuideBookCategoryClient(PatchouliCompat.CHIMERA_CATEGORY_ID, PatchouliCompat.CHIMERA_FIRST_ENTRY)) {
                LocalPlayer p = Minecraft.getInstance().player;
                if (p != null && p.connection != null) {
                    this.onClose();
                    p.connection.sendCommand("aliran guide");
                }
            }
            return true;
        }

        // Header 3D Visual toggle button
        int headerX = leftPos + 6;
        int headerY = topPos + 6;
        int headerW = WIN_W - 12;
        int badgeW = getCombatBadgeWidth();
        int badgeX = headerX + headerW - badgeW - 4;
        int visX = badgeX - VISUAL_BTN_W - 3;
        int visY = headerY + 5;
        if (isInside(mx, my, visX, visY, VISUAL_BTN_W, VISUAL_BTN_H)) {
            ModNetwork.sendChimeraAction(ChimeraActionPayload.toggleOrnament());
            playClick();
            return true;
        }

        // Tab switching (3 tabs)
        int ty = topPos + 33;
        int t0x = leftPos + 6;
        int t1x = t0x + TAB_W + TAB_GAP;
        int t2x = t1x + TAB_W + TAB_GAP;
        if (isInside(mx, my, t0x, ty, TAB_W, TAB_H)) {
            if (activeTab != 0) {
                activeTab = 0;
                playClick();
            }
            return true;
        }
        if (isInside(mx, my, t1x, ty, TAB_W, TAB_H)) {
            if (activeTab != 1) {
                activeTab = 1;
                playClick();
            }
            return true;
        }
        if (isInside(mx, my, t2x, ty, TAB_W, TAB_H)) {
            if (activeTab != 2) {
                activeTab = 2;
                playClick();
            }
            return true;
        }

        if (activeTab == 0) {
            // 1) Click an occupied Active Genome Slot box to unequip it directly
            List<String> equipped = ChimeraGenomeClientState.getEquippedGenome();
            int boxCount = Math.max(5, equipped.size());
            int totalSlotsW = 302;
            int dynSlotW = (totalSlotsW - (boxCount - 1) * SLOT_GAP) / boxCount;
            int slotsStartX = leftPos + (WIN_W - (boxCount * dynSlotW + (boxCount - 1) * SLOT_GAP)) / 2;
            int slotY = topPos + SLOTS_Y_OFF;
            for (int i = 0; i < equipped.size(); i++) {
                int sx = slotsStartX + i * (dynSlotW + SLOT_GAP);
                if (isInside(mx, my, sx, slotY, dynSlotW, SLOT_H)) {
                    ChimeraTrait slotted = ChimeraTrait.fromId(equipped.get(i));
                    if (slotted != null) {
                        ModNetwork.sendChimeraAction(ChimeraActionPayload.toggleGenomeSlot(slotted.getId()));
                        playClick();
                    }
                    return true;
                }
            }

            // 2) Click any visible unlocked Genome Trait card to equip / unequip
            int x0 = leftPos + 6;
            int gridY = topPos + TRAIT_GRID_Y_OFF;
            int startIndex = genomeScrollRow * 2;
            int endIndex = Math.min(GENOME_TRAITS.size(), startIndex + TRAIT_VISIBLE_ROWS * 2);
            for (int i = startIndex; i < endIndex; i++) {
                ChimeraTrait trait = GENOME_TRAITS.get(i);
                int rel = i - startIndex;
                int cx = x0 + (rel % 2) * (TRAIT_CARD_W + TRAIT_GAP_X);
                int cy = gridY + (rel / 2) * (TRAIT_CARD_H + TRAIT_GAP_Y);
                if (isInside(mx, my, cx, cy, TRAIT_CARD_W, TRAIT_CARD_H)) {
                    if (ChimeraGenomeClientState.isTraitUnlocked(trait)) {
                        ModNetwork.sendChimeraAction(ChimeraActionPayload.toggleGenomeSlot(trait.getId()));
                        playClick();
                    }
                    return true;
                }
            }

            // 3) Click optional "Evolve Chimeric Predator" button when eligible
            if (ChimeraGenomeClientState.canConvertChimericPredator()) {
                int fusHeaderY = gridY + TRAIT_VISIBLE_ROWS * (TRAIT_CARD_H + TRAIT_GAP_Y) + 2;
                int bx = leftPos + WIN_W - 6 - EVOLVE_BTN_W;
                int by = fusHeaderY - 1;
                if (isInside(mx, my, bx, by, EVOLVE_BTN_W, EVOLVE_BTN_H)) {
                    ModNetwork.sendChimeraAction(ChimeraActionPayload.evolveChimericPredator());
                    playClick();
                    return true;
                }
            }
        } else if (activeTab == 1) {
            int leftX = leftPos + MOB_COL_X_OFF;
            int rightX = leftPos + ACT_COL_X_OFF;

            // Mobility toggles
            int mY = topPos + MOB_LIST_Y_OFF;
            for (int i = 0; i < MOBILITY_TRAITS.size(); i++) {
                ChimeraTrait trait = MOBILITY_TRAITS.get(i);
                int cy = mY + i * (MOB_CARD_H + MOB_GAP_Y);
                if (isInside(mx, my, leftX, cy, MOB_CARD_W, MOB_CARD_H)) {
                    if (ChimeraGenomeClientState.isTraitUnlocked(trait)) {
                        ModNetwork.sendChimeraAction(ChimeraActionPayload.toggleMobility(trait.getId()));
                        playClick();
                    }
                    return true;
                }
            }

            // R Active selector
            int aY = topPos + ACT_LIST_Y_OFF;
            ChimeraRacialActive[] allActives = ChimeraRacialActive.values();
            for (int i = 0; i < allActives.length; i++) {
                ChimeraRacialActive act = allActives[i];
                int cy = aY + i * (ACT_CARD_H + ACT_GAP_Y);
                if (isInside(mx, my, rightX, cy, ACT_CARD_W, ACT_CARD_H)) {
                    ChimeraTrait req = act.getRequiredTrait();
                    boolean unlocked = req == null || ChimeraGenomeClientState.isTraitUnlocked(req);
                    if (unlocked && act != ChimeraGenomeClientState.getSelectedRacialActive()) {
                        ModNetwork.sendChimeraAction(ChimeraActionPayload.selectRacialActive(act.getId()));
                        playClick();
                    }
                    return true;
                }
            }
        } else {
            // Tab 2: Mimicry Manager clicks
            int x0 = leftPos + 6;
            List<ChimeraDataSyncPayload.ActiveMimicEntry> actives = ChimeraGenomeClientState.getActiveMimics();
            int ay = topPos + MIMIC_ACTIVE_Y_OFF;
            int shown = Math.min(MIMIC_ACTIVE_MAX_VISIBLE, actives.size());
            for (int i = 0; i < shown; i++) {
                ChimeraDataSyncPayload.ActiveMimicEntry entry = actives.get(i);
                int cy = ay + i * (MIMIC_ACTIVE_H + MIMIC_ACTIVE_GAP);
                int discX = x0 + MIMIC_ACTIVE_W - MIMIC_DISCARD_W - 2;
                int pinX = discX - MIMIC_PIN_W - 3;
                int btnY = cy + 2;
                int btnH = MIMIC_ACTIVE_H - 4;
                if (isInside(mx, my, pinX, btnY, MIMIC_PIN_W, btnH)) {
                    ModNetwork.sendChimeraAction(ChimeraActionPayload.toggleMimicPin(entry.skillId()));
                    playClick();
                    return true;
                }
                if (isInside(mx, my, discX, btnY, MIMIC_DISCARD_W, btnH)) {
                    ModNetwork.sendChimeraAction(ChimeraActionPayload.discardActiveMimic(entry.skillId()));
                    playClick();
                    return true;
                }
            }

            List<String> library = ChimeraGenomeClientState.getMimicLibrary();
            int libY = topPos + MIMIC_LIB_Y_OFF;
            int startIndex = mimicLibScrollRow * 2;
            int endIndex = Math.min(library.size(), startIndex + MIMIC_LIB_VISIBLE_ROWS * 2);
            for (int i = startIndex; i < endIndex; i++) {
                String skillId = library.get(i);
                int rel = i - startIndex;
                int cx = x0 + (rel % 2) * (MIMIC_LIB_CARD_W + TRAIT_GAP_X);
                int cy = libY + (rel / 2) * (MIMIC_LIB_CARD_H + TRAIT_GAP_Y);
                if (isInside(mx, my, cx, cy, MIMIC_LIB_CARD_W, MIMIC_LIB_CARD_H)) {
                    int delX = cx + MIMIC_LIB_CARD_W - MIMIC_LIB_DEL_W - 2;
                    int delY = cy + 2;
                    int delH = MIMIC_LIB_CARD_H - 4;
                    if (isInside(mx, my, delX, delY, MIMIC_LIB_DEL_W, delH)) {
                        ModNetwork.sendChimeraAction(ChimeraActionPayload.removeMimicSample(skillId));
                    } else {
                        ModNetwork.sendChimeraAction(ChimeraActionPayload.remanifestMimicSample(skillId));
                    }
                    playClick();
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    // ==================== Tooltip Builders ====================

    private List<Component> buildTraitTooltip(ChimeraTrait trait, boolean unlocked, boolean activeOrEquipped) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(trait.getNameKey())
                .withStyle(activeOrEquipped ? ChatFormatting.GOLD : (unlocked ? ChatFormatting.AQUA : ChatFormatting.GRAY)));
        lines.add(Component.translatable(trait.getDescKey()).withStyle(ChatFormatting.WHITE));
        if (!unlocked) {
            lines.add(Component.translatable("gui.tensura_ali_addon.chimera.tooltip.progress",
                    ChimeraGenomeClientState.getAbsorptionProgress(trait), trait.getRequiredAbsorptions())
                    .withStyle(ChatFormatting.YELLOW));
        } else if (trait.isGenome()) {
            if (ChimeraGenomeClientState.getCombatLockRemainingTicks() > 0) {
                int sec = Math.max(1, (ChimeraGenomeClientState.getCombatLockRemainingTicks() + 19) / 20);
                lines.add(Component.translatable("gui.tensura_ali_addon.chimera.tooltip.combat_locked", sec)
                        .withStyle(ChatFormatting.RED));
            } else {
                lines.add(Component.translatable(activeOrEquipped
                                ? "gui.tensura_ali_addon.chimera.tooltip.click_unequip"
                                : "gui.tensura_ali_addon.chimera.tooltip.click_equip")
                        .withStyle(ChatFormatting.GREEN));
            }
        } else {
            lines.add(Component.translatable("gui.tensura_ali_addon.chimera.tooltip.click_toggle")
                    .withStyle(ChatFormatting.GREEN));
        }
        return lines;
    }

    private List<Component> buildFusionTooltip(ChimeraFusion fus, boolean discovered, boolean active, int maxFusions) {
        List<Component> lines = new ArrayList<>();
        if (!discovered) {
            lines.add(Component.literal("???").withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("gui.tensura_ali_addon.chimera.tooltip.fusion_undiscovered")
                    .withStyle(ChatFormatting.DARK_GRAY));
            return lines;
        }
        lines.add(Component.translatable(fus.getNameKey())
                .withStyle(active ? ChatFormatting.GOLD : ChatFormatting.LIGHT_PURPLE));
        lines.add(Component.translatable(fus.getDescKey()).withStyle(ChatFormatting.WHITE));
        lines.add(formatFusionIngredient(fus.getFirst()));
        lines.add(formatFusionIngredient(fus.getSecond()));
        if (maxFusions <= 0) {
            lines.add(Component.translatable("gui.tensura_ali_addon.chimera.tooltip.fusion_stage_req")
                    .withStyle(ChatFormatting.RED));
        } else if (active) {
            lines.add(Component.translatable("gui.tensura_ali_addon.chimera.tooltip.fusion_active")
                    .withStyle(ChatFormatting.GREEN));
        }
        return lines;
    }

    private Component formatFusionIngredient(ChimeraTrait trait) {
        boolean eq = ChimeraGenomeClientState.isGenomeEquipped(trait);
        boolean unl = ChimeraGenomeClientState.isTraitUnlocked(trait);
        ChatFormatting fmt = eq ? ChatFormatting.GREEN : (unl ? ChatFormatting.AQUA : ChatFormatting.RED);
        String prefix = eq ? "[+] " : (unl ? "[o] " : "[x] ");
        return Component.literal(prefix).append(Component.translatable(trait.getNameKey())).withStyle(fmt);
    }

    private List<Component> buildActiveTooltip(ChimeraRacialActive act, int stage, boolean unlocked, boolean selected, boolean onCooldown) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(act.getNameKey())
                .withStyle(selected ? ChatFormatting.GOLD : (unlocked ? ChatFormatting.AQUA : ChatFormatting.GRAY)));
        lines.add(Component.translatable(act.getDescKey()).withStyle(ChatFormatting.WHITE));
        int mpCost = (int) Math.round(act.getBaseMpCost() * (1.0D + (stage - 1) * 0.25D));
        lines.add(Component.translatable("gui.tensura_ali_addon.chimera.tooltip.active_stats",
                mpCost, act.getCooldownSeconds()).withStyle(ChatFormatting.GRAY));
        if (!unlocked && act.getRequiredTrait() != null) {
            lines.add(Component.translatable("gui.tensura_ali_addon.chimera.tooltip.active_req",
                    Component.translatable(act.getRequiredTrait().getNameKey())).withStyle(ChatFormatting.RED));
        } else if (selected) {
            lines.add(Component.translatable("gui.tensura_ali_addon.chimera.tooltip.active_selected")
                    .withStyle(ChatFormatting.GOLD));
        } else if (onCooldown) {
            lines.add(Component.translatable("gui.tensura_ali_addon.chimera.tooltip.active_wait_cd")
                    .withStyle(ChatFormatting.RED));
        } else {
            lines.add(Component.translatable("gui.tensura_ali_addon.chimera.tooltip.click_select_active")
                    .withStyle(ChatFormatting.GREEN));
        }
        return lines;
    }

    // ==================== Utilities ====================

    private void playClick() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    private String trimText(String text, int maxPx) {
        if (this.font.width(text) <= maxPx) {
            return text;
        }
        return this.font.plainSubstrByWidth(text, Math.max(4, maxPx - 6)) + "..";
    }

    private static boolean isInside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void drawBorder(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }
}
