package com.ali.tensuraaliaddon.client.geo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

/**
 * GeckoLib 4.7.5 GeoObjectRenderer for racial 3D ornaments (Adapter Wheel, Construct Core, Astral Halo).
 * Omits GeoObjectRenderer's default (0.5, 0.51, 0.5) block-center shift so ornaments align cleanly at
 * (0, 0, 0) in PlayerRenderer space, and applies per-bone metallic vs fullbright-crystal tinting.
 */
public final class RacialOrnamentGeoRenderer extends GeoObjectRenderer<RacialOrnamentAnimatable> {
    public RacialOrnamentGeoRenderer() {
        super(new RacialOrnamentGeoModel());
    }

    @Override
    public void preRender(
            PoseStack poseStack,
            RacialOrnamentAnimatable animatable,
            BakedGeoModel model,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            boolean isReRender,
            float partialTick,
            int packedLight,
            int packedOverlay,
            int colour
    ) {
        if (!isReRender) {
            // Convert from PlayerRenderer's Y-down pose space into upright GeckoLib Y-up model space
            poseStack.scale(1.0F, -1.0F, 1.0F);
        }
        scaleModelForRender(this.scaleWidth, this.scaleHeight, poseStack, animatable, model, isReRender, partialTick, packedLight, packedOverlay);
    }

    @Override
    public void renderRecursively(
            PoseStack poseStack,
            RacialOrnamentAnimatable animatable,
            GeoBone bone,
            RenderType renderType,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            boolean isReRender,
            float partialTick,
            int packedLight,
            int packedOverlay,
            int colour
    ) {
        String name = bone.getName();
        boolean isGlowBone = name.contains("glow")
                || name.contains("crystal")
                || name.contains("stage3")
                || name.contains("star")
                || name.contains("vein")
                || name.contains("membrane");
        int boneColor = isGlowBone ? animatable.getCoreArgb() : animatable.getFrameArgb();
        int boneLight = isGlowBone ? LightTexture.FULL_BRIGHT : animatable.getFrameLight();
        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer,
                isReRender, partialTick, boneLight, packedOverlay, boneColor);
    }
}
