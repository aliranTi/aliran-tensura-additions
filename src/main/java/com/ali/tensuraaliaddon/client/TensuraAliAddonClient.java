package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.compat.CuriosCompat;
import com.ali.tensuraaliaddon.compat.TensuraSkillWikiCompat;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import org.lwjgl.glfw.GLFW;

@Mod(value = TensuraAliAddon.MOD_ID, dist = Dist.CLIENT)
public final class TensuraAliAddonClient {
    public static KeyMapping OPEN_PROGRESS_GUI_KEY;

    public TensuraAliAddonClient(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(TensuraAliAddonClient::onClientSetup);
        modEventBus.addListener(TensuraAliAddonClient::onAddLayers);
        modEventBus.addListener(AliranHudOverlay::register);
        modEventBus.addListener(TensuraAliAddonClient::onRegisterKeyMappings);

        TensuraSkillWikiCompat.registerIfLoaded(NeoForge.EVENT_BUS);
        GatewayPearlTooltipHandler.register(NeoForge.EVENT_BUS);
        TensuraMenuButtonHook.register(NeoForge.EVENT_BUS);
        NeoForge.EVENT_BUS.addListener(TensuraAliAddonClient::onLoggingOut);
        NeoForge.EVENT_BUS.addListener(TensuraAliAddonClient::onEntityLeaveLevel);
        NeoForge.EVENT_BUS.addListener(TensuraAliAddonClient::onClientTick);

        ModNetwork.setClientOpenGuiCallback(tab -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                mc.setScreen(new AliranProgressScreen(tab));
            }
        });
        ModNetwork.setClientOpenChimeraGuiCallback(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                mc.player.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable(
                                "message.tensura_ali_addon.chimera_gui_preview",
                                ChimeraGenomeClientState.getUnlockedTraitCount(),
                                ChimeraGenomeClientState.getWeaponKills(),
                                net.minecraft.network.chat.Component.translatable(
                                        ChimeraGenomeClientState.getSelectedRacialActive().getNameKey()
                                )
                        ).withStyle(net.minecraft.ChatFormatting.AQUA),
                        false
                );
            }
        });
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            if (CuriosCompat.isCuriosLoaded()) {
                CuriosRelicRenderers.registerAll();
            }
        });
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        OPEN_PROGRESS_GUI_KEY = new KeyMapping(
                "key.tensura_ali_addon.open_progress_gui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                "key.categories.tensura_ali_addon"
        );
        event.register(OPEN_PROGRESS_GUI_KEY);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        HudStatusClientState.tickDown();
        if (OPEN_PROGRESS_GUI_KEY != null && OPEN_PROGRESS_GUI_KEY.consumeClick() && mc.screen == null) {
            mc.setScreen(new AliranProgressScreen(0));
        }
    }

    private static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide()) {
            return;
        }
        int id = event.getEntity().getId();
        AdapterWheelClientState.remove(id);
        ConstructCoreClientState.remove(id);
        AstralHaloClientState.remove(id);
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        GatewayProgressClientState.clear();
        ConstructCoreClientState.clear();
        AdaptationTriggerClientState.clear();
        AstralHaloClientState.clear();
        AdapterWheelClientState.clear();
        HudStatusClientState.clear();
        ChimeraGenomeClientState.clear();
    }

    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer playerRenderer) {
                playerRenderer.addLayer(new AdapterWheelRenderLayer(playerRenderer));
                playerRenderer.addLayer(new ConstructCoreRenderLayer(playerRenderer));
                playerRenderer.addLayer(new AstralHaloRenderLayer(playerRenderer));
            }
        }
    }
}
