package com.ali.tensuraaliaddon.client.geo;

import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Reusable GeckoLib 4.7.5 GeoAnimatable backing Blockbench-compatible 3D racial ornaments
 * (Adapter Wheel, Construct Core, and Astral Constellation Halo).
 */
public final class RacialOrnamentAnimatable implements GeoAnimatable {
    private final String ornamentId;
    private final RawAnimation idleAnimation;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this, false);

    // Per-frame render state set immediately before rendering
    private int stage = 1;
    private int frameArgb = 0xFFFFFFFF;
    private int coreArgb = 0xFFFFFFFF;
    private int frameLight = 0x00F000F0;
    private float extraSpinRad = 0.0F;
    private double tickTime = 0.0D;

    public RacialOrnamentAnimatable(String ornamentId) {
        this.ornamentId = ornamentId;
        this.idleAnimation = RawAnimation.begin().thenLoop("animation." + ornamentId + ".idle");
    }

    public String getOrnamentId() {
        return ornamentId;
    }

    public void prepareFrame(int stage, int frameArgb, int coreArgb, int frameLight, float extraSpinDeg, double tickTime) {
        this.stage = stage;
        this.frameArgb = frameArgb;
        this.coreArgb = coreArgb;
        this.frameLight = frameLight;
        this.extraSpinRad = (float) Math.toRadians(extraSpinDeg);
        this.tickTime = tickTime;
    }

    public int getStage() {
        return stage;
    }

    public int getFrameArgb() {
        return frameArgb;
    }

    public int getCoreArgb() {
        return coreArgb;
    }

    public int getFrameLight() {
        return frameLight;
    }

    public float getExtraSpinRad() {
        return extraSpinRad;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idle_controller", 0, state -> state.setAndContinue(idleAnimation)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object object) {
        return tickTime;
    }
}
