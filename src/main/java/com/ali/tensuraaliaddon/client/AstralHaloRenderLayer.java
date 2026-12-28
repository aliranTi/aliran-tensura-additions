package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.client.geo.RacialOrnamentAnimatable;
import com.ali.tensuraaliaddon.client.geo.RacialOrnamentGeoRenderer;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.astral.AstralRaceHandler;
import com.mojang.blaze3d.vertex.PoseStack;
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
 * Renders the Blockbench/GeckoLib floating 3D Astral Constellation Halo behind Astral Kin shoulders.
 * Backed by geo/astral_halo.geo.json and animations/astral_halo.animation.json.
 */
public class AstralHaloRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation HALO_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID,
            "textures/entity/adaptation_wheel.png"
    );

    private final RacialOrnamentAnimatable animatable = new RacialOrnamentAnimatable("astral_halo");
    private final RacialOrnamentGeoRenderer geoRenderer = new RacialOrnamentGeoRenderer();

    private int cachedLocalEntityId = Integer.MIN_VALUE;
    private int cachedLocalTick = Integer.MIN_VALUE;
    private int cachedLocalStage = 0;

    public AstralHaloRenderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer) {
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
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.ASTRAL_RENDER_HALO.get()) {
            return;
        }

        int stage;
        if (player == Minecraft.getInstance().player) {
            int pid = player.getId();
            int tick = player.tickCount;
            if (pid != cachedLocalEntityId || (tick - cachedLocalTick) >= 4 || tick < cachedLocalTick) {
                cachedLocalEntityId = pid;
                cachedLocalTick = tick;
                cachedLocalStage = AstralRaceHandler.getAstralStage(player);
            }
            stage = cachedLocalStage;
        } else {
            int synced = AstralHaloClientState.getSyncedStage(player.getId());
            stage = synced >= 0 ? synced : 0;
        }
        if (stage <= 0) {
            return;
        }

        float pulse = AstralHaloClientState.getPulseIntensity(player.getId());

        int ringR, ringG, ringB, starR, starG, starB;
        switch (stage) {
            case 1 -> {
                ringR = 115; ringG = 165; ringB = 245;
                starR = 205; starG = 232; starB = 255;
            }
            case 2 -> {
                ringR = 128; ringG = 140; ringB = 255;
                starR = 165; starG = 245; starB = 255;
            }
            case 3 -> {
                ringR = 175; ringG = 195; ringB = 255;
                starR = 255; starG = 228; starB = 138;
            }
            default -> {
                ringR = 255; ringG = 242; ringB = 190;
                starR = 255; starG = 255; starB = 255;
            }
        }
        if (pulse > 0.01F) {
            starR = Mth.clamp((int) (starR + (255 - starR) * pulse * 0.85F), 0, 255);
            starG = Mth.clamp((int) (starG + (255 - starG) * pulse * 0.85F), 0, 255);
            starB = Mth.clamp((int) (starB + (255 - starB) * pulse * 0.85F), 0, 255);
        }

        int frameArgb = (0xFF << 24) | (ringR << 16) | (ringG << 8) | ringB;
        int coreArgb = (0xFF << 24) | (starR << 16) | (starG << 8) | starB;

        double animTime = ageInTicks * (1.0D + (stage - 1) * 0.25D + pulse * 2.0D);
        animatable.prepareFrame(stage, frameArgb, coreArgb, LightTexture.FULL_BRIGHT, 0.0F, animTime);

        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        poseStack.translate(0.0F, 0.08F, 0.24F);
        float scale = (0.95F + (stage - 1) * 0.05F) * (1.0F + pulse * 0.16F);
        poseStack.scale(scale, scale, scale);

        RenderType renderType = RenderType.entityCutoutNoCull(HALO_TEXTURE);
        geoRenderer.render(poseStack, animatable, bufferSource, renderType, bufferSource.getBuffer(renderType), LightTexture.FULL_BRIGHT, partialTick);

        poseStack.popPose();
    }
}
