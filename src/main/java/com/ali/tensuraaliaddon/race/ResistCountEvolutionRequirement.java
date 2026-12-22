package com.ali.tensuraaliaddon.race;

import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.skill.resist.ResistSkill;
import io.github.manasmods.tensura.race.template.EvolutionRequirement;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashSet;
import java.util.Set;

/**
 * Custom Tensura EvolutionRequirement tracking real unlocked Tensura Resistances
 * (including Nullifications as satisfied resistances) or Nullifications specifically.
 */
public class ResistCountEvolutionRequirement extends EvolutionRequirement {
    private final int required;
    private final boolean nullificationsOnly;

    public ResistCountEvolutionRequirement(int required, boolean nullificationsOnly) {
        this.required = Math.max(1, required);
        this.nullificationsOnly = nullificationsOnly;
    }

    @Override
    public float getProgress(ManasRaceInstance instance, LivingEntity entity) {
        int current = countUnlocked(entity, nullificationsOnly);
        return Math.min(1.0F, (float) current / (float) required);
    }

    @Override
    public Component getRequirementComponent(ManasRaceInstance instance, LivingEntity entity) {
        int current = countUnlocked(entity, nullificationsOnly);
        String key = nullificationsOnly
                ? "evolution.tensura_ali_addon.requirement.nullifications"
                : "evolution.tensura_ali_addon.requirement.resistances";
        return Component.translatable(key, current, required);
    }

    public int getRequired() {
        return required;
    }

    public boolean isNullificationsOnly() {
        return nullificationsOnly;
    }

    public static int countUnlocked(LivingEntity entity, boolean nullificationsOnly) {
        if (entity == null) {
            return 0;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        Set<ResourceLocation> ids = new HashSet<>();
        for (ManasSkillInstance inst : storage.getLearnedSkills()) {
            if (inst == null || inst.getMastery() < 0.0D || inst.getSkillId() == null) {
                continue;
            }
            if (!(inst.getSkill() instanceof ResistSkill resistSkill)) {
                continue;
            }
            if (nullificationsOnly) {
                if (resistSkill.getResistType() == ResistSkill.ResistType.NULLIFICATION) {
                    ids.add(inst.getSkillId());
                }
            } else {
                if (resistSkill.getResistType() == ResistSkill.ResistType.RESISTANCE
                        || resistSkill.getResistType() == ResistSkill.ResistType.NULLIFICATION) {
                    ids.add(inst.getSkillId());
                }
            }
        }
        return ids.size();
    }
}
