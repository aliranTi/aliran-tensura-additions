package com.ali.tensuraaliaddon.race.chimera;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.StaticRaceDisplayConfig;
import com.ali.tensuraaliaddon.advancement.AliAdvancementHelper;
import com.ali.tensuraaliaddon.registry.ModAttachments;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Optional;

/**
 * Shared base class for the 5-stage branching Spiritual Chimera lineage:
 * Stage 1: Lesser Chimera
 * Stage 2: Greater Chimera
 * Stage 3: Feral Chimera / Umbral Chimera / Arcane Chimera (branching)
 * Stage 4: Apex Chimera (convergence retaining Stage 3 branch heritage)
 * Stage 5: Absolute Being (post-Awakening endgame pinnacle)
 */
public abstract class AbstractChimeraRace extends DefaultRace {
    private final RaceConfig.Default displayConfig;

    protected AbstractChimeraRace(Difficulty difficulty) {
        super(difficulty);
        double previewSize = switch (getChimeraStage()) {
            case 1 -> -0.08D;
            case 2 -> -0.04D;
            case 4 -> 0.04D;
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
        // Modifiers are explicitly defined per stage in each concrete Chimera race constructor.
    }

    /**
     * Evolution stage from 1 (Lesser Chimera) to 5 (Absolute Being).
     */
    public abstract int getChimeraStage();

    /**
     * Branch identity for Stage 3 races (NONE for Stages 1, 2, 4, and 5).
     */
    public ChimeraBranch getChimeraBranch() {
        return ChimeraBranch.NONE;
    }

    /**
     * Progressive Alignment:
     * - Stages 1-2: Alignment.DEFAULT (needAir = true, needFood = true, making Aquatic breathing essential).
     * - Stages 3-5: Alignment.CHAOS (transcends air/food, 2.0x magicule gain, opens both True Demon Lord & True Hero).
     */
    @Override
    public Alignment getAlignment() {
        return getChimeraStage() >= 3 ? Alignment.CHAOS : Alignment.DEFAULT;
    }

    @Override
    public List<ManasSkill> getIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(
                ModSkills.CHIMERIC_SYNTHESIS.get(),
                ModSkills.SHIFTING_FLESH.get()
        );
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
        syncStageHeritageAndAlignment(entity);
        clampHealthToMax(entity);
        grantChimeraAdvancements(entity);
        ChimeraRaceHandler.refreshPlayerState(entity, true);
    }

    @Override
    public void onRaceEvolution(ManasRaceInstance from, LivingEntity entity, ManasRaceInstance to) {
        super.onRaceEvolution(from, entity, to);
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        grantIntrinsicSkills(to != null ? to : from, entity);
        syncStageHeritageAndAlignment(entity);
        clampHealthToMax(entity);
        grantChimeraAdvancements(entity);
        ChimeraRaceHandler.refreshPlayerState(entity, true);
    }

    private void grantChimeraAdvancements(LivingEntity entity) {
        if (entity instanceof net.minecraft.server.level.ServerPlayer sp) {
            AliAdvancementHelper.award(sp, AliAdvancementHelper.ADV_ROOT);
            AliAdvancementHelper.award(sp, AliAdvancementHelper.ADV_CHIMERA_ORIGIN);
            if (getChimeraStage() >= 5) {
                AliAdvancementHelper.award(sp, AliAdvancementHelper.ADV_ABSOLUTE_BEING);
            }
        }
    }

    private void syncStageHeritageAndAlignment(LivingEntity entity) {
        if (entity instanceof Player player) {
            ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
            ChimeraBranch branch = getChimeraBranch();
            if (branch != ChimeraBranch.NONE) {
                data.setInheritedBranch(branch);
            }
            data.clampEquippedSlots(getChimeraStage());
        }
        if (getChimeraStage() >= 3) {
            IExistence existence = TensuraStorages.getExistenceFrom(entity);
            if (existence.getAlignment() == Alignment.DEFAULT) {
                existence.setAlignment(Alignment.CHAOS);
                existence.markDirty();
            }
        }
    }

    private void clampHealthToMax(LivingEntity entity) {
        float maxHp = entity.getMaxHealth();
        if (maxHp > 0.0F && entity.getHealth() > maxHp) {
            entity.setHealth(maxHp);
        }
    }

    private void grantIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        boolean modified = false;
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
                inst.markDirty();
            });
            modified = true;
        }
        if (modified) {
            storage.markDirty();
        }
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

        int stage = getChimeraStage();
        if (entity instanceof Player player) {
            ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);

            // Aquatic mobility trait grants real underwater breathing (critical in Stages 1-2 with Alignment.DEFAULT)
            if (data.isMobilityTraitActive(ChimeraTrait.AQUATIC) && player.getAirSupply() < player.getMaxAirSupply()) {
                player.setAirSupply(player.getMaxAirSupply());
            }

            // Nocturnal mobility trait grants flicker-free Night Vision (20s refreshed at 12s)
            if (data.isMobilityTraitActive(ChimeraTrait.NOCTURNAL) && (player.tickCount % 20) == 0) {
                MobEffectInstance currentNv = player.getEffect(MobEffects.NIGHT_VISION);
                if (currentNv == null || currentNv.getDuration() <= 240) {
                    player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
                }
            }

            // Predatory Sustain: disable free vanilla food HP regeneration in Stages 1-3 (and halve in Stage 4)
            // without preventing normal hunger drain in Stages 1-2 or blocking potions/skills.
            boolean predatoryLock = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.CHIMERA_NO_PASSIVE_REGEN_EARLY.get();
            if (predatoryLock && !player.isCreative() && !player.isSpectator()) {
                if (stage <= 3 && (player.tickCount % 5) == 0) {
                    if (player.getFoodData().getFoodLevel() > 17) {
                        player.getFoodData().setFoodLevel(17);
                    }
                    if (player.getFoodData().getSaturationLevel() > 0.0F) {
                        player.getFoodData().setSaturation(0.0F);
                    }
                } else if (stage == 4) {
                    if ((player.tickCount % 5) == 0) {
                        if (player.getFoodData().getFoodLevel() > 17) {
                            player.getFoodData().setFoodLevel(17);
                        }
                        if (player.getFoodData().getSaturationLevel() > 0.0F) {
                            player.getFoodData().setSaturation(0.0F);
                        }
                    }
                    // 50% passive HP regeneration rate (0.5 HP every 80 ticks) at Apex Chimera
                    if ((player.tickCount % 80) == 0 && player.getHealth() < player.getMaxHealth()) {
                        player.heal(0.5F);
                    }
                }
            }
        }

        // Stage 5 Absolute Being passively recovers Spiritual Health
        if (stage >= 5 && (entity.tickCount % 60) == 0) {
            IExistence existence = TensuraStorages.getExistenceFrom(entity);
            double maxShp = entity.getAttributeValue(TensuraAttributes.MAX_SPIRITUAL_HEALTH);
            if (maxShp > 0.0D && existence.getSpiritualHealth() < maxShp) {
                existence.setSpiritualHealth(Math.min(maxShp, existence.getSpiritualHealth() + maxShp * 0.025D));
                existence.markDirty();
            }
        }
    }

    @Override
    public boolean canActivateAbility(ManasRaceInstance instance, LivingEntity entity) {
        return true;
    }

    @Override
    public void onActivateAbility(ManasRaceInstance instance, LivingEntity entity) {
        if (entity instanceof ServerPlayer serverPlayer && !serverPlayer.level().isClientSide()) {
            ChimeraRaceHandler.handleRacialAbilityKey(serverPlayer);
        }
    }
}
