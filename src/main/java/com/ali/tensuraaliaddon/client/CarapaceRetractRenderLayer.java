package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.client.geo.CarapaceAnimClientState;
import com.ali.tensuraaliaddon.client.geo.ChimericCarapaceArmorRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.Map;

/**
 * Renders the brief (~0.38s) organic retraction animation whenever a player unequips any piece
 * of Living Carapace armor (via Flesh Morph toggle or manual inventory removal), smoothly shrinking
 * horns, bone plates, and striated muscle back into the player's body with zero inventory delay.
 */
public final class CarapaceRetractRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final ChimericCarapaceArmorRenderer retractRenderer = new ChimericCarapaceArmorRenderer();

    public CarapaceRetractRenderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer) {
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
        Map<EquipmentSlot, CarapaceAnimClientState.RetractingPiece> retracting =
                CarapaceAnimClientState.getRetractingPieces(player.getId());
        if (retracting.isEmpty()) {
            return;
        }

        for (Map.Entry<EquipmentSlot, CarapaceAnimClientState.RetractingPiece> entry : retracting.entrySet()) {
            retractRenderer.renderRetractingPiece(
                    poseStack,
                    bufferSource,
                    packedLight,
                    player,
                    entry.getValue().stack(),
                    entry.getKey(),
                    this.getParentModel(),
                    partialTick,
                    limbSwing,
                    limbSwingAmount,
                    netHeadYaw,
                    headPitch
            );
        }
    }
}
