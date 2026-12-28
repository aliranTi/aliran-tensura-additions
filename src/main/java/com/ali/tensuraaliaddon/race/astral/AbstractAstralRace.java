package com.ali.tensuraaliaddon.race.astral;

import com.ali.tensuraaliaddon.network.ModNetwork;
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
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Shared base class for the 4-stage "Astral Kin" (Descendente Astral) starter race line:
 * Astral Kin (1) -> Starborn (2) -> Astral Sage (3) -> Celestial Sovereign (4).
 */
public abstract class AbstractAstralRace extends DefaultRace {
    private final RaceConfig.Default displayConfig;

    protected AbstractAstralRace(Difficulty difficulty) {
        super(difficulty);
        this.displayConfig = new StaticRaceDisplayConfig(this::getBaseAuraRange, this::getBaseMagiculeRange, 0.0D);
    }

    @Override
    public RaceConfig.Default getDefaultConfig() {
        return displayConfig;
    }

    @Override
    public void applyDefaultAttributeModifiers() {
        // Modifiers are explicitly defined per stage in each concrete Astral race constructor.
    }

    /**
     * Evolution stage from 1 (Astral Kin) to 4 (Celestial Sovereign).
     */
    public abstract int getAstralStage();

    @Override
    public Alignment getAlignment() {
        return Alignment.DEFAULT;
    }

    @Override
    public List<ManasSkill> getIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        int stage = getAstralStage();
        List<ManasSkill> skills = new ArrayList<>();
        skills.add(ModSkills.CELESTIAL_SEAL.get());
        skills.add(ExtraSkills.MAGIC_SENSE.get());

        if (stage >= 2) {
            skills.add(ExtraSkills.THOUGHT_ACCELERATION.get());
        }
        if (stage == 3) {
            skills.add(ResistanceSkills.MAGIC_RESISTANCE.get());
        } else if (stage >= 4) {
            skills.add(ResistanceSkills.MAGIC_NULLIFICATION.get());
            skills.add(ExtraSkills.CHANT_ANNULMENT.get());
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
        ModNetwork.syncAstralHalo(entity, false);
    }

    @Override
    public void onRaceEvolution(ManasRaceInstance from, LivingEntity entity, ManasRaceInstance to) {
        super.onRaceEvolution(from, entity, to);
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        grantIntrinsicSkills(to != null ? to : from, entity);
        clampHealthToMax(entity);
        ModNetwork.syncAstralHalo(entity, true);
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
        return getAstralStage() >= 4;
    }

    @Override
    public void onTick(ManasRaceInstance instance, LivingEntity entity) {
        if (entity == null || entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }
        // Stage 4 Celestial Sovereign passively recovers SHP under open sky
        if (getAstralStage() >= 4 && (entity.tickCount % 60) == 0) {
            if (entity.level().canSeeSky(entity.blockPosition().above())) {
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
        // Celestial Seal is delivered as a proper Intrinsic Skill (tensura_ali_addon:celestial_seal)
        return false;
    }
}
