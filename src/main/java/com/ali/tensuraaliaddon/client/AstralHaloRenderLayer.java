package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.client.geo.RacialOrnamentAnimatable;
import com.ali.tensuraaliaddon.client.geo.RacialOrnamentGeoRenderer;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.astral.AstralRaceHandler;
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
 * Renders the Blockbench/GeckoLib floating 3D Astral Constellation Halo above Astral Kin heads.
 * Backed by geo/astral_halo.geo.json and animations/astral_halo.animation.json.
 * When the player also has the Adaptation Wheel active, this layer yields to AdapterWheelRenderLayer
 * so both ornaments fuse seamlessly into the orbital Astral-Adaptation Wheel.
 */
public class AstralHaloRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation HALO_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID,
            "textures/entity/adaptation_wheel.png"
    );

    private static int cachedLocalEntityId = Integer.MIN_VALUE;
    private static int cachedLocalTick = Integer.MIN_VALUE;
    private static int cachedLocalStage = 0;

    private final RacialOrnamentAnimatable animatable = new RacialOrnamentAnimatable("astral_halo");
    private final RacialOrnamentGeoRenderer geoRenderer = new RacialOrnamentGeoRenderer();

    public AstralHaloRenderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer) {
        super(renderer);
    }

    static int resolveEffectiveStage(AbstractClientPlayer player) {
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.ASTRAL_RENDER_HALO.get()) {
            return 0;
        }
        if (player == Minecraft.getInstance().player) {
            int pid = player.getId();
            int tick = player.tickCount;
            if (pid != cachedLocalEntityId || (tick - cachedLocalTick) >= 4 || tick < cachedLocalTick) {
                cachedLocalEntityId = pid;
                cachedLocalTick = tick;
                cachedLocalStage = AstralRaceHandler.getAstralStage(player);
            }
            return cachedLocalStage;
        }
        int synced = AstralHaloClientState.getSyncedStage(player.getId());
        return Math.max(0, synced);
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

        int stage = resolveEffectiveStage(player);
        if (stage <= 0) {
            return;
        }
        // Yield when the player also has the Adaptation Wheel active; AdapterWheelRenderLayer renders the fused form.
        if (AdapterWheelRenderLayer.resolveEffectiveTier(player) > 0) {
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

        // Use a strictly monotonic level-shared clock so GeckoLib never rewinds on pulse decay or stutters across multiplayer players
        double levelClock = player.level().getGameTime() + partialTick;
        animatable.prepareFrame(stage, frameArgb, coreArgb, LightTexture.FULL_BRIGHT, 0.0F, levelClock);

        float scale = (1.05F + (stage - 1) * 0.05F) * (1.0F + pulse * 0.16F);

        poseStack.pushPose();
        this.getParentModel().head.translateAndRotate(poseStack);
        poseStack.translate(0.0F, -0.70F, 0.04F);
        poseStack.mulPose(Axis.XP.rotationDegrees(10.0F));
        float extraStageDeg = stage > 1 ? (ageInTicks * (stage - 1) * 0.40F) : 0.0F;
        if (extraStageDeg != 0.0F) {
            poseStack.mulPose(Axis.YP.rotationDegrees(extraStageDeg));
        }
        poseStack.scale(scale, scale, scale);

        RenderType renderType = RenderType.entityCutoutNoCull(HALO_TEXTURE);
        geoRenderer.render(poseStack, animatable, bufferSource, renderType, bufferSource.getBuffer(renderType), LightTexture.FULL_BRIGHT, partialTick);

        poseStack.popPose();
    }
}
