package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRacialActive;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.ArrayList;
import java.util.List;

/**
 * Compact, dynamic Tensura-styled HUD overlay rendered above the hotbar by default
 * (configurable to TOP_LEFT or TOP_RIGHT). Zero per-frame allocations when idle, and
 * caches built pills + widths until HudStatusClientState's version changes.
 */
public final class AliranHudOverlay {
    public static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "aliran_status_hud");

    private static final ResourceLocation ICON_UMBRAL =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/intrinsic/umbral_domain.png");
    private static final ResourceLocation ICON_SHADOW_UNIQUE =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/unique/shadow_sovereign.png");
    private static final ResourceLocation ICON_SHADOW_ULT =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/ultimate/lord_of_shadows.png");
    private static final ResourceLocation ICON_CELESTIAL =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/intrinsic/celestial_seal.png");
    private static final ResourceLocation ICON_ADAPT_UNIQUE =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/unique/adaptive_resistance.png");
    private static final ResourceLocation ICON_ADAPT_ULT =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/ultimate/lord_of_adaptation.png");
    private static final ResourceLocation ICON_CHIMERA_SYNTHESIS =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/intrinsic/chimeric_synthesis.png");
    private static final ResourceLocation ICON_SHIFTING_FLESH =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/intrinsic/shifting_flesh.png");

    private record HudPill(
            ResourceLocation icon,
            String text,
            int width,
            int borderColor,
            int textColor,
            float progressRatio, // < 0 means no mini progress bar
            int barColor
    ) {
    }

    private static int lastBuiltVersion = Integer.MIN_VALUE;
    private static int lastChimeraVersion = Integer.MIN_VALUE;
    private static String lastLangCode = "";
    private static List<HudPill> cachedPills = List.of();
    private static int cachedTotalWidth = 0;

    private AliranHudOverlay() {
    }

    public static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, LAYER_ID, AliranHudOverlay::render);
    }

    private static boolean hasActiveChimeraHudStatus() {
        boolean showSurge = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.HUD_SHOW_CHIMERA_SURGE.get();
        boolean showActiveCd = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.HUD_SHOW_CHIMERA_ACTIVE_CD.get();
        return (showSurge && ChimeraGenomeClientState.getSurgeRemainingTicks() > 0)
                || (showActiveCd && ChimeraGenomeClientState.getActiveCooldownRemainingTicks() > 0);
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) {
            return;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.HUD_OVERLAY_ENABLED.get()) {
            return;
        }
        if (!HudStatusClientState.hasAnyActiveStatus() && !hasActiveChimeraHudStatus()) {
            return;
        }

        Font font = mc.font;
        int stateVersion = HudStatusClientState.getVersion();
        int chimeraVersion = ChimeraGenomeClientState.getVersion();
        String langCode = mc.getLanguageManager().getSelected();
        if (stateVersion != lastBuiltVersion || chimeraVersion != lastChimeraVersion || !langCode.equals(lastLangCode)) {
            rebuildCache(font);
            lastBuiltVersion = stateVersion;
            lastChimeraVersion = chimeraVersion;
            lastLangCode = langCode;
        }

        List<HudPill> pills = cachedPills;
        if (pills.isEmpty()) {
            return;
        }

        String pos = AliAddonConfig.SPEC.isLoaded()
                ? AliAddonConfig.HUD_OVERLAY_POSITION.get()
                : "ABOVE_HOTBAR";

        int screenW = graphics.guiWidth();
        int screenH = graphics.guiHeight();
        int pillH = 18;
        int gap = 4;

        if ("TOP_LEFT".equalsIgnoreCase(pos) || "TOP_RIGHT".equalsIgnoreCase(pos)) {
            boolean right = "TOP_RIGHT".equalsIgnoreCase(pos);
            int y = right ? 32 : 8;
            for (int i = 0; i < pills.size(); i++) {
                HudPill pill = pills.get(i);
                int x = right ? (screenW - pill.width() - 8) : 8;
                drawPill(graphics, font, pill, x, y, pill.width(), pillH);
                y += pillH + 3;
            }
        } else {
            int x = (screenW - cachedTotalWidth) / 2;
            int y = mc.player.isCreative() ? (screenH - 44) : (screenH - 64);
            for (int i = 0; i < pills.size(); i++) {
                HudPill pill = pills.get(i);
                drawPill(graphics, font, pill, x, y, pill.width(), pillH);
                x += pill.width() + gap;
            }
        }
    }

    private static void rebuildCache(Font font) {
        List<HudPill> list = new ArrayList<>(4);

        boolean showUmbral = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.HUD_SHOW_UMBRAL_DOMAIN.get();
        int umbralTicks = HudStatusClientState.getUmbralDomainTicks();
        if (showUmbral && umbralTicks > 0) {
            String roman = toRoman(HudStatusClientState.getUmbralDomainStage());
            String label = Component.translatable("hud.tensura_ali_addon.umbral_domain",
                    roman, formatTenthsSeconds(umbralTicks)).getString();
            list.add(new HudPill(ICON_UMBRAL, label, measurePillWidth(font, label), 0xFF9E56D8, 0xFFEAD4FF, -1.0F, 0));
        }

        boolean showAmbush = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.HUD_SHOW_SHADOW_AMBUSH.get();
        int ambushTicks = HudStatusClientState.getShadowAmbushTicks();
        if (showAmbush && ambushTicks > 0) {
            boolean ult = HudStatusClientState.isShadowAmbushUltimate();
            String label = Component.translatable("hud.tensura_ali_addon.shadow_ambush",
                    formatTenthsSeconds(ambushTicks)).getString();
            list.add(new HudPill(
                    ult ? ICON_SHADOW_ULT : ICON_SHADOW_UNIQUE,
                    label,
                    measurePillWidth(font, label),
                    ult ? 0xFFD9A028 : 0xFF8B42D8,
                    ult ? 0xFFFFE694 : 0xFFE4C8FF,
                    -1.0F,
                    0
            ));
        }

        boolean showEnv = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.HUD_SHOW_ENV_STATE.get();
        if (showEnv) {
            int env = HudStatusClientState.getEnvState();
            if (env == HudStatusClientState.ENV_SHADOWBORN_SUNLIGHT) {
                String label = Component.translatable("hud.tensura_ali_addon.env.sunlight").getString();
                list.add(new HudPill(ICON_UMBRAL, label, measurePillWidth(font, label), 0xFFD85C3A, 0xFFFFB496, -1.0F, 0));
            } else if (env == HudStatusClientState.ENV_ASTRAL_STARLIGHT) {
                String label = Component.translatable("hud.tensura_ali_addon.env.starlight").getString();
                list.add(new HudPill(ICON_CELESTIAL, label, measurePillWidth(font, label), 0xFF4EC4F0, 0xFFD6F8FF, -1.0F, 0));
            } else if (env == HudStatusClientState.ENV_ASTRAL_UNDERGROUND) {
                String label = Component.translatable("hud.tensura_ali_addon.env.underground").getString();
                list.add(new HudPill(ICON_CELESTIAL, label, measurePillWidth(font, label), 0xFFB84C58, 0xFFFFB8C0, -1.0F, 0));
            }
        }

        boolean showAdapt = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.HUD_SHOW_ADAPTATION_PROGRESS.get();
        if (showAdapt && HudStatusClientState.hasActiveAdaptationIndicator()) {
            String skillName = shortenSkillName(HudStatusClientState.getAdaptSkillKey());
            int cur = HudStatusClientState.getAdaptCurrent();
            int req = Math.max(1, HudStatusClientState.getAdaptRequired());
            boolean isNull = HudStatusClientState.isAdaptIsNullification();
            String label = skillName + " " + cur + "/" + req;
            float ratio = Math.max(0.0F, Math.min(1.0F, (float) cur / (float) req));
            list.add(new HudPill(
                    isNull ? ICON_ADAPT_ULT : ICON_ADAPT_UNIQUE,
                    label,
                    measurePillWidth(font, label),
                    isNull ? 0xFFC89020 : 0xFF1A8C96,
                    isNull ? 0xFFFFE89A : 0xFFA8F8FF,
                    ratio,
                    isNull ? 0xFFE8B430 : 0xFF3DC262
            ));
        }

        boolean showChimeraSurge = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.HUD_SHOW_CHIMERA_SURGE.get();
        int surgeTicks = ChimeraGenomeClientState.getSurgeRemainingTicks();
        if (showChimeraSurge && surgeTicks > 0) {
            String label = Component.translatable("hud.tensura_ali_addon.chimera_surge",
                    formatTenthsSeconds(surgeTicks)).getString();
            float ratio = Math.max(0.0F, Math.min(1.0F, surgeTicks / 200.0F));
            list.add(new HudPill(
                    ICON_CHIMERA_SYNTHESIS,
                    label,
                    measurePillWidth(font, label),
                    0xFFD96448,
                    0xFFFFDEC2,
                    ratio,
                    0xFFE84A3A
            ));
        }

        boolean showChimeraCd = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.HUD_SHOW_CHIMERA_ACTIVE_CD.get();
        int activeCdTicks = ChimeraGenomeClientState.getActiveCooldownRemainingTicks();
        if (showChimeraCd && activeCdTicks > 0) {
            ChimeraRacialActive active = ChimeraGenomeClientState.getSelectedRacialActive();
            String activeName = shortenSkillName(Component.translatable(active.getNameKey()).getString());
            String label = Component.translatable("hud.tensura_ali_addon.chimera_active_cd",
                    activeName, formatTenthsSeconds(activeCdTicks)).getString();
            float maxTicks = Math.max(20.0F, active.getCooldownSeconds() * 20.0F);
            float ratio = Math.max(0.0F, Math.min(1.0F, activeCdTicks / maxTicks));
            list.add(new HudPill(
                    ICON_SHIFTING_FLESH,
                    label,
                    measurePillWidth(font, label),
                    0xFFA63A48,
                    0xFFE8D8C8,
                    ratio,
                    0xFFD99A4E
            ));
        }

        int totalW = 0;
        for (int i = 0; i < list.size(); i++) {
            totalW += list.get(i).width();
            if (i > 0) {
                totalW += 4;
            }
        }
        cachedPills = list;
        cachedTotalWidth = totalW;
    }

    private static String formatTenthsSeconds(int ticks) {
        int tenths = (Math.max(0, ticks) + 1) / 2;
        return (tenths / 10) + "." + (tenths % 10);
    }

    private static int measurePillWidth(Font font, String text) {
        return 22 + font.width(text) + 6;
    }

    private static void drawPill(GuiGraphics g, Font font, HudPill pill, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xD8081C26);
        g.fill(x, y, x + w, y + 1, pill.borderColor());
        g.fill(x, y + h - 1, x + w, y + h, 0xE021262B);
        g.fill(x, y, x + 1, y + h, pill.borderColor());
        g.fill(x + w - 1, y, x + w, y + h, 0xE021262B);

        g.blit(pill.icon(), x + 3, y + 3, 12, 12, 0.0F, 0.0F, 32, 32, 32, 32);

        int textY = pill.progressRatio() >= 0.0F ? (y + 3) : (y + 5);
        g.drawString(font, pill.text(), x + 19, textY, pill.textColor(), true);

        if (pill.progressRatio() >= 0.0F) {
            int barX = x + 19;
            int barY = y + h - 4;
            int barW = w - 23;
            g.fill(barX, barY, barX + barW, barY + 2, 0xFF10242A);
            int fillW = Math.max(1, Math.round(barW * pill.progressRatio()));
            g.fill(barX, barY, barX + fillW, barY + 2, pill.barColor());
        }
    }

    private static String shortenSkillName(String name) {
        if (name == null) {
            return "";
        }
        String trimmed = name.trim();
        if (trimmed.length() <= 16) {
            return trimmed;
        }
        return trimmed.substring(0, 15) + ".";
    }

    private static String toRoman(int stage) {
        return switch (stage) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            default -> "IV";
        };
    }
}
