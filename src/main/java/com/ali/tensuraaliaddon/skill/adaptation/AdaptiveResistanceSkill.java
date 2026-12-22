package com.ali.tensuraaliaddon.skill.adaptation;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import io.github.manasmods.manascore.network.api.util.Changeable;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public class AdaptiveResistanceSkill extends Skill {
    public static final int MODE_STATUS = 0;
    public static final int MODE_EVOLVE = 1;

    public AdaptiveResistanceSkill() {
        super(SkillType.UNIQUE);
    }

    @Override
    public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/unique/adaptive_resistance.png");
    }

    @Override
    public double getDefaultAcquiringMagiculeCost() {
        return 0.0D;
    }

    @Override
    public int getMaxMastery() {
        return AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.UNIQUE_MAX_MASTERY.get() : 100;
    }

    @Override
    public boolean canBeToggled(ManasSkillInstance instance, LivingEntity entity) {
        return true;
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
            case MODE_STATUS -> "adaptive_resistance.status";
            case MODE_EVOLVE -> "adaptive_resistance.evolve";
            default -> super.getModeId(instance, mode);
        };
    }

    @Override
    public void onLearnSkill(ManasSkillInstance instance, LivingEntity entity) {
        super.onLearnSkill(instance, entity);
        if (!entity.level().isClientSide() && AliAddonConfig.AUTO_TOGGLE_ON_LEARN.get() && !instance.isToggled()) {
            instance.setToggled(true);
            instance.onToggleOn(entity);
            instance.markDirty();
        }
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (entity.level().isClientSide()) {
            return;
        }
        if (mode == MODE_EVOLVE) {
            ResistanceAdaptationHelper.tryManualEvolveToUltimate(entity, instance);
            instance.setCoolDown(3, MODE_EVOLVE);
        } else {
            ResistanceAdaptationHelper.sendAdaptationStatus(entity, instance, false);
            instance.setCoolDown(2, MODE_STATUS);
        }
        instance.markDirty();
    }

    @Override
    public boolean onTakenDamage(ManasSkillInstance instance, LivingEntity entity, DamageSource source, Changeable<Float> amount) {
        if (entity.level().isClientSide() || !instance.isToggled()) {
            return true;
        }
        CompoundTag tag = instance.getTag();
        if (tag == null) {
            return true;
        }
        long lastAdaptTick = tag.getLong(ResistanceAdaptationHelper.TAG_LAST_ADAPT_TICK);
        if (lastAdaptTick == entity.level().getGameTime()) {
            double multiplier = Math.max(0.10D,
                    AliAddonConfig.UNIQUE_ADAPTING_HIT_DAMAGE_MULTIPLIER.get()
                            - AdapterRaceHandler.getRacialAdaptingDamageReduction(entity));
            if (multiplier < 1.0D && amount.get() != null && amount.get() > 0.0F) {
                amount.set((float) (amount.get() * multiplier));
            }
        }
        return true;
    }
}
