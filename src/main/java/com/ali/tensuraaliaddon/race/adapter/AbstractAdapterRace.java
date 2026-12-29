package com.ali.tensuraaliaddon.race.adapter;

import com.ali.tensuraaliaddon.TensuraAliAddon;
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
import io.github.manasmods.tensura.storage.Alignment;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Optional;

/**
 * Shared base class for the 4-stage "The Adapter" starter challenge race line:
 * Adapter (1) -> Evolved Adapter (2) -> True Adapter (3) -> Apex Adapter (4).
 */
public abstract class AbstractAdapterRace extends DefaultRace {
    private final RaceConfig.Default displayConfig;

    protected AbstractAdapterRace(Difficulty difficulty) {
        super(difficulty);
        double previewSize = switch (getAdapterStage()) {
            case 1 -> 0.55D;
            case 2 -> 0.35D;
            case 3 -> 0.15D;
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
        // Modifiers are explicitly defined per stage in each concrete Adapter race constructor.
    }

    /**
     * Evolution stage from 1 (Adapter) to 4 (Apex Adapter).
     */
    public abstract int getAdapterStage();

    @Override
    public Alignment getAlignment() {
        return Alignment.MAJIN;
    }

    @Override
    public List<ManasSkill> getIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        int stage = getAdapterStage();
        if (stage >= 4) {
            return List.of(ModSkills.LORD_OF_ADAPTATION.get(), ModSkills.ADAPTIVE_PULSE.get());
        }
        if (stage == 3) {
            if (entity != null && SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_ADAPTATION.get())) {
                return List.of(ModSkills.LORD_OF_ADAPTATION.get(), ModSkills.ADAPTIVE_PULSE.get());
            }
            return List.of(ModSkills.ADAPTIVE_RESISTANCE.get(), ModSkills.ADAPTIVE_PULSE.get());
        }
        return List.of(ModSkills.ADAPTIVE_PULSE.get());
    }

    @Override
    public void learnIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        ensureAdapterIntrinsicSkills(entity);
    }

    @Override
    public void onRaceSet(ManasRaceInstance instance, LivingEntity entity) {
        super.onRaceSet(instance, entity);
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        AdapterRaceHandler.enforcePureSkillPool(entity);
        ensureAdapterIntrinsicSkills(entity);
        clampHealthToMax(entity);
    }

    @Override
    public void onRaceEvolution(ManasRaceInstance from, LivingEntity entity, ManasRaceInstance to) {
        super.onRaceEvolution(from, entity, to);
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        AdapterRaceHandler.enforcePureSkillPool(entity);
        ensureAdapterIntrinsicSkills(entity);
        clampHealthToMax(entity);
    }

    private void clampHealthToMax(LivingEntity entity) {
        float maxHp = entity.getMaxHealth();
        if (maxHp > 0.0F && entity.getHealth() > maxHp) {
            entity.setHealth(maxHp);
        }
    }

    public void ensureAdapterIntrinsicSkills(LivingEntity entity) {
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        boolean modified = ensureLearned(entity, storage, ModSkills.ADAPTIVE_PULSE.get(), false);
        int stage = getAdapterStage();
        if (stage >= 4) {
            modified |= ensureLearned(entity, storage, ModSkills.LORD_OF_ADAPTATION.get(), true);
        } else if (stage == 3 && !SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_ADAPTATION.get())) {
            modified |= ensureLearned(entity, storage, ModSkills.ADAPTIVE_RESISTANCE.get(), true);
        }
        if (modified) {
            storage.markDirty();
        }
    }

    private static boolean ensureLearned(LivingEntity entity, SkillStorage storage, ManasSkill skill, boolean autoToggle) {
        boolean newlyUnlocked = !SkillUtils.hasSkillFully(entity, skill);
        if (newlyUnlocked) {
            TensuraSkillInstance skillInst = new TensuraSkillInstance(skill);
            skillInst.setMastery(0.0D);
            if (!SkillHelper.learnSkill(entity, skillInst, -1, Component.empty())) {
                storage.learnSkill(skillInst, Component.empty());
            }
        }

        Optional<ManasSkillInstance> finalInst = storage.getSkill(skill);
        if (finalInst.isEmpty()) {
            return newlyUnlocked;
        }
        ManasSkillInstance inst = finalInst.get();
        boolean changed = newlyUnlocked;
        if (inst.getMastery() < 0.0D) {
            inst.setMastery(0.0D);
            changed = true;
        }
        // Only auto-toggle ON when the skill was just unlocked/restored, respecting manual toggle-OFF across relogs
        if (changed && autoToggle && inst.canBeToggled(entity) && !inst.isToggled()) {
            inst.setToggled(true);
            inst.onToggleOn(entity);
        }
        if (changed) {
            inst.markDirty();
        }
        return changed;
    }

    @Override
    public boolean canTick(ManasRaceInstance instance, LivingEntity entity) {
        return getAdapterStage() >= 3;
    }

    @Override
    public void onTick(ManasRaceInstance instance, LivingEntity entity) {
        if (entity == null || entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }
        int stage = getAdapterStage();
        if (stage < 3 || (entity.tickCount % 40) != 0) {
            return;
        }
        // Passive adaptive regeneration for True Adapter (stage 3) and Apex Adapter (stage 4)
        float healFraction = (stage >= 4) ? 0.025F : 0.012F;
        if (entity.getHealth() < entity.getMaxHealth()) {
            entity.heal(entity.getMaxHealth() * healFraction);
        }
        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        double maxShp = entity.getAttributeValue(TensuraAttributes.MAX_SPIRITUAL_HEALTH);
        if (maxShp > 0.0D && existence.getSpiritualHealth() < maxShp) {
            existence.setSpiritualHealth(Math.min(maxShp, existence.getSpiritualHealth() + maxShp * healFraction));
            existence.markDirty();
        }
    }

    @Override
    public boolean canActivateAbility(ManasRaceInstance instance, LivingEntity entity) {
        // Adaptive Pulse is delivered as a proper Intrinsic Skill (tensura_ali_addon:adaptive_pulse)
        // equippable in Tensura skill slots rather than bound to the racial ability keybind.
        return false;
    }
}
