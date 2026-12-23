package com.ali.tensuraaliaddon.skill.shadow;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.relic.RelicEffectHandler;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.ability.subclass.ISpatialMovement;
import io.github.manasmods.tensura.registry.effect.TensuraMobEffects;
import io.github.manasmods.tensura.registry.skill.ExtraSkills;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.player.ITensuraPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Unique Skill: Shadow Sovereign (Soberano das Sombras).
 * Evolved from mastered Shadow Motion + mastered Spatial Motion + Black Flame + Seed/Egg + 350,000 EP.
 */
public class ShadowSovereignSkill extends Skill implements ISpatialMovement {
    public static final int MODE_WALK = 0;
    public static final int MODE_STEP = 1;
    public static final int MODE_STORAGE = 2;
    public static final int MODE_BLINK = 3;
    public static final int MODE_WARP = 4;
    public static final int MODE_EVOLVE = 5;

    private static final int WARP_POINTS_BONUS = 4;

    public ShadowSovereignSkill() {
        super(SkillType.UNIQUE);
    }

    @Override
    public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/unique/shadow_sovereign.png");
    }

    @Override
    public double getDefaultAcquiringMagiculeCost() {
        return 0.0D;
    }

    @Override
    public int getMaxMastery() {
        return 100;
    }

    @Override
    public boolean canBeToggled(ManasSkillInstance instance, LivingEntity entity) {
        return true;
    }

    @Override
    public int getModes(ManasSkillInstance instance) {
        return 6;
    }

    @Override
    public int nextMode(LivingEntity entity, ManasSkillInstance instance, int mode, boolean reverse) {
        int total = getModes(instance);
        int next = reverse ? mode - 1 : mode + 1;
        if (next < 0) {
            return total - 1;
        }
        return next >= total ? 0 : next;
    }

    @Override
    public String getModeId(ManasSkillInstance instance, int mode) {
        return switch (mode) {
            case MODE_WALK -> "shadow_sovereign.walk";
            case MODE_STEP -> "shadow_sovereign.step";
            case MODE_STORAGE -> "shadow_sovereign.storage";
            case MODE_BLINK -> "shadow_sovereign.blink";
            case MODE_WARP -> "shadow_sovereign.warp";
            case MODE_EVOLVE -> "shadow_sovereign.evolve";
            default -> super.getModeId(instance, mode);
        };
    }

    @Override
    public int getSpatialMovementModeIndex() {
        return MODE_WARP;
    }

    @Override
    public boolean canWarp(ManasSkillInstance instance, LivingEntity entity) {
        return true;
    }

    @Override
    public boolean canPortal(ManasSkillInstance instance, LivingEntity entity) {
        return true;
    }

    @Override
    public boolean canDimensionTravel(ManasSkillInstance instance, LivingEntity entity) {
        // Unlocked upon mastering Shadow Sovereign
        return instance != null && instance.isMastered(entity);
    }

    @Override
    public double getWarpCost(double distance) {
        double mult = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOW_UNIQUE_WARP_COST_MULTIPLIER.get() : 0.80D;
        return ExtraSkills.SPATIAL_MOTION.get().getWarpCost(distance) * mult;
    }

    @Override
    public double getPortalCost(double distance) {
        double mult = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOW_UNIQUE_WARP_COST_MULTIPLIER.get() : 0.80D;
        return ExtraSkills.SPATIAL_MOTION.get().getPortalCost(distance) * mult;
    }

    @Override
    public int getWarpChargeTick(ManasSkillInstance instance, LivingEntity entity) {
        int base = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOW_UNIQUE_WARP_CHARGE_TICKS.get() : 30;
        return instance != null && instance.isMastered(entity) ? Math.max(10, base / 2) : base;
    }

    @Override
    public int getWarpCooldown(ManasSkillInstance instance, LivingEntity entity) {
        int baseSec = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOW_UNIQUE_WARP_COOLDOWN_SECONDS.get() : 10;
        int adjustedSec = RelicEffectHandler.getAdjustedShadowWarpCooldownSeconds(entity, baseSec);
        return adjustedSec * 20;
    }

    @Override
    public void onLearnSkill(ManasSkillInstance instance, LivingEntity entity) {
        super.onLearnSkill(instance, entity);
        if (instance.getMastery() >= 0.0D && entity instanceof ServerPlayer player) {
            ITensuraPlayer data = TensuraStorages.getPlayerDataFrom(player);
            data.setMaxWarpPoints(data.getMaxWarpPoints() + WARP_POINTS_BONUS);
            data.markDirty();
        }
    }

    @Override
    public void onForgetSkill(ManasSkillInstance instance, LivingEntity entity) {
        super.onForgetSkill(instance, entity);
        if (instance.getMastery() >= 0.0D && entity instanceof ServerPlayer player) {
            ITensuraPlayer data = TensuraStorages.getPlayerDataFrom(player);
            data.setMaxWarpPoints(Math.max(1, data.getMaxWarpPoints() - WARP_POINTS_BONUS));
            data.removeWarpPointOverMax(WARP_POINTS_BONUS);
            data.markDirty();
        }
    }

    @Override
    protected boolean isAffectedByAbility(ManasSkillInstance instance, LivingEntity entity, int mode) {
        return entity.hasEffect(TensuraMobEffects.getReference(TensuraMobEffects.REST));
    }

    @Override
    public boolean onHeld(ManasSkillInstance instance, LivingEntity entity, int heldTicks, int mode) {
        if (mode == MODE_WALK) {
            return ShadowEvolutionHelper.handleShadowWalkHeld(instance, entity, heldTicks, mode, false);
        }
        return false;
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (entity.level().isClientSide()) {
            return;
        }
        switch (mode) {
            case MODE_STEP -> ShadowEvolutionHelper.handleShadowStepTarget(instance, entity, MODE_STEP, false);
            case MODE_STORAGE -> ShadowEvolutionHelper.handleSingleShadowStorage(instance, entity, false);
            case MODE_BLINK -> ShadowEvolutionHelper.handleSpatialBlink(instance, entity, MODE_BLINK, false);
            case MODE_WARP -> {
                if (entity instanceof ServerPlayer sp) {
                    openSpatialMovementMenu(sp, this);
                }
            }
            case MODE_EVOLVE -> {
                ShadowEvolutionHelper.tryManualEvolveToUltimate(entity);
                instance.setCoolDown(3, MODE_EVOLVE);
                instance.markDirty();
            }
            default -> {
            }
        }
    }
}
