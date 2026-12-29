package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.client.geo.RacialOrnamentAnimatable;
import com.ali.tensuraaliaddon.client.geo.RacialOrnamentGeoRenderer;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Renders the Blockbench/GeckoLib 8-handled golden Adaptation Dharma Wheel floating above Adapter players.
 * Backed by geo/adapter_wheel.geo.json and animations/adapter_wheel.animation.json.
 * When the player is also an Astral Kin, fuses seamlessly with the Astral Halo into the
 * orbital-beam Astral-Adaptation Wheel (geo/astral_adapter_wheel.geo.json).
 */
public class AdapterWheelRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation WHEEL_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID,
            "textures/entity/adaptation_wheel.png"
    );

    private static int cachedLocalEntityId = Integer.MIN_VALUE;
    private static int cachedLocalTick = Integer.MIN_VALUE;
    private static int cachedLocalStage = 0;

    private final RacialOrnamentAnimatable wheelAnimatable = new RacialOrnamentAnimatable("adapter_wheel");
    private final RacialOrnamentAnimatable fusedAnimatable = new RacialOrnamentAnimatable("astral_adapter_wheel");
    private final RacialOrnamentGeoRenderer geoRenderer = new RacialOrnamentGeoRenderer();

    public AdapterWheelRenderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer) {
        super(renderer);
    }

    static int resolveEffectiveTier(AbstractClientPlayer player) {
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.ADAPTER_RENDER_WHEEL.get()) {
            return 0;
        }
        if (player == Minecraft.getInstance().player) {
            int pid = player.getId();
            int tick = player.tickCount;
            if (pid != cachedLocalEntityId || (tick - cachedLocalTick) >= 4 || tick < cachedLocalTick) {
                cachedLocalEntityId = pid;
                cachedLocalTick = tick;
                cachedLocalStage = AdapterRaceHandler.getWheelVisualTier(player);
            }
            return cachedLocalStage;
        }
        int synced = AdapterWheelClientState.getSyncedTier(player.getId());
        return Math.max(0, synced);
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

        int stage = resolveEffectiveTier(player);
        if (stage <= 0) {
            return;
        }

        int astralStage = AstralHaloRenderLayer.resolveEffectiveStage(player);
        boolean fused = astralStage > 0;

        float flash = AdapterWheelClientState.getFlashIntensity(player.getId());
        boolean majorFlash = AdapterWheelClientState.isMajorFlash(player.getId());
        float astralPulse = fused ? AstralHaloClientState.getPulseIntensity(player.getId()) : 0.0F;
        float combinedGlow = Math.max(flash, astralPulse);

        float clickSpin = AdapterWheelClientState.getSpinDegrees(player.getId());
        float idleDrift = switch (stage) {
            case 1 -> 0.0F;
            case 2 -> ageInTicks * 0.25F;
            case 3 -> ageInTicks * 0.50F;
            default -> ageInTicks * 0.85F;
        };

        int frameR, frameG, frameB, coreR, coreG, coreB;
        switch (stage) {
            case 1 -> {
                frameR = 220; frameG = 175; frameB = 82;
                coreR = 255; coreG = 210; coreB = 110;
            }
            case 2 -> {
                frameR = 245; frameG = 208; frameB = 96;
                coreR = 110; coreG = 240; coreB = 225;
            }
            case 3 -> {
                frameR = 255; frameG = 226; frameB = 118;
                coreR = 155; coreG = 255; coreB = 245;
            }
            default -> {
                frameR = 255; frameG = 242; frameB = 175;
                coreR = 255; coreG = 255; coreB = 255;
            }
        }
        if (fused) {
            // Tint orbital beams & celestial core by Astral Kin evolution stage while keeping golden wheel frame
            switch (astralStage) {
                case 1 -> {
                    coreR = 145; coreG = 205; coreB = 255;
                }
                case 2 -> {
                    coreR = 150; coreG = 235; coreB = 255;
                }
                case 3 -> {
                    coreR = 215; coreG = 235; coreB = 180;
                }
                default -> {
                    coreR = 255; coreG = 250; coreB = 225;
                }
            }
            if (combinedGlow > 0.01F) {
                coreR = Mth.clamp((int) (coreR + (255 - coreR) * combinedGlow * 0.85F), 0, 255);
                coreG = Mth.clamp((int) (coreG + (255 - coreG) * combinedGlow * 0.85F), 0, 255);
                coreB = Mth.clamp((int) (coreB + (255 - coreB) * combinedGlow * 0.85F), 0, 255);
            }
        }
        if (combinedGlow > 0.01F) {
            frameR = Mth.clamp((int) (frameR + (255 - frameR) * combinedGlow * 0.85F), 0, 255);
            frameG = Mth.clamp((int) (frameG + (255 - frameG) * combinedGlow * 0.85F), 0, 255);
            frameB = Mth.clamp((int) (frameB + (255 - frameB) * combinedGlow * 0.85F), 0, 255);
        }

        int frameArgb = (0xFF << 24) | (frameR << 16) | (frameG << 8) | frameB;
        int coreArgb = (0xFF << 24) | (coreR << 16) | (coreG << 8) | coreB;
        int effectiveStage = fused ? Math.max(stage, astralStage) : stage;
        int wheelLight = (effectiveStage >= 4 || combinedGlow > 0.15F) ? LightTexture.FULL_BRIGHT : packedLight;

        double levelClock = player.level().getGameTime() + partialTick;
        RacialOrnamentAnimatable activeAnimatable = fused ? fusedAnimatable : wheelAnimatable;
        activeAnimatable.prepareFrame(effectiveStage, frameArgb, coreArgb, wheelLight, clickSpin + idleDrift, levelClock);

        float headOffsetY = fused ? -0.76F : -0.74F;
        float pulseScale = Math.max(flash * (majorFlash ? 0.14F : 0.06F), astralPulse * 0.14F);
        float finalScale = (1.0F + pulseScale) * (1.0F + (effectiveStage - 1) * 0.04F);

        poseStack.pushPose();
        this.getParentModel().head.translateAndRotate(poseStack);
        poseStack.translate(0.0F, headOffsetY, 0.04F);
        poseStack.mulPose(Axis.XP.rotationDegrees(10.0F));
        poseStack.scale(finalScale, finalScale, finalScale);

        RenderType renderType = RenderType.entityCutoutNoCull(WHEEL_TEXTURE);
        geoRenderer.render(poseStack, activeAnimatable, bufferSource, renderType, bufferSource.getBuffer(renderType), wheelLight, partialTick);

        poseStack.popPose();
    }
}
