package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.compat.CuriosCompat;
import com.ali.tensuraaliaddon.compat.PatchouliCompat;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.gateway.GatewayAdvancementLockManager;
import com.ali.tensuraaliaddon.gateway.GatewayCompletionTracker;
import com.ali.tensuraaliaddon.race.ResistCountEvolutionRequirement;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import com.ali.tensuraaliaddon.race.astral.AstralRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraTrait;
import com.ali.tensuraaliaddon.race.construct.ConstructRaceHandler;
import com.ali.tensuraaliaddon.race.shadowborn.ShadowbornRaceHandler;
import com.ali.tensuraaliaddon.registry.ModItems;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.ali.tensuraaliaddon.relic.RelicBitmasks;
import com.ali.tensuraaliaddon.skill.artifice.ArtificeEvolutionHelper;
import com.ali.tensuraaliaddon.skill.possession.PossessionEvolutionHelper;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.registry.skill.ExtraSkills;
import io.github.manasmods.tensura.registry.skill.IntrinsicSkills;
import io.github.manasmods.tensura.registry.skill.ResistanceSkills;
import io.github.manasmods.tensura.registry.skill.UniqueSkills;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Custom 2-tab Progress GUI modeled directly on Tensura: Reincarnated's gunmetal & abyssal-navy windows.
 * Tab 0: Race & Skill Lines (clickable rows open a live /aliran progress style checklist of met/unmet requirements).
 * Tab 1: Gateways & Relics (scrollable gateway checklist with live lock tooltips + 3x3 animated relic showcase).
 */
public class AliranProgressScreen extends Screen {
    public static final ResourceLocation GUI_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/gui/progress_gui.png");

    private static final int WIN_W = 244;
    private static final int WIN_H = 188;
    private static final int GUIDE_BTN_SIZE = 24;
    private static final int TAB_W = 108;
    private static final int TAB_H = 18;
    private static final int VISIBLE_GATEWAY_ROWS = 9;
    private static final int VISIBLE_DETAIL_ROWS = 8;

    private static final int DETAIL_NONE = -1;
    private static final int DETAIL_ADAPTATION = 0;
    private static final int DETAIL_POSSESSION = 1;
    private static final int DETAIL_COMMAND = 2;
    private static final int DETAIL_SHADOW = 3;
    private static final int DETAIL_ARTIFICE = 4;
    private static final int DETAIL_RACE = 5;

    private static final Component TAB_RACE_SKILLS = Component.translatable("gui.tensura_ali_addon.tab.race_skills");
    private static final Component TAB_GATEWAYS_RELICS = Component.translatable("gui.tensura_ali_addon.tab.gateways_relics");
    private static final Component BACK_LABEL = Component.translatable("gui.tensura_ali_addon.back");
    private static final Component GENOME_LABEL = Component.translatable("gui.tensura_ali_addon.open_genome");

    private static final ResourceLocation ICON_ADAPT_PULSE = tex("textures/skill/intrinsic/adaptive_pulse.png");
    private static final ResourceLocation ICON_ADAPT_UNIQUE = tex("textures/skill/unique/adaptive_resistance.png");
    private static final ResourceLocation ICON_ADAPT_ULT = tex("textures/skill/ultimate/lord_of_adaptation.png");
    private static final ResourceLocation ICON_POSSESS_UNIQUE = tex("textures/skill/unique/usurping_possession.png");
    private static final ResourceLocation ICON_POSSESS_ULT = tex("textures/skill/ultimate/lord_of_possession.png");
    private static final ResourceLocation ICON_COMMAND_ULT = tex("textures/skill/ultimate/lord_of_command.png");
    private static final ResourceLocation ICON_UMBRAL_DOMAIN = tex("textures/skill/intrinsic/umbral_domain.png");
    private static final ResourceLocation ICON_SHADOW_UNIQUE = tex("textures/skill/unique/shadow_sovereign.png");
    private static final ResourceLocation ICON_SHADOW_ULT = tex("textures/skill/ultimate/lord_of_shadows.png");
    private static final ResourceLocation ICON_CORE_OVERLOAD = tex("textures/skill/intrinsic/core_overload.png");
    private static final ResourceLocation ICON_ARTIFICE_ULT = tex("textures/skill/ultimate/lord_of_artifice.png");
    private static final ResourceLocation ICON_CELESTIAL_SEAL = tex("textures/skill/intrinsic/celestial_seal.png");
    private static final ResourceLocation ICON_CHIMERA_SYNTHESIS = tex("textures/skill/intrinsic/chimeric_synthesis.png");

    private int activeTab;
    private int leftPos;
    private int topPos;
    private int gatewayScrollOffset = 0;
    private int selectedDetail = DETAIL_NONE;
    private int detailScrollOffset = 0;

    // View-model snapshots refreshed in init(), on tab/detail switch, and every 10 ticks in tick()
    private int refreshCooldownTicks = 0;
    private int cachedCustomStage = 0;
    private int cachedResistCount = 0;
    private int cachedNullCount = 0;
    private List<SkillLineRow> cachedSkillLines = List.of();
    private DetailViewData cachedDetailView = null;
    private int cachedEquippedMask = 0;
    private int cachedInventoryMask = 0;
    private List<GatewayRowSnapshot> cachedGatewayRows = List.of();
    private int cachedCompletedGateways = 0;
    private ItemStack[] cachedRelicStacks;
    private ItemStack cachedGuideBookStack = ItemStack.EMPTY;

    private record GatewayRowSnapshot(
            String id,
            boolean done,
            boolean locked,
            GatewayAdvancementLockManager.LockDecision decision
    ) {
    }

    private record SkillLineRow(
            int detailId,
            ResourceLocation icon,
            Component title,
            String tierLabel,
            int tierColor,
            float masteryRatio,
            String rightLabel,
            List<Component> tooltip
    ) {
    }

    private record RequirementEntry(boolean met, Component text) {
    }

    private record DetailViewData(
            ResourceLocation icon,
            Component headerTitle,
            Component goalSubtitle,
            List<RequirementEntry> entries
    ) {
    }

    public AliranProgressScreen(int initialTab) {
        super(Component.translatable("gui.tensura_ali_addon.progress.title"));
        this.activeTab = (initialTab == 1) ? 1 : 0;
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = (this.width - WIN_W) / 2;
        this.topPos = (this.height - WIN_H) / 2 + 6;
        if (this.cachedRelicStacks == null) {
            this.cachedRelicStacks = new ItemStack[]{
                    new ItemStack(ModItems.ADAPTATION_CHARM.get()),
                    new ItemStack(ModItems.USURPER_SEAL.get()),
                    new ItemStack(ModItems.SOVEREIGN_INSIGNIA.get()),
                    new ItemStack(ModItems.CONDENSED_MAGICULE_CORE.get()),
                    new ItemStack(ModItems.UMBRAL_CLOAK.get()),
                    new ItemStack(ModItems.ARTIFICE_GAUNTLETS.get()),
                    new ItemStack(ModItems.ECLIPSE_RELIQUARY.get()),
                    new ItemStack(ModItems.SOVEREIGN_FORGE_RELIQUARY.get()),
                    new ItemStack(ModItems.GATEWAY_SOVEREIGN_CROWN.get())
            };
        }
        if (this.cachedGuideBookStack.isEmpty() && PatchouliCompat.isPatchouliLoaded()) {
            ItemStack book = PatchouliCompat.createGuideBookStack();
            this.cachedGuideBookStack = book.isEmpty() ? new ItemStack(Items.BOOK) : book;
        }
        refreshSnapshot();
    }

    @Override
    public void tick() {
        super.tick();
        if (++refreshCooldownTicks >= 10) {
            refreshCooldownTicks = 0;
            refreshSnapshot();
        }
    }

    private void refreshSnapshot() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (activeTab == 0) {
            cachedCustomStage = getCustomRaceStage(player);
            cachedResistCount = ResistCountEvolutionRequirement.countUnlocked(player, false);
            cachedNullCount = ResistCountEvolutionRequirement.countUnlocked(player, true);
            if (selectedDetail != DETAIL_NONE) {
                cachedDetailView = buildDetailView(player, selectedDetail);
            } else {
                cachedDetailView = null;
                cachedSkillLines = buildSkillLines(player);
            }
        } else {
            cachedEquippedMask = CuriosCompat.scanEquippedRelicMask(player);
            int invMask = 0;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (!stack.isEmpty()) {
                    invMask |= CuriosCompat.relicBitFor(stack.getItem());
                }
            }
            cachedInventoryMask = invMask;

            List<String> allGateways = GatewayCompletionTracker.getActiveGatewayIds();
            Set<String> completed = GatewayProgressClientState.getCompletedGateways();
            boolean lockEnabled = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.GATEWAY_ADVANCEMENT_LOCK_ENABLED.get();
            List<GatewayRowSnapshot> rows = new ArrayList<>(allGateways.size());
            int doneCount = 0;
            for (String gwId : allGateways) {
                boolean isDone = completed.contains(gwId);
                if (isDone) {
                    doneCount++;
                }
                ResourceLocation gwRl = ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, gwId);
                GatewayAdvancementLockManager.LockDecision decision = GatewayAdvancementLockManager.evaluateAccess(
                        lockEnabled,
                        gwRl.toString(),
                        GatewayProgressClientState::hasCompletedAdvancement,
                        GatewayProgressClientState::hasCompletedGateway
                );
                rows.add(new GatewayRowSnapshot(gwId, isDone, !isDone && !decision.allowed(), decision));
            }
            cachedGatewayRows = rows;
            cachedCompletedGateways = doneCount;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && activeTab == 0 && selectedDetail != DETAIL_NONE) {
            selectedDetail = DETAIL_NONE;
            detailScrollOffset = 0;
            refreshSnapshot();
            return true;
        }
        if (TensuraAliAddonClient.OPEN_PROGRESS_GUI_KEY != null
                && TensuraAliAddonClient.OPEN_PROGRESS_GUI_KEY.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (PatchouliCompat.isPatchouliLoaded()) {
                int gx = leftPos + WIN_W + 3;
                int gy = topPos + 6;
                if (mouseX >= gx && mouseX <= gx + GUIDE_BTN_SIZE && mouseY >= gy && mouseY <= gy + GUIDE_BTN_SIZE) {
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    if (!PatchouliCompat.openGuideBookEntryClient(PatchouliCompat.OVERVIEW_WELCOME_ENTRY, 0)) {
                        LocalPlayer p = Minecraft.getInstance().player;
                        if (p != null && p.connection != null) {
                            this.onClose();
                            p.connection.sendCommand("aliran guide");
                        }
                    }
                    return true;
                }
            }

            int tabY = topPos - TAB_H + 2;
            int tab0X = leftPos + 8;
            int tab1X = tab0X + TAB_W + 6;
            if (mouseY >= tabY && mouseY <= tabY + TAB_H) {
                if (mouseX >= tab0X && mouseX <= tab0X + TAB_W) {
                    activeTab = 0;
                    selectedDetail = DETAIL_NONE;
                    detailScrollOffset = 0;
                    refreshSnapshot();
                    return true;
                }
                if (mouseX >= tab1X && mouseX <= tab1X + TAB_W) {
                    activeTab = 1;
                    refreshSnapshot();
                    return true;
                }
            }

            if (activeTab == 0) {
                int contentX = leftPos + 10;
                int contentY = topPos + 33;
                int contentW = WIN_W - 20;

                if (selectedDetail != DETAIL_NONE) {
                    // Back button in top-right of detail header card
                    int backW = 46;
                    int backX = contentX + contentW - backW - 4;
                    int backY = contentY + 4;
                    if (mouseX >= backX && mouseX <= backX + backW && mouseY >= backY && mouseY <= backY + 14) {
                        selectedDetail = DETAIL_NONE;
                        detailScrollOffset = 0;
                        refreshSnapshot();
                        return true;
                    }
                    LocalPlayer player = Minecraft.getInstance().player;
                    if (selectedDetail == DETAIL_RACE && player != null && ChimeraRaceHandler.isChimeraRace(player)) {
                        int genW = 50;
                        int genX = backX - genW - 4;
                        if (mouseX >= genX && mouseX <= genX + genW && mouseY >= backY && mouseY <= backY + 14) {
                            Minecraft.getInstance().setScreen(new ChimeraGenomeScreen());
                            return true;
                        }
                    }
                } else {
                    LocalPlayer player = Minecraft.getInstance().player;
                    // Quick-access [Genome] button on the Chimera Race Card
                    if (player != null && ChimeraRaceHandler.isChimeraRace(player)) {
                        int genW = 50;
                        int genX = contentX + contentW - genW - 5;
                        int genY = contentY + 21;
                        if (mouseX >= genX && mouseX <= genX + genW && mouseY >= genY && mouseY <= genY + 12) {
                            Minecraft.getInstance().setScreen(new ChimeraGenomeScreen());
                            return true;
                        }
                    }
                    // Clickable Race Card when player is one of our 5 custom starter races
                    if (player != null && cachedCustomStage > 0
                            && mouseX >= contentX && mouseX <= contentX + contentW
                            && mouseY >= contentY && mouseY <= contentY + 36) {
                        selectedDetail = DETAIL_RACE;
                        detailScrollOffset = 0;
                        refreshSnapshot();
                        return true;
                    }

                    // Clickable 5 Skill Line rows
                    int rowY = contentY + 41;
                    for (int i = 0; i < 5; i++) {
                        if (mouseX >= contentX && mouseX <= contentX + contentW
                                && mouseY >= rowY && mouseY <= rowY + 19) {
                            selectedDetail = i;
                            detailScrollOffset = 0;
                            refreshSnapshot();
                            return true;
                        }
                        rowY += 21;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (activeTab == 1) {
            int total = GatewayCompletionTracker.getActiveGatewayIds().size();
            int maxScroll = Math.max(0, total - VISIBLE_GATEWAY_ROWS);
            if (scrollY < 0 && gatewayScrollOffset < maxScroll) {
                gatewayScrollOffset++;
                return true;
            } else if (scrollY > 0 && gatewayScrollOffset > 0) {
                gatewayScrollOffset--;
                return true;
            }
        } else if (activeTab == 0 && selectedDetail != DETAIL_NONE && cachedDetailView != null) {
            int maxScroll = Math.max(0, cachedDetailView.entries().size() - VISIBLE_DETAIL_ROWS);
            if (scrollY < 0 && detailScrollOffset < maxScroll) {
                detailScrollOffset++;
                return true;
            } else if (scrollY > 0 && detailScrollOffset > 0) {
                detailScrollOffset--;
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // In MC 1.21.1, super.render() invokes renderBackground() (menu blur + dark veil) first;
        // call it before drawing our window so the blur stays cleanly behind the GUI.
        super.render(g, mouseX, mouseY, partialTick);

        // 1) Draw top 2 tabs (Tensura style)
        drawTab(g, 0, leftPos + 8, topPos - TAB_H + 2, TAB_RACE_SKILLS);
        drawTab(g, 1, leftPos + 8 + TAB_W + 6, topPos - TAB_H + 2, TAB_GATEWAYS_RELICS);

        // 2) Draw main Tensura gunmetal + abyssal navy frame (244 x 188)
        g.blit(GUI_TEXTURE, leftPos, topPos, 0, 0, WIN_W, WIN_H, 256, 256);

        // 3) Header Title + EP Summary
        LocalPlayer player = Minecraft.getInstance().player;
        g.drawString(this.font, this.title, leftPos + 12, topPos + 11, 0xFF7CE8F2, true);
        if (player != null) {
            IExistence existence = TensuraStorages.getExistenceFrom(player);
            String epStr = "EP: " + formatCompact(existence.getEP());
            int epW = this.font.width(epStr);
            g.drawString(this.font, epStr, leftPos + WIN_W - epW - 12, topPos + 11, 0xFFFFE28A, true);
        }

        // 4) Render active tab body & collect hover tooltip
        List<Component> hoverTooltip = null;
        if (player != null) {
            if (activeTab == 0) {
                if (selectedDetail != DETAIL_NONE) {
                    hoverTooltip = renderRequirementDetailPanel(g, player, mouseX, mouseY);
                } else {
                    hoverTooltip = renderRaceAndSkillsTab(g, player, mouseX, mouseY);
                }
            } else {
                hoverTooltip = renderGatewaysAndRelicsTab(g, player, mouseX, mouseY);
            }
        }

        // 5) Optional 1-click Patchouli Compendium bookmark button beside top-right frame
        if (PatchouliCompat.isPatchouliLoaded()) {
            int gx = leftPos + WIN_W + 3;
            int gy = topPos + 6;
            boolean gHover = mouseX >= gx && mouseX <= gx + GUIDE_BTN_SIZE && mouseY >= gy && mouseY <= gy + GUIDE_BTN_SIZE;
            drawInnerCard(g, gx, gy, GUIDE_BTN_SIZE, GUIDE_BTN_SIZE, gHover ? 0xFFFFE28A : 0xFF1E5D75);
            if (!this.cachedGuideBookStack.isEmpty()) {
                g.renderItem(this.cachedGuideBookStack, gx + 4, gy + 4);
            }
            if (gHover) {
                hoverTooltip = List.of(
                        Component.translatable("gui.tensura_ali_addon.open_guide").withStyle(ChatFormatting.GOLD),
                        Component.translatable("gui.tensura_ali_addon.open_guide.hint").withStyle(ChatFormatting.GRAY)
                );
            }
        }

        if (hoverTooltip != null && !hoverTooltip.isEmpty()) {
            g.renderComponentTooltip(this.font, hoverTooltip, mouseX, mouseY);
        }
    }

    private void drawTab(GuiGraphics g, int tabIndex, int x, int y, Component label) {
        boolean active = (activeTab == tabIndex);
        int u = active ? 0 : 112;
        g.blit(GUI_TEXTURE, x, y, u, 194, TAB_W, TAB_H, 256, 256);
        int tw = this.font.width(label);
        int textColor = active ? 0xFFE8FFFF : 0xFF8AA2B2;
        g.drawString(this.font, label, x + (TAB_W - tw) / 2, y + 5, textColor, true);
    }

    private void drawEmeraldBar(GuiGraphics g, int x, int y, int width, float ratio) {
        float clamped = Math.max(0.0F, Math.min(1.0F, ratio));
        int barW = Math.min(120, Math.max(10, width));
        g.blit(GUI_TEXTURE, x, y, 0, 218, barW, 7, 256, 256);
        int fillW = Math.round(barW * clamped);
        if (fillW > 0) {
            g.blit(GUI_TEXTURE, x, y, 0, 228, fillW, 7, 256, 256);
        }
    }

    // ==================== TAB 0: RACE & SKILL LINES OVERVIEW ====================

    private List<Component> renderRaceAndSkillsTab(GuiGraphics g, LocalPlayer player, int mouseX, int mouseY) {
        int contentX = leftPos + 10;
        int contentY = topPos + 33;
        int contentW = WIN_W - 20;

        int customStage = cachedCustomStage;
        boolean isChimera = ChimeraRaceHandler.isChimeraRace(player);
        int maxStage = isChimera ? 5 : 4;
        boolean raceClickable = customStage > 0;
        boolean raceHover = raceClickable
                && mouseX >= contentX && mouseX <= contentX + contentW
                && mouseY >= contentY && mouseY <= contentY + 36;

        // Top Race Card (224 x 36)
        drawInnerCard(g, contentX, contentY, contentW, 36, raceHover ? 0xFF2FB8C4 : 0xFF144B60);
        Optional<ManasRaceInstance> raceOpt = RaceAPI.getRaceFrom(player).getRace();
        Component raceName = raceOpt.map(r -> r.getRace().getName())
                .orElse(Component.translatable("gui.tensura_ali_addon.race.none"));

        int resistCount = cachedResistCount;
        int nullCount = cachedNullCount;
        IExistence existence = TensuraStorages.getExistenceFrom(player);

        g.drawString(this.font,
                Component.translatable("gui.tensura_ali_addon.race.label", raceName),
                contentX + 6, contentY + 5, 0xFFE8FFFF, true);

        String stageBadge = customStage > 0
                ? Component.translatable("gui.tensura_ali_addon.race.stage", customStage, maxStage).getString() + " \u25B8"
                : Component.translatable("gui.tensura_ali_addon.race.tensura_native").getString();
        int badgeW = this.font.width(stageBadge);
        g.drawString(this.font, stageBadge, contentX + contentW - badgeW - 6, contentY + 5,
                customStage >= maxStage ? 0xFFFFE280 : 0xFF66E2F0, true);

        if (isChimera) {
            String chimeraSummary = Component.translatable(
                    "gui.tensura_ali_addon.race.chimera_summary",
                    ChimeraGenomeClientState.getUnlockedTraitCount(),
                    ChimeraGenomeClientState.getWeaponKills(),
                    ChimeraGenomeClientState.getActiveFusions(customStage).size()
            ).getString();
            g.drawString(this.font, clipText(chimeraSummary, contentW - 14), contentX + 6, contentY + 15, 0xFFE2C8A8, false);
        } else {
            String resSummary = Component.translatable("gui.tensura_ali_addon.race.resist_summary", resistCount, nullCount).getString();
            g.drawString(this.font, resSummary, contentX + 6, contentY + 17, 0xFFA4C6D8, false);
        }

        double nextEp = getNextRaceEpTarget(player, customStage);
        float raceBarRatio = nextEp > 0.0D
                ? (float) Math.min(1.0D, existence.getEP() / nextEp)
                : 1.0F;
        int barW = isChimera ? 88 : 120;
        drawEmeraldBar(g, contentX + 6, contentY + 26, barW, raceBarRatio);
        String nextLabel = (customStage >= maxStage)
                ? Component.translatable("gui.tensura_ali_addon.race.max_stage").getString()
                : (nextEp > 0.0D
                ? Component.translatable("gui.tensura_ali_addon.race.next_ep", formatCompact(nextEp)).getString()
                : (existence.isTrueDemonLord() || existence.isTrueHero() ? "Awakened" : "Active"));
        g.drawString(this.font, clipText(nextLabel, isChimera ? 68 : 88), contentX + (isChimera ? 98 : 132), contentY + 26, 0xFFCFEAF6, false);

        boolean genHover = false;
        if (isChimera) {
            int genW = 50;
            int genX = contentX + contentW - genW - 5;
            int genY = contentY + 21;
            genHover = mouseX >= genX && mouseX <= genX + genW && mouseY >= genY && mouseY <= genY + 12;
            g.fill(genX, genY, genX + genW, genY + 12, genHover ? 0xFFD99A4E : 0xFF8C2D38);
            g.fill(genX + 1, genY + 1, genX + genW - 1, genY + 11, genHover ? 0xFF451922 : 0xFF2B1018);
            int gw = this.font.width(GENOME_LABEL);
            g.drawString(this.font, GENOME_LABEL, genX + (genW - gw) / 2, genY + 2,
                    genHover ? 0xFFFFF2C2 : 0xFFE2D6BC, true);
        }

        List<Component> hovered = null;
        if (genHover) {
            hovered = List.of(
                    Component.translatable("gui.tensura_ali_addon.chimera.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                    Component.translatable("gui.tensura_ali_addon.click_details").withStyle(ChatFormatting.YELLOW)
            );
        } else if (raceHover) {
            hovered = List.of(
                    raceName.copy().withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                    Component.translatable("gui.tensura_ali_addon.click_details").withStyle(ChatFormatting.YELLOW)
            );
        }

        // Skill Lines List (5 clickable rows from cached snapshot)
        List<SkillLineRow> rows = cachedSkillLines;
        int rowY = contentY + 41;

        for (SkillLineRow row : rows) {
            boolean isHovered = mouseX >= contentX && mouseX <= contentX + contentW
                    && mouseY >= rowY && mouseY <= rowY + 19;
            drawInnerCard(g, contentX, rowY, contentW, 19, isHovered ? 0xFF2FB8C4 : 0xFF103D4F);

            // 16x16 square Tensura skill icon
            g.blit(row.icon(), contentX + 2, rowY + 1, 16, 16, 0.0F, 0.0F, 32, 32, 32, 32);

            // Title & Right Status + Click Indicator
            g.drawString(this.font, row.title(), contentX + 22, rowY + 2, 0xFFE8F6FF, true);
            String rightWithArrow = row.rightLabel() + " \u25B8";
            int rightW = this.font.width(rightWithArrow);
            g.drawString(this.font, rightWithArrow, contentX + contentW - rightW - 5, rowY + 2, row.tierColor(), false);

            // Mini mastery bar
            drawEmeraldBar(g, contentX + 22, rowY + 11, 110, row.masteryRatio());
            g.drawString(this.font, row.tierLabel(), contentX + 138, rowY + 11, 0xFF8FB5C8, false);

            if (isHovered) {
                hovered = row.tooltip();
            }
            rowY += 21;
        }

        return hovered;
    }

    // ==================== TAB 0 DETAIL VIEW: LIVE REQUIREMENT CHECKLIST ====================

    private List<Component> renderRequirementDetailPanel(GuiGraphics g, LocalPlayer player, int mouseX, int mouseY) {
        int contentX = leftPos + 10;
        int contentY = topPos + 33;
        int contentW = WIN_W - 20;

        DetailViewData detail = cachedDetailView != null ? cachedDetailView : buildDetailView(player, selectedDetail);

        // Header Card (224 x 34) with Icon, Title, Goal Subtitle, and Back Button
        drawInnerCard(g, contentX, contentY, contentW, 34, 0xFF1A5E75);
        g.blit(detail.icon(), contentX + 4, contentY + 4, 16, 16, 0.0F, 0.0F, 32, 32, 32, 32);
        g.drawString(this.font, clipText(detail.headerTitle().getString(), contentW - 76),
                contentX + 24, contentY + 5, 0xFFE8FFFF, true);

        // Count met requirements for summary badge
        int metCount = 0;
        for (RequirementEntry entry : detail.entries()) {
            if (entry.met()) {
                metCount++;
            }
        }
        String goalText = clipText(detail.goalSubtitle().getString(), contentW - 12);
        g.drawString(this.font, goalText, contentX + 6, contentY + 22, 0xFFFFE28A, false);

        // Clickable [<- Back] Button (plus [Genome] button when viewing Chimera Race Detail)
        int backW = 46;
        int backX = contentX + contentW - backW - 4;
        int backY = contentY + 4;
        boolean backHover = mouseX >= backX && mouseX <= backX + backW
                && mouseY >= backY && mouseY <= backY + 14;
        g.fill(backX, backY, backX + backW, backY + 14, backHover ? 0xFF3CC2D4 : 0xFF1A4B60);
        g.fill(backX + 1, backY + 1, backX + backW - 1, backY + 13, backHover ? 0xFF18465A : 0xFF0B2432);
        int bw = this.font.width(BACK_LABEL);
        g.drawString(this.font, BACK_LABEL, backX + (backW - bw) / 2, backY + 3,
                backHover ? 0xFFFFFFFF : 0xFFAEE8F2, true);

        if (selectedDetail == DETAIL_RACE && ChimeraRaceHandler.isChimeraRace(player)) {
            int genW = 50;
            int genX = backX - genW - 4;
            boolean genHover = mouseX >= genX && mouseX <= genX + genW
                    && mouseY >= backY && mouseY <= backY + 14;
            g.fill(genX, backY, genX + genW, backY + 14, genHover ? 0xFFD99A4E : 0xFF8C2D38);
            g.fill(genX + 1, backY + 1, genX + genW - 1, backY + 13, genHover ? 0xFF451922 : 0xFF2B1018);
            int gw = this.font.width(GENOME_LABEL);
            g.drawString(this.font, GENOME_LABEL, genX + (genW - gw) / 2, backY + 3,
                    genHover ? 0xFFFFF2C2 : 0xFFE2D6BC, true);
        }

        // Checklist Panel (224 x 106)
        int listY = contentY + 38;
        int listH = 106;
        drawInnerCard(g, contentX, listY, contentW, listH, 0xFF103D4F);

        List<RequirementEntry> entries = detail.entries();
        int maxScroll = Math.max(0, entries.size() - VISIBLE_DETAIL_ROWS);
        if (detailScrollOffset > maxScroll) {
            detailScrollOffset = maxScroll;
        }

        // Progress bar + count footer inside checklist header
        float progressRatio = entries.isEmpty() ? 1.0F : (float) metCount / (float) entries.size();
        drawEmeraldBar(g, contentX + 6, listY + 5, 120, progressRatio);
        String countStr = Component.translatable("gui.tensura_ali_addon.req_progress", metCount, entries.size()).getString();
        g.drawString(this.font, countStr, contentX + 132, listY + 5,
                metCount == entries.size() ? 0xFF5CE88A : 0xFFC2DCE8, false);

        List<Component> hovered = null;
        int rowY = listY + 16;
        for (int i = 0; i < VISIBLE_DETAIL_ROWS && (detailScrollOffset + i) < entries.size(); i++) {
            RequirementEntry entry = entries.get(detailScrollOffset + i);
            boolean rowHover = mouseX >= contentX + 3 && mouseX <= contentX + contentW - 6
                    && mouseY >= rowY && mouseY <= rowY + 10;
            if (rowHover) {
                g.fill(contentX + 3, rowY - 1, contentX + contentW - 5, rowY + 10, 0x332FB8C4);
            }

            String mark = entry.met() ? "\u2714 " : "\u2718 ";
            int col = entry.met() ? 0xFF5CE88A : 0xFFFF7272;
            String raw = entry.text().getString();
            String clipped = clipText(mark + raw, contentW - 14);
            g.drawString(this.font, clipped, contentX + 6, rowY, col, false);

            if (rowHover) {
                hovered = List.of(
                        Component.literal(mark).append(entry.text())
                                .withStyle(entry.met() ? ChatFormatting.GREEN : ChatFormatting.RED)
                );
            }
            rowY += 11;
        }

        // Scrollbar if more than 8 requirements
        if (maxScroll > 0) {
            int trackX = contentX + contentW - 4;
            int trackTop = listY + 16;
            int trackH = listH - 20;
            g.fill(trackX, trackTop, trackX + 2, trackTop + trackH, 0xFF0A202B);
            int thumbH = Math.max(14, (trackH * VISIBLE_DETAIL_ROWS) / entries.size());
            int thumbY = trackTop + (int) (((double) detailScrollOffset / maxScroll) * (trackH - thumbH));
            g.fill(trackX, thumbY, trackX + 2, thumbY + thumbH, 0xFF3CC2D4);
        }

        return hovered;
    }

    private DetailViewData buildDetailView(LocalPlayer player, int detailId) {
        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        IExistence existence = TensuraStorages.getExistenceFrom(player);
        boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
        boolean seedOrEgg = existence.isDemonLordSeed() || existence.isHeroEgg() || awakened;

        return switch (detailId) {
            case DETAIL_ADAPTATION -> buildAdaptationDetail(player, storage, existence, awakened);
            case DETAIL_POSSESSION -> buildPossessionDetail(player, storage, existence, awakened, seedOrEgg);
            case DETAIL_COMMAND -> buildCommandDetail(player, storage, existence, awakened);
            case DETAIL_SHADOW -> buildShadowDetail(player, storage, existence, awakened, seedOrEgg);
            case DETAIL_ARTIFICE -> buildArtificeDetail(player, storage, existence, awakened);
            default -> buildRaceDetail(player, storage, existence, awakened);
        };
    }

    private DetailViewData buildAdaptationDetail(LocalPlayer player, SkillStorage storage, IExistence existence, boolean awakened) {
        List<RequirementEntry> list = new ArrayList<>();
        Optional<ManasSkillInstance> ultOpt = storage.getSkill(ModSkills.LORD_OF_ADAPTATION.get());
        if (ultOpt.isPresent() && ultOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance inst = ultOpt.get();
            list.add(new RequirementEntry(true, Component.translatable(
                    "command.tensura_ali_addon.progress.completed_mastery",
                    ModSkills.LORD_OF_ADAPTATION.get().getName(),
                    (int) Math.max(0.0D, inst.getMastery()), inst.getMaxMastery())));
            list.add(new RequirementEntry(true, Component.translatable(
                    "gui.tensura_ali_addon.race.resist_summary",
                    ResistCountEvolutionRequirement.countUnlocked(player, false),
                    ResistCountEvolutionRequirement.countUnlocked(player, true))));
            return new DetailViewData(
                    tex("textures/skill/ultimate/lord_of_adaptation.png"),
                    Component.translatable("gui.tensura_ali_addon.line.adaptation"),
                    Component.translatable("gui.tensura_ali_addon.race.max_stage"),
                    list
            );
        }

        Optional<ManasSkillInstance> uniqueOpt = storage.getSkill(ModSkills.ADAPTIVE_RESISTANCE.get());
        if (uniqueOpt.isPresent() && uniqueOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance inst = uniqueOpt.get();
            list.add(new RequirementEntry(inst.isMastered(player), Component.translatable(
                    "command.tensura_ali_addon.progress.req.skill_mastery",
                    ModSkills.ADAPTIVE_RESISTANCE.get().getName(),
                    (int) Math.max(0.0D, inst.getMastery()), inst.getMaxMastery())));
            boolean either = AliAddonConfig.SPEC.isLoaded() && AliAddonConfig.UNIQUE_REQUIRE_AWAKENED_OR_MASTERED_TO_EVOLVE.get();
            list.add(new RequirementEntry(awakened, Component.translatable(
                    either ? "command.tensura_ali_addon.progress.req.awakened_or"
                            : "command.tensura_ali_addon.progress.req.awakened")));
            double minEp = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.UNIQUE_EVOLVE_MIN_EP.get() : 1000000.0D;
            if (minEp > 0.0D) {
                list.add(epEntry(existence.getEP(), minEp));
            }
            int minRes = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.UNIQUE_EVOLVE_MIN_RESISTANCES.get() : 12;
            if (minRes > 0) {
                int curRes = ResistCountEvolutionRequirement.countUnlocked(player, false);
                list.add(new RequirementEntry(curRes >= minRes,
                        Component.translatable("evolution.tensura_ali_addon.requirement.resistances", curRes, minRes)));
            }
            list.add(skillReqEntry(player, storage, ModSkills.ADAPTIVE_PULSE.get(), true));
            return new DetailViewData(
                    tex("textures/skill/unique/adaptive_resistance.png"),
                    Component.translatable("gui.tensura_ali_addon.line.adaptation"),
                    Component.translatable("command.tensura_ali_addon.progress.next_goal", ModSkills.LORD_OF_ADAPTATION.get().getName()),
                    list
            );
        }

        // Neither Unique nor Ultimate yet — mirror /aliran progress logic
        boolean isAdapterBelow3 = AdapterRaceHandler.isAdapterRace(player)
                && AdapterRaceHandler.getAdapterStage(player) < 3;
        boolean triggersEnabled = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.TRIGGERS_ENABLED.get();

        if (!isAdapterBelow3 && !triggersEnabled) {
            list.add(new RequirementEntry(false, Component.translatable(
                    "command.tensura_ali_addon.progress.reincarnation_only",
                    ModSkills.ADAPTIVE_RESISTANCE.get().getName())));
            return new DetailViewData(
                    tex("textures/skill/intrinsic/adaptive_pulse.png"),
                    Component.translatable("gui.tensura_ali_addon.line.adaptation"),
                    Component.translatable("command.tensura_ali_addon.progress.next_goal", ModSkills.ADAPTIVE_RESISTANCE.get().getName()),
                    list
            );
        }

        Component goalSubtitle = isAdapterBelow3
                ? Component.translatable("command.tensura_ali_addon.progress.adapter_stage3_unlock", ModSkills.ADAPTIVE_RESISTANCE.get().getName())
                : Component.translatable("command.tensura_ali_addon.progress.next_goal", ModSkills.ADAPTIVE_RESISTANCE.get().getName());

        list.add(skillReqEntry(player, storage, ModSkills.ADAPTIVE_PULSE.get(), true));
        if (!AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.TRIGGER_RESISTANCE_COUNT_ENABLED.get()) {
            int cur = ResistCountEvolutionRequirement.countUnlocked(player, false);
            int req = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.TRIGGER_RESISTANCE_COUNT_REQUIRED.get() : 3;
            list.add(new RequirementEntry(cur >= req,
                    Component.translatable("command.tensura_ali_addon.progress.req.trigger_resistances", cur, req)));
        }
        if (!AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_ENABLED.get()) {
            int cur = AdaptationTriggerClientState.getSurvivedDamageTypes();
            int req = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_TYPES_REQUIRED.get() : 5;
            list.add(new RequirementEntry(cur >= req,
                    Component.translatable("command.tensura_ali_addon.progress.req.trigger_damage_types", cur, req)));
        }
        if (!AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.TRIGGER_NEAR_DEATH_ENABLED.get()) {
            int cur = AdaptationTriggerClientState.getNearDeathCount();
            int req = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.TRIGGER_NEAR_DEATH_COUNT_REQUIRED.get() : 3;
            int pct = AliAddonConfig.SPEC.isLoaded() ? (int) Math.round(AliAddonConfig.TRIGGER_NEAR_DEATH_HP_THRESHOLD.get() * 100.0D) : 20;
            list.add(new RequirementEntry(cur >= req,
                    Component.translatable("command.tensura_ali_addon.progress.req.trigger_near_death", cur, req, pct)));
        }
        if (!AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_ENABLED.get()) {
            int cur = AdaptationTriggerClientState.getPeakDebuffs();
            int req = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_REQUIRED.get() : 3;
            list.add(new RequirementEntry(cur >= req,
                    Component.translatable("command.tensura_ali_addon.progress.req.trigger_debuffs", cur, req)));
        }
        return new DetailViewData(
                tex("textures/skill/intrinsic/adaptive_pulse.png"),
                Component.translatable("gui.tensura_ali_addon.line.adaptation"),
                goalSubtitle,
                list
        );
    }

    private DetailViewData buildPossessionDetail(LocalPlayer player, SkillStorage storage, IExistence existence, boolean awakened, boolean seedOrEgg) {
        List<RequirementEntry> list = new ArrayList<>();
        Optional<ManasSkillInstance> ultOpt = storage.getSkill(ModSkills.LORD_OF_POSSESSION.get());
        if (ultOpt.isPresent() && ultOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance inst = ultOpt.get();
            list.add(new RequirementEntry(true, Component.translatable(
                    "command.tensura_ali_addon.progress.completed_mastery",
                    ModSkills.LORD_OF_POSSESSION.get().getName(),
                    (int) Math.max(0.0D, inst.getMastery()), inst.getMaxMastery())));
            return new DetailViewData(
                    tex("textures/skill/ultimate/lord_of_possession.png"),
                    Component.translatable("gui.tensura_ali_addon.line.possession"),
                    Component.translatable("gui.tensura_ali_addon.race.max_stage"),
                    list
            );
        }

        double currentEp = PossessionEvolutionHelper.getEffectiveEp(player);
        Optional<ManasSkillInstance> uniqueOpt = storage.getSkill(ModSkills.USURPING_POSSESSION.get());
        if (uniqueOpt.isPresent() && uniqueOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance inst = uniqueOpt.get();
            list.add(new RequirementEntry(awakened, Component.translatable("message.tensura_ali_addon.possession_req_awakened")));
            if (!AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.POSSESSION_EVO_REQUIRE_UNIQUE_MASTERED.get()) {
                list.add(new RequirementEntry(inst.isMastered(player), Component.translatable(
                        "message.tensura_ali_addon.possession_req_mastery",
                        (int) Math.max(0.0D, inst.getMastery()), inst.getMaxMastery())));
            }
            double minEp = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.POSSESSION_EVO_MIN_EP.get() : 1000000.0D;
            if (minEp > 0.0D) {
                list.add(epEntry(currentEp, minEp));
            }
            int minAbs = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.POSSESSION_EVO_MIN_ABSORBED_SKILLS.get() : 10;
            if (minAbs > 0) {
                int absorbed = Math.max(PossessionEvolutionHelper.getAbsorbedSkillsCount(player),
                        HudStatusClientState.getAbsorbedSkillsCount());
                list.add(new RequirementEntry(absorbed >= minAbs,
                        Component.translatable("message.tensura_ali_addon.possession_req_absorbed", absorbed, minAbs)));
            }
            if (AliAddonConfig.SPEC.isLoaded()) {
                for (ManasSkill req : PossessionEvolutionHelper.resolveConfiguredSkills(AliAddonConfig.POSSESSION_EVO_REQUIRED_SKILLS.get())) {
                    list.add(new RequirementEntry(SkillUtils.hasSkillFully(player, req),
                            Component.translatable("message.tensura_ali_addon.possession_req_skill", req.getName())));
                }
            }
            return new DetailViewData(
                    tex("textures/skill/unique/usurping_possession.png"),
                    Component.translatable("gui.tensura_ali_addon.line.possession"),
                    Component.translatable("command.tensura_ali_addon.progress.next_goal", ModSkills.LORD_OF_POSSESSION.get().getName()),
                    list
            );
        }

        // Requirements for Usurping Possession
        list.add(skillReqEntry(player, storage, IntrinsicSkills.POSSESSION.get(), true));
        boolean reqAbsorbMastered = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.USURPING_POSSESSION_REQUIRE_ABSORB_MASTERED.get();
        list.add(skillReqEntry(player, storage, IntrinsicSkills.ABSORB_DISSOLVE.get(), reqAbsorbMastered));
        if (!AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.USURPING_POSSESSION_REQUIRE_SEED_OR_EGG.get()) {
            list.add(new RequirementEntry(seedOrEgg, Component.translatable("command.tensura_ali_addon.progress.req.seed_or_egg")));
        }
        double minEp = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.USURPING_POSSESSION_MIN_EP.get() : 200000.0D;
        if (minEp > 0.0D) {
            list.add(epEntry(currentEp, minEp));
        }
        if (AliAddonConfig.SPEC.isLoaded()) {
            for (ManasSkill req : PossessionEvolutionHelper.resolveConfiguredSkills(AliAddonConfig.USURPING_POSSESSION_REQUIRED_SKILLS.get())) {
                list.add(new RequirementEntry(SkillUtils.hasSkillFully(player, req),
                        Component.translatable("message.tensura_ali_addon.possession_req_skill", req.getName())));
            }
        }
        return new DetailViewData(
                tex("textures/skill/unique/usurping_possession.png"),
                Component.translatable("gui.tensura_ali_addon.line.possession"),
                Component.translatable("command.tensura_ali_addon.progress.next_goal", ModSkills.USURPING_POSSESSION.get().getName()),
                list
        );
    }

    private DetailViewData buildCommandDetail(LocalPlayer player, SkillStorage storage, IExistence existence, boolean awakened) {
        List<RequirementEntry> list = new ArrayList<>();
        Optional<ManasSkillInstance> ultOpt = storage.getSkill(ModSkills.LORD_OF_COMMAND.get());
        if (ultOpt.isPresent() && ultOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance inst = ultOpt.get();
            list.add(new RequirementEntry(true, Component.translatable(
                    "command.tensura_ali_addon.progress.completed_mastery",
                    ModSkills.LORD_OF_COMMAND.get().getName(),
                    (int) Math.max(0.0D, inst.getMastery()), inst.getMaxMastery())));
            return new DetailViewData(
                    tex("textures/skill/ultimate/lord_of_command.png"),
                    Component.translatable("gui.tensura_ali_addon.line.command"),
                    Component.translatable("gui.tensura_ali_addon.race.max_stage"),
                    list
            );
        }

        list.add(skillReqEntry(player, storage, UniqueSkills.COMMANDER.get(), true));
        list.add(skillReqEntry(player, storage, UniqueSkills.SPEARHEAD.get(), false));
        if (!AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.COMMAND_EVO_REQUIRE_AWAKENING.get()) {
            list.add(new RequirementEntry(awakened, Component.translatable("command.tensura_ali_addon.progress.req.awakened")));
        }
        double minEp = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.COMMAND_EVO_MIN_EP.get() : 1000000.0D;
        if (minEp > 0.0D) {
            list.add(epEntry(existence.getEP(), minEp));
        }
        return new DetailViewData(
                tex("textures/skill/ultimate/lord_of_command.png"),
                Component.translatable("gui.tensura_ali_addon.line.command"),
                Component.translatable("command.tensura_ali_addon.progress.next_goal", ModSkills.LORD_OF_COMMAND.get().getName()),
                list
        );
    }

    private DetailViewData buildShadowDetail(LocalPlayer player, SkillStorage storage, IExistence existence, boolean awakened, boolean seedOrEgg) {
        List<RequirementEntry> list = new ArrayList<>();
        Optional<ManasSkillInstance> ultOpt = storage.getSkill(ModSkills.LORD_OF_SHADOWS.get());
        if (ultOpt.isPresent() && ultOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance inst = ultOpt.get();
            list.add(new RequirementEntry(true, Component.translatable(
                    "command.tensura_ali_addon.progress.completed_mastery",
                    ModSkills.LORD_OF_SHADOWS.get().getName(),
                    (int) Math.max(0.0D, inst.getMastery()), inst.getMaxMastery())));
            return new DetailViewData(
                    tex("textures/skill/ultimate/lord_of_shadows.png"),
                    Component.translatable("gui.tensura_ali_addon.line.shadow"),
                    Component.translatable("gui.tensura_ali_addon.race.max_stage"),
                    list
            );
        }

        Optional<ManasSkillInstance> uniqueOpt = storage.getSkill(ModSkills.SHADOW_SOVEREIGN.get());
        if (uniqueOpt.isPresent() && uniqueOpt.get().getMastery() >= 0.0D) {
            list.add(skillReqEntry(player, storage, ModSkills.SHADOW_SOVEREIGN.get(), true));
            boolean reqSpatialDomMastered = !AliAddonConfig.SPEC.isLoaded()
                    || AliAddonConfig.SHADOW_ULTIMATE_REQUIRE_SPATIAL_DOMINATION_MASTERED.get();
            list.add(skillReqEntry(player, storage, ExtraSkills.SPATIAL_DOMINATION.get(), reqSpatialDomMastered));
            list.add(new RequirementEntry(awakened, Component.translatable("command.tensura_ali_addon.progress.req.awakened")));
            double minEp = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOW_ULTIMATE_MIN_EP.get() : 1500000.0D;
            if (minEp > 0.0D) {
                list.add(epEntry(existence.getEP(), minEp));
            }
            return new DetailViewData(
                    tex("textures/skill/unique/shadow_sovereign.png"),
                    Component.translatable("gui.tensura_ali_addon.line.shadow"),
                    Component.translatable("command.tensura_ali_addon.progress.next_goal", ModSkills.LORD_OF_SHADOWS.get().getName()),
                    list
            );
        }

        list.add(skillReqEntry(player, storage, ExtraSkills.SHADOW_MOTION.get(), true));
        list.add(skillReqEntry(player, storage, ExtraSkills.SPATIAL_MOTION.get(), true));
        if (!AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.SHADOW_UNIQUE_REQUIRE_BLACK_FLAME.get()) {
            list.add(skillReqEntry(player, storage, ExtraSkills.BLACK_FLAME.get(), false));
        }
        if (!AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.SHADOW_UNIQUE_REQUIRE_SEED_OR_EGG.get()) {
            list.add(new RequirementEntry(seedOrEgg, Component.translatable("command.tensura_ali_addon.progress.req.seed_or_egg")));
        }
        double minEp = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOW_UNIQUE_MIN_EP.get() : 350000.0D;
        if (minEp > 0.0D) {
            list.add(epEntry(existence.getEP(), minEp));
        }
        return new DetailViewData(
                tex("textures/skill/unique/shadow_sovereign.png"),
                Component.translatable("gui.tensura_ali_addon.line.shadow"),
                Component.translatable("command.tensura_ali_addon.progress.next_goal", ModSkills.SHADOW_SOVEREIGN.get().getName()),
                list
        );
    }

    private DetailViewData buildArtificeDetail(LocalPlayer player, SkillStorage storage, IExistence existence, boolean awakened) {
        List<RequirementEntry> list = new ArrayList<>();
        Optional<ManasSkillInstance> ultOpt = storage.getSkill(ModSkills.LORD_OF_ARTIFICE.get());
        if (ultOpt.isPresent() && ultOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance inst = ultOpt.get();
            ArtificeEvolutionHelper.EnchantmentProgress progress =
                    ArtificeEvolutionHelper.getEnchantmentProgress(player, inst);
            list.add(new RequirementEntry(true, Component.translatable(
                    "command.tensura_ali_addon.progress.completed_mastery",
                    ModSkills.LORD_OF_ARTIFICE.get().getName(),
                    (int) Math.max(0.0D, inst.getMastery()), inst.getMaxMastery())));
            list.add(new RequirementEntry(progress.masteryPercent() >= 100.0D, Component.translatable(
                    "command.tensura_ali_addon.progress.artifice_enchantments",
                    progress.unlockedCount(),
                    progress.totalPool(),
                    (int) progress.masteryPercent())));
            return new DetailViewData(
                    tex("textures/skill/ultimate/lord_of_artifice.png"),
                    Component.translatable("gui.tensura_ali_addon.line.artifice"),
                    Component.translatable("gui.tensura_ali_addon.race.max_stage"),
                    list
            );
        }

        boolean reqCraftsman = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.ARTIFICE_REQUIRE_GODLY_CRAFTSMAN_MASTERED.get();
        if (reqCraftsman) {
            list.add(skillReqEntry(player, storage, UniqueSkills.GODLY_CRAFTSMAN.get(), true));
        } else {
            list.add(skillReqEntry(player, storage, UniqueSkills.RESEARCHER.get(), true));
        }
        if (!AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.ARTIFICE_REQUIRE_AWAKENING.get()) {
            list.add(new RequirementEntry(awakened, Component.translatable("command.tensura_ali_addon.progress.req.awakened")));
        }
        double minEp = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ARTIFICE_MIN_EP.get() : 1500000.0D;
        if (minEp > 0.0D) {
            list.add(epEntry(existence.getEP(), minEp));
        }
        return new DetailViewData(
                tex("textures/skill/ultimate/lord_of_artifice.png"),
                Component.translatable("gui.tensura_ali_addon.line.artifice"),
                Component.translatable("command.tensura_ali_addon.progress.next_goal", ModSkills.LORD_OF_ARTIFICE.get().getName()),
                list
        );
    }

    private DetailViewData buildRaceDetail(LocalPlayer player, SkillStorage storage, IExistence existence, boolean awakened) {
        List<RequirementEntry> list = new ArrayList<>();
        int stage = getCustomRaceStage(player);
        Optional<ManasRaceInstance> raceOpt = RaceAPI.getRaceFrom(player).getRace();
        Component raceName = raceOpt.map(r -> r.getRace().getName())
                .orElse(Component.translatable("gui.tensura_ali_addon.race.none"));

        ResourceLocation icon = ICON_ADAPT_PULSE;
        boolean isChimera = ChimeraRaceHandler.isChimeraRace(player);
        int maxStage = isChimera ? 5 : 4;
        if (ConstructRaceHandler.isConstructRace(player)) {
            icon = ICON_CORE_OVERLOAD;
        } else if (ShadowbornRaceHandler.isShadowbornRace(player)) {
            icon = ICON_UMBRAL_DOMAIN;
        } else if (AstralRaceHandler.isAstralRace(player)) {
            icon = ICON_CELESTIAL_SEAL;
        } else if (isChimera) {
            icon = ICON_CHIMERA_SYNTHESIS;
        }

        if (stage >= maxStage) {
            list.add(new RequirementEntry(true, Component.translatable("gui.tensura_ali_addon.race.max_stage")));
            if (isChimera) {
                appendChimeraPredatorProgress(player, list);
            }
            return new DetailViewData(icon, raceName, Component.translatable("gui.tensura_ali_addon.race.stage", maxStage, maxStage), list);
        }

        double nextEp = getNextRaceEpTarget(player, stage);
        if (nextEp > 0.0D) {
            list.add(epEntry(EnergyHelper.getBaseMaxEP(player), nextEp));
        }

        int curRes = ResistCountEvolutionRequirement.countUnlocked(player, false);
        int curNull = ResistCountEvolutionRequirement.countUnlocked(player, true);

        if (AdapterRaceHandler.isAdapterRace(player)) {
            if (stage == 1) {
                int reqRes = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ADAPTER_EVO2_RESISTANCES.get() : 5;
                list.add(new RequirementEntry(curRes >= reqRes, Component.translatable("evolution.tensura_ali_addon.requirement.resistances", curRes, reqRes)));
                list.add(skillReqEntry(player, storage, ModSkills.ADAPTIVE_PULSE.get(), true));
            } else if (stage == 2) {
                int reqRes = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ADAPTER_EVO3_RESISTANCES.get() : 7;
                list.add(new RequirementEntry(curRes >= reqRes, Component.translatable("evolution.tensura_ali_addon.requirement.resistances", curRes, reqRes)));
                int dmgReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_TYPES_REQUIRED.get() : 5;
                int ndReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.TRIGGER_NEAR_DEATH_COUNT_REQUIRED.get() : 3;
                int debReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_REQUIRED.get() : 3;
                int hpPct = AliAddonConfig.SPEC.isLoaded() ? (int) Math.round(AliAddonConfig.TRIGGER_NEAR_DEATH_HP_THRESHOLD.get() * 100.0D) : 20;
                list.add(new RequirementEntry(AdaptationTriggerClientState.getSurvivedDamageTypes() >= dmgReq,
                        Component.translatable("command.tensura_ali_addon.progress.req.trigger_damage_types", AdaptationTriggerClientState.getSurvivedDamageTypes(), dmgReq)));
                list.add(new RequirementEntry(AdaptationTriggerClientState.getNearDeathCount() >= ndReq,
                        Component.translatable("command.tensura_ali_addon.progress.req.trigger_near_death", AdaptationTriggerClientState.getNearDeathCount(), ndReq, hpPct)));
                list.add(new RequirementEntry(AdaptationTriggerClientState.getPeakDebuffs() >= debReq,
                        Component.translatable("command.tensura_ali_addon.progress.req.trigger_debuffs", AdaptationTriggerClientState.getPeakDebuffs(), debReq)));
            } else if (stage == 3) {
                int reqNull = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ADAPTER_EVO4_NULLIFICATIONS.get() : 6;
                list.add(new RequirementEntry(awakened, Component.translatable("command.tensura_ali_addon.progress.req.awakened")));
                list.add(skillReqEntry(player, storage, ModSkills.LORD_OF_ADAPTATION.get(), false));
                list.add(new RequirementEntry(curNull >= reqNull, Component.translatable("evolution.tensura_ali_addon.requirement.nullifications", curNull, reqNull)));
            }
        } else if (ConstructRaceHandler.isConstructRace(player)) {
            if (stage == 1) {
                int reqRes = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CONSTRUCT_EVO2_RESISTANCES.get() : 4;
                list.add(new RequirementEntry(curRes >= reqRes, Component.translatable("evolution.tensura_ali_addon.requirement.resistances", curRes, reqRes)));
                list.add(skillReqEntry(player, storage, ModSkills.CORE_OVERLOAD.get(), true));
            } else if (stage == 2) {
                int reqRes = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CONSTRUCT_EVO3_RESISTANCES.get() : 7;
                list.add(new RequirementEntry(curRes >= reqRes, Component.translatable("evolution.tensura_ali_addon.requirement.resistances", curRes, reqRes)));
                list.add(skillReqEntry(player, storage, ExtraSkills.STRENGTHEN_BODY.get(), true));
            } else if (stage == 3) {
                int reqRes = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CONSTRUCT_EVO4_RESISTANCES.get() : 10;
                list.add(new RequirementEntry(awakened, Component.translatable("command.tensura_ali_addon.progress.req.awakened")));
                list.add(new RequirementEntry(curRes >= reqRes, Component.translatable("evolution.tensura_ali_addon.requirement.resistances", curRes, reqRes)));
                list.add(skillReqEntry(player, storage, ExtraSkills.STEEL_STRENGTH.get(), true));
            }
        } else if (ShadowbornRaceHandler.isShadowbornRace(player)) {
            boolean hasShadowHigher = SkillUtils.hasSkillFully(player, ModSkills.SHADOW_SOVEREIGN.get())
                    || SkillUtils.hasSkillFully(player, ModSkills.LORD_OF_SHADOWS.get());
            if (stage == 1) {
                int reqRes = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOWBORN_EVO2_RESISTANCES.get() : 3;
                list.add(new RequirementEntry(curRes >= reqRes, Component.translatable("evolution.tensura_ali_addon.requirement.resistances", curRes, reqRes)));
                list.add(skillReqEntry(player, storage, ModSkills.UMBRAL_DOMAIN.get(), true));
            } else if (stage == 2) {
                int reqRes = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOWBORN_EVO3_RESISTANCES.get() : 6;
                list.add(new RequirementEntry(curRes >= reqRes, Component.translatable("evolution.tensura_ali_addon.requirement.resistances", curRes, reqRes)));
                if (hasShadowHigher) {
                    list.add(new RequirementEntry(true, ExtraSkills.SHADOW_MOTION.get().getName()));
                } else {
                    list.add(skillReqEntry(player, storage, ExtraSkills.SHADOW_MOTION.get(), true));
                }
            } else if (stage == 3) {
                int reqRes = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOWBORN_EVO4_RESISTANCES.get() : 9;
                list.add(new RequirementEntry(awakened, Component.translatable("command.tensura_ali_addon.progress.req.awakened")));
                list.add(new RequirementEntry(curRes >= reqRes, Component.translatable("evolution.tensura_ali_addon.requirement.resistances", curRes, reqRes)));
                if (hasShadowHigher) {
                    list.add(new RequirementEntry(true, ExtraSkills.SPATIAL_MOTION.get().getName()));
                } else {
                    list.add(skillReqEntry(player, storage, ExtraSkills.SPATIAL_MOTION.get(), true));
                }
            }
        } else if (AstralRaceHandler.isAstralRace(player)) {
            if (stage == 1) {
                int reqRes = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ASTRAL_EVO2_RESISTANCES.get() : 3;
                list.add(new RequirementEntry(curRes >= reqRes, Component.translatable("evolution.tensura_ali_addon.requirement.resistances", curRes, reqRes)));
                list.add(skillReqEntry(player, storage, ModSkills.CELESTIAL_SEAL.get(), true));
            } else if (stage == 2) {
                int reqRes = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ASTRAL_EVO3_RESISTANCES.get() : 6;
                list.add(new RequirementEntry(curRes >= reqRes, Component.translatable("evolution.tensura_ali_addon.requirement.resistances", curRes, reqRes)));
                list.add(skillReqEntry(player, storage, ExtraSkills.THOUGHT_ACCELERATION.get(), true));
            } else if (stage == 3) {
                int reqRes = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ASTRAL_EVO4_RESISTANCES.get() : 9;
                boolean hasMagicRes = SkillUtils.hasSkillFully(player, ResistanceSkills.MAGIC_RESISTANCE.get())
                        || SkillUtils.hasSkillFully(player, ResistanceSkills.MAGIC_NULLIFICATION.get());
                list.add(new RequirementEntry(awakened, Component.translatable("command.tensura_ali_addon.progress.req.awakened")));
                list.add(new RequirementEntry(curRes >= reqRes, Component.translatable("evolution.tensura_ali_addon.requirement.resistances", curRes, reqRes)));
                list.add(new RequirementEntry(hasMagicRes, ResistanceSkills.MAGIC_RESISTANCE.get().getName()));
            }
        } else if (isChimera) {
            int curTraits = ChimeraGenomeClientState.getUnlockedTraitCount();
            int curKills = ChimeraGenomeClientState.getWeaponKills();
            if (stage == 1) {
                int reqTraits = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO2_TRAITS.get() : 3;
                int reqKills = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO2_KILLS.get() : 75;
                list.add(new RequirementEntry(curTraits >= reqTraits, Component.translatable("evolution.tensura_ali_addon.requirement.chimera_traits", curTraits, reqTraits)));
                list.add(new RequirementEntry(curKills >= reqKills, Component.translatable("evolution.tensura_ali_addon.requirement.chimera_kills", curKills, reqKills)));
            } else if (stage == 2) {
                int reqTraits = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO3_TRAITS.get() : 6;
                int reqKills = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO3_KILLS.get() : 250;
                list.add(new RequirementEntry(curTraits >= reqTraits, Component.translatable("evolution.tensura_ali_addon.requirement.chimera_traits", curTraits, reqTraits)));
                list.add(new RequirementEntry(curKills >= reqKills, Component.translatable("evolution.tensura_ali_addon.requirement.chimera_kills", curKills, reqKills)));
                list.add(skillReqEntry(player, storage, ModSkills.CHIMERIC_SYNTHESIS.get(), true));
                list.add(skillReqEntry(player, storage, ModSkills.SHIFTING_FLESH.get(), true));
                boolean hasNoct = ChimeraGenomeClientState.isTraitUnlocked(ChimeraTrait.NOCTURNAL);
                list.add(new RequirementEntry(hasNoct, Component.translatable("evolution.tensura_ali_addon.requirement.chimera_specific_trait",
                        Component.translatable(ChimeraTrait.NOCTURNAL.getNameKey()), hasNoct ? "\u2714" : "\u2718")));
                boolean hasArc = ChimeraGenomeClientState.isTraitUnlocked(ChimeraTrait.ARCANE_CORE);
                list.add(new RequirementEntry(hasArc, Component.translatable("evolution.tensura_ali_addon.requirement.chimera_specific_trait",
                        Component.translatable(ChimeraTrait.ARCANE_CORE.getNameKey()), hasArc ? "\u2714" : "\u2718")));
            } else if (stage == 3) {
                int reqTraits = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO4_TRAITS.get() : 10;
                int reqKills = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO4_KILLS.get() : 650;
                int availFusions = ChimeraGenomeClientState.getAvailableFusionCount();
                list.add(new RequirementEntry(awakened, Component.translatable("command.tensura_ali_addon.progress.req.awakened")));
                list.add(new RequirementEntry(curTraits >= reqTraits, Component.translatable("evolution.tensura_ali_addon.requirement.chimera_traits", curTraits, reqTraits)));
                list.add(new RequirementEntry(availFusions >= 1, Component.translatable("evolution.tensura_ali_addon.requirement.chimera_fusions", availFusions, 1)));
                list.add(new RequirementEntry(curKills >= reqKills, Component.translatable("evolution.tensura_ali_addon.requirement.chimera_kills", curKills, reqKills)));
            } else if (stage == 4) {
                int reqTraits = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO5_TRAITS.get() : ChimeraTrait.values().length;
                int reqKills = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_EVO5_KILLS.get() : 1500;
                int availFusions = ChimeraGenomeClientState.getAvailableFusionCount();
                list.add(new RequirementEntry(awakened, Component.translatable("command.tensura_ali_addon.progress.req.awakened")));
                list.add(new RequirementEntry(curTraits >= reqTraits, Component.translatable("evolution.tensura_ali_addon.requirement.chimera_traits", curTraits, reqTraits)));
                list.add(new RequirementEntry(availFusions >= 2, Component.translatable("evolution.tensura_ali_addon.requirement.chimera_fusions", availFusions, 2)));
                list.add(new RequirementEntry(curKills >= reqKills, Component.translatable("evolution.tensura_ali_addon.requirement.chimera_kills", curKills, reqKills)));
            }
            appendChimeraPredatorProgress(player, list);
        }

        return new DetailViewData(
                icon,
                raceName,
                Component.translatable("gui.tensura_ali_addon.race.detail_title", stage, stage + 1),
                list
        );
    }

    private static void appendChimeraPredatorProgress(LocalPlayer player, List<RequirementEntry> list) {
        int mimics = ChimeraGenomeClientState.getMimickedSkillsCount();
        if (ChimeraGenomeClientState.hasChimericPredator()) {
            list.add(new RequirementEntry(true, Component.translatable(
                    "command.tensura_ali_addon.progress.chimera_predator_done",
                    ModSkills.CHIMERIC_PREDATOR.get().getName(), mimics)));
        } else if (SkillUtils.hasSkillPermanently(player, UniqueSkills.PREDATOR.get())) {
            int reqMimics = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_CHIMERIC_PREDATOR_MIN_MIMICS.get() : 20;
            list.add(new RequirementEntry(ChimeraGenomeClientState.canConvertChimericPredator(),
                    Component.translatable("command.tensura_ali_addon.progress.chimera_predator_convert", mimics, reqMimics)));
        } else {
            int reqMimics = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_PREDATOR_UNLOCK_MIN_MIMICS.get() : 10;
            boolean mimicUnlocked = ChimeraGenomeClientState.isTraitUnlocked(ChimeraTrait.MIMIC_CELL);
            list.add(new RequirementEntry(mimicUnlocked && mimics >= reqMimics,
                    Component.translatable("command.tensura_ali_addon.progress.chimera_predator_unlock", mimics, reqMimics)));
        }
    }

    private static RequirementEntry epEntry(double currentEp, double requiredEp) {
        return new RequirementEntry(
                currentEp >= requiredEp,
                Component.translatable("message.tensura_ali_addon.possession_req_ep",
                        formatCompact(currentEp), formatCompact(requiredEp))
        );
    }

    private static RequirementEntry skillReqEntry(LocalPlayer player, SkillStorage storage, ManasSkill skill, boolean requireMastered) {
        Optional<ManasSkillInstance> instOpt = storage.getSkill(skill);
        if (instOpt.isEmpty() || instOpt.get().getMastery() < 0.0D) {
            return new RequirementEntry(false, Component.translatable(
                    requireMastered ? "command.tensura_ali_addon.progress.req.skill_mastery"
                            : "command.tensura_ali_addon.progress.req.skill_unlocked",
                    skill.getName(), 0, 100));
        }
        ManasSkillInstance inst = instOpt.get();
        int cur = (int) Math.max(0.0D, inst.getMastery());
        int max = Math.max(1, inst.getMaxMastery());
        boolean met = !requireMastered || inst.isMastered(player);
        return new RequirementEntry(met, Component.translatable(
                requireMastered ? "command.tensura_ali_addon.progress.req.skill_mastery"
                        : "command.tensura_ali_addon.progress.req.skill_unlocked",
                skill.getName(), cur, max));
    }

    private List<SkillLineRow> buildSkillLines(LocalPlayer player) {
        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        List<SkillLineRow> list = new ArrayList<>(5);

        list.add(buildLine(
                DETAIL_ADAPTATION, player, storage,
                Component.translatable("gui.tensura_ali_addon.line.adaptation"),
                ModSkills.ADAPTIVE_PULSE.get(), ICON_ADAPT_PULSE,
                ModSkills.ADAPTIVE_RESISTANCE.get(), ICON_ADAPT_UNIQUE,
                ModSkills.LORD_OF_ADAPTATION.get(), ICON_ADAPT_ULT
        ));
        list.add(buildLine(
                DETAIL_POSSESSION, player, storage,
                Component.translatable("gui.tensura_ali_addon.line.possession"),
                null, null,
                ModSkills.USURPING_POSSESSION.get(), ICON_POSSESS_UNIQUE,
                ModSkills.LORD_OF_POSSESSION.get(), ICON_POSSESS_ULT
        ));
        list.add(buildLine(
                DETAIL_COMMAND, player, storage,
                Component.translatable("gui.tensura_ali_addon.line.command"),
                null, null,
                null, null,
                ModSkills.LORD_OF_COMMAND.get(), ICON_COMMAND_ULT
        ));
        list.add(buildLine(
                DETAIL_SHADOW, player, storage,
                Component.translatable("gui.tensura_ali_addon.line.shadow"),
                ModSkills.UMBRAL_DOMAIN.get(), ICON_UMBRAL_DOMAIN,
                ModSkills.SHADOW_SOVEREIGN.get(), ICON_SHADOW_UNIQUE,
                ModSkills.LORD_OF_SHADOWS.get(), ICON_SHADOW_ULT
        ));
        list.add(buildLine(
                DETAIL_ARTIFICE, player, storage,
                Component.translatable("gui.tensura_ali_addon.line.artifice"),
                ModSkills.CORE_OVERLOAD.get(), ICON_CORE_OVERLOAD,
                null, null,
                ModSkills.LORD_OF_ARTIFICE.get(), ICON_ARTIFICE_ULT
        ));

        return list;
    }

    private SkillLineRow buildLine(
            int detailId,
            LocalPlayer player,
            SkillStorage storage,
            Component title,
            ManasSkill intrinsicSkill, ResourceLocation intrinsicTex,
            ManasSkill uniqueSkill, ResourceLocation uniqueTex,
            ManasSkill ultSkill, ResourceLocation ultTex
    ) {
        ManasSkill activeSkill = null;
        ResourceLocation iconLoc = ultTex;
        String tierName;
        int tierColor;

        if (ultSkill != null && SkillUtils.hasSkillFully(player, ultSkill)) {
            activeSkill = ultSkill;
            iconLoc = ultTex;
            tierName = "Ultimate";
            tierColor = 0xFFFFD86B;
        } else if (uniqueSkill != null && SkillUtils.hasSkillFully(player, uniqueSkill)) {
            activeSkill = uniqueSkill;
            iconLoc = uniqueTex;
            tierName = "Unique";
            tierColor = 0xFF5CE8E0;
        } else if (intrinsicSkill != null && SkillUtils.hasSkillFully(player, intrinsicSkill)) {
            activeSkill = intrinsicSkill;
            iconLoc = intrinsicTex;
            tierName = "Intrinsic";
            tierColor = 0xFFF0B478;
        } else {
            iconLoc = uniqueTex != null ? uniqueTex : ultTex;
            tierName = Component.translatable("gui.tensura_ali_addon.skill.locked").getString();
            tierColor = 0xFF7B909E;
        }

        float ratio = 0.0F;
        String rightLabel = tierName;
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(title.copy().withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));

        if (activeSkill != null) {
            Optional<ManasSkillInstance> instOpt = storage.getSkill(activeSkill);
            if (instOpt.isPresent()) {
                ManasSkillInstance inst = instOpt.get();
                int maxM = Math.max(1, inst.getMaxMastery());
                int curM = Math.max(0, (int) inst.getMastery());
                ratio = Math.min(1.0F, (float) curM / (float) maxM);
                rightLabel = curM + "/" + maxM;
                tooltip.add(Component.literal(activeSkill.getName().getString() + " (" + tierName + ")")
                        .withStyle(ChatFormatting.GOLD));
                tooltip.add(Component.translatable("gui.tensura_ali_addon.skill.mastery", curM, maxM)
                        .withStyle(ChatFormatting.GREEN));
            }
        } else {
            tooltip.add(Component.translatable("gui.tensura_ali_addon.skill.not_unlocked")
                    .withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("gui.tensura_ali_addon.click_details").withStyle(ChatFormatting.YELLOW));

        return new SkillLineRow(
                detailId,
                iconLoc,
                title,
                tierName,
                tierColor,
                ratio,
                rightLabel,
                tooltip
        );
    }

    // ==================== TAB 1: GATEWAYS & RELICS ====================

    private List<Component> renderGatewaysAndRelicsTab(GuiGraphics g, LocalPlayer player, int mouseX, int mouseY) {
        int contentX = leftPos + 10;
        int contentY = topPos + 33;
        int contentW = WIN_W - 20;

        List<GatewayRowSnapshot> allGateways = cachedGatewayRows;
        int completedCount = cachedCompletedGateways;

        // Top Summary Bar (224 x 22)
        drawInnerCard(g, contentX, contentY, contentW, 22, 0xFF144B60);
        String gwTitle = Component.translatable("gui.tensura_ali_addon.gateways.header", completedCount, allGateways.size()).getString();
        g.drawString(this.font, gwTitle, contentX + 6, contentY + 4, 0xFFE8FFFF, true);
        float gwRatio = allGateways.isEmpty() ? 0.0F : (float) completedCount / (float) allGateways.size();
        drawEmeraldBar(g, contentX + 6, contentY + 13, 120, gwRatio);

        // Active Relic Tier badge on right
        int equippedMask = cachedEquippedMask;
        String tierStr;
        int tierCol;
        if ((equippedMask & RelicBitmasks.MASK_ADVANCED) != 0) {
            tierStr = Component.translatable("gui.tensura_ali_addon.relics.tier_crown").getString();
            tierCol = 0xFFFFE280;
        } else if ((equippedMask & RelicBitmasks.MASK_INTERMEDIATE) != 0) {
            tierStr = Component.translatable("gui.tensura_ali_addon.relics.tier_intermediate").getString();
            tierCol = 0xFFD48CFF;
        } else if ((equippedMask & RelicBitmasks.MASK_BASIC) != 0) {
            tierStr = Component.translatable("gui.tensura_ali_addon.relics.tier_basic").getString();
            tierCol = 0xFF66E2F0;
        } else {
            tierStr = Component.translatable("gui.tensura_ali_addon.relics.tier_none").getString();
            tierCol = 0xFF7B909E;
        }
        int tw = this.font.width(tierStr);
        g.drawString(this.font, tierStr, contentX + contentW - tw - 6, contentY + 7, tierCol, true);

        // Split bottom area: Left = Scrollable Gateways (140px), Right = 3x3 Relics Grid (80px)
        int splitY = contentY + 26;
        int listW = 140;
        int listH = 118;
        drawInnerCard(g, contentX, splitY, listW, listH, 0xFF103D4F);

        List<Component> hovered = null;

        int maxScroll = Math.max(0, allGateways.size() - VISIBLE_GATEWAY_ROWS);
        if (gatewayScrollOffset > maxScroll) {
            gatewayScrollOffset = maxScroll;
        }

        int rowY = splitY + 4;
        for (int i = 0; i < VISIBLE_GATEWAY_ROWS && (gatewayScrollOffset + i) < allGateways.size(); i++) {
            GatewayRowSnapshot gw = allGateways.get(gatewayScrollOffset + i);
            String gwId = gw.id();
            boolean isDone = gw.done();
            boolean isLocked = gw.locked();

            boolean rowHover = mouseX >= contentX + 2 && mouseX <= contentX + listW - 6
                    && mouseY >= rowY && mouseY <= rowY + 11;
            if (rowHover) {
                g.fill(contentX + 2, rowY - 1, contentX + listW - 5, rowY + 11, 0x442FB8C4);
            }

            String marker = isDone ? "\u2714 " : (isLocked ? "\u2718 " : "\u25CB ");
            int col = isDone ? 0xFF5CE88A : (isLocked ? 0xFFE86464 : 0xFF78E2F0);
            String gwName = Component.translatable(TensuraAliAddon.MOD_ID + "." + gwId).getString();
            String clipped = clipText(marker + gwName, listW - 12);
            g.drawString(this.font, clipped, contentX + 4, rowY + 1, col, false);

            if (rowHover) {
                List<Component> tip = new ArrayList<>();
                tip.add(Component.translatable(TensuraAliAddon.MOD_ID + "." + gwId)
                        .withStyle(isDone ? ChatFormatting.GREEN : (isLocked ? ChatFormatting.RED : ChatFormatting.AQUA), ChatFormatting.BOLD));
                if (isDone) {
                    tip.add(Component.translatable("gui.tensura_ali_addon.gateway.status_done").withStyle(ChatFormatting.GREEN));
                } else if (isLocked) {
                    tip.add(Component.translatable("gui.tensura_ali_addon.gateway.status_locked").withStyle(ChatFormatting.RED));
                    for (String reqAdv : gw.decision().missingAdvancements()) {
                        tip.add(Component.literal(" - " + reqAdv).withStyle(ChatFormatting.GRAY));
                    }
                    for (String reqGw : gw.decision().missingGateways()) {
                        tip.add(Component.literal(" - ")
                                .append(Component.translatable(TensuraAliAddon.MOD_ID + "." + reqGw))
                                .withStyle(ChatFormatting.YELLOW));
                    }
                } else {
                    tip.add(Component.translatable("gui.tensura_ali_addon.gateway.status_unlocked").withStyle(ChatFormatting.AQUA));
                }
                hovered = tip;
            }
            rowY += 12;
        }

        if (maxScroll > 0) {
            int trackX = contentX + listW - 4;
            int trackTop = splitY + 4;
            int trackH = listH - 8;
            g.fill(trackX, trackTop, trackX + 2, trackTop + trackH, 0xFF0A202B);
            int thumbH = Math.max(14, (trackH * VISIBLE_GATEWAY_ROWS) / allGateways.size());
            int thumbY = trackTop + (int) (((double) gatewayScrollOffset / maxScroll) * (trackH - thumbH));
            g.fill(trackX, thumbY, trackX + 2, thumbY + thumbH, 0xFF3CC2D4);
        }

        // Right 3x3 Relics Panel (80 x 118)
        int relicX = contentX + listW + 4;
        int relicW = contentW - listW - 4;
        drawInnerCard(g, relicX, splitY, relicW, listH, 0xFF103D4F);
        Component relHeader = Component.translatable("gui.tensura_ali_addon.relics.header");
        int rhW = this.font.width(relHeader);
        g.drawString(this.font, relHeader, relicX + (relicW - rhW) / 2, splitY + 5, 0xFFFFE28A, true);

        ItemStack[] stacks = cachedRelicStacks;
        if (stacks != null) {
            int gridStartX = relicX + (relicW - (3 * 22 - 4)) / 2;
            int gridStartY = splitY + 20;
            for (int idx = 0; idx < stacks.length; idx++) {
                ItemStack stack = stacks[idx];
                int colIdx = idx % 3;
                int rowIdx = idx / 3;
                int sx = gridStartX + colIdx * 22;
                int sy = gridStartY + rowIdx * 24;

                int bit = CuriosCompat.relicBitFor(stack.getItem());
                boolean equipped = (equippedMask & bit) != 0;
                boolean inInv = (cachedInventoryMask & bit) != 0;
                boolean slotHover = mouseX >= sx && mouseX <= sx + 18 && mouseY >= sy && mouseY <= sy + 18;

                int slotBorder = equipped ? 0xFFE8C048 : (slotHover ? 0xFF4CE0F0 : (inInv ? 0xFF28728A : 0xFF183442));
                int slotBg = equipped ? 0xFF163848 : 0xFF0A1D28;
                g.fill(sx, sy, sx + 18, sy + 18, slotBorder);
                g.fill(sx + 1, sy + 1, sx + 17, sy + 17, slotBg);

                g.renderItem(stack, sx + 1, sy + 1);
                if (!equipped && !inInv) {
                    g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x77050F16);
                }

                if (slotHover) {
                    List<Component> tip = new ArrayList<>();
                    tip.add(stack.getHoverName().copy().withStyle(equipped ? ChatFormatting.GOLD : ChatFormatting.AQUA));
                    if (equipped) {
                        tip.add(Component.translatable("gui.tensura_ali_addon.relic.equipped").withStyle(ChatFormatting.GREEN));
                    } else if (inInv) {
                        tip.add(Component.translatable("gui.tensura_ali_addon.relic.in_inventory").withStyle(ChatFormatting.YELLOW));
                    } else {
                        tip.add(Component.translatable("gui.tensura_ali_addon.relic.not_owned").withStyle(ChatFormatting.GRAY));
                    }
                    hovered = tip;
                }
            }
        }

        Component hint = Component.translatable("gui.tensura_ali_addon.scroll_hint");
        int hw = this.font.width(hint);
        g.drawString(this.font, hint, relicX + (relicW - hw) / 2, splitY + listH - 13, 0xFF6B8A9C, false);

        return hovered;
    }

    private void drawInnerCard(GuiGraphics g, int x, int y, int w, int h, int borderColor) {
        g.fill(x, y, x + w, y + h, borderColor);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF09222F);
    }

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, path);
    }

    private static int getCustomRaceStage(LocalPlayer player) {
        int s = AdapterRaceHandler.getAdapterStage(player);
        if (s > 0) return s;
        s = ConstructRaceHandler.getConstructStage(player);
        if (s > 0) return s;
        s = ShadowbornRaceHandler.getShadowbornStage(player);
        if (s > 0) return s;
        s = AstralRaceHandler.getAstralStage(player);
        if (s > 0) return s;
        return ChimeraRaceHandler.getChimeraStage(player);
    }

    private static double getNextRaceEpTarget(LocalPlayer player, int stage) {
        if (stage <= 0 || !AliAddonConfig.SPEC.isLoaded()) {
            return 0.0D;
        }
        if (ChimeraRaceHandler.isChimeraRace(player)) {
            if (stage >= 5) {
                return 0.0D;
            }
            return switch (stage) {
                case 1 -> AliAddonConfig.CHIMERA_EVO2_EP.get();
                case 2 -> AliAddonConfig.CHIMERA_EVO3_EP.get();
                case 3 -> AliAddonConfig.CHIMERA_EVO4_EP.get();
                default -> AliAddonConfig.CHIMERA_EVO5_EP.get();
            };
        }
        if (stage >= 4) {
            return 0.0D;
        }
        if (AdapterRaceHandler.isAdapterRace(player)) {
            return switch (stage) {
                case 1 -> AliAddonConfig.ADAPTER_EVO2_EP.get();
                case 2 -> AliAddonConfig.ADAPTER_EVO3_EP.get();
                default -> AliAddonConfig.ADAPTER_EVO4_EP.get();
            };
        }
        if (ConstructRaceHandler.isConstructRace(player)) {
            return switch (stage) {
                case 1 -> AliAddonConfig.CONSTRUCT_EVO2_EP.get();
                case 2 -> AliAddonConfig.CONSTRUCT_EVO3_EP.get();
                default -> AliAddonConfig.CONSTRUCT_EVO4_EP.get();
            };
        }
        if (ShadowbornRaceHandler.isShadowbornRace(player)) {
            return switch (stage) {
                case 1 -> AliAddonConfig.SHADOWBORN_EVO2_EP.get();
                case 2 -> AliAddonConfig.SHADOWBORN_EVO3_EP.get();
                default -> AliAddonConfig.SHADOWBORN_EVO4_EP.get();
            };
        }
        if (AstralRaceHandler.isAstralRace(player)) {
            return switch (stage) {
                case 1 -> AliAddonConfig.ASTRAL_EVO2_EP.get();
                case 2 -> AliAddonConfig.ASTRAL_EVO3_EP.get();
                default -> AliAddonConfig.ASTRAL_EVO4_EP.get();
            };
        }
        return 0.0D;
    }

    private String clipText(String text, int maxWidth) {
        if (this.font.width(text) <= maxWidth) {
            return text;
        }
        String suffix = "...";
        int limit = Math.max(8, maxWidth - this.font.width(suffix));
        return this.font.plainSubstrByWidth(text, limit) + suffix;
    }

    private static String formatCompact(double value) {
        if (value >= 1_000_000.0D) {
            return String.format(Locale.ROOT, "%.2fM", value / 1_000_000.0D);
        }
        if (value >= 1_000.0D) {
            return String.format(Locale.ROOT, "%.1fK", value / 1_000.0D);
        }
        return String.valueOf((long) Math.floor(value));
    }
}
