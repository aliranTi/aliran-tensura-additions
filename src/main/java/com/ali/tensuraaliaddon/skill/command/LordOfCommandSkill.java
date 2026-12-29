package com.ali.tensuraaliaddon.skill.command;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.relic.RelicEffectHandler;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.ability.skill.common.ThoughtCommunicationSkill;
import io.github.manasmods.tensura.ability.skill.extra.ThoughtAccelerationSkill;
import io.github.manasmods.tensura.ability.skill.intrinsic.CharmSkill;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.util.AttributeHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

public class LordOfCommandSkill extends Skill {
    public static final int MODE_FORMATION = 0;
    public static final int MODE_TARGETING = 1;
    public static final int MODE_THOUGHT_DOMINATION = 2;
    public static final int MODE_SOVEREIGN_RALLY = 3;

    private static final ResourceLocation MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "lord_of_command");
    private static final String TAG_APPLIED_CHANT_SPEED = "AliAppliedChantSpeed";

    public LordOfCommandSkill() {
        super(SkillType.ULTIMATE);
    }

    @Override
    public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/ultimate/lord_of_command.png");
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
    public double getMagiculeCost(LivingEntity entity, ManasSkillInstance instance, int mode) {
        if (mode == MODE_SOVEREIGN_RALLY) {
            double base = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.COMMAND_EVO_RALLY_MP_COST.get() : 10000.0D;
            return RelicEffectHandler.getAdjustedRallyMpCost(entity, base);
        }
        return 0.0D;
    }

    @Override
    public boolean checkAcquiringRequirement(Player player, double curEP) {
        return CommandEvolutionHelper.meetsAcquisitionRequirements(player);
    }

    @Override
    public void onLearnSkill(ManasSkillInstance instance, LivingEntity entity) {
        super.onLearnSkill(instance, entity);
        if (!entity.level().isClientSide() && instance.getMastery() >= 0.0D) {
            CommandEvolutionHelper.syncFromBaseSkillsOnLearn(entity, instance, false);
        }
    }

    @Override
    public boolean canBeToggled(ManasSkillInstance instance, LivingEntity entity) {
        return instance.getMastery() >= 0.0D;
    }

    @Override
    public boolean canTick(ManasSkillInstance instance, LivingEntity entity) {
        return instance.isToggled();
    }

    @Override
    public int getModes(ManasSkillInstance instance) {
        return 4;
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
            case MODE_FORMATION -> "lord_of_command.formation";
            case MODE_TARGETING -> "lord_of_command.targeting";
            case MODE_THOUGHT_DOMINATION -> "lord_of_command.thought_domination";
            case MODE_SOVEREIGN_RALLY -> "lord_of_command.sovereign_rally";
            default -> super.getModeId(instance, mode);
        };
    }

    @Override
    public void onToggleOn(ManasSkillInstance instance, LivingEntity entity) {
        double chantSpeed = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.COMMAND_EVO_CHANT_SPEED.get() : 3.0D;
        // AttributeHelper.multiplyChantSpeed is idempotent (addPermanentAttributeIfHigher); always re-apply
        // on toggle-on so CHANT_SPEED is restored after player death/respawn when transient attributes clear.
        AttributeHelper.multiplyChantSpeed(entity, chantSpeed);
        CompoundTag tag = instance.getOrCreateTag();
        if (!tag.contains(TAG_APPLIED_CHANT_SPEED) || Math.abs(tag.getDouble(TAG_APPLIED_CHANT_SPEED) - chantSpeed) > 1.0e-6D) {
            tag.putDouble(TAG_APPLIED_CHANT_SPEED, chantSpeed);
            instance.markDirty();
        }

        ThoughtAccelerationSkill.onToggle(instance, entity, MODIFIER_ID, true);

        double resDeg = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.COMMAND_EVO_RESISTANCE_DEGRADATION.get() : 2.0D;
        double meleeDodge = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.COMMAND_EVO_MELEE_DODGE.get() : 20.0D;
        double projDodge = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.COMMAND_EVO_PROJECTILE_DODGE.get() : 20.0D;
        double dodgeNegate = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.COMMAND_EVO_DODGE_NEGATION.get() : 75.0D;

        addOrReplaceModifier(entity, TensuraAttributes.RESISTANCE_DEGRADATION, resDeg);
        addOrReplaceModifier(entity, TensuraAttributes.AUTO_MELEE_DODGE_CHANCE, meleeDodge);
        addOrReplaceModifier(entity, TensuraAttributes.AUTO_PROJECTILE_DODGE_CHANCE, projDodge);
        addOrReplaceModifier(entity, TensuraAttributes.DODGE_NEGATE_CHANCE, dodgeNegate);
    }

    @Override
    public void onToggleOff(ManasSkillInstance instance, LivingEntity entity) {
        removeToggleModifiers(instance, entity);
    }

    @Override
    public void onForgetSkill(ManasSkillInstance instance, LivingEntity entity) {
        removeToggleModifiers(instance, entity);
        super.onForgetSkill(instance, entity);
    }

    private void removeToggleModifiers(ManasSkillInstance instance, LivingEntity entity) {
        CompoundTag tag = instance.getTag();
        if (tag != null && tag.contains(TAG_APPLIED_CHANT_SPEED)) {
            double applied = tag.getDouble(TAG_APPLIED_CHANT_SPEED);
            if (applied > 0.0D) {
                AttributeHelper.removeChantSpeed(entity, applied);
            }
            tag.remove(TAG_APPLIED_CHANT_SPEED);
            instance.markDirty();
        }

        ThoughtAccelerationSkill.onToggle(instance, entity, MODIFIER_ID, false);
        removeModifier(entity, TensuraAttributes.RESISTANCE_DEGRADATION);
        removeModifier(entity, TensuraAttributes.AUTO_MELEE_DODGE_CHANCE);
        removeModifier(entity, TensuraAttributes.AUTO_PROJECTILE_DODGE_CHANCE);
        removeModifier(entity, TensuraAttributes.DODGE_NEGATE_CHANCE);
    }

    @Override
    public void onTick(ManasSkillInstance instance, LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return;
        }
        CommandEvolutionHelper.tickWarAura(instance, entity);
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (entity.level().isClientSide()) {
            return;
        }
        switch (mode) {
            case MODE_FORMATION -> {
                if (entity instanceof Player player) {
                    if (player.isSecondaryUseActive()) {
                        ThoughtCommunicationSkill.movementBehaviour(instance, entity);
                    } else {
                        CommandEvolutionHelper.issueFormationOrder(instance, player);
                    }
                } else {
                    ThoughtCommunicationSkill.movementBehaviour(instance, entity);
                }
            }
            case MODE_TARGETING -> ThoughtCommunicationSkill.targetingBehaviour(instance, entity);
            case MODE_THOUGHT_DOMINATION -> CharmSkill.charm(instance, entity, mode);
            case MODE_SOVEREIGN_RALLY -> {
                if (CommandEvolutionHelper.triggerSovereignRally(instance, entity)) {
                    int cd = RelicEffectHandler.getAdjustedRallyCooldownSeconds(entity, AliAddonConfig.COMMAND_EVO_RALLY_COOLDOWN_SECONDS.get());
                    instance.setCoolDown(cd, MODE_SOVEREIGN_RALLY);
                } else {
                    instance.setCoolDown(2, MODE_SOVEREIGN_RALLY);
                }
                instance.markDirty();
            }
            default -> {
            }
        }
    }

    @Override
    public void onSubordinateDeath(ManasSkillInstance instance, LivingEntity owner, LivingEntity subordinate, DamageSource source) {
        if (owner.level().isClientSide()) {
            return;
        }
        CommandEvolutionHelper.handleSubordinateDeath(instance, owner, subordinate, source);
    }

    private static void addOrReplaceModifier(
            LivingEntity entity,
            net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute,
            double amount
    ) {
        AttributeInstance attrInst = entity.getAttribute(attribute);
        if (attrInst != null) {
            attrInst.addOrReplacePermanentModifier(
                    new AttributeModifier(MODIFIER_ID, amount, AttributeModifier.Operation.ADD_VALUE)
            );
        }
    }

    private static void removeModifier(
            LivingEntity entity,
            net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute
    ) {
        AttributeInstance attrInst = entity.getAttribute(attribute);
        if (attrInst != null) {
            attrInst.removeModifier(MODIFIER_ID);
        }
    }
}
