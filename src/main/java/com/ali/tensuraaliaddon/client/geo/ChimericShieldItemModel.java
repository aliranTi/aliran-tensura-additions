package com.ali.tensuraaliaddon.client.geo;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.item.ChimericArmamentHelper;
import com.ali.tensuraaliaddon.item.ChimericShieldItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib 4.7.5 GeoModel for Rib Aegis (3D Living Flesh Shield).
 * Evolves ribcage plate geometry across Tiers 1..5 and drives articulated bone-spike
 * flare during blocking plus ballistic 0.35s Spike Burst extension on Perfect Parry.
 */
public final class ChimericShieldItemModel extends GeoModel<ChimericShieldItem> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "geo/item/chimeric_shield.geo.json"
    );
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "textures/item/chimera_arsenal_geo.png"
    );
    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "animations/item/chimeric_shield.animation.json"
    );

    @Override
    public ResourceLocation getModelResource(ChimericShieldItem animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ChimericShieldItem animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(ChimericShieldItem animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(
            ChimericShieldItem animatable,
            long instanceId,
            AnimationState<ChimericShieldItem> animationState
    ) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        ItemStack stack = animationState.getData(DataTickets.ITEMSTACK);
        int tier = stack != null ? ChimericArmamentHelper.getStoredTier(stack) : 1;

        setHidden("shield_t2", tier < 2);
        setHidden("shield_t3", tier < 3);
        setHidden("shield_vein_t3", tier < 3);
        setHidden("shield_heart_t4", tier < 4);
        setHidden("shield_spikes_t4", tier < 4);
        setHidden("shield_gold_t5", tier < 5);
        setHidden("shield_t5_crest", tier < 5);

        ItemDisplayContext perspective = animationState.getData(DataTickets.ITEM_RENDER_PERSPECTIVE);
        boolean inHand = perspective == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                || perspective == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || perspective == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || perspective == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;

        double now = KatanaAnimClientState.getCurrentClientTimeTick(animationState.getPartialTick());
        double parryElapsed = -1.0D;
        boolean isBlocking = false;

        if (inHand) {
            LocalPlayer local = Minecraft.getInstance().player;
            if (local != null && stack != null && ChimericArmamentHelper.isOwnedBy(stack, local)) {
                parryElapsed = ShieldAnimClientState.getParryElapsedSeconds(local.getId());
                isBlocking = local.isUsingItem() && ChimericArmamentHelper.isRibAegis(local.getUseItem());
            }
        }

        ShieldAnimClientState.ShieldPose pose = inHand
                ? ShieldAnimClientState.computePose(parryElapsed, isBlocking, now)
                : ShieldAnimClientState.ShieldPose.REST;

        getBone("shield_spikes").ifPresent(bone -> {
            bone.updateScale(1.0F, 1.0F, pose.spikeZScale());
            bone.setPosZ(-pose.spikeOffsetZ());
        });
        if (tier >= 4) {
            getBone("shield_spikes_t4").ifPresent(bone -> {
                bone.updateScale(1.0F, 1.0F, pose.spikeZScale());
                bone.setPosZ(-pose.spikeOffsetZ());
            });
            getBone("shield_heart_t4").ifPresent(bone ->
                    bone.updateScale(pose.heartPulseScale(), pose.heartPulseScale(), pose.heartPulseScale()));
        }
        if (tier >= 3) {
            getBone("shield_vein_t3").ifPresent(bone ->
                    bone.updateScale(pose.veinPulseScale(), pose.veinPulseScale(), 1.0F));
        }
        if (tier >= 5) {
            getBone("shield_gold_t5").ifPresent(bone ->
                    bone.updateScale(pose.veinPulseScale(), pose.veinPulseScale(), 1.0F));
        }
    }

    private void setHidden(String boneName, boolean hidden) {
        getBone(boneName).ifPresent(bone -> bone.setHidden(hidden));
    }
}
