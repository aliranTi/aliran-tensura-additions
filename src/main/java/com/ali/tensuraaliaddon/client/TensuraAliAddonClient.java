package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.client.geo.CarapaceAnimClientState;
import com.ali.tensuraaliaddon.client.geo.KatanaAnimClientState;
import com.ali.tensuraaliaddon.client.geo.ShieldAnimClientState;
import com.ali.tensuraaliaddon.compat.CuriosCompat;
import com.ali.tensuraaliaddon.compat.TensuraSkillWikiCompat;
import com.ali.tensuraaliaddon.item.ChimeraCoreItem;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.registry.ModItems;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import org.lwjgl.glfw.GLFW;

@Mod(value = TensuraAliAddon.MOD_ID, dist = Dist.CLIENT)
public final class TensuraAliAddonClient {
    public static KeyMapping OPEN_PROGRESS_GUI_KEY;
    private static boolean wasJumpingLastTick = false;
    private static boolean wasOnGroundLastTick = true;

    public TensuraAliAddonClient(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(TensuraAliAddonClient::onClientSetup);
        modEventBus.addListener(TensuraAliAddonClient::onAddLayers);
        modEventBus.addListener(AliranHudOverlay::register);
        modEventBus.addListener(TensuraAliAddonClient::onRegisterKeyMappings);
        modEventBus.addListener(TensuraAliAddonClient::onRegisterClientExtensions);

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
                mc.setScreen(new ChimeraGenomeScreen());
            }
        });
        ModNetwork.setClientCoreEffectCallback(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.gameRenderer != null) {
                ItemStack coreDisplay = ChimeraCoreItem.createChargedDisplayStack(new ItemStack(ModItems.CHIMERA_CORE.get()));
                mc.gameRenderer.displayItemActivation(coreDisplay);
            }
        });
        ModNetwork.setClientOpenArsenalRadialCallback(payload -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                mc.setScreen(new LivingArsenalRadialScreen(payload));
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

    private static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm,
                                                   ItemStack itemInHand, float partialTick, float equipProcess,
                                                   float swingProcess) {
                InteractionHand expectedHand = (arm == player.getMainArm())
                        ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                if (!player.isUsingItem()
                        || player.getUseItemRemainingTicks() <= 0
                        || player.getUsedItemHand() != expectedHand) {
                    return false;
                }

                float useTicks = (itemInHand.getUseDuration(player) - player.getUseItemRemainingTicks()) + partialTick;
                float t = Mth.clamp(useTicks / 3.5F, 0.0F, 1.0F);
                float ease = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);

                int sign = (arm == HumanoidArm.RIGHT) ? 1 : -1;
                // Start from vanilla applyItemArmTransform, then raise a compact forearm guard in lower view
                poseStack.translate(
                        sign * (0.56F - 0.18F * ease),
                        -0.52F + equipProcess * -0.6F + 0.07F * ease,
                        -0.72F - 0.08F * ease
                );
                poseStack.mulPose(Axis.YP.rotationDegrees(sign * 48.0F * ease));
                poseStack.mulPose(Axis.XP.rotationDegrees(18.0F * ease));
                poseStack.mulPose(Axis.ZP.rotationDegrees(sign * 15.0F * ease));
                float blockScale = 1.0F - 0.18F * ease;
                poseStack.scale(blockScale, blockScale, blockScale);
                return true;
            }
        }, ModItems.CHIMERIC_CLAW.get());

        event.registerItem(new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm,
                                                   ItemStack itemInHand, float partialTick, float equipProcess,
                                                   float swingProcess) {
                InteractionHand expectedHand = (arm == player.getMainArm())
                        ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                if (!player.isUsingItem()
                        || player.getUseItemRemainingTicks() <= 0
                        || player.getUsedItemHand() != expectedHand) {
                    return false;
                }

                float useTicks = (itemInHand.getUseDuration(player) - player.getUseItemRemainingTicks()) + partialTick;
                float t = Mth.clamp(useTicks / 3.0F, 0.0F, 1.0F);
                float ease = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);

                int sign = (arm == HumanoidArm.RIGHT) ? 1 : -1;
                poseStack.translate(
                        sign * (0.56F - 0.22F * ease),
                        -0.52F + equipProcess * -0.60F + 0.08F * ease,
                        -0.72F - 0.04F * ease
                );
                poseStack.mulPose(Axis.YP.rotationDegrees(sign * 24.0F * ease));
                poseStack.mulPose(Axis.XP.rotationDegrees(-6.0F * ease));
                poseStack.mulPose(Axis.ZP.rotationDegrees(sign * 8.0F * ease));
                float shieldScale = 0.96F - 0.06F * ease;
                poseStack.scale(shieldScale, shieldScale, shieldScale);
                return true;
            }
        }, ModItems.CHIMERIC_SHIELD.get());
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        HudStatusClientState.tickDown();
        ChimeraGenomeClientState.tickDown();
        CarapaceAnimClientState.tickClientLevel(mc.level);
        KatanaAnimClientState.tickLocalPlayer(mc.player);

        // Client mid-air Jump rising-edge trigger for Spiritual Chimera Stages 2-3 native Elytra flight.
        // Requires wasOnGroundLastTick == false so the initial ground jump (which clears onGround() before Post tick)
        // never triggers Elytra immediately; matches vanilla LocalPlayer double-jump / airborne activation.
        boolean jumpingNow = mc.player.input != null && mc.player.input.jumping;
        boolean onGroundNow = mc.player.onGround();
        if (jumpingNow && !wasJumpingLastTick && !wasOnGroundLastTick && mc.screen == null
                && !onGroundNow
                && !mc.player.isFallFlying()
                && !mc.player.isInWater()
                && !mc.player.isPassenger()
                && !mc.player.onClimbable()
                && !mc.player.getAbilities().flying
                && !mc.player.hasEffect(MobEffects.LEVITATION)
                && ChimeraRaceHandler.canUseChimeraElytraFlight(mc.player)) {
            if (mc.player.tryToStartFallFlying()) {
                mc.player.connection.send(new ServerboundPlayerCommandPacket(
                        mc.player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
            }
        }
        wasJumpingLastTick = jumpingNow;
        wasOnGroundLastTick = onGroundNow;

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
        ChimeraVisualClientState.remove(id);
        CarapaceAnimClientState.remove(id);
        ShieldAnimClientState.remove(id);
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        GatewayProgressClientState.clear();
        ConstructCoreClientState.clear();
        AdaptationTriggerClientState.clear();
        AstralHaloClientState.clear();
        AdapterWheelClientState.clear();
        HudStatusClientState.clear();
        ChimeraGenomeClientState.clear();
        ChimeraVisualClientState.clear();
        CarapaceAnimClientState.clear();
        KatanaAnimClientState.clear();
        ShieldAnimClientState.clear();
        wasJumpingLastTick = false;
        wasOnGroundLastTick = true;
    }

    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer playerRenderer) {
                playerRenderer.addLayer(new AdapterWheelRenderLayer(playerRenderer));
                playerRenderer.addLayer(new ConstructCoreRenderLayer(playerRenderer));
                playerRenderer.addLayer(new AstralHaloRenderLayer(playerRenderer));
                playerRenderer.addLayer(new ChimeraOrnamentRenderLayer(playerRenderer));
                playerRenderer.addLayer(new CarapaceRetractRenderLayer(playerRenderer));
            }
        }
    }
}
