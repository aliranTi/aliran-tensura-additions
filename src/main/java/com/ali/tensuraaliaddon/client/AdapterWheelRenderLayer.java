package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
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
 * Renders the 8-handled golden Adaptation Dharma Wheel floating above Adapter race players.
 * Visually evolves across Stages 1-4 and physically clicks 45 degrees per adaptation step.
 */
public class AdapterWheelRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation WHEEL_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID,
            "textures/entity/adaptation_wheel.png"
    );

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

        float time = ageInTicks;
        float bob = Mth.sin(time * 0.08F) * 0.032F;
        float flash = AdapterWheelClientState.getFlashIntensity(player.getId());
        boolean majorFlash = AdapterWheelClientState.isMajorFlash(player.getId());

        // Base spin from adaptation clicks + very gentle idle drift for higher stages
        float clickSpin = AdapterWheelClientState.getSpinDegrees(player.getId());
        float idleDrift = switch (stage) {
            case 1 -> 0.0F;
            case 2 -> time * 0.25F;
            case 3 -> time * 0.50F;
            default -> time * 0.85F;
        };

        // Position horizontally above the head (head top is at head.y / 16 - 0.50 in model space)
        float headOffsetY = (this.getParentModel().head.y / 16.0F) - 0.74F + bob;

        poseStack.pushPose();
        poseStack.translate(0.0F, headOffsetY, 0.04F);
        // Subtle backward tilt so the wheel silhouette reads cleanly from both front and back
        poseStack.mulPose(Axis.XP.rotationDegrees(10.0F));

        // Slight visual pulse when adapting
        float pulseScale = 1.0F + flash * (majorFlash ? 0.14F : 0.06F);
        float stageScale = 1.0F + (stage - 1) * 0.04F;
        float finalScale = pulseScale * stageScale;
        poseStack.scale(finalScale, finalScale, finalScale);

        // Stage-dependent tint for the golden wheel frame
        int frameR, frameG, frameB;
        int coreR, coreG, coreB;
        switch (stage) {
            case 1 -> { // Antique bronze-gold
                frameR = 220; frameG = 175; frameB = 82;
                coreR = 255; coreG = 210; coreB = 110;
            }
            case 2 -> { // Bright metallic gold + aqua core
                frameR = 245; frameG = 208; frameB = 96;
                coreR = 110; coreG = 240; coreB = 225;
            }
            case 3 -> { // Radiant gold + luminous cyan-gold core
                frameR = 255; frameG = 226; frameB = 118;
                coreR = 155; coreG = 255; coreB = 245;
            }
            default -> { // Apex divine luminous white-gold
                frameR = 255; frameG = 242; frameB = 175;
                coreR = 255; coreG = 255; coreB = 255;
            }
        }

        if (flash > 0.01F) {
            frameR = Mth.clamp((int) (frameR + (255 - frameR) * flash * 0.85F), 0, 255);
            frameG = Mth.clamp((int) (frameG + (255 - frameG) * flash * 0.85F), 0, 255);
            frameB = Mth.clamp((int) (frameB + (255 - frameB) * flash * 0.85F), 0, 255);
        }

        int wheelLight = (stage >= 4 || flash > 0.15F) ? LightTexture.FULL_BRIGHT : packedLight;
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(WHEEL_TEXTURE));

        // === Main 8-Handled Dharma Wheel ===
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(clickSpin + idleDrift));

        float ringRadius = 0.44F;
        float rimHalfLen = 0.195F; // Covers each side of the octagon cleanly
        float rimThickness = 0.058F;
        float rimHeight = 0.052F;

        // 8 octagonal rim segments + 8 spokes + 8 iconic outer handle bulbs
        for (int i = 0; i < 8; i++) {
            float angleDeg = i * 45.0F;

            // Rim segment (shifted by 22.5 deg so corners align cleanly with the 8 spokes)
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(angleDeg + 22.5F));
            poseStack.translate(0.0F, 0.0F, ringRadius);
            drawBox(poseStack, consumer, -rimHalfLen, -rimHeight * 0.5F, -rimThickness * 0.5F,
                    rimHalfLen, rimHeight * 0.5F, rimThickness * 0.5F,
                    0.0F, 0.5F, 0.0F, 1.0F, frameR, frameG, frameB, 255, wheelLight);
            poseStack.popPose();

            // Spoke + outer handle knob
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(angleDeg));

            // Radial spoke from center out to outer handle
            drawBox(poseStack, consumer, -0.022F, -0.020F, 0.05F,
                    0.022F, 0.020F, 0.58F,
                    0.0F, 0.5F, 0.0F, 1.0F, frameR, frameG, frameB, 255, wheelLight);

            // Outer handle bulb (iconic 8-handle Dharma wheel silhouette)
            drawBox(poseStack, consumer, -0.052F, -0.052F, 0.54F,
                    0.052F, 0.052F, 0.644F,
                    0.0F, 0.5F, 0.0F, 1.0F, frameR, frameG, frameB, 255, wheelLight);

            // Inner glowing accent bead on handle tips for Stage 3+
            if (stage >= 3) {
                drawBox(poseStack, consumer, -0.028F, -0.028F, 0.628F,
                        0.028F, 0.028F, 0.668F,
                        0.5F, 1.0F, 0.0F, 1.0F, coreR, coreG, coreB, 255, LightTexture.FULL_BRIGHT);
            }
            poseStack.popPose();
        }

        // Central golden hub bezel
        drawBox(poseStack, consumer, -0.095F, -0.040F, -0.095F,
                0.095F, 0.040F, 0.095F,
                0.0F, 0.5F, 0.0F, 1.0F, frameR, frameG, frameB, 255, wheelLight);

        // Central luminous adaptation core (fullbright)
        drawBox(poseStack, consumer, -0.058F, -0.054F, -0.058F,
                0.058F, 0.054F, 0.058F,
                0.5F, 1.0F, 0.0F, 1.0F, coreR, coreG, coreB, 255, LightTexture.FULL_BRIGHT);

        poseStack.popPose();

        // === Stage 3 & 4 Extra Inner Counter-Rotating Sacred Ring ===
        if (stage >= 3) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(-(clickSpin * 0.5F + time * (stage >= 4 ? 1.8F : 0.9F))));
            float innerRadius = 0.255F;
            float innerHalfLen = 0.112F;
            float innerThick = 0.026F;
            float innerHeight = 0.026F;
            int innerLight = LightTexture.FULL_BRIGHT;

            for (int i = 0; i < 8; i++) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.YP.rotationDegrees(i * 45.0F + 22.5F));
                poseStack.translate(0.0F, 0.0F, innerRadius);
                drawBox(poseStack, consumer, -innerHalfLen, -innerHeight * 0.5F, -innerThick * 0.5F,
                        innerHalfLen, innerHeight * 0.5F, innerThick * 0.5F,
                        0.5F, 1.0F, 0.0F, 1.0F, coreR, coreG, coreB, 255, innerLight);
                poseStack.popPose();
            }
            poseStack.popPose();
        }

        poseStack.popPose();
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

        // Top (+Y)
        quad(consumer, pose, mat,
                x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0,
                u0, u1, v0, v1, r, g, b, a, light, 0.0F, 1.0F, 0.0F);
        // Bottom (-Y)
        quad(consumer, pose, mat,
                x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1,
                u0, u1, v0, v1, r, g, b, a, light, 0.0F, -1.0F, 0.0F);
        // North (-Z)
        quad(consumer, pose, mat,
                x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0,
                u0, u1, v0, v1, r, g, b, a, light, 0.0F, 0.0F, -1.0F);
        // South (+Z)
        quad(consumer, pose, mat,
                x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1,
                u0, u1, v0, v1, r, g, b, a, light, 0.0F, 0.0F, 1.0F);
        // West (-X)
        quad(consumer, pose, mat,
                x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1,
                u0, u1, v0, v1, r, g, b, a, light, -1.0F, 0.0F, 0.0F);
        // East (+X)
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
