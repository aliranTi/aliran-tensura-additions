package com.ali.tensuraaliaddon.race.adapter;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.registry.ModSkills;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.race.TensuraRace;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.storage.Alignment;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Shared base class for the 4-stage "The Adapter" starter challenge race line:
 * Adapter (1) -> Evolved Adapter (2) -> True Adapter (3) -> Apex Adapter (4).
 */
public abstract class AbstractAdapterRace extends TensuraRace {
    private static final String TAG_PULSE_LAST_TICK = "AliAdapterPulseLastTick";

    protected AbstractAdapterRace(Difficulty difficulty) {
        super(difficulty);
    }

    /**
     * Evolution stage from 1 (Adapter) to 4 (Apex Adapter).
     */
    public abstract int getAdapterStage();

    public abstract String getIconPathName();

    @Override
    public ResourceLocation getRaceIcon() {
        return ResourceLocation.fromNamespaceAndPath(
                TensuraAliAddon.MOD_ID,
                "textures/race/" + getIconPathName() + ".png"
        );
    }

    @Override
    public Alignment getAlignment() {
        return Alignment.DEFAULT;
    }

    @Override
    public List<ManasSkill> getIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        if (getAdapterStage() >= 4 || (entity != null && SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_ADAPTATION.get()))) {
            return List.of(ModSkills.LORD_OF_ADAPTATION.get());
        }
        return List.of(ModSkills.ADAPTIVE_RESISTANCE.get());
    }

    @Override
    public void learnIntrinsicSkills(ManasRaceInstance instance, LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        ensureAdaptationSkill(entity);
    }

    @Override
    public void onRaceSet(ManasRaceInstance instance, LivingEntity entity) {
        super.onRaceSet(instance, entity);
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        AdapterRaceHandler.enforcePureSkillPool(entity);
        ensureAdaptationSkill(entity);
        clampHealthToMax(entity);
    }

    @Override
    public void onRaceEvolution(ManasRaceInstance from, LivingEntity entity, ManasRaceInstance to) {
        super.onRaceEvolution(from, entity, to);
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        AdapterRaceHandler.enforcePureSkillPool(entity);
        ensureAdaptationSkill(entity);
        clampHealthToMax(entity);
    }

    private void clampHealthToMax(LivingEntity entity) {
        float maxHp = entity.getMaxHealth();
        if (maxHp > 0.0F && entity.getHealth() > maxHp) {
            entity.setHealth(maxHp);
        }
    }

    private void ensureAdaptationSkill(LivingEntity entity) {
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        ManasSkill targetSkill = (getAdapterStage() >= 4 || SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_ADAPTATION.get()))
                ? ModSkills.LORD_OF_ADAPTATION.get()
                : ModSkills.ADAPTIVE_RESISTANCE.get();

        if (!SkillUtils.hasSkillFully(entity, targetSkill)) {
            TensuraSkillInstance skillInst = new TensuraSkillInstance(targetSkill);
            skillInst.setMastery(0.0D);
            if (!SkillHelper.learnSkill(entity, skillInst, -1, Component.empty())) {
                storage.learnSkill(skillInst, Component.empty());
            }
        }

        Optional<ManasSkillInstance> finalInst = storage.getSkill(targetSkill);
        finalInst.ifPresent(inst -> {
            if (inst.getMastery() < 0.0D) {
                inst.setMastery(0.0D);
            }
            if (!inst.isToggled()) {
                inst.setToggled(true);
                inst.onToggleOn(entity);
            }
            inst.markDirty();
            storage.markDirty();
        });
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
        return entity != null && entity.isAlive();
    }

    /**
     * Racial Active Ability: Adaptive Pulse
     * Cleanses harmful status effects (1 / 2 / 3 / ALL by stage), grants Resistance I/II,
     * and restores a percentage of Max HP.
     */
    @Override
    public void onActivateAbility(ManasRaceInstance instance, LivingEntity entity) {
        if (entity == null || entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }
        long now = entity.level().getGameTime();
        int cooldownSeconds = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ADAPTER_PULSE_COOLDOWN_SECONDS.get() : 45;
        long cooldownTicks = cooldownSeconds * 20L;

        CompoundTag data = entity.getPersistentData();
        long lastTick = data.getLong(TAG_PULSE_LAST_TICK);
        if (lastTick > 0L && (now - lastTick) < cooldownTicks) {
            long remainingSec = Math.max(1L, (cooldownTicks - (now - lastTick) + 19L) / 20L);
            if (entity instanceof ServerPlayer player) {
                player.displayClientMessage(
                        Component.translatable("message.tensura_ali_addon.adapter_pulse_cooldown", remainingSec)
                                .withStyle(ChatFormatting.YELLOW),
                        true
                );
            }
            return;
        }

        int stage = getAdapterStage();
        double mpPerStage = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ADAPTER_PULSE_MP_COST_PER_STAGE.get() : 250.0D;
        double mpCost = mpPerStage * stage;
        boolean isCreative = entity instanceof Player p && p.isCreative();
        if (mpCost > 0.0D && !isCreative) {
            IExistence existence = TensuraStorages.getExistenceFrom(entity);
            if (existence.getMagicule() < mpCost) {
                if (entity instanceof ServerPlayer player) {
                    player.displayClientMessage(
                            Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost)
                                    .withStyle(ChatFormatting.RED),
                            true
                    );
                }
                return;
            }
            existence.setMagicule(Math.max(0.0D, existence.getMagicule() - mpCost));
            existence.markDirty();
        }

        data.putLong(TAG_PULSE_LAST_TICK, now);

        int maxCleanse = (stage >= 4) ? Integer.MAX_VALUE : stage;
        int cleansed = 0;

        List<Holder<MobEffect>> harmful = new ArrayList<>();
        for (MobEffectInstance effectInst : entity.getActiveEffects()) {
            if (effectInst.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                harmful.add(effectInst.getEffect());
            }
        }
        for (Holder<MobEffect> eff : harmful) {
            if (cleansed >= maxCleanse) {
                break;
            }
            if (entity.removeEffect(eff)) {
                cleansed++;
            }
        }

        int durationTicks = (5 + (stage * 2)) * 20;
        int resistAmp = (stage >= 3) ? 1 : 0; // Resistance I (stage 1-2) or II (stage 3-4)
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, durationTicks, resistAmp, false, true, true));

        float healPct = 0.05F * stage;
        entity.heal(entity.getMaxHealth() * healPct);

        if (entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.END_ROD,
                    entity.getX(),
                    entity.getY() + entity.getBbHeight() * 0.5D,
                    entity.getZ(),
                    14 + stage * 4,
                    0.5D,
                    0.6D,
                    0.5D,
                    0.08D
            );
        }

        entity.level().playSound(
                null,
                entity.blockPosition(),
                SoundEvents.BEACON_POWER_SELECT,
                SoundSource.PLAYERS,
                0.85F,
                1.1F + (stage * 0.08F)
        );
        ModNetwork.sendWheelSpin(entity, 2, true);

        if (entity instanceof ServerPlayer player) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.adapter_pulse_activated", cleansed)
                            .withStyle(ChatFormatting.AQUA),
                    true
            );
        }
    }
}
