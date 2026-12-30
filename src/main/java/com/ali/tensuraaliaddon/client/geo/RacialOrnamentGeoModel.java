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
        return animatable.getModelResource();
    }

    @Override
    public ResourceLocation getTextureResource(RacialOrnamentAnimatable animatable) {
        return animatable.getTextureResource();
    }

    @Override
    public ResourceLocation getAnimationResource(RacialOrnamentAnimatable animatable) {
        return animatable.getAnimationResource();
    }

    @Override
    public void setCustomAnimations(RacialOrnamentAnimatable animatable, long instanceId, AnimationState<RacialOrnamentAnimatable> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        boolean hideStage3 = animatable.getStage() < 3;
        boolean hideStage4 = animatable.getStage() < 4;
        boolean hideWings = !animatable.isShowWings();
        getBone("inner_ring_stage3").ifPresent(bone -> bone.setHidden(hideStage3));
        getBone("outer_ring_stage3").ifPresent(bone -> bone.setHidden(hideStage3));
        getBone("astrolabe_stage3").ifPresent(bone -> bone.setHidden(hideStage3));
        getBone("ribcage_ribs").ifPresent(bone -> bone.setHidden(hideStage3));
        getBone("shoulder_spurs").ifPresent(bone -> bone.setHidden(hideStage4));
        getBone("wing_left").ifPresent(bone -> {
            bone.setHidden(hideWings);
            if (!hideWings) {
                bone.setRotY(animatable.getWingSpreadRad() + animatable.getWingFlapRad());
                bone.setRotZ(animatable.getWingTiltRad());
                bone.setScaleX(animatable.getWingScaleX());
                bone.setScaleY(animatable.getWingScaleY());
            }
        });
        getBone("wing_right").ifPresent(bone -> {
            bone.setHidden(hideWings);
            if (!hideWings) {
                bone.setRotY(-(animatable.getWingSpreadRad() + animatable.getWingFlapRad()));
                bone.setRotZ(-animatable.getWingTiltRad());
                bone.setScaleX(animatable.getWingScaleX());
                bone.setScaleY(animatable.getWingScaleY());
            }
        });

        // Set absolute Y rotation (do not add to bone.getRotY(), as GeckoLib does not reset un-keyframed bones per frame)
        getBone("main_wheel").ifPresent(bone -> bone.setRotY(animatable.getExtraSpinRad()));
    }
}
