package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.relic.RelicEffectHandler;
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
 * Renders 3D visual models for all 6 equipped Aliran Tensura Additions Curios Relics on players:
 * - Crown of Gateways (head)
 * - Umbral Cloak (back)
 * - Sovereign's Insignia (necklace / chest)
 * - Usurper's Seal (ring / right hand)
 * - Adaptation Charm (charm / left hip)
 * - Condensed Magicule Core (charm / orbiting right hip)
 */
public class RelicsRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation RELICS_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID,
            "textures/entity/relics_3d.png"
    );

    // UV ranges for the 4 tiles in the 64x16 atlas
    private static final float U_GOLD_0 = 0.00F, U_GOLD_1 = 0.25F;
    private static final float U_CLOAK_0 = 0.25F, U_CLOAK_1 = 0.50F;
    private static final float U_GEM_0 = 0.50F, U_GEM_1 = 0.75F;
    private static final float U_TRIM_0 = 0.75F, U_TRIM_1 = 1.00F;

    private int cachedLocalEntityId = Integer.MIN_VALUE;
    private int cachedLocalTick = Integer.MIN_VALUE;
    private int cachedLocalMask = 0;

    public RelicsRenderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer) {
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
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.RELICS_RENDER_VISUALS.get()) {
            return;
        }

        int mask;
        if (player == Minecraft.getInstance().player) {
            int pid = player.getId();
            int tick = player.tickCount;
            if (pid != cachedLocalEntityId || (tick - cachedLocalTick) >= 4 || tick < cachedLocalTick) {
                cachedLocalEntityId = pid;
                cachedLocalTick = tick;
                cachedLocalMask = RelicEffectHandler.getVisibleRelicMask(player);
            }
            mask = cachedLocalMask;
        } else {
            int syncedMask = RelicVisualClientState.getMask(player.getId());
            mask = syncedMask >= 0 ? syncedMask : 0;
        }

        if (mask == 0) {
            return;
        }

        // Prevent head/collar clipping under First-Person Model / Real Camera while keeping
        // hand, wrist, waist, and inventory paperdoll visuals intact.
        boolean hideHeadAndNeck = ClientRenderCompat.isLocalFirstPersonBodyView(player);

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(RELICS_TEXTURE));

        if (!hideHeadAndNeck && (mask & RelicVisualClientState.BIT_CROWN) != 0) {
            renderCrown(poseStack, consumer, packedLight);
        }
        if (!hideHeadAndNeck && (mask & RelicVisualClientState.BIT_UMBRAL_CLOAK) != 0) {
            renderUmbralCloak(poseStack, consumer, packedLight, limbSwingAmount, ageInTicks);
        }
        if ((mask & RelicVisualClientState.BIT_SOVEREIGN_INSIGNIA) != 0) {
            renderSovereignInsignia(poseStack, consumer, packedLight);
        }
        if ((mask & RelicVisualClientState.BIT_USURPER_SEAL) != 0) {
            renderUsurperSeal(poseStack, consumer, packedLight);
        }
        if ((mask & RelicVisualClientState.BIT_ADAPTATION_CHARM) != 0) {
            renderAdaptationCharm(poseStack, consumer, packedLight, ageInTicks, limbSwingAmount);
        }
        if ((mask & RelicVisualClientState.BIT_MAGICULE_CORE) != 0) {
            renderMagiculeCore(poseStack, consumer, ageInTicks);
        }
        if ((mask & RelicVisualClientState.BIT_ARTIFICE_GAUNTLETS) != 0) {
            renderArtificeGauntlets(poseStack, consumer, packedLight);
        }
        if ((mask & RelicVisualClientState.BIT_ECLIPSE_RELIQUARY) != 0) {
            renderEclipseReliquary(poseStack, consumer, packedLight, ageInTicks);
        }
        if ((mask & RelicVisualClientState.BIT_SOVEREIGN_FORGE_RELIQUARY) != 0) {
            renderSovereignForgeReliquary(poseStack, consumer, packedLight);
        }
    }

    /**
     * 1) Crown of Gateways (Head): Royal golden crown with tall front spires and glowing gems.
     */
    private void renderCrown(PoseStack poseStack, VertexConsumer consumer, int light) {
        poseStack.pushPose();
        this.getParentModel().head.translateAndRotate(poseStack);

        float r = 0.285F;
        float t = 0.032F;
        float yBot = -0.455F;
        float yTop = -0.545F;

        // 4 sides of the golden crown circlet
        drawBox(poseStack, consumer, -r, yTop, -r, r, yBot, -r + t, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, -r, yTop, r - t, r, yBot, r, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, -r, yTop, -r, -r + t, yBot, r, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, r - t, yTop, -r, r, yBot, r, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);

        // Front central sovereign spire (tallest) + 2 flanking front spires
        drawBox(poseStack, consumer, -0.042F, -0.665F, -r - 0.008F, 0.042F, yTop, -r + t, U_GOLD_0, U_GOLD_1, 255, 232, 128, light);
        drawBox(poseStack, consumer, -0.195F, -0.615F, -r, -0.125F, yTop, -r + t, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, 0.125F, -0.615F, -r, 0.195F, yTop, -r + t, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);

        // Side & back spires
        drawBox(poseStack, consumer, -r, -0.610F, -0.038F, -r + t, yTop, 0.038F, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, r - t, -0.610F, -0.038F, r, yTop, 0.038F, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, -0.038F, -0.600F, r - t, 0.038F, yTop, r, U_GOLD_0, U_GOLD_1, 255, 224, 108, light);

        // 3 luminous fullbright crown jewels (Cyan center, Violet left, Gold-Crimson right)
        drawBox(poseStack, consumer, -0.032F, -0.575F, -r - 0.020F, 0.032F, -0.495F, -r + 0.002F,
                U_GEM_0, U_GEM_1, 100, 245, 255, LightTexture.FULL_BRIGHT);
        drawBox(poseStack, consumer, -0.185F, -0.530F, -r - 0.015F, -0.135F, -0.475F, -r + 0.002F,
                U_GEM_0, U_GEM_1, 196, 118, 255, LightTexture.FULL_BRIGHT);
        drawBox(poseStack, consumer, 0.135F, -0.530F, -r - 0.015F, 0.185F, -0.475F, -r + 0.002F,
                U_GEM_0, U_GEM_1, 255, 118, 128, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
    }

    /**
     * 2) Umbral Cloak (Back): Dark obsidian-violet shoulder mantle + flowing shadowed cape.
     */
    private void renderUmbralCloak(PoseStack poseStack, VertexConsumer consumer, int light, float limbSwingAmount, float ageInTicks) {
        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);

        // Upper shoulder mantle wrap
        drawBox(poseStack, consumer, -0.295F, -0.022F, -0.158F, 0.295F, 0.095F, 0.168F,
                U_CLOAK_0, U_CLOAK_1, 255, 255, 255, light);
        // Violet cowl trim along back of collar
        drawBox(poseStack, consumer, -0.280F, -0.048F, 0.120F, 0.280F, -0.008F, 0.185F,
                U_TRIM_0, U_TRIM_1, 255, 255, 255, light);

        // Two golden-amethyst clasps on front shoulders
        drawBox(poseStack, consumer, -0.205F, 0.010F, -0.178F, -0.135F, 0.075F, -0.148F,
                U_GOLD_0, U_GOLD_1, 240, 200, 95, light);
        drawBox(poseStack, consumer, 0.135F, 0.010F, -0.178F, 0.205F, 0.075F, -0.148F,
                U_GOLD_0, U_GOLD_1, 240, 200, 95, light);
        drawBox(poseStack, consumer, -0.185F, 0.026F, -0.186F, -0.155F, 0.058F, -0.172F,
                U_GEM_0, U_GEM_1, 188, 108, 255, LightTexture.FULL_BRIGHT);
        drawBox(poseStack, consumer, 0.155F, 0.026F, -0.186F, 0.185F, 0.058F, -0.172F,
                U_GEM_0, U_GEM_1, 188, 108, 255, LightTexture.FULL_BRIGHT);

        // Flowing cape hinged from upper back
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.045F, 0.148F);
        float flutter = Mth.sin(ageInTicks * 0.08F) * 2.5F;
        float swingDeg = 7.0F + Math.min(38.0F, limbSwingAmount * 36.0F) + flutter;
        poseStack.mulPose(Axis.XP.rotationDegrees(swingDeg));

        // Main dark cloak sheet
        drawBox(poseStack, consumer, -0.275F, 0.0F, 0.0F, 0.275F, 0.80F, 0.036F,
                U_CLOAK_0, U_CLOAK_1, 255, 255, 255, light);
        // Royal violet hem trim at bottom
        drawBox(poseStack, consumer, -0.278F, 0.78F, -0.004F, 0.278F, 0.865F, 0.040F,
                U_TRIM_0, U_TRIM_1, 255, 255, 255, light);
        // Subtle luminous purple central emblem on back of cloak
        drawBox(poseStack, consumer, -0.055F, 0.26F, 0.032F, 0.055F, 0.42F, 0.044F,
                U_GEM_0, U_GEM_1, 168, 86, 255, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
        poseStack.popPose();
    }

    /**
     * 3) Sovereign's Insignia (Necklace): Golden collar chain + royal crimson-gold chest medallion.
     */
    private void renderSovereignInsignia(PoseStack poseStack, VertexConsumer consumer, int light) {
        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);

        // Diagonal golden neck chain straps
        drawBox(poseStack, consumer, -0.125F, 0.005F, -0.155F, -0.075F, 0.105F, -0.132F,
                U_GOLD_0, U_GOLD_1, 255, 215, 96, light);
        drawBox(poseStack, consumer, 0.075F, 0.005F, -0.155F, 0.125F, 0.105F, -0.132F,
                U_GOLD_0, U_GOLD_1, 255, 215, 96, light);
        drawBox(poseStack, consumer, -0.085F, 0.085F, -0.158F, 0.085F, 0.128F, -0.132F,
                U_GOLD_0, U_GOLD_1, 255, 215, 96, light);

        // Central Sovereign Crest Medallion
        drawBox(poseStack, consumer, -0.068F, 0.115F, -0.175F, 0.068F, 0.245F, -0.138F,
                U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        drawBox(poseStack, consumer, -0.036F, 0.145F, -0.184F, 0.036F, 0.215F, -0.168F,
                U_GEM_0, U_GEM_1, 255, 76, 92, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
    }

    /**
     * 4) Usurper's Seal (Ring): Ornate gold & glowing violet signet band on the right wrist/hand.
     */
    private void renderUsurperSeal(PoseStack poseStack, VertexConsumer consumer, int light) {
        poseStack.pushPose();
        this.getParentModel().rightArm.translateAndRotate(poseStack);

        // Golden signet ring/band wrapping right hand
        drawBox(poseStack, consumer, -0.198F, 0.485F, -0.138F, 0.074F, 0.548F, 0.138F,
                U_GOLD_0, U_GOLD_1, 245, 202, 92, light);
        // Glowing violet usurper gem on outer back of right hand
        drawBox(poseStack, consumer, -0.218F, 0.492F, -0.042F, -0.186F, 0.542F, 0.042F,
                U_GEM_0, U_GEM_1, 186, 84, 255, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
    }

    /**
     * 5) Adaptation Charm (Charm): Mini golden Dharma talisman suspended at the left hip.
     */
    private void renderAdaptationCharm(PoseStack poseStack, VertexConsumer consumer, int light, float ageInTicks, float limbSwingAmount) {
        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        poseStack.translate(0.285F, 0.650F, 0.0F);
        float sway = Mth.sin(ageInTicks * 0.10F) * (4.0F + limbSwingAmount * 14.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(sway));

        // Belt tether + miniature golden charm wheel
        drawBox(poseStack, consumer, -0.018F, -0.075F, -0.018F, 0.018F, 0.0F, 0.018F,
                U_GOLD_0, U_GOLD_1, 224, 180, 74, light);
        drawBox(poseStack, consumer, -0.022F, 0.0F, -0.078F, 0.022F, 0.156F, 0.078F,
                U_GOLD_0, U_GOLD_1, 255, 218, 96, light);
        // Glowing amber core in charm center
        drawBox(poseStack, consumer, -0.032F, 0.044F, -0.034F, 0.032F, 0.112F, 0.034F,
                U_GEM_0, U_GEM_1, 255, 222, 118, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
    }

    /**
     * 6) Condensed Magicule Core (Charm): Radiant cyan crystal orb gently orbiting beside the right hip.
     */
    private void renderMagiculeCore(PoseStack poseStack, VertexConsumer consumer, float ageInTicks) {
        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        float bob = Mth.sin(ageInTicks * 0.11F) * 0.045F;
        poseStack.translate(-0.365F, 0.560F + bob, 0.02F);

        // Rotating inner glowing cyan diamond crystal
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(ageInTicks * 2.4F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(35.0F));
        drawBox(poseStack, consumer, -0.058F, -0.058F, -0.058F, 0.058F, 0.058F, 0.058F,
                U_GEM_0, U_GEM_1, 88, 242, 255, LightTexture.FULL_BRIGHT);
        poseStack.popPose();

        // Counter-rotating golden containment ring around the core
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

    /**
     * 7) Forge Gauntlets (Hands): Heavy steel-gold runic gauntlets with cyan rune gems on both forearms.
     */
    private void renderArtificeGauntlets(PoseStack poseStack, VertexConsumer consumer, int light) {
        // Right gauntlet
        poseStack.pushPose();
        this.getParentModel().rightArm.translateAndRotate(poseStack);
        drawBox(poseStack, consumer, -0.205F, 0.340F, -0.145F, 0.080F, 0.640F, 0.145F,
                U_GOLD_0, U_GOLD_1, 215, 185, 95, light);
        drawBox(poseStack, consumer, -0.218F, 0.420F, -0.048F, -0.188F, 0.540F, 0.048F,
                U_GEM_0, U_GEM_1, 90, 240, 255, LightTexture.FULL_BRIGHT);
        poseStack.popPose();

        // Left gauntlet
        poseStack.pushPose();
        this.getParentModel().leftArm.translateAndRotate(poseStack);
        drawBox(poseStack, consumer, -0.080F, 0.340F, -0.145F, 0.205F, 0.640F, 0.145F,
                U_GOLD_0, U_GOLD_1, 215, 185, 95, light);
        drawBox(poseStack, consumer, 0.188F, 0.420F, -0.048F, 0.218F, 0.540F, 0.048F,
                U_GEM_0, U_GEM_1, 90, 240, 255, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    /**
     * 8) Eclipse Reliquary (Belt): Obsidian-gold waist belt with luminous violet-cyan eclipse buckle.
     */
    private void renderEclipseReliquary(PoseStack poseStack, VertexConsumer consumer, int light, float ageInTicks) {
        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);

        // Dark obsidian waist sash with golden trim
        drawBox(poseStack, consumer, -0.275F, 0.600F, -0.155F, 0.275F, 0.705F, 0.155F,
                U_CLOAK_0, U_CLOAK_1, 255, 255, 255, light);
        drawBox(poseStack, consumer, -0.282F, 0.612F, -0.160F, 0.282F, 0.634F, 0.160F,
                U_GOLD_0, U_GOLD_1, 240, 200, 96, light);
        drawBox(poseStack, consumer, -0.282F, 0.672F, -0.160F, 0.282F, 0.694F, 0.160F,
                U_GOLD_0, U_GOLD_1, 240, 200, 96, light);

        // Front Eclipse Buckle (gold frame + glowing violet/cyan dual core)
        drawBox(poseStack, consumer, -0.088F, 0.585F, -0.185F, 0.088F, 0.720F, -0.145F,
                U_GOLD_0, U_GOLD_1, 255, 224, 108, light);
        float pulse = 0.5F + 0.5F * Mth.sin(ageInTicks * 0.14F);
        int gr = (int) Mth.lerp(pulse, 170.0F, 92.0F);
        int gg = (int) Mth.lerp(pulse, 85.0F, 242.0F);
        drawBox(poseStack, consumer, -0.048F, 0.618F, -0.198F, 0.048F, 0.688F, -0.175F,
                U_GEM_0, U_GEM_1, gr, gg, 255, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
    }

    /**
     * 9) Sovereign Forge Reliquary (Bracelet): Royal golden-crimson runic bracer on the left wrist.
     */
    private void renderSovereignForgeReliquary(PoseStack poseStack, VertexConsumer consumer, int light) {
        poseStack.pushPose();
        this.getParentModel().leftArm.translateAndRotate(poseStack);

        // Royal golden bracer cuff wrapping left wrist/forearm
        drawBox(poseStack, consumer, -0.078F, 0.420F, -0.142F, 0.204F, 0.555F, 0.142F,
                U_GOLD_0, U_GOLD_1, 255, 218, 96, light);
        // Crimson Sovereign crest gem + cyan forge accent on outer forearm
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
