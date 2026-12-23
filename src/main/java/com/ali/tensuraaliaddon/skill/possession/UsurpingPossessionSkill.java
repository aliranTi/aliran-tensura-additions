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

public class UsurpingPossessionSkill extends Skill implements ICloning {
    public static final int MODE_POSSESS = 0;
    public static final int MODE_EVOLVE = 1;

    public UsurpingPossessionSkill() {
        super(SkillType.UNIQUE);
    }

    @Override
    public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/unique/usurping_possession.png");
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
        return 100;
    }

    @Override
    public boolean checkAcquiringRequirement(Player player, double curEP) {
        return PossessionEvolutionHelper.meetsUniqueRequirements(player);
    }

    @Override
    public void onLearnSkill(ManasSkillInstance instance, LivingEntity entity) {
        super.onLearnSkill(instance, entity);
        if (!entity.level().isClientSide() && instance.getMastery() >= 0.0D) {
            PossessionEvolutionHelper.syncFromBasePossessionOnUniqueLearn(entity, instance);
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
            case MODE_POSSESS -> "usurping_possession.possess";
            case MODE_EVOLVE -> "usurping_possession.evolve";
            default -> super.getModeId(instance, mode);
        };
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (!(entity instanceof Player player) || entity.level().isClientSide()) {
            return;
        }

        if (mode == MODE_EVOLVE) {
            PossessionEvolutionHelper.tryManualEvolveToUltimate(player, instance);
            instance.setCoolDown(3, MODE_EVOLVE);
            instance.markDirty();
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
        int configuredDespawn = AliAddonConfig.USURPING_POSSESSION_BODY_DESPAWN_SECONDS.get();
        int bodyDespawnSeconds = configuredDespawn <= 0 ? -1 : configuredDespawn;

        if (existence.isSpiritualForm()) {
            double range = RelicEffectHandler.getAdjustedPossessionRange(player, AliAddonConfig.USURPING_POSSESSION_RANGE.get());
            LivingEntity target = ObjectSelectionHelper.getTargetingEntity(player, range, false);
            if (target == null || !target.isAlive()) {
                player.sendSystemMessage(Component.translatable("tensura.targeting.not_targeted").withStyle(ChatFormatting.RED));
                PossessionEvolutionHelper.playFailSound(level, player);
                return;
            }
            if (!PossessionEvolutionHelper.canPossessUnique(target, player, this)) {
                player.sendSystemMessage(Component.translatable("tensura.targeting.not_allowed").withStyle(ChatFormatting.RED));
                PossessionEvolutionHelper.playFailSound(level, player);
                return;
            }
            if (PossessionEvolutionHelper.possess(instance, player, existence, target, false)) {
                int cooldown = AliAddonConfig.USURPING_POSSESSION_COOLDOWN_SECONDS.get();
                if (cooldown > 0) {
                    instance.setCoolDown(cooldown, MODE_POSSESS);
                }
            }
        } else {
            PossessionSkill.turnSpiritual(instance, player, existence, bodyDespawnSeconds);
        }
    }

    @Override
    public void onCloneTick(CloneEntity clone, LivingEntity owner) {
        PossessionEvolutionHelper.handleCloneTick(this, clone, owner);
    }
}
