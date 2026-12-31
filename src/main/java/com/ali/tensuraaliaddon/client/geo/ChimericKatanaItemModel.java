package com.ali.tensuraaliaddon.client.geo;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.item.ChimericArmamentHelper;
import com.ali.tensuraaliaddon.item.ChimericBladeItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib 4.7.5 GeoModel for Flesh Razor (3D organic Chimeric Katana).
 * Dynamically evolves bone visibility across Tiers 1..5 (Raw Flesh & Teeth -> Ribbed Guard
 * -> Serrated Maw & Arterial Vein -> Apex Organic Odachi & Living Heart -> Crowned Ribs & Gold Pulse)
 * and applies cascading organic sprout animation + subtle heartbeat pulse.
 */
public final class ChimericKatanaItemModel extends GeoModel<ChimericBladeItem> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "geo/item/chimeric_katana.geo.json"
    );
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "textures/item/chimera_arsenal_geo.png"
    );
    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "animations/item/chimeric_katana.animation.json"
    );

    @Override
    public ResourceLocation getModelResource(ChimericBladeItem animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ChimericBladeItem animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(ChimericBladeItem animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(
            ChimericBladeItem animatable,
            long instanceId,
            AnimationState<ChimericBladeItem> animationState
    ) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        ItemStack stack = animationState.getData(DataTickets.ITEMSTACK);
        int tier = stack != null ? ChimericArmamentHelper.getStoredTier(stack) : 1;

        // Tier-gated anatomical evolution (1..5)
        setHidden("katana_guard_t2", tier < 2);
        setHidden("katana_fangs_t2", tier < 2);
        setHidden("katana_fangs_t3", tier < 3);
        setHidden("katana_vein_t3", tier < 3);
        setHidden("katana_tip_std", tier >= 4);
        setHidden("katana_guard_t4", tier < 4);
        setHidden("katana_odachi_t4", tier < 4);
        setHidden("katana_guard_t5", tier < 5);
        setHidden("katana_gold_t5", tier < 5);

        ItemDisplayContext perspective = animationState.getData(DataTickets.ITEM_RENDER_PERSPECTIVE);
        boolean inHand = perspective == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                || perspective == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || perspective == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || perspective == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;

        double now = KatanaAnimClientState.getCurrentClientTimeTick(animationState.getPartialTick());
        KatanaAnimClientState.KatanaPose pose = KatanaAnimClientState.computeCurrentPose(now, inHand);

        getBone("katana_guard_group").ifPresent(bone ->
                bone.updateScale(pose.guardScale(), pose.guardScale(), pose.guardScale()));
        getBone("katana_blade_group").ifPresent(bone ->
                bone.updateScale(pose.bladeThicknessScale(), pose.bladeLengthScale(), pose.bladeThicknessScale()));

        // Subtle organic heartbeat on living core & arterial vein
        if (tier >= 3) {
            getBone("katana_vein_t3").ifPresent(bone ->
                    bone.updateScale(pose.veinPulseScale(), 1.0F, pose.veinPulseScale()));
        }
        if (tier >= 4) {
            getBone("katana_guard_t4").ifPresent(bone ->
                    bone.updateScale(pose.heartPulseScale(), pose.heartPulseScale(), pose.heartPulseScale()));
        }
        if (tier >= 5) {
            getBone("katana_guard_t5").ifPresent(bone ->
                    bone.updateScale(pose.heartPulseScale(), pose.heartPulseScale(), pose.heartPulseScale()));
            getBone("katana_gold_t5").ifPresent(bone ->
                    bone.updateScale(pose.veinPulseScale(), 1.0F, pose.veinPulseScale()));
        }
    }

    private void setHidden(String boneName, boolean hidden) {
        getBone(boneName).ifPresent(bone -> bone.setHidden(hidden));
    }
}
