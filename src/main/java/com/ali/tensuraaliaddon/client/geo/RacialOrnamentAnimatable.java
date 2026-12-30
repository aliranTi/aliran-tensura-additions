package com.ali.tensuraaliaddon.client.geo;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import net.minecraft.resources.ResourceLocation;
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
    private static final ResourceLocation DEFAULT_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/entity/adaptation_wheel.png");

    private final String ornamentId;
    private final ResourceLocation modelResource;
    private final ResourceLocation textureResource;
    private final ResourceLocation animationResource;
    private final RawAnimation idleAnimation;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this, false);

    // Per-frame render state set immediately before rendering
    private int stage = 1;
    private int frameArgb = 0xFFFFFFFF;
    private int coreArgb = 0xFFFFFFFF;
    private int frameLight = 0x00F000F0;
    private float extraSpinRad = 0.0F;
    private boolean showWings = false;
    private float wingSpreadRad = 0.0F;
    private float wingFlapRad = 0.0F;
    private float wingTiltRad = 0.0F;
    private float wingScaleX = 1.0F;
    private float wingScaleY = 1.0F;
    private double tickTime = 0.0D;

    public RacialOrnamentAnimatable(String ornamentId) {
        this(ornamentId, DEFAULT_TEXTURE);
    }

    public RacialOrnamentAnimatable(String ornamentId, ResourceLocation textureResource) {
        this.ornamentId = ornamentId;
        this.modelResource = ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "geo/" + ornamentId + ".geo.json");
        this.textureResource = textureResource != null ? textureResource : DEFAULT_TEXTURE;
        this.animationResource = ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "animations/" + ornamentId + ".animation.json");
        this.idleAnimation = RawAnimation.begin().thenLoop("animation." + ornamentId + ".idle");
    }

    public String getOrnamentId() {
        return ornamentId;
    }

    public ResourceLocation getModelResource() {
        return modelResource;
    }

    public ResourceLocation getTextureResource() {
        return textureResource;
    }

    public ResourceLocation getAnimationResource() {
        return animationResource;
    }

    public void prepareFrame(int stage, int frameArgb, int coreArgb, int frameLight, float extraSpinDeg, double tickTime) {
        this.stage = stage;
        this.frameArgb = frameArgb;
        this.coreArgb = coreArgb;
        this.frameLight = frameLight;
        this.extraSpinRad = (float) Math.toRadians(extraSpinDeg);
        this.showWings = false;
        this.wingSpreadRad = 0.0F;
        this.wingFlapRad = 0.0F;
        this.wingTiltRad = 0.0F;
        this.wingScaleX = 1.0F;
        this.wingScaleY = 1.0F;
        this.tickTime = tickTime;
    }

    public void prepareChimeraFrame(
            int stage,
            int frameArgb,
            int coreArgb,
            int frameLight,
            boolean showWings,
            float wingSpreadDeg,
            float wingFlapDeg,
            float wingTiltDeg,
            float wingScaleX,
            float wingScaleY,
            double tickTime
    ) {
        this.stage = stage;
        this.frameArgb = frameArgb;
        this.coreArgb = coreArgb;
        this.frameLight = frameLight;
        this.extraSpinRad = 0.0F;
        this.showWings = showWings;
        this.wingSpreadRad = (float) Math.toRadians(wingSpreadDeg);
        this.wingFlapRad = (float) Math.toRadians(wingFlapDeg);
        this.wingTiltRad = (float) Math.toRadians(wingTiltDeg);
        this.wingScaleX = wingScaleX;
        this.wingScaleY = wingScaleY;
        this.tickTime = tickTime;
    }

    public boolean isShowWings() {
        return showWings;
    }

    public float getWingSpreadRad() {
        return wingSpreadRad;
    }

    public float getWingFlapRad() {
        return wingFlapRad;
    }

    public float getWingTiltRad() {
        return wingTiltRad;
    }

    public float getWingScaleX() {
        return wingScaleX;
    }

    public float getWingScaleY() {
        return wingScaleY;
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
