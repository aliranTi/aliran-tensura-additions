package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.construct.ConstructRaceHandler;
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
 * Renders a subtle, floating 3D Magisteel & Magicule Core behind Construct of Magicule players' backs.
 * Visually evolves across Stages 1-4 and pulses brightly when Core Overload is activated.
 */
public class ConstructCoreRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation CORE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID,
            "textures/entity/adaptation_wheel.png"
    );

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
        float bob = Mth.sin(ageInTicks * 0.10F) * 0.018F;

        // Color palette evolves from raw Magisteel + Cyan -> Arcane Violet-Cyan -> Sovereign Gold-Cyan -> Divine White-Gold
        int frameR, frameG, frameB;
        int crystalR, crystalG, crystalB;
        switch (stage) {
            case 1 -> {
                frameR = 135; frameG = 152; frameB = 175; // Raw Magisteel slate-silver
                crystalR = 72; crystalG = 215; crystalB = 240; // Magicule cyan
            }
            case 2 -> {
                frameR = 128; frameG = 148; frameB = 205; // Arcane steel-blue
                crystalR = 135; crystalG = 115; crystalB = 255; // Arcane violet
            }
            case 3 -> {
                frameR = 215; frameG = 178; frameB = 96; // Sovereign gilded magisteel
                crystalR = 88; crystalG = 245; crystalB = 240; // Brilliant aqua-cyan
            }
            default -> {
                frameR = 250; frameG = 232; frameB = 155; // Divine radiant gold
                crystalR = 225; crystalG = 252; crystalB = 255; // Celestial white-cyan
            }
        }

        if (pulse > 0.01F) {
            crystalR = Mth.clamp((int) (crystalR + (255 - crystalR) * pulse * 0.85F), 0, 255);
            crystalG = Mth.clamp((int) (crystalG + (255 - crystalG) * pulse * 0.85F), 0, 255);
            crystalB = Mth.clamp((int) (crystalB + (255 - crystalB) * pulse * 0.85F), 0, 255);
        }

        int frameLight = (stage >= 4 || pulse > 0.2F) ? LightTexture.FULL_BRIGHT : packedLight;
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(CORE_TEXTURE));

        poseStack.pushPose();
        // Anchor subtly to the player's torso back so it moves naturally when sneaking/leaning
        this.getParentModel().body.translateAndRotate(poseStack);
        poseStack.translate(0.0F, 0.30F + bob, 0.25F);

        float scale = (0.92F + (stage - 1) * 0.04F) * (1.0F + pulse * 0.18F);
        poseStack.scale(scale, scale, scale);

        float spinSpeed = 1.1F + stage * 0.35F + pulse * 5.0F;
        float mainAngle = ageInTicks * spinSpeed;

        // 1) Central hovering Magicule Crystal (diamond-rotated cube)
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(mainAngle * 1.4F));
        poseStack.mulPose(Axis.XP.rotationDegrees(45.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
        drawBox(poseStack, consumer, -0.052F, -0.052F, -0.052F,
                0.052F, 0.052F, 0.052F,
                0.5F, 1.0F, 0.0F, 1.0F, crystalR, crystalG, crystalB, 255, LightTexture.FULL_BRIGHT);
        poseStack.popPose();

        // 2) Primary vertical Magisteel Gyro Ring (8 subtle segments)
        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotationDegrees(mainAngle));
        drawRing(poseStack, consumer, 0.145F, 0.062F, 0.020F, 0.024F,
                0.0F, 0.5F, frameR, frameG, frameB, frameLight);
        // 4 subtle cardinal rune pins
        for (int i = 0; i < 4; i++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotationDegrees(i * 90.0F));
            poseStack.translate(0.0F, 0.168F, 0.0F);
            drawBox(poseStack, consumer, -0.016F, -0.020F, -0.018F,
                    0.016F, 0.020F, 0.018F,
                    0.5F, 1.0F, 0.0F, 1.0F, crystalR, crystalG, crystalB, 255, LightTexture.FULL_BRIGHT);
            poseStack.popPose();
        }
        poseStack.popPose();

        // 3) Stage 3 & 4 counter-rotating outer arcane ring
        if (stage >= 3) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotationDegrees(-mainAngle * 0.75F));
            poseStack.mulPose(Axis.YP.rotationDegrees(stage >= 4 ? 18.0F : 10.0F));
            drawRing(poseStack, consumer, 0.210F, 0.088F, 0.014F, 0.016F,
                    0.5F, 1.0F, crystalR, crystalG, crystalB, LightTexture.FULL_BRIGHT);
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private static void drawRing(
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
