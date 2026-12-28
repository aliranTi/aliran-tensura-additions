package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * Official Curios API {@link ICurioRenderer} registrations for all 9 Gateway Relics.
 * Delegates multiplayer visibility sync, Curios's per-slot hide button, and Accessories/CCLayer
 * bridge compatibility directly to Curios instead of maintaining a custom PlayerRenderer layer and packet.
 */
public final class CuriosRelicRenderers {
    private static final ResourceLocation RELICS_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID,
            "textures/entity/relics_3d.png"
    );

    private static final float U_GOLD_0 = 0.00F, U_GOLD_1 = 0.25F;
    private static final float U_CLOAK_0 = 0.25F, U_CLOAK_1 = 0.50F;
    private static final float U_GEM_0 = 0.50F, U_GEM_1 = 0.75F;
    private static final float U_TRIM_0 = 0.75F, U_TRIM_1 = 1.00F;

    private CuriosRelicRenderers() {
    }

    public static void registerAll() {
        CuriosRendererRegistry.register(ModItems.GATEWAY_SOVEREIGN_CROWN.get(), () -> new RelicCurioRenderer(RelicVisualType.CROWN));
        CuriosRendererRegistry.register(ModItems.UMBRAL_CLOAK.get(), () -> new RelicCurioRenderer(RelicVisualType.UMBRAL_CLOAK));
        CuriosRendererRegistry.register(ModItems.SOVEREIGN_INSIGNIA.get(), () -> new RelicCurioRenderer(RelicVisualType.SOVEREIGN_INSIGNIA));
        CuriosRendererRegistry.register(ModItems.USURPER_SEAL.get(), () -> new RelicCurioRenderer(RelicVisualType.USURPER_SEAL));
        CuriosRendererRegistry.register(ModItems.ADAPTATION_CHARM.get(), () -> new RelicCurioRenderer(RelicVisualType.ADAPTATION_CHARM));
        CuriosRendererRegistry.register(ModItems.CONDENSED_MAGICULE_CORE.get(), () -> new RelicCurioRenderer(RelicVisualType.MAGICULE_CORE));
        CuriosRendererRegistry.register(ModItems.ARTIFICE_GAUNTLETS.get(), () -> new RelicCurioRenderer(RelicVisualType.ARTIFICE_GAUNTLETS));
        CuriosRendererRegistry.register(ModItems.ECLIPSE_RELIQUARY.get(), () -> new RelicCurioRenderer(RelicVisualType.ECLIPSE_RELIQUARY));
        CuriosRendererRegistry.register(ModItems.SOVEREIGN_FORGE_RELIQUARY.get(), () -> new RelicCurioRenderer(RelicVisualType.SOVEREIGN_FORGE_RELIQUARY));
        TensuraAliAddon.LOGGER.info("Registered 9 official Curios ICurioRenderer relic visualizers.");
    }

    private enum RelicVisualType {
        CROWN,
        UMBRAL_CLOAK,
        SOVEREIGN_INSIGNIA,
        USURPER_SEAL,
        ADAPTATION_CHARM,
        MAGICULE_CORE,
        ARTIFICE_GAUNTLETS,
        ECLIPSE_RELIQUARY,
        SOVEREIGN_FORGE_RELIQUARY
    }

    private static final class RelicCurioRenderer implements ICurioRenderer {
        private final RelicVisualType type;

        private RelicCurioRenderer(RelicVisualType type) {
            this.type = type;
        }

        @Override
        public <T extends LivingEntity, M extends EntityModel<T>> void render(
                ItemStack stack,
                SlotContext slotContext,
                PoseStack poseStack,
                RenderLayerParent<T, M> renderLayerParent,
                MultiBufferSource bufferSource,
                int packedLight,
                float limbSwing,
                float limbSwingAmount,
                float partialTicks,
                float ageInTicks,
                float netHeadYaw,
                float headPitch
        ) {
            LivingEntity entity = slotContext != null ? slotContext.entity() : null;
            if (entity == null || entity.isInvisible() || entity.isSpectator()) {
                return;
            }
            if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.RELICS_RENDER_VISUALS.get()) {
                return;
            }
            if (!(renderLayerParent.getModel() instanceof HumanoidModel<?> model)) {
                return;
            }
            // Prevent head/collar clipping under First-Person Model / Real Camera
            if ((type == RelicVisualType.CROWN || type == RelicVisualType.UMBRAL_CLOAK)
                    && entity instanceof AbstractClientPlayer clientPlayer
                    && ClientRenderCompat.isLocalFirstPersonBodyView(clientPlayer)) {
                return;
            }

            VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(RELICS_TEXTURE));
            switch (type) {
                case CROWN -> renderCrown(model, poseStack, consumer, packedLight);
                case UMBRAL_CLOAK -> renderUmbralCloak(model, poseStack, consumer, packedLight, limbSwingAmount, ageInTicks);
                case SOVEREIGN_INSIGNIA -> renderSovereignInsignia(model, poseStack, consumer, packedLight);
                case USURPER_SEAL -> renderUsurperSeal(model, poseStack, consumer, packedLight);
                case ADAPTATION_CHARM -> renderAdaptationCharm(model, poseStack, consumer, packedLight, ageInTicks, limbSwingAmount);
                case MAGICULE_CORE -> renderMagiculeCore(model, poseStack, consumer, ageInTicks);
                case ARTIFICE_GAUNTLETS -> renderArtificeGauntlets(model, poseStack, consumer, packedLight);
                case ECLIPSE_RELIQUARY -> renderEclipseReliquary(model, poseStack, consumer, packedLight, ageInTicks);
                case SOVEREIGN_FORGE_RELIQUARY -> renderSovereignForgeReliquary(model, poseStack, consumer, packedLight);
            }
        }
    }

    private static void renderCrown(HumanoidModel<?> model, PoseStack poseStack, VertexConsumer consumer, int light) {
        poseStack.pushPose();
        model.head.translateAndRotate(poseStack);

        float r = 0.285F;
        float t = 0.032F;
        float yBot = -0.455F;
        float yTop = -0.545F;

        drawBox(poseStack, consumer, -r, yTop, -r, r, yBot, -r + t, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, -r, yTop, r - t, r, yBot, r, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, -r, yTop, -r, -r + t, yBot, r, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, r - t, yTop, -r, r, yBot, r, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);

        drawBox(poseStack, consumer, -0.042F, -0.665F, -r - 0.008F, 0.042F, yTop, -r + t, U_GOLD_0, U_GOLD_1, 255, 232, 128, light);
        drawBox(poseStack, consumer, -0.195F, -0.615F, -r, -0.125F, yTop, -r + t, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, 0.125F, -0.615F, -r, 0.195F, yTop, -r + t, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);

        drawBox(poseStack, consumer, -r, -0.610F, -0.038F, -r + t, yTop, 0.038F, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, r - t, -0.610F, -0.038F, r, yTop, 0.038F, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, -0.038F, -0.600F, r - t, 0.038F, yTop, r, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);

        drawBox(poseStack, consumer, -0.032F, -0.575F, -r - 0.020F, 0.032F, -0.495F, -r + 0.002F,
                U_GEM_0, U_GEM_1, 100, 245, 255, LightTexture.FULL_BRIGHT);
        drawBox(poseStack, consumer, -0.185F, -0.530F, -r - 0.015F, -0.135F, -0.475F, -r + 0.002F,
                U_GEM_0, U_GEM_1, 196, 118, 255, LightTexture.FULL_BRIGHT);
        drawBox(poseStack, consumer, 0.135F, -0.530F, -r - 0.015F, 0.185F, -0.475F, -r + 0.002F,
                U_GEM_0, U_GEM_1, 255, 118, 128, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
    }

    private static void renderUmbralCloak(HumanoidModel<?> model, PoseStack poseStack, VertexConsumer consumer, int light, float limbSwingAmount, float ageInTicks) {
        poseStack.pushPose();
        model.body.translateAndRotate(poseStack);

        drawBox(poseStack, consumer, -0.295F, -0.022F, -0.158F, 0.295F, 0.095F, 0.168F,
                U_CLOAK_0, U_CLOAK_1, 255, 255, 255, light);
        drawBox(poseStack, consumer, -0.280F, -0.048F, 0.120F, 0.280F, -0.008F, 0.185F,
                U_TRIM_0, U_TRIM_1, 255, 255, 255, light);

        drawBox(poseStack, consumer, -0.205F, 0.010F, -0.178F, -0.135F, 0.075F, -0.148F,
                U_GOLD_0, U_GOLD_1, 240, 200, 95, light);
        drawBox(poseStack, consumer, 0.135F, 0.010F, -0.178F, 0.205F, 0.075F, -0.148F,
                U_GOLD_0, U_GOLD_1, 240, 200, 95, light);
        drawBox(poseStack, consumer, -0.185F, 0.026F, -0.186F, -0.155F, 0.058F, -0.172F,
                U_GEM_0, U_GEM_1, 188, 108, 255, LightTexture.FULL_BRIGHT);
        drawBox(poseStack, consumer, 0.155F, 0.026F, -0.186F, 0.185F, 0.058F, -0.172F,
                U_GEM_0, U_GEM_1, 188, 108, 255, LightTexture.FULL_BRIGHT);

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.045F, 0.148F);
        float flutter = Mth.sin(ageInTicks * 0.08F) * 2.5F;
        float swingDeg = 7.0F + Math.min(38.0F, limbSwingAmount * 36.0F) + flutter;
        poseStack.mulPose(Axis.XP.rotationDegrees(swingDeg));

        drawBox(poseStack, consumer, -0.275F, 0.0F, 0.0F, 0.275F, 0.80F, 0.036F,
                U_CLOAK_0, U_CLOAK_1, 255, 255, 255, light);
        drawBox(poseStack, consumer, -0.278F, 0.78F, -0.004F, 0.278F, 0.865F, 0.040F,
                U_TRIM_0, U_TRIM_1, 255, 255, 255, light);
        drawBox(poseStack, consumer, -0.055F, 0.26F, 0.032F, 0.055F, 0.42F, 0.044F,
                U_GEM_0, U_GEM_1, 168, 86, 255, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
        poseStack.popPose();
    }

    private static void renderSovereignInsignia(HumanoidModel<?> model, PoseStack poseStack, VertexConsumer consumer, int light) {
        poseStack.pushPose();
        model.body.translateAndRotate(poseStack);

        drawBox(poseStack, consumer, -0.125F, 0.005F, -0.155F, -0.075F, 0.105F, -0.132F,
                U_GOLD_0, U_GOLD_1, 255, 215, 96, light);
        drawBox(poseStack, consumer, 0.075F, 0.005F, -0.155F, 0.125F, 0.105F, -0.132F,
                U_GOLD_0, U_GOLD_1, 255, 215, 96, light);
        drawBox(poseStack, consumer, -0.085F, 0.085F, -0.158F, 0.085F, 0.128F, -0.132F,
                U_GOLD_0, U_GOLD_1, 255, 215, 96, light);

        drawBox(poseStack, consumer, -0.068F, 0.115F, -0.175F, 0.068F, 0.245F, -0.138F,
                U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, -0.036F, 0.145F, -0.184F, 0.036F, 0.215F, -0.168F,
                U_GEM_0, U_GEM_1, 255, 76, 92, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
    }

    private static void renderUsurperSeal(HumanoidModel<?> model, PoseStack poseStack, VertexConsumer consumer, int light) {
        poseStack.pushPose();
        model.rightArm.translateAndRotate(poseStack);

        drawBox(poseStack, consumer, -0.198F, 0.485F, -0.138F, 0.074F, 0.548F, 0.138F,
                U_GOLD_0, U_GOLD_1, 245, 202, 92, light);
        drawBox(poseStack, consumer, -0.218F, 0.492F, -0.042F, -0.186F, 0.542F, 0.042F,
                U_GEM_0, U_GEM_1, 186, 84, 255, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
    }

    private static void renderAdaptationCharm(HumanoidModel<?> model, PoseStack poseStack, VertexConsumer consumer, int light, float ageInTicks, float limbSwingAmount) {
        poseStack.pushPose();
        model.body.translateAndRotate(poseStack);
        poseStack.translate(0.285F, 0.650F, 0.0F);
        float sway = Mth.sin(ageInTicks * 0.10F) * (4.0F + limbSwingAmount * 14.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(sway));

        drawBox(poseStack, consumer, -0.018F, -0.075F, -0.018F, 0.018F, 0.0F, 0.018F,
                U_GOLD_0, U_GOLD_1, 224, 180, 74, light);
        drawBox(poseStack, consumer, -0.022F, 0.0F, -0.078F, 0.022F, 0.156F, 0.078F,
                U_GOLD_0, U_GOLD_1, 255, 218, 96, light);
        drawBox(poseStack, consumer, -0.032F, 0.044F, -0.034F, 0.032F, 0.112F, 0.034F,
                U_GEM_0, U_GEM_1, 255, 222, 118, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
    }

    private static void renderMagiculeCore(HumanoidModel<?> model, PoseStack poseStack, VertexConsumer consumer, float ageInTicks) {
        poseStack.pushPose();
        model.body.translateAndRotate(poseStack);
        float bob = Mth.sin(ageInTicks * 0.11F) * 0.045F;
        poseStack.translate(-0.365F, 0.560F + bob, 0.02F);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(ageInTicks * 2.4F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(35.0F));
        drawBox(poseStack, consumer, -0.058F, -0.058F, -0.058F, 0.058F, 0.058F, 0.058F,
                U_GEM_0, U_GEM_1, 88, 242, 255, LightTexture.FULL_BRIGHT);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-ageInTicks * 1.6F));
        poseStack.mulPose(Axis.XP.rotationDegrees(22.0F));
        float r = 0.095F;
        float t = 0.018F;
        drawBox(poseStack, consumer, -r, -t, -r, r, t, -r + t, U_GOLD_0, U_GOLD_1, 255, 226, 115, LightTexture.FULL_BRIGHT);
        drawBox(poseStack, consumer, -r, -t, r - t, r, t, r, U_GOLD_0, U_GOLD_1, 255, 226, 115, LightTexture.FULL_BRIGHT);
        drawBox(poseStack, consumer, -r, -t, -r, -r + t, t, r, U_GOLD_0, U_GOLD_1, 255, 226, 115, LightTexture.FULL_BRIGHT);
        drawBox(poseStack, consumer, r - t, -t, -r, r, t, r, U_GOLD_0, U_GOLD_1, 255, 226, 115, LightTexture.FULL_BRIGHT);
        poseStack.popPose();

        poseStack.popPose();
    }

    private static void renderArtificeGauntlets(HumanoidModel<?> model, PoseStack poseStack, VertexConsumer consumer, int light) {
        poseStack.pushPose();
        model.rightArm.translateAndRotate(poseStack);
        drawBox(poseStack, consumer, -0.205F, 0.340F, -0.145F, 0.080F, 0.640F, 0.145F,
                U_GOLD_0, U_GOLD_1, 215, 185, 95, light);
        drawBox(poseStack, consumer, -0.218F, 0.420F, -0.048F, -0.188F, 0.540F, 0.048F,
                U_GEM_0, U_GEM_1, 90, 240, 255, LightTexture.FULL_BRIGHT);
        poseStack.popPose();

        poseStack.pushPose();
        model.leftArm.translateAndRotate(poseStack);
        drawBox(poseStack, consumer, -0.080F, 0.340F, -0.145F, 0.205F, 0.640F, 0.145F,
                U_GOLD_0, U_GOLD_1, 215, 185, 95, light);
        drawBox(poseStack, consumer, 0.188F, 0.420F, -0.048F, 0.218F, 0.540F, 0.048F,
                U_GEM_0, U_GEM_1, 90, 240, 255, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    private static void renderEclipseReliquary(HumanoidModel<?> model, PoseStack poseStack, VertexConsumer consumer, int light, float ageInTicks) {
        poseStack.pushPose();
        model.body.translateAndRotate(poseStack);

        drawBox(poseStack, consumer, -0.275F, 0.600F, -0.155F, 0.275F, 0.705F, 0.155F,
                U_CLOAK_0, U_CLOAK_1, 255, 255, 255, light);
        drawBox(poseStack, consumer, -0.282F, 0.612F, -0.160F, 0.282F, 0.634F, 0.160F,
                U_GOLD_0, U_GOLD_1, 240, 200, 96, light);
        drawBox(poseStack, consumer, -0.282F, 0.672F, -0.160F, 0.282F, 0.694F, 0.160F,
                U_GOLD_0, U_GOLD_1, 240, 200, 96, light);

        drawBox(poseStack, consumer, -0.088F, 0.585F, -0.185F, 0.088F, 0.720F, -0.145F,
                U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        float pulse = 0.5F + 0.5F * Mth.sin(ageInTicks * 0.14F);
        int gr = (int) Mth.lerp(pulse, 170.0F, 92.0F);
        int gg = (int) Mth.lerp(pulse, 85.0F, 242.0F);
        drawBox(poseStack, consumer, -0.048F, 0.618F, -0.198F, 0.048F, 0.688F, -0.175F,
                U_GEM_0, U_GEM_1, gr, gg, 255, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
    }

    private static void renderSovereignForgeReliquary(HumanoidModel<?> model, PoseStack poseStack, VertexConsumer consumer, int light) {
        poseStack.pushPose();
        model.leftArm.translateAndRotate(poseStack);

        drawBox(poseStack, consumer, -0.078F, 0.420F, -0.142F, 0.204F, 0.555F, 0.142F,
                U_GOLD_0, U_GOLD_1, 255, 218, 96, light);
        drawBox(poseStack, consumer, 0.190F, 0.452F, -0.048F, 0.220F, 0.522F, 0.048F,
                U_GEM_0, U_GEM_1, 255, 82, 96, LightTexture.FULL_BRIGHT);
        drawBox(poseStack, consumer, 0.196F, 0.472F, -0.024F, 0.226F, 0.502F, 0.024F,
                U_GEM_0, U_GEM_1, 100, 245, 255, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
    }

    private static void drawBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float u0, float u1,
            int r, int g, int b,
            int light
    ) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        float v0 = 0.0F;
        float v1 = 1.0F;

        quad(consumer, pose, mat, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, u0, u1, v0, v1, r, g, b, light, 0, 1, 0);
        quad(consumer, pose, mat, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, u0, u1, v0, v1, r, g, b, light, 0, -1, 0);
        quad(consumer, pose, mat, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, u0, u1, v0, v1, r, g, b, light, 0, 0, -1);
        quad(consumer, pose, mat, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, u0, u1, v0, v1, r, g, b, light, 0, 0, 1);
        quad(consumer, pose, mat, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, u0, u1, v0, v1, r, g, b, light, -1, 0, 0);
        quad(consumer, pose, mat, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, u0, u1, v0, v1, r, g, b, light, 1, 0, 0);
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
            int r, int g, int b,
            int light,
            float nx, float ny, float nz
    ) {
        consumer.addVertex(mat, x0, y0, z0).setColor(r, g, b, 255).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(mat, x1, y1, z1).setColor(r, g, b, 255).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(mat, x2, y2, z2).setColor(r, g, b, 255).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(mat, x3, y3, z3).setColor(r, g, b, 255).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
