package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * Non-Mixin integration that adds a compact Tensura-styled quick-access button to Tensura's
 * MainScreen to open AliranProgressScreen directly without modifying Tensura bytecode.
 */
public final class TensuraMenuButtonHook {
    private static final String TENSURA_MAIN_SCREEN_CLASS = "io.github.manasmods.tensura.client.screen.MainScreen";
    private static final ResourceLocation BUTTON_ICON =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/unique/adaptive_resistance.png");

    private TensuraMenuButtonHook() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(TensuraMenuButtonHook::onScreenInit);
    }

    private static void onScreenInit(ScreenEvent.Init.Post event) {
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.GUI_SHOW_TENSURA_MENU_BUTTON.get()) {
            return;
        }
        Screen screen = event.getScreen();
        if (screen == null || !TENSURA_MAIN_SCREEN_CLASS.equals(screen.getClass().getName())) {
            return;
        }

        // Position neatly at bottom-left corner outside Tensura's centered main panel
        int btnX = Math.max(6, (screen.width / 2) - 122);
        int btnY = Math.min(screen.height - 26, (screen.height / 2) + 84);

        AliranMenuButton button = new AliranMenuButton(
                btnX,
                btnY,
                20,
                20,
                b -> Minecraft.getInstance().setScreen(new AliranProgressScreen(0))
        );
        button.setTooltip(Tooltip.create(Component.translatable("gui.tensura_ali_addon.tensura_button.tooltip")));
        event.addListener(button);
    }

    private static final class AliranMenuButton extends Button {
        private AliranMenuButton(int x, int y, int width, int height, OnPress onPress) {
            super(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            int u = this.isHoveredOrFocused() ? 24 : 0;
            g.blit(AliranProgressScreen.GUI_TEXTURE, this.getX(), this.getY(), u, 236, 20, 20, 256, 256);
            g.blit(BUTTON_ICON, this.getX() + 3, this.getY() + 3, 14, 14, 0.0F, 0.0F, 32, 32, 32, 32);
        }
    }
}
