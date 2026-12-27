package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.compat.TensuraSkillWikiCompat;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = TensuraAliAddon.MOD_ID, dist = Dist.CLIENT)
public final class TensuraAliAddonClient {
    public TensuraAliAddonClient(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(TensuraAliAddonClient::onAddLayers);
        TensuraSkillWikiCompat.registerIfLoaded(NeoForge.EVENT_BUS);
        GatewayPearlTooltipHandler.register(NeoForge.EVENT_BUS);
        NeoForge.EVENT_BUS.addListener(TensuraAliAddonClient::onLoggingOut);
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        GatewayProgressClientState.clear();
        ConstructCoreClientState.clear();
        AdaptationTriggerClientState.clear();
        AstralHaloClientState.clear();
        RelicVisualClientState.clear();
        AdapterWheelClientState.clear();
    }

    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer playerRenderer) {
                playerRenderer.addLayer(new AdapterWheelRenderLayer(playerRenderer));
                playerRenderer.addLayer(new ConstructCoreRenderLayer(playerRenderer));
                playerRenderer.addLayer(new AstralHaloRenderLayer(playerRenderer));
                playerRenderer.addLayer(new RelicsRenderLayer(playerRenderer));
            }
        }
    }
}
