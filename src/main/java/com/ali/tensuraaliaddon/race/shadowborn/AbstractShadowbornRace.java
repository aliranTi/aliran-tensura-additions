package com.ali.tensuraaliaddon.race.shadowborn;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.StaticRaceDisplayConfig;
import com.ali.tensuraaliaddon.registry.ModSkills;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.config.race.RaceConfig;
import io.github.manasmods.tensura.race.template.DefaultRace;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.skill.ExtraSkills;
import io.github.manasmods.tensura.registry.skill.ResistanceSkills;
import io.github.manasmods.tensura.storage.Alignment;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Shared base class for the 4-stage "Shadowborn" (Nascido das Sombras) starter race line:
 * Shadowkin (1) -> Phantom Stalker (2) -> Umbral Lord (3) -> Abyssal Sovereign (4).
 */
public abstract class AbstractShadowbornRace extends DefaultRace {
    private final RaceConfig.Default displayConfig;

    protected AbstractShadowbornRace(Difficulty difficulty) {
        super(difficulty);
        double previewSize = switch (getShadowbornStage()) {
            case 1 -> -0.10D;
            case 2 -> -0.06D;
            case 3 -> -0.03D;
            default -> 0.0D;
        };
        this.displayConfig = new StaticRaceDisplayConfig(this::getBaseAuraRange, this::getBaseMagiculeRange, previewSize);
    }

    @Override
    public RaceConfig.Default getDefaultConfig() {
        return displayConfig;
    }

    @Override
    public void applyDefaultAttributeModifiers() {
        // Modifiers are explicitly defined per stage in each concrete Shadowborn race constructor.
    }

    /**
     * Evolution stage from 1 (Shadowkin) to 4 (Abyssal Sovereign).
     */
    public abstract int getShadowbornStage();

    @Override
    public Alignment getAlignment() {
        return Alignment.MAJIN;
    }

    @Override
    public List<ManasSkill> getIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        int stage = getShadowbornStage();
        List<ManasSkill> skills = new ArrayList<>();
        skills.add(ModSkills.UMBRAL_DOMAIN.get());

        if (stage >= 4) {
            skills.add(ResistanceSkills.DARKNESS_ATTACK_NULLIFICATION.get());
            skills.add(ExtraSkills.MAGIC_SENSE.get());
            if (entity == null || (!SkillUtils.hasSkillFully(entity, ModSkills.SHADOW_SOVEREIGN.get())
                    && !SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_SHADOWS.get()))) {
                skills.add(ExtraSkills.SHADOW_MOTION.get());
                skills.add(ExtraSkills.SPATIAL_MOTION.get());
            }
        } else if (stage == 3) {
            skills.add(ResistanceSkills.DARKNESS_ATTACK_RESISTANCE.get());
            if (entity == null || (!SkillUtils.hasSkillFully(entity, ModSkills.SHADOW_SOVEREIGN.get())
                    && !SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_SHADOWS.get()))) {
                skills.add(ExtraSkills.SHADOW_MOTION.get());
                skills.add(ExtraSkills.SPATIAL_MOTION.get());
            }
        } else if (stage == 2) {
            skills.add(ResistanceSkills.DARKNESS_ATTACK_RESISTANCE.get());
            if (entity == null || (!SkillUtils.hasSkillFully(entity, ModSkills.SHADOW_SOVEREIGN.get())
                    && !SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_SHADOWS.get()))) {
                skills.add(ExtraSkills.SHADOW_MOTION.get());
            }
        } else {
            skills.add(ResistanceSkills.DARKNESS_ATTACK_RESISTANCE.get());
        }
        return skills;
    }

    @Override
    public void learnIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        grantIntrinsicSkills(instance, entity);
    }

    @Override
    public void onRaceSet(ManasRaceInstance instance, LivingEntity entity) {
        super.onRaceSet(instance, entity);
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        grantIntrinsicSkills(instance, entity);
        clampHealthToMax(entity);
    }

    @Override
    public void onRaceEvolution(ManasRaceInstance from, LivingEntity entity, ManasRaceInstance to) {
        super.onRaceEvolution(from, entity, to);
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        grantIntrinsicSkills(to != null ? to : from, entity);
        clampHealthToMax(entity);
    }

    private void clampHealthToMax(LivingEntity entity) {
        float maxHp = entity.getMaxHealth();
        if (maxHp > 0.0F && entity.getHealth() > maxHp) {
            entity.setHealth(maxHp);
        }
    }

    public void grantIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        for (ManasSkill skill : getIntrinsicSkills(instance, entity)) {
            if (SkillUtils.hasSkillFully(entity, skill)) {
                continue;
            }
            TensuraSkillInstance skillInst = new TensuraSkillInstance(skill);
            skillInst.setMastery(0.0D);
            if (!SkillHelper.learnSkill(entity, skillInst, -1, Component.empty())) {
                storage.learnSkill(skillInst, Component.empty());
            }
            Optional<ManasSkillInstance> learned = storage.getSkill(skill);
            learned.ifPresent(inst -> {
                if (inst.getMastery() < 0.0D) {
                    inst.setMastery(0.0D);
                }
                if (inst.canBeToggled(entity) && !inst.isToggled()) {
                    inst.setToggled(true);
                    inst.onToggleOn(entity);
                }
                inst.markDirty();
            });
        }
        storage.markDirty();
    }

    @Override
    public boolean canTick(ManasRaceInstance instance, LivingEntity entity) {
        return true;
    }

    @Override
    public void onTick(ManasRaceInstance instance, LivingEntity entity) {
        if (entity == null || entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }
        // Passive flicker-free Night Vision (20s refreshed at 12s to stay well above vanilla's 10s blink threshold)
        boolean nightVisionEnabled = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.SHADOWBORN_NIGHT_VISION_ENABLED.get();
        if (nightVisionEnabled && (entity.tickCount % 20) == 0) {
            MobEffectInstance currentNv = entity.getEffect(MobEffects.NIGHT_VISION);
            if (currentNv == null || currentNv.getDuration() <= 240) {
                entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
            }
        }

        // Stage 4 Abyssal Sovereign passively recovers SHP while in darkness or inside Umbral Domain
        int stage = getShadowbornStage();
        if (stage >= 4 && (entity.tickCount % 60) == 0) {
            boolean inDarkness = entity.level().getMaxLocalRawBrightness(entity.blockPosition()) <= 7
                    || ShadowbornRaceHandler.isUmbralDomainActive(entity);
            if (inDarkness) {
                IExistence existence = TensuraStorages.getExistenceFrom(entity);
                double maxShp = entity.getAttributeValue(TensuraAttributes.MAX_SPIRITUAL_HEALTH);
                if (maxShp > 0.0D && existence.getSpiritualHealth() < maxShp) {
                    existence.setSpiritualHealth(Math.min(maxShp, existence.getSpiritualHealth() + maxShp * 0.025D));
                    existence.markDirty();
                }
            }
        }
    }

    @Override
    public boolean canActivateAbility(ManasRaceInstance instance, LivingEntity entity) {
        // Umbral Domain is delivered as a proper Intrinsic Skill (tensura_ali_addon:umbral_domain)
        return false;
    }
}
