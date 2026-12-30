package com.ali.tensuraaliaddon.client;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.client.geo.RacialOrnamentAnimatable;
import com.ali.tensuraaliaddon.client.geo.RacialOrnamentGeoRenderer;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.chimera.ChimeraBranch;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraTrait;
import com.mojang.blaze3d.vertex.PoseStack;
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
 * Renders the Spiritual Chimera evolving 3D white bone exoskeleton (spine, curved ribcage, shoulder spurs)
 * and dynamic organic 3D wings (when Winged Membrane is unlocked & ON) via GeckoLib 4.7.5.
 * Toggleable globally in AliAddonConfig and per-player inside the Shift + R Chimera GUI.
 */
public class ChimeraOrnamentRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation CHIMERA_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID,
            "textures/entity/chimera_ornament.png"
    );

    private final RacialOrnamentAnimatable animatable = new RacialOrnamentAnimatable("chimera_ornament", CHIMERA_TEXTURE);
    private final RacialOrnamentGeoRenderer geoRenderer = new RacialOrnamentGeoRenderer();

    private int cachedLocalEntityId = Integer.MIN_VALUE;
    private int cachedLocalTick = Integer.MIN_VALUE;
    private int cachedLocalStage = 0;

    public ChimeraOrnamentRenderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer) {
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
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.CHIMERA_RENDER_ORNAMENT.get()) {
            return;
        }

        int stage;
        ChimeraBranch branch;
        boolean wingedActive;
        boolean ornamentVisible;

        if (player == Minecraft.getInstance().player) {
            int pid = player.getId();
            int tick = player.tickCount;
            if (pid != cachedLocalEntityId || (tick - cachedLocalTick) >= 4 || tick < cachedLocalTick) {
                cachedLocalEntityId = pid;
                cachedLocalTick = tick;
                cachedLocalStage = ChimeraRaceHandler.getChimeraStage(player);
            }
            stage = cachedLocalStage;
            branch = ChimeraGenomeClientState.getInheritedBranch();
            wingedActive = ChimeraGenomeClientState.isMobilityActive(ChimeraTrait.WINGED);
            ornamentVisible = ChimeraGenomeClientState.isOrnamentVisible();
        } else {
            ChimeraVisualClientState.VisualState synced = ChimeraVisualClientState.getState(player.getId());
            if (synced == null) {
                return;
            }
            stage = synced.stage();
            ChimeraBranch[] branches = ChimeraBranch.values();
            branch = (synced.branchOrdinal() >= 0 && synced.branchOrdinal() < branches.length)
                    ? branches[synced.branchOrdinal()]
                    : ChimeraBranch.NONE;
            wingedActive = synced.wingedActive();
            ornamentVisible = synced.ornamentVisible();
        }

        if (stage <= 0 || !ornamentVisible) {
            return;
        }

        // Pure white multiplier preserves exact painted ivory bone & crimson-flesh scalloped wing membrane colors,
        // while glowing dorsal/sternum bio-veins tint dynamically by stage & branch.
        int boneArgb = 0xFFFFFFFF;
        int veinArgb;
        if (stage >= 5) {
            veinArgb = 0xFFFFB240; // Absolute Being: blazing crimson-gold bio-veins
        } else {
            veinArgb = switch (branch) {
                case UMBRAL -> 0xFFB042FF;
                case ARCANE -> 0xFF3CE0D8;
                case FERAL -> 0xFFE3243B;
                default -> 0xFFB81E32;
            };
        }
        int frameLight = stage >= 5 ? LightTexture.FULL_BRIGHT : packedLight;

        // Smooth fold/unfold: wings fold sleekly against the back while grounded/walking/small-hopping,
        // and smoothly unfurl wide open when flying, Elytra-gliding, or dropping from a high ledge.
        boolean flying = player.isFallFlying()
                || player.getAbilities().flying
                || (!player.onGround() && !player.isInWater() && !player.isPassenger() && player.fallDistance > 2.2F);
        float open = wingedActive
                ? ChimeraVisualClientState.stepWingOpenFactor(player.getId(), flying, ageInTicks)
                : 0.0F;

        // GeckoLib negates Bedrock X when baking bones (wing_left sits at -X, wing_right at +X).
        // Therefore POSITIVE rotY on wing_left sweeps backward (+Z behind the back), and POSITIVE rotZ tilts downward;
        // wing_right mirrors automatically with -rotY and -rotZ.
        float openSpreadDeg = player.isFallFlying() ? 22.0F : 12.0F;
        float openTiltDeg = player.isFallFlying() ? 4.0F : 0.0F;
        float wingSpreadDeg = Mth.lerp(open, 64.0F, openSpreadDeg);
        float wingTiltDeg = Mth.lerp(open, 8.0F, openTiltDeg);
        float wingScaleX = Mth.lerp(open, 0.42F, 1.0F);
        float wingScaleY = Mth.lerp(open, 0.82F, 1.0F);

        float wingFlapDeg = 0.0F;
        if (wingedActive) {
            float idleBreathe = Mth.sin(ageInTicks * 0.08F) * 1.5F;
            float flightFlap = player.isFallFlying()
                    ? Mth.sin(ageInTicks * 0.22F) * 5.0F
                    : Mth.sin(ageInTicks * 0.42F) * 18.0F;
            wingFlapDeg = Mth.lerp(open, idleBreathe, flightFlap);
        }

        double levelClock = player.level().getGameTime() + partialTick;
        animatable.prepareChimeraFrame(
                stage, boneArgb, veinArgb, frameLight, wingedActive,
                wingSpreadDeg, wingFlapDeg, wingTiltDeg, wingScaleX, wingScaleY, levelClock
        );

        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        // Align origin to torso midpoint (player torso runs y=0..0.75 in body space)
        poseStack.translate(0.0F, 0.375F, 0.0F);
        float scale = 0.96F + Math.min(4, stage - 1) * 0.025F;
        poseStack.scale(scale, scale, scale);

        RenderType renderType = RenderType.entityCutoutNoCull(CHIMERA_TEXTURE);
        geoRenderer.render(poseStack, animatable, bufferSource, renderType, bufferSource.getBuffer(renderType), frameLight, partialTick);

        poseStack.popPose();
    }
}
