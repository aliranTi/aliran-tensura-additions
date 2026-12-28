package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.client.geo.RacialOrnamentAnimatable;
import com.ali.tensuraaliaddon.client.geo.RacialOrnamentGeoRenderer;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Renders the Blockbench/GeckoLib 8-handled golden Adaptation Dharma Wheel floating above Adapter players.
 * Backed by geo/adapter_wheel.geo.json and animations/adapter_wheel.animation.json.
 */
public class AdapterWheelRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation WHEEL_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID,
            "textures/entity/adaptation_wheel.png"
    );

    private final RacialOrnamentAnimatable animatable = new RacialOrnamentAnimatable("adapter_wheel");
    private final RacialOrnamentGeoRenderer geoRenderer = new RacialOrnamentGeoRenderer();

    private int cachedLocalEntityId = Integer.MIN_VALUE;
    private int cachedLocalTick = Integer.MIN_VALUE;
    private int cachedLocalStage = 0;

    public AdapterWheelRenderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer) {
        super(renderer);
    }

    @Override
    public void render(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            AbstractClientPlayer player,
            float limbSwing,
            float limbSwingAmount,
            float partialTick,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        if (player == null || player.isInvisible() || player.isSpectator()) {
            return;
        }
        if (ClientRenderCompat.isLocalFirstPersonBodyView(player)) {
            return;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.ADAPTER_RENDER_WHEEL.get()) {
            return;
        }

        int stage;
        if (player == Minecraft.getInstance().player) {
            int pid = player.getId();
            int tick = player.tickCount;
            if (pid != cachedLocalEntityId || (tick - cachedLocalTick) >= 4 || tick < cachedLocalTick) {
                cachedLocalEntityId = pid;
                cachedLocalTick = tick;
                cachedLocalStage = AdapterRaceHandler.getWheelVisualTier(player);
            }
            stage = cachedLocalStage;
        } else {
            int synced = AdapterWheelClientState.getSyncedTier(player.getId());
            stage = synced >= 0 ? synced : 0;
        }
        if (stage <= 0) {
            return;
        }

        float flash = AdapterWheelClientState.getFlashIntensity(player.getId());
        boolean majorFlash = AdapterWheelClientState.isMajorFlash(player.getId());
        float clickSpin = AdapterWheelClientState.getSpinDegrees(player.getId());
        float idleDrift = switch (stage) {
            case 1 -> 0.0F;
            case 2 -> ageInTicks * 0.25F;
            case 3 -> ageInTicks * 0.50F;
            default -> ageInTicks * 0.85F;
        };

        int frameR, frameG, frameB, coreR, coreG, coreB;
        switch (stage) {
            case 1 -> {
                frameR = 220; frameG = 175; frameB = 82;
                coreR = 255; coreG = 210; coreB = 110;
            }
            case 2 -> {
                frameR = 245; frameG = 208; frameB = 96;
                coreR = 110; coreG = 240; coreB = 225;
            }
            case 3 -> {
                frameR = 255; frameG = 226; frameB = 118;
                coreR = 155; coreG = 255; coreB = 245;
            }
            default -> {
                frameR = 255; frameG = 242; frameB = 175;
                coreR = 255; coreG = 255; coreB = 255;
            }
        }
        if (flash > 0.01F) {
            frameR = Mth.clamp((int) (frameR + (255 - frameR) * flash * 0.85F), 0, 255);
            frameG = Mth.clamp((int) (frameG + (255 - frameG) * flash * 0.85F), 0, 255);
            frameB = Mth.clamp((int) (frameB + (255 - frameB) * flash * 0.85F), 0, 255);
        }

        int frameArgb = (0xFF << 24) | (frameR << 16) | (frameG << 8) | frameB;
        int coreArgb = (0xFF << 24) | (coreR << 16) | (coreG << 8) | coreB;
        int wheelLight = (stage >= 4 || flash > 0.15F) ? LightTexture.FULL_BRIGHT : packedLight;

        animatable.prepareFrame(stage, frameArgb, coreArgb, wheelLight, clickSpin + idleDrift, ageInTicks);

        float headOffsetY = (this.getParentModel().head.y / 16.0F) - 0.74F;
        float finalScale = (1.0F + flash * (majorFlash ? 0.14F : 0.06F)) * (1.0F + (stage - 1) * 0.04F);

        poseStack.pushPose();
        poseStack.translate(0.0F, headOffsetY, 0.04F);
        poseStack.mulPose(Axis.XP.rotationDegrees(10.0F));
        poseStack.scale(finalScale, finalScale, finalScale);

        RenderType renderType = RenderType.entityCutoutNoCull(WHEEL_TEXTURE);
        geoRenderer.render(poseStack, animatable, bufferSource, renderType, bufferSource.getBuffer(renderType), wheelLight, partialTick);

        poseStack.popPose();
    }
}
