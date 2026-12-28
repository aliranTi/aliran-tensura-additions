package com.ali.tensuraaliaddon.client.geo;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib GeoModel resolving Blockbench-editable .geo.json and .animation.json resources
 * for our 3D racial ornaments, toggling Stage 3+ bonus rings and applying live click-spin.
 */
public final class RacialOrnamentGeoModel extends GeoModel<RacialOrnamentAnimatable> {
    private static final ResourceLocation SHARED_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/entity/adaptation_wheel.png");

    @Override
    public ResourceLocation getModelResource(RacialOrnamentAnimatable animatable) {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "geo/" + animatable.getOrnamentId() + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(RacialOrnamentAnimatable animatable) {
        return SHARED_TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(RacialOrnamentAnimatable animatable) {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "animations/" + animatable.getOrnamentId() + ".animation.json");
    }

    @Override
    public void setCustomAnimations(RacialOrnamentAnimatable animatable, long instanceId, AnimationState<RacialOrnamentAnimatable> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        boolean hideStage3 = animatable.getStage() < 3;
        getBone("inner_ring_stage3").ifPresent(bone -> bone.setHidden(hideStage3));
        getBone("outer_ring_stage3").ifPresent(bone -> bone.setHidden(hideStage3));
        getBone("astrolabe_stage3").ifPresent(bone -> bone.setHidden(hideStage3));

        // Set absolute Y rotation (do not add to bone.getRotY(), as GeckoLib does not reset un-keyframed bones per frame)
        getBone("main_wheel").ifPresent(bone -> bone.setRotY(animatable.getExtraSpinRad()));
    }
}
