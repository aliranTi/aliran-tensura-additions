package com.ali.tensuraaliaddon.client.geo;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.item.ChimericArmamentHelper;
import com.ali.tensuraaliaddon.item.ChimericGreatswordItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib 4.7.5 GeoModel for Bonebreaker (3D Darkin-inspired Living Greatsword).
 * Dynamically evolves bone visibility across Tiers 1..5 and applies draw/morph sprout
 * animation plus subtle living eye/heart & arterial vein heartbeat pulses.
 */
public final class ChimericGreatswordItemModel extends GeoModel<ChimericGreatswordItem> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "geo/item/chimeric_greatsword.geo.json"
    );
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "textures/item/chimera_arsenal_geo.png"
    );
    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "animations/item/chimeric_greatsword.animation.json"
    );

    @Override
    public ResourceLocation getModelResource(ChimericGreatswordItem animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ChimericGreatswordItem animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(ChimericGreatswordItem animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(
            ChimericGreatswordItem animatable,
            long instanceId,
            AnimationState<ChimericGreatswordItem> animationState
    ) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        ItemStack stack = animationState.getData(DataTickets.ITEMSTACK);
        int tier = stack != null ? ChimericArmamentHelper.getStoredTier(stack) : 1;

        // Tier-gated anatomical evolution (1..5)
        setHidden("gs_guard_t2", tier < 2);
        setHidden("gs_fangs_t2", tier < 2);
        setHidden("gs_fangs_t3", tier < 3);
        setHidden("gs_vein_t3", tier < 3);
        setHidden("gs_tip_std", tier >= 4);
        setHidden("gs_guard_t4", tier < 4);
        setHidden("gs_colossus_t4", tier < 4);
        setHidden("gs_guard_t5", tier < 5);
        setHidden("gs_gold_t5", tier < 5);

        ItemDisplayContext perspective = animationState.getData(DataTickets.ITEM_RENDER_PERSPECTIVE);
        boolean inHand = perspective == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                || perspective == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || perspective == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || perspective == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;

        double now = KatanaAnimClientState.getCurrentClientTimeTick(animationState.getPartialTick());
        KatanaAnimClientState.KatanaPose pose = KatanaAnimClientState.computeCurrentPose(now, inHand);

        getBone("gs_guard_group").ifPresent(bone ->
                bone.updateScale(pose.guardScale(), pose.guardScale(), pose.guardScale()));
        getBone("gs_blade_group").ifPresent(bone ->
                bone.updateScale(pose.bladeThicknessScale(), pose.bladeLengthScale(), pose.bladeThicknessScale()));

        if (tier >= 3) {
            getBone("gs_vein_t3").ifPresent(bone ->
                    bone.updateScale(pose.veinPulseScale(), 1.0F, pose.veinPulseScale()));
        }
        if (tier >= 4) {
            getBone("gs_guard_t4").ifPresent(bone ->
                    bone.updateScale(pose.heartPulseScale(), pose.heartPulseScale(), pose.heartPulseScale()));
        }
        if (tier >= 5) {
            getBone("gs_guard_t5").ifPresent(bone ->
                    bone.updateScale(pose.heartPulseScale(), pose.heartPulseScale(), pose.heartPulseScale()));
            getBone("gs_gold_t5").ifPresent(bone ->
                    bone.updateScale(pose.veinPulseScale(), 1.0F, pose.veinPulseScale()));
        }
    }

    private void setHidden(String boneName, boolean hidden) {
        getBone(boneName).ifPresent(bone -> bone.setHidden(hidden));
    }
}
