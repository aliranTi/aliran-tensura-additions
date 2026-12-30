package com.ali.tensuraaliaddon.client.geo;

import com.ali.tensuraaliaddon.item.ChimericCarapaceItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/**
 * GeckoLib 4.7.5 GeoArmorRenderer for the 3D Living Carapace armor set.
 * Handles both normal equipped rendering (with cascading equip growth & idle pulse)
 * and the client-side retraction ghost pass when a piece is unequipped.
 */
public final class ChimericCarapaceArmorRenderer extends GeoArmorRenderer<ChimericCarapaceItem> {
    private final ChimericCarapaceArmorModel carapaceModel;

    public ChimericCarapaceArmorRenderer() {
        this(new ChimericCarapaceArmorModel());
    }

    private ChimericCarapaceArmorRenderer(ChimericCarapaceArmorModel model) {
        super(model);
        this.carapaceModel = model;
    }

    /**
     * Renders a single departing armor slot playing its reverse unequip retraction animation.
     */
    public void renderRetractingPiece(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            Entity entity,
            ItemStack departingStack,
            EquipmentSlot slot,
            HumanoidModel<?> parentModel,
            float partialTick,
            float limbSwing,
            float limbSwingAmount,
            float netHeadYaw,
            float headPitch
    ) {
        if (!(departingStack.getItem() instanceof ChimericCarapaceItem)) {
            return;
        }
        this.carapaceModel.setRetractPass(true);
        try {
            prepForRender(entity, departingStack, slot, parentModel, bufferSource,
                    partialTick, limbSwing, limbSwingAmount, netHeadYaw, headPitch);
            applyBoneVisibilityBySlot(slot);
            RenderType renderType = RenderType.armorCutoutNoCull(ChimericCarapaceArmorModel.TEXTURE);
            renderToBuffer(poseStack, bufferSource.getBuffer(renderType), packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        } finally {
            this.carapaceModel.setRetractPass(false);
        }
    }
}
