package com.ali.tensuraaliaddon.skill.intrinsic;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.astral.AstralRaceHandler;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Intrinsic Skill of the Astral Kin race line: Celestial Seal (Selo Celestial).
 * Equippable in any Tensura skill slot and required (mastered) to evolve from Astral Kin
 * into Starborn. Fires a piercing astral beam scaling with Max Magicule that marks hit targets
 * with Glowing and Magic Vulnerability (+20% to +45% incoming magic damage).
 */
public class CelestialSealSkill extends Skill {
    public CelestialSealSkill() {
        super(SkillType.INTRINSIC);
    }

    @Override
    public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath(
                TensuraAliAddon.MOD_ID,
                "textures/skill/intrinsic/celestial_seal.png"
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
        return "celestial_seal.activate";
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (entity == null || entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        int raceStage = AstralRaceHandler.getAstralStage(entity);
        boolean mastered = instance.isMastered(entity);
        int effectiveStage = raceStage > 0 ? raceStage : (mastered ? 2 : 1);

        double mpPerStage = AliAddonConfig.SPEC.isLoaded()
                ? AliAddonConfig.ASTRAL_SEAL_MP_COST_PER_STAGE.get() : 300.0D;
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

        // Compute piercing beam distance (clipped to solid blocks)
        double maxRange = 22.0D + (effectiveStage * 6.0D); // 28 / 34 / 40 / 46 blocks
        Vec3 start = entity.getEyePosition();
        Vec3 look = entity.getLookAngle().normalize();
        Vec3 intendedEnd = start.add(look.scale(maxRange));

        BlockHitResult blockHit = serverLevel.clip(new ClipContext(
                start, intendedEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity
        ));
        Vec3 end = blockHit.getType() == HitResult.Type.MISS ? intendedEnd : blockHit.getLocation();
        double beamLen = start.distanceTo(end);

        // Compute magic damage scaled gently by sqrt(Max Magicule) with a sane per-stage cap
        double maxMagicule = Math.max(0.0D, entity.getAttributeValue(TensuraAttributes.MAX_MAGICULE));
        double magicScale = Math.sqrt(maxMagicule) * (0.12D + effectiveStage * 0.035D);
        double maxScaledBonus = switch (effectiveStage) {
            case 1 -> 18.0D;
            case 2 -> 34.0D;
            case 3 -> 58.0D;
            default -> 95.0D;
        };
        float damage = (float) (6.0D + effectiveStage * 4.0D + Math.min(maxScaledBonus, magicScale));

        int markDurationSeconds = 8 + (effectiveStage * 2); // 10s / 12s / 14s / 16s
        double vulnBonus = switch (effectiveStage) {
            case 1 -> 0.20D;
            case 2 -> 0.28D;
            case 3 -> 0.36D;
            default -> 0.45D;
        };

        // Single enclosing AABB query + ray-clip test for piercing hits (avoids up to 69 getEntitiesOfClass calls/cast)
        Vec3 beamEnd = start.add(look.scale(beamLen));
        AABB beamBounds = new AABB(start, beamEnd).inflate(1.25D);
        List<LivingEntity> candidates = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                beamBounds,
                target -> target != entity && target.isAlive() && !isAllied(entity, target)
        );
        int hitCount = 0;
        for (LivingEntity target : candidates) {
            if (target.getBoundingBox().inflate(0.85D).clip(start, beamEnd).isEmpty()) {
                continue;
            }
            hitCount++;
            target.hurt(serverLevel.damageSources().indirectMagic(entity, entity), damage);
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, markDurationSeconds * 20, 0, false, true, true));
            AstralRaceHandler.applyMagicVulnerabilityMark(target, markDurationSeconds, vulnBonus);

            serverLevel.sendParticles(
                    ParticleTypes.ENCHANT,
                    target.getX(),
                    target.getY() + target.getBbHeight() * 0.55D,
                    target.getZ(),
                    16,
                    0.45D,
                    0.5D,
                    0.45D,
                    0.15D
            );
        }

        // Sample along the beam for particles only
        int steps = Math.max(8, (int) Math.ceil(beamLen * 1.5D));
        for (int i = 1; i <= steps; i++) {
            double dist = (beamLen * i) / steps;
            Vec3 pt = start.add(look.scale(dist));

            if ((i % 2) == 0) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, pt.x, pt.y, pt.z, 1, 0.04D, 0.04D, 0.04D, 0.0D);
            }
            if ((i % 3) == 0) {
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, pt.x, pt.y, pt.z, 1, 0.08D, 0.08D, 0.08D, 0.01D);
            }
        }

        int baseCd = AliAddonConfig.SPEC.isLoaded()
                ? AliAddonConfig.ASTRAL_SEAL_COOLDOWN_SECONDS.get() : 18;
        int finalCd = mastered ? Math.max(3, (int) Math.round(baseCd * 0.80D)) : baseCd;
        instance.setCoolDown(finalCd, mode);
        if (!mastered) {
            addMasteryPoint(instance, entity, 5);
        }
        instance.markDirty();

        serverLevel.playSound(
                null,
                entity.blockPosition(),
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS,
                1.0F,
                1.25F + (effectiveStage * 0.10F)
        );
        serverLevel.playSound(
                null,
                entity.blockPosition(),
                SoundEvents.ILLUSIONER_CAST_SPELL,
                SoundSource.PLAYERS,
                0.75F,
                1.35F
        );

        if (raceStage > 0) {
            ModNetwork.syncAstralHalo(entity, true);
        }

        if (entity instanceof ServerPlayer player) {
            int vulnPct = (int) Math.round(vulnBonus * 100.0D);
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.celestial_seal_hit", hitCount, vulnPct)
                            .withStyle(ChatFormatting.AQUA),
                    true
            );
        }
    }

    private static boolean isAllied(LivingEntity caster, LivingEntity candidate) {
        if (caster.isAlliedTo(candidate)) {
            return true;
        }
        return candidate instanceof TamableAnimal tame && tame.isOwnedBy(caster);
    }
}
