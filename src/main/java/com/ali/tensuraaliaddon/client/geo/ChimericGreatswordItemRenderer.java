package com.ali.tensuraaliaddon.client.geo;

import com.ali.tensuraaliaddon.item.ChimericGreatswordItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/**
 * GeckoLib 4.7.5 GeoItemRenderer for Bonebreaker (Living Greatsword).
 * Applies fullbright emissive lighting selectively to arterial vein & living guard heart/eye bones (Tiers 3..5).
 */
public final class ChimericGreatswordItemRenderer extends GeoItemRenderer<ChimericGreatswordItem> {
    public ChimericGreatswordItemRenderer() {
        super(new ChimericGreatswordItemModel());
    }

    @Override
    public void renderRecursively(
            PoseStack poseStack,
            ChimericGreatswordItem animatable,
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
        boolean isEmissive = name.equals("gs_vein_t3")
                || name.equals("gs_gold_t5")
                || name.equals("gs_guard_t4")
                || name.equals("gs_guard_t5");
        int boneLight = isEmissive ? LightTexture.FULL_BRIGHT : packedLight;
        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer,
                isReRender, partialTick, boneLight, packedOverlay, colour);
    }
}
