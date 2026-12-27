package com.ali.tensuraaliaddon.skill.intrinsic;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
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

/**
 * Intrinsic Skill of The Adapter race line: Adaptive Pulse.
 * Equippable in any Tensura skill slot and required (mastered) to evolve from The Adapter
 * into Evolved Adapter. Cleanses harmful status effects, grants Resistance I/II, and heals Max HP.
 */
public class AdaptivePulseSkill extends Skill {
    public AdaptivePulseSkill() {
        super(SkillType.INTRINSIC);
    }

    @Override
    public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath(
                TensuraAliAddon.MOD_ID,
                "textures/skill/intrinsic/adaptive_pulse.png"
        );
    }

    @Override
    public double getDefaultAcquiringMagiculeCost() {
        return 0.0D;
    }

    @Override
    public int getMaxMastery() {
        return 100;
    }

    @Override
    public boolean canBeToggled(ManasSkillInstance instance, LivingEntity entity) {
        return false;
    }

    @Override
    public String getModeId(ManasSkillInstance instance, int mode) {
        return "adaptive_pulse.activate";
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (entity == null || entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }

        int raceStage = AdapterRaceHandler.getAdapterStage(entity);
        boolean mastered = instance.isMastered(entity);
        int effectiveStage = raceStage > 0 ? raceStage : (mastered ? 2 : 1);

        double mpPerStage = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ADAPTER_PULSE_MP_COST_PER_STAGE.get() : 250.0D;
        double mpCost = mpPerStage * effectiveStage;
        if (mastered) {
            mpCost *= 0.80D;
        }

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

        int maxCleanse = (effectiveStage >= 4) ? Integer.MAX_VALUE : effectiveStage;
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

        int durationTicks = (5 + (effectiveStage * 2)) * 20;
        int resistAmp = (effectiveStage >= 3) ? 1 : 0; // Resistance I (stage 1-2) or II (stage 3-4)
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, durationTicks, resistAmp, false, true, true));

        float healPct = 0.05F * effectiveStage;
        entity.heal(entity.getMaxHealth() * healPct);

        int baseCd = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ADAPTER_PULSE_COOLDOWN_SECONDS.get() : 45;
        int finalCd = mastered ? Math.max(3, (int) Math.round(baseCd * 0.80D)) : baseCd;
        instance.setCoolDown(finalCd, mode);
        if (!mastered) {
            addMasteryPoint(instance, entity, 5);
        }
        instance.markDirty();

        if (entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.END_ROD,
                    entity.getX(),
                    entity.getY() + entity.getBbHeight() * 0.5D,
                    entity.getZ(),
                    14 + effectiveStage * 4,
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
                1.1F + (effectiveStage * 0.08F)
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
