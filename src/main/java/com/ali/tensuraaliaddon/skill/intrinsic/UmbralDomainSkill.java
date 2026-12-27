package com.ali.tensuraaliaddon.skill.intrinsic;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.shadowborn.ShadowbornRaceHandler;
import com.ali.tensuraaliaddon.registry.ModSkills;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Intrinsic Skill of the Shadowborn race line: Umbral Domain (Domínio da Penumbra).
 * Equippable in any Tensura skill slot and required (mastered) to evolve from Shadowkin
 * into Phantom Stalker. Unleashes a personal shroud of darkness that blinds/slows nearby
 * foes, nullifies direct sunlight penalties, and boosts user dodge and attack damage.
 */
public class UmbralDomainSkill extends Skill {
    public UmbralDomainSkill() {
        super(SkillType.INTRINSIC);
    }

    @Override
    public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath(
                TensuraAliAddon.MOD_ID,
                "textures/skill/intrinsic/umbral_domain.png"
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
        return "umbral_domain.activate";
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (entity == null || entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }

        int raceStage = ShadowbornRaceHandler.getShadowbornStage(entity);
        boolean mastered = instance.isMastered(entity);
        int effectiveStage = raceStage > 0 ? raceStage : (mastered ? 2 : 1);

        double mpPerStage = AliAddonConfig.SPEC.isLoaded()
                ? AliAddonConfig.SHADOWBORN_DOMAIN_MP_COST_PER_STAGE.get() : 250.0D;
        double mpCost = mpPerStage * effectiveStage;

        // Space & Shadow skill synergy: -15% MP if Shadow Sovereign or Lord of Shadows is owned
        if (SkillUtils.hasSkillFully(entity, ModSkills.SHADOW_SOVEREIGN.get())
                || SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_SHADOWS.get())) {
            mpCost *= 0.85D;
        }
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

        int durationSeconds = 6 + (effectiveStage * 2); // 8s / 10s / 12s / 14s
        double radius = 6.0D + (effectiveStage * 2.0D); // 8 / 10 / 12 / 14 blocks
        ShadowbornRaceHandler.activateUmbralDomain(entity, effectiveStage, durationSeconds, radius);

        int baseCd = AliAddonConfig.SPEC.isLoaded()
                ? AliAddonConfig.SHADOWBORN_DOMAIN_COOLDOWN_SECONDS.get() : 40;
        int finalCd = mastered ? Math.max(5, (int) Math.round(baseCd * 0.80D)) : baseCd;
        instance.setCoolDown(finalCd, mode);
        if (!mastered) {
            addMasteryPoint(instance, entity, 5);
        }
        instance.markDirty();

        if (entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.SQUID_INK,
                    entity.getX(),
                    entity.getY() + 0.9D,
                    entity.getZ(),
                    22 + effectiveStage * 8,
                    1.2D,
                    0.6D,
                    1.2D,
                    0.08D
            );
            serverLevel.sendParticles(
                    ParticleTypes.LARGE_SMOKE,
                    entity.getX(),
                    entity.getY() + 0.5D,
                    entity.getZ(),
                    16 + effectiveStage * 4,
                    radius * 0.25D,
                    0.35D,
                    radius * 0.25D,
                    0.02D
            );
        }

        entity.level().playSound(
                null,
                entity.blockPosition(),
                SoundEvents.WARDEN_SONIC_CHARGE,
                SoundSource.PLAYERS,
                0.55F,
                0.65F + (effectiveStage * 0.08F)
        );
        entity.level().playSound(
                null,
                entity.blockPosition(),
                SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS,
                0.70F,
                0.60F
        );

        if (entity instanceof ServerPlayer player) {
            player.displayClientMessage(
                    Component.translatable(
                            "message.tensura_ali_addon.umbral_domain_activated",
                            durationSeconds,
                            (int) radius
                    ).withStyle(ChatFormatting.DARK_PURPLE),
                    true
            );
        }
    }
}
