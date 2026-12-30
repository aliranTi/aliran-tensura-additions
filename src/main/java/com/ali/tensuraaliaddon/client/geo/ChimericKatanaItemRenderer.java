package com.ali.tensuraaliaddon.client.geo;

import com.ali.tensuraaliaddon.item.ChimericBladeItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/**
 * GeckoLib 4.7.5 GeoItemRenderer for Flesh Razor (Chimeric Katana).
 * Applies fullbright emissive lighting selectively to living arterial vein & pulsing guard core bones
 * (Tiers 3..5) while preserving natural shading on striated muscle, ivory teeth, and curved ribs.
 */
public final class ChimericKatanaItemRenderer extends GeoItemRenderer<ChimericBladeItem> {
    public ChimericKatanaItemRenderer() {
        super(new ChimericKatanaItemModel());
    }

    @Override
    public void renderRecursively(
            PoseStack poseStack,
            ChimericBladeItem animatable,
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
        boolean isEmissive = name.equals("katana_vein_t3")
                || name.equals("katana_gold_t5")
                || name.equals("katana_guard_t4")
                || name.equals("katana_guard_t5");
        int boneLight = isEmissive ? LightTexture.FULL_BRIGHT : packedLight;
        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer,
                isReRender, partialTick, boneLight, packedOverlay, colour);
    }
}
