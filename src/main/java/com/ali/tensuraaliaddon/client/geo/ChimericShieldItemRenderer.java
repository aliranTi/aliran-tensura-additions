package com.ali.tensuraaliaddon.client.geo;

import com.ali.tensuraaliaddon.item.ChimericShieldItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/**
 * GeckoLib 4.7.5 GeoItemRenderer for Rib Aegis (Living Flesh Shield).
 * Applies fullbright emissive lighting selectively to arterial vein, pulsing shield heart, and golden sovereign veins.
 */
public final class ChimericShieldItemRenderer extends GeoItemRenderer<ChimericShieldItem> {
    public ChimericShieldItemRenderer() {
        super(new ChimericShieldItemModel());
    }

    @Override
    public void renderRecursively(
            PoseStack poseStack,
            ChimericShieldItem animatable,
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
        boolean isEmissive = name.equals("shield_vein_t3")
                || name.equals("shield_heart_t4")
                || name.equals("shield_gold_t5");
        int boneLight = isEmissive ? LightTexture.FULL_BRIGHT : packedLight;
        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer,
                isReRender, partialTick, boneLight, packedOverlay, colour);
    }
}
