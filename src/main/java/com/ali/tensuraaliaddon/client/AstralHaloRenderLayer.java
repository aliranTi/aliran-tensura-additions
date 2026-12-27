package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.astral.AstralRaceHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Renders a subtle, floating 3D Astral Constellation Halo rotating behind the shoulders of
 * Astral Kin race players. Evolves across Stages 1-4 and pulses brightly when casting Celestial Seal.
 */
public class AstralHaloRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation HALO_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID,
            "textures/entity/adaptation_wheel.png"
    );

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
        float bob = Mth.sin(ageInTicks * 0.08F) * 0.020F;

        int ringR, ringG, ringB;
        int starR, starG, starB;
        switch (stage) {
            case 1 -> { // Soft starlight azure + pale silver
                ringR = 115; ringG = 165; ringB = 245;
                starR = 205; starG = 232; starB = 255;
            }
            case 2 -> { // Starborn indigo-cyan + bright sky stars
                ringR = 128; ringG = 140; ringB = 255;
                starR = 165; starG = 245; starB = 255;
            }
            case 3 -> { // Astral Sage gilded sapphire + radiant gold stars
                ringR = 175; ringG = 195; ringB = 255;
                starR = 255; starG = 228; starB = 138;
            }
            default -> { // Celestial Sovereign pure white-gold
                ringR = 255; ringG = 242; ringB = 190;
                starR = 255; starG = 255; starB = 255;
            }
        }

        if (pulse > 0.01F) {
            starR = Mth.clamp((int) (starR + (255 - starR) * pulse * 0.85F), 0, 255);
            starG = Mth.clamp((int) (starG + (255 - starG) * pulse * 0.85F), 0, 255);
            starB = Mth.clamp((int) (starB + (255 - starB) * pulse * 0.85F), 0, 255);
        }

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(HALO_TEXTURE));

        poseStack.pushPose();
        // Anchor subtly behind the upper shoulders
        this.getParentModel().body.translateAndRotate(poseStack);
        poseStack.translate(0.0F, 0.08F + bob, 0.24F);

        float scale = (0.95F + (stage - 1) * 0.05F) * (1.0F + pulse * 0.16F);
        poseStack.scale(scale, scale, scale);

        float spin = ageInTicks * (0.9F + stage * 0.30F + pulse * 4.5F);

        // 1) Primary Constellation Orbit Ring + 6 Orbiting Star Nodes
        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotationDegrees(spin));
        drawThinRing(poseStack, consumer, 0.29F, 0.115F, 0.012F, 0.012F,
                0.5F, 1.0F, ringR, ringG, ringB, LightTexture.FULL_BRIGHT);

        int starCount = (stage >= 3) ? 6 : 4;
        float stepDeg = 360.0F / starCount;
        for (int i = 0; i < starCount; i++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotationDegrees(i * stepDeg));
            poseStack.translate(0.0F, 0.29F, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
            float s = (i % 2 == 0) ? 0.026F : 0.019F;
            drawBox(poseStack, consumer, -s, -s, -s, s, s, s,
                    0.5F, 1.0F, 0.0F, 1.0F, starR, starG, starB, 255, LightTexture.FULL_BRIGHT);
            poseStack.popPose();
        }
        poseStack.popPose();

        // 2) Stage 3 & 4 Counter-Rotating Inner Celestial Astrolabe Ring
        if (stage >= 3) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotationDegrees(-spin * 0.7F));
            poseStack.mulPose(Axis.XP.rotationDegrees(stage >= 4 ? 14.0F : 8.0F));
            drawThinRing(poseStack, consumer, 0.19F, 0.075F, 0.010F, 0.010F,
                    0.5F, 1.0F, starR, starG, starB, LightTexture.FULL_BRIGHT);
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private static void drawThinRing(
            PoseStack poseStack,
            VertexConsumer consumer,
            float radius,
            float halfLen,
            float thickness,
            float depth,
            float u0,
            float u1,
            int r,
            int g,
            int b,
            int light
    ) {
        for (int i = 0; i < 8; i++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotationDegrees(i * 45.0F + 22.5F));
            poseStack.translate(0.0F, radius, 0.0F);
            drawBox(poseStack, consumer,
                    -halfLen, -thickness * 0.5F, -depth * 0.5F,
                    halfLen, thickness * 0.5F, depth * 0.5F,
                    u0, u1, 0.0F, 1.0F, r, g, b, 255, light);
            poseStack.popPose();
        }
    }

    private static void drawBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float u0, float u1, float v0, float v1,
            int r, int g, int b, int a,
            int light
    ) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();

        quad(consumer, pose, mat,
                x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0,
                u0, u1, v0, v1, r, g, b, a, light, 0.0F, 1.0F, 0.0F);
        quad(consumer, pose, mat,
                x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1,
                u0, u1, v0, v1, r, g, b, a, light, 0.0F, -1.0F, 0.0F);
        quad(consumer, pose, mat,
                x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0,
                u0, u1, v0, v1, r, g, b, a, light, 0.0F, 0.0F, -1.0F);
        quad(consumer, pose, mat,
                x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1,
                u0, u1, v0, v1, r, g, b, a, light, 0.0F, 0.0F, 1.0F);
        quad(consumer, pose, mat,
                x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1,
                u0, u1, v0, v1, r, g, b, a, light, -1.0F, 0.0F, 0.0F);
        quad(consumer, pose, mat,
                x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0,
                u0, u1, v0, v1, r, g, b, a, light, 1.0F, 0.0F, 0.0F);
    }

    private static void quad(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float u0, float u1, float v0, float v1,
            int r, int g, int b, int a,
            int light,
            float nx, float ny, float nz
    ) {
        consumer.addVertex(mat, x0, y0, z0)
                .setColor(r, g, b, a)
                .setUv(u0, v0)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
        consumer.addVertex(mat, x1, y1, z1)
                .setColor(r, g, b, a)
                .setUv(u0, v1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
        consumer.addVertex(mat, x2, y2, z2)
                .setColor(r, g, b, a)
                .setUv(u1, v1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
        consumer.addVertex(mat, x3, y3, z3)
                .setColor(r, g, b, a)
                .setUv(u1, v0)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
