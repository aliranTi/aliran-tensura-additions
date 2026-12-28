package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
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
import java.util.Locale;

/**
 * Compact, dynamic Tensura-styled HUD overlay rendered above the hotbar by default
 * (configurable to TOP_LEFT or TOP_RIGHT). Draws nothing when no tracked state is active.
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

    private record HudPill(
            ResourceLocation icon,
            String text,
            int borderColor,
            int textColor,
            float progressRatio, // < 0 means no mini progress bar
            int barColor
    ) {
    }

    private AliranHudOverlay() {
    }

    public static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, LAYER_ID, AliranHudOverlay::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) {
            return;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.HUD_OVERLAY_ENABLED.get()) {
            return;
        }

        List<HudPill> pills = collectActivePills();
        if (pills.isEmpty()) {
            return;
        }

        Font font = mc.font;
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
            for (HudPill pill : pills) {
                int w = measurePillWidth(font, pill);
                int x = right ? (screenW - w - 8) : 8;
                drawPill(graphics, font, pill, x, y, w, pillH);
                y += pillH + 3;
            }
        } else {
            // Default: compact horizontal row centered neatly above the hotbar & survival bars
            int totalW = 0;
            int[] widths = new int[pills.size()];
            for (int i = 0; i < pills.size(); i++) {
                widths[i] = measurePillWidth(font, pills.get(i));
                totalW += widths[i];
                if (i > 0) totalW += gap;
            }
            int x = (screenW - totalW) / 2;
            // Place cleanly above health/armor/food rows (creative has no survival bars)
            int y = mc.player.isCreative() ? (screenH - 44) : (screenH - 64);
            for (int i = 0; i < pills.size(); i++) {
                drawPill(graphics, font, pills.get(i), x, y, widths[i], pillH);
                x += widths[i] + gap;
            }
        }
    }

    private static List<HudPill> collectActivePills() {
        List<HudPill> list = new ArrayList<>(4);

        boolean showUmbral = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.HUD_SHOW_UMBRAL_DOMAIN.get();
        if (showUmbral && HudStatusClientState.getUmbralDomainTicks() > 0) {
            double secs = HudStatusClientState.getUmbralDomainTicks() / 20.0D;
            String roman = toRoman(HudStatusClientState.getUmbralDomainStage());
            String label = Component.translatable("hud.tensura_ali_addon.umbral_domain",
                    roman, String.format(Locale.ROOT, "%.1f", secs)).getString();
            list.add(new HudPill(ICON_UMBRAL, label, 0xFF9E56D8, 0xFFEAD4FF, -1.0F, 0));
        }

        boolean showAmbush = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.HUD_SHOW_SHADOW_AMBUSH.get();
        if (showAmbush && HudStatusClientState.getShadowAmbushTicks() > 0) {
            double secs = HudStatusClientState.getShadowAmbushTicks() / 20.0D;
            boolean ult = HudStatusClientState.isShadowAmbushUltimate();
            String label = Component.translatable("hud.tensura_ali_addon.shadow_ambush",
                    String.format(Locale.ROOT, "%.1f", secs)).getString();
            list.add(new HudPill(
                    ult ? ICON_SHADOW_ULT : ICON_SHADOW_UNIQUE,
                    label,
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
                list.add(new HudPill(ICON_UMBRAL, label, 0xFFD85C3A, 0xFFFFB496, -1.0F, 0));
            } else if (env == HudStatusClientState.ENV_ASTRAL_STARLIGHT) {
                String label = Component.translatable("hud.tensura_ali_addon.env.starlight").getString();
                list.add(new HudPill(ICON_CELESTIAL, label, 0xFF4EC4F0, 0xFFD6F8FF, -1.0F, 0));
            } else if (env == HudStatusClientState.ENV_ASTRAL_UNDERGROUND) {
                String label = Component.translatable("hud.tensura_ali_addon.env.underground").getString();
                list.add(new HudPill(ICON_CELESTIAL, label, 0xFFB84C58, 0xFFFFB8C0, -1.0F, 0));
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
                    isNull ? 0xFFC89020 : 0xFF1A8C96,
                    isNull ? 0xFFFFE89A : 0xFFA8F8FF,
                    ratio,
                    isNull ? 0xFFE8B430 : 0xFF3DC262
            ));
        }

        return list;
    }

    private static int measurePillWidth(Font font, HudPill pill) {
        return 22 + font.width(pill.text()) + 6;
    }

    private static void drawPill(GuiGraphics g, Font font, HudPill pill, int x, int y, int w, int h) {
        // Tensura dark-abyssal navy card with metallic bevel border
        g.fill(x, y, x + w, y + h, 0xD8081C26);
        g.fill(x, y, x + w, y + 1, pill.borderColor());
        g.fill(x, y + h - 1, x + w, y + h, 0xE021262B);
        g.fill(x, y, x + 1, y + h, pill.borderColor());
        g.fill(x + w - 1, y, x + w, y + h, 0xE021262B);

        // Crisp 12x12 square skill icon on left
        g.blit(pill.icon(), x + 3, y + 3, 12, 12, 0.0F, 0.0F, 32, 32, 32, 32);

        // Label text
        int textY = pill.progressRatio() >= 0.0F ? (y + 3) : (y + 5);
        g.drawString(font, pill.text(), x + 19, textY, pill.textColor(), true);

        // Optional micro progress bar along bottom inside pill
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
