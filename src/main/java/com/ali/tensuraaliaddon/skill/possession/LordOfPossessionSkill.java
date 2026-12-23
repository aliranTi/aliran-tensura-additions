package com.ali.tensuraaliaddon.skill.possession;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.relic.RelicEffectHandler;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.ability.skill.intrinsic.PossessionSkill;
import io.github.manasmods.tensura.ability.subclass.ICloning;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.registry.effect.TensuraMobEffects;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.ObjectSelectionHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class LordOfPossessionSkill extends Skill implements ICloning {
    public static final int MODE_SPIRITUAL_POSSESSION = 0;
    public static final int MODE_DIRECT_POSSESSION = 1;

    public LordOfPossessionSkill() {
        super(SkillType.ULTIMATE);
    }

    @Override
    public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/ultimate/lord_of_possession.png");
    }

    @Override
    public double getDefaultAcquiringMagiculeCost() {
        return 0.0D;
    }

    @Override
    public int getAcquirementMastery(LivingEntity entity) {
        return 0;
    }

    @Override
    public int getMaxMastery() {
        return 1000;
    }

    @Override
    public boolean checkAcquiringRequirement(Player player, double curEP) {
        return PossessionEvolutionHelper.meetsUltimateRequirements(player);
    }

    @Override
    public void onLearnSkill(ManasSkillInstance instance, LivingEntity entity) {
        super.onLearnSkill(instance, entity);
        if (!entity.level().isClientSide() && instance.getMastery() >= 0.0D) {
            PossessionEvolutionHelper.syncFromPreEvolutionOnUltimateLearn(entity, instance);
        }
    }

    @Override
    public int getModes(ManasSkillInstance instance) {
        return 2;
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
            case MODE_SPIRITUAL_POSSESSION -> "lord_of_possession.spiritual";
            case MODE_DIRECT_POSSESSION -> "lord_of_possession.direct";
            default -> super.getModeId(instance, mode);
        };
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (!(entity instanceof Player player) || entity.level().isClientSide()) {
            return;
        }

        Level level = entity.level();
        if (SkillUtils.inSpiritualWorld(level.dimension())) {
            player.displayClientMessage(
                    Component.translatable("tensura.ability.activation_failed.location").withStyle(ChatFormatting.RED),
                    false
            );
            PossessionEvolutionHelper.playFailSound(level, player);
            return;
        }

        if (entity.hasEffect(TensuraMobEffects.getReference(TensuraMobEffects.ENERGY_BLOCKADE))) {
            player.displayClientMessage(
                    Component.translatable("tensura.ability.activation_failed.status").withStyle(ChatFormatting.RED),
                    false
            );
            PossessionEvolutionHelper.playFailSound(level, player);
            return;
        }

        IExistence existence = TensuraStorages.getExistenceFrom(player);
        int configuredDespawn = AliAddonConfig.POSSESSION_EVO_BODY_DESPAWN_SECONDS.get();
        int bodyDespawnSeconds = configuredDespawn <= 0 ? -1 : configuredDespawn;

        if (mode == MODE_DIRECT_POSSESSION) {
            LivingEntity target = findTarget(player);
            if (target == null) {
                return;
            }
            if (!PossessionEvolutionHelper.canPossessUltimate(target, player)) {
                player.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
                PossessionEvolutionHelper.playFailSound(level, player);
                return;
            }
            if (!PossessionEvolutionHelper.hasEnoughMagiculesForTarget(player, existence, target, true)) {
                PossessionEvolutionHelper.playFailSound(level, player);
                return;
            }

            // Seamlessly leave the current body behind if not yet in Spiritual Form
            if (!existence.isSpiritualForm()) {
                PossessionSkill.turnSpiritual(instance, player, existence, bodyDespawnSeconds);
            }

            if (PossessionEvolutionHelper.possess(instance, player, existence, target, true)) {
                int cooldown = AliAddonConfig.POSSESSION_EVO_COOLDOWN_SECONDS.get();
                if (cooldown > 0) {
                    instance.setCoolDown(cooldown, MODE_DIRECT_POSSESSION);
                }
            }
            return;
        }

        // MODE_SPIRITUAL_POSSESSION: classic two-step flow with expanded targeting and permanent skill absorption
        if (existence.isSpiritualForm()) {
            LivingEntity target = findTarget(player);
            if (target == null) {
                return;
            }
            if (!PossessionEvolutionHelper.canPossessUltimate(target, player)) {
                player.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
                PossessionEvolutionHelper.playFailSound(level, player);
                return;
            }
            if (PossessionEvolutionHelper.possess(instance, player, existence, target, true)) {
                int cooldown = AliAddonConfig.POSSESSION_EVO_COOLDOWN_SECONDS.get();
                if (cooldown > 0) {
                    instance.setCoolDown(cooldown, MODE_SPIRITUAL_POSSESSION);
                }
            }
        } else {
            PossessionSkill.turnSpiritual(instance, player, existence, bodyDespawnSeconds);
        }
    }

    private LivingEntity findTarget(Player player) {
        double range = RelicEffectHandler.getAdjustedPossessionRange(player, AliAddonConfig.POSSESSION_EVO_RANGE.get());
        LivingEntity target = ObjectSelectionHelper.getTargetingEntity(player, range, false);
        if (target == null || !target.isAlive()) {
            player.sendSystemMessage(Component.translatable("tensura.targeting.not_targeted").withStyle(ChatFormatting.RED));
            PossessionEvolutionHelper.playFailSound(player.level(), player);
            return null;
        }
        return target;
    }

    @Override
    public void onCloneTick(CloneEntity clone, LivingEntity owner) {
        PossessionEvolutionHelper.handleCloneTick(this, clone, owner);
    }
}
