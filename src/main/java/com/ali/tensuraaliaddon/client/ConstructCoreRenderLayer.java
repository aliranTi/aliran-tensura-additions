package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.client.geo.RacialOrnamentAnimatable;
import com.ali.tensuraaliaddon.client.geo.RacialOrnamentGeoRenderer;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.construct.ConstructRaceHandler;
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
 * Renders the Blockbench/GeckoLib floating 3D Magisteel & Magicule Core behind Construct players' backs.
 * Backed by geo/construct_core.geo.json and animations/construct_core.animation.json.
 */
public class ConstructCoreRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation CORE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID,
            "textures/entity/adaptation_wheel.png"
    );

    private final RacialOrnamentAnimatable animatable = new RacialOrnamentAnimatable("construct_core");
    private final RacialOrnamentGeoRenderer geoRenderer = new RacialOrnamentGeoRenderer();

    private int cachedLocalEntityId = Integer.MIN_VALUE;
    private int cachedLocalTick = Integer.MIN_VALUE;
    private int cachedLocalStage = 0;

    public ConstructCoreRenderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer) {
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
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.CONSTRUCT_RENDER_CORE.get()) {
            return;
        }

        int stage;
        if (player == Minecraft.getInstance().player) {
            int pid = player.getId();
            int tick = player.tickCount;
            if (pid != cachedLocalEntityId || (tick - cachedLocalTick) >= 4 || tick < cachedLocalTick) {
                cachedLocalEntityId = pid;
                cachedLocalTick = tick;
                cachedLocalStage = ConstructRaceHandler.getConstructStage(player);
            }
            stage = cachedLocalStage;
        } else {
            int synced = ConstructCoreClientState.getSyncedStage(player.getId());
            stage = synced >= 0 ? synced : 0;
        }
        if (stage <= 0) {
            return;
        }

        float pulse = ConstructCoreClientState.getPulseIntensity(player.getId());

        int frameR, frameG, frameB, crystalR, crystalG, crystalB;
        switch (stage) {
            case 1 -> {
                frameR = 135; frameG = 152; frameB = 175;
                crystalR = 72; crystalG = 215; crystalB = 240;
            }
            case 2 -> {
                frameR = 128; frameG = 148; frameB = 205;
                crystalR = 135; crystalG = 115; crystalB = 255;
            }
            case 3 -> {
                frameR = 215; frameG = 178; frameB = 96;
                crystalR = 88; crystalG = 245; crystalB = 240;
            }
            default -> {
                frameR = 250; frameG = 232; frameB = 155;
                crystalR = 225; crystalG = 252; crystalB = 255;
            }
        }
        if (pulse > 0.01F) {
            crystalR = Mth.clamp((int) (crystalR + (255 - crystalR) * pulse * 0.85F), 0, 255);
            crystalG = Mth.clamp((int) (crystalG + (255 - crystalG) * pulse * 0.85F), 0, 255);
            crystalB = Mth.clamp((int) (crystalB + (255 - crystalB) * pulse * 0.85F), 0, 255);
        }

        int frameArgb = (0xFF << 24) | (frameR << 16) | (frameG << 8) | frameB;
        int coreArgb = (0xFF << 24) | (crystalR << 16) | (crystalG << 8) | crystalB;
        int frameLight = (stage >= 4 || pulse > 0.2F) ? LightTexture.FULL_BRIGHT : packedLight;

        // Use a strictly monotonic level-shared clock so GeckoLib never rewinds on pulse decay or stutters across multiplayer players
        double levelClock = player.level().getGameTime() + partialTick;
        animatable.prepareFrame(stage, frameArgb, coreArgb, frameLight, 0.0F, levelClock);

        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        poseStack.translate(0.0F, 0.30F, 0.25F);
        float extraStageAndPulseDeg = (stage > 1 ? (ageInTicks * (stage - 1) * 0.45F) : 0.0F) + (pulse * 90.0F);
        if (extraStageAndPulseDeg != 0.0F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(extraStageAndPulseDeg));
        }
        float scale = (0.92F + (stage - 1) * 0.04F) * (1.0F + pulse * 0.18F);
        poseStack.scale(scale, scale, scale);

        RenderType renderType = RenderType.entityCutoutNoCull(CORE_TEXTURE);
        geoRenderer.render(poseStack, animatable, bufferSource, renderType, bufferSource.getBuffer(renderType), frameLight, partialTick);

        poseStack.popPose();
    }
}
