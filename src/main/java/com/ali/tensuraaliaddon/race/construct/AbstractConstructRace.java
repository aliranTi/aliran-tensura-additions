package com.ali.tensuraaliaddon.race.construct;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Shared base class for the 4-stage "Construct of Magicule" starter race line:
 * Magisteel Automaton (1) -> Arcane Golem (2) -> Sovereign Construct (3) -> Divine Automaton (4).
 */
public abstract class AbstractConstructRace extends DefaultRace {
    private final RaceConfig.Default displayConfig;

    protected AbstractConstructRace(Difficulty difficulty) {
        super(difficulty);
        this.displayConfig = new StaticRaceDisplayConfig(this::getBaseAuraRange, this::getBaseMagiculeRange, 0.0D);
    }

    @Override
    public RaceConfig.Default getDefaultConfig() {
        return displayConfig;
    }

    @Override
    public void applyDefaultAttributeModifiers() {
        // Modifiers are explicitly defined per stage in each concrete Construct race constructor.
    }

    /**
     * Evolution stage from 1 (Magisteel Automaton) to 4 (Divine Automaton).
     */
    public abstract int getConstructStage();

    @Override
    public Alignment getAlignment() {
        return Alignment.DEFAULT;
    }

    @Override
    public List<ManasSkill> getIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        int stage = getConstructStage();
        List<ManasSkill> skills = new ArrayList<>();
        skills.add(ModSkills.CORE_OVERLOAD.get());
        if (stage >= 4) {
            skills.add(ResistanceSkills.PAIN_NULLIFICATION.get());
            skills.add(ResistanceSkills.POISON_NULLIFICATION.get());
            skills.add(ResistanceSkills.PHYSICAL_ATTACK_RESISTANCE.get());
            skills.add(ExtraSkills.STRENGTHEN_BODY.get());
            skills.add(ExtraSkills.STEEL_STRENGTH.get());
            skills.add(ExtraSkills.MAGIC_SENSE.get());
        } else if (stage == 3) {
            skills.add(ResistanceSkills.PAIN_RESISTANCE.get());
            skills.add(ResistanceSkills.POISON_RESISTANCE.get());
            skills.add(ResistanceSkills.PHYSICAL_ATTACK_RESISTANCE.get());
            skills.add(ExtraSkills.STRENGTHEN_BODY.get());
            skills.add(ExtraSkills.STEEL_STRENGTH.get());
        } else if (stage == 2) {
            skills.add(ResistanceSkills.PAIN_RESISTANCE.get());
            skills.add(ResistanceSkills.POISON_RESISTANCE.get());
            skills.add(ExtraSkills.STRENGTHEN_BODY.get());
        } else {
            skills.add(ResistanceSkills.PAIN_RESISTANCE.get());
            skills.add(ResistanceSkills.POISON_RESISTANCE.get());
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
        ModNetwork.syncConstructCore(entity, false);
    }

    @Override
    public void onRaceEvolution(ManasRaceInstance from, LivingEntity entity, ManasRaceInstance to) {
        super.onRaceEvolution(from, entity, to);
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        grantIntrinsicSkills(to != null ? to : from, entity);
        ModNetwork.syncConstructCore(entity, true);
    }

    private void grantIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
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
        // Infinite underwater breath (Constructs do not breathe)
        if (entity.getAirSupply() < entity.getMaxAirSupply()) {
            entity.setAirSupply(entity.getMaxAirSupply());
        }

        // Core Maintenance & Hunger immunity: keep player food at 17 (can sprint, never starves,
        // and disables free vanilla natural health regeneration from >= 18 food/saturation).
        // Throttled to every 10 ticks to avoid AppleSkin / HUD packet churn; optionally allows
        // Farmer's Delight / Diet / Spice of Life buff foods via [construct_race].constructAllowFoodBuffs.
        if (entity instanceof Player player && !player.isCreative() && !player.isSpectator() && (entity.tickCount % 10) == 0) {
            boolean coreMaintenance = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.CONSTRUCT_CORE_MAINTENANCE_ENABLED.get();
            boolean allowFoodBuffs = AliAddonConfig.SPEC.isLoaded() && AliAddonConfig.CONSTRUCT_ALLOW_FOOD_BUFFS.get();
            if (coreMaintenance && !allowFoodBuffs) {
                if (player.getFoodData().getFoodLevel() != 17) {
                    player.getFoodData().setFoodLevel(17);
                }
                if (player.getFoodData().getSaturationLevel() > 0.0F) {
                    player.getFoodData().setSaturation(0.0F);
                }
                if (player.getFoodData().getExhaustionLevel() > 0.0F) {
                    player.getFoodData().setExhaustion(0.0F);
                }
            } else if (allowFoodBuffs) {
                // Keep immune to starvation without zeroing saturation or blocking modded buff foods
                if (player.getFoodData().getFoodLevel() < 18) {
                    player.getFoodData().setFoodLevel(18);
                }
                if (player.getFoodData().getExhaustionLevel() > 0.0F) {
                    player.getFoodData().setExhaustion(0.0F);
                }
            } else if (player.getFoodData().getFoodLevel() < 20) {
                player.getFoodData().setFoodLevel(20);
                player.getFoodData().setSaturation(5.0F);
            }
        }

        // Stage 4 Divine Automaton slowly regenerates Spiritual Health (core stability)
        int stage = getConstructStage();
        if (stage >= 4 && (entity.tickCount % 60) == 0) {
            IExistence existence = TensuraStorages.getExistenceFrom(entity);
            double maxShp = entity.getAttributeValue(TensuraAttributes.MAX_SPIRITUAL_HEALTH);
            if (maxShp > 0.0D && existence.getSpiritualHealth() < maxShp) {
                existence.setSpiritualHealth(Math.min(maxShp, existence.getSpiritualHealth() + maxShp * 0.02D));
                existence.markDirty();
            }
        }
    }

    @Override
    public boolean canActivateAbility(ManasRaceInstance instance, LivingEntity entity) {
        // Core Overload is delivered as a proper Intrinsic Skill (tensura_ali_addon:core_overload)
        // equippable in Tensura skill slots rather than bound to the racial ability keybind.
        return false;
    }
}
