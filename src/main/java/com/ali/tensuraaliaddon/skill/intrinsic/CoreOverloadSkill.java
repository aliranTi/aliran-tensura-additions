package com.ali.tensuraaliaddon.skill.intrinsic;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.construct.ConstructRaceHandler;
import com.ali.tensuraaliaddon.registry.ModSkills;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.skill.UniqueSkills;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Intrinsic Skill of the Construct of Magicule race line: Core Overload.
 * Equippable in any Tensura skill slot. Consumes Magicules to grant an Absorption shield,
 * Damage Resistance stability, partial durability repair to equipped armor, and core HP/SHP repair.
 * Scales with Construct evolution stage (1-4) and gains -20% MP/CD bonus when mastered.
 */
public class CoreOverloadSkill extends Skill {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    public CoreOverloadSkill() {
        super(SkillType.INTRINSIC);
    }

    @Override
    public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath(
                TensuraAliAddon.MOD_ID,
                "textures/skill/intrinsic/core_overload.png"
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
        return "core_overload.activate";
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (entity == null || entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }

        int raceStage = ConstructRaceHandler.getConstructStage(entity);
        boolean mastered = instance.isMastered(entity);
        // Works cleanly even if copied/stolen by another race (defaults to stage 1, or 2 when mastered)
        int effectiveStage = raceStage > 0 ? raceStage : (mastered ? 2 : 1);

        double mpPerStage = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CONSTRUCT_OVERLOAD_MP_COST_PER_STAGE.get() : 300.0D;
        double mpCost = mpPerStage * effectiveStage;

        // Forge-line synergy: owning Researcher, Godly Craftsman, or Lord of Artifice reduces MP by 15%
        if (hasForgeLineSkill(entity)) {
            mpCost *= 0.85D;
        }
        // Mastered bonus: -20% MP cost & cooldown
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

        // 1) Absorption shield + Damage Resistance stability
        int durationTicks = (8 + (effectiveStage * 3)) * 20;
        int absorptionAmp = Math.max(0, effectiveStage - 1); // Absorption I / II / III / IV
        int resistAmp = (effectiveStage >= 3) ? 1 : 0;       // Resistance I / II
        entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, durationTicks, absorptionAmp, false, true, true));
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, durationTicks, resistAmp, false, true, true));

        // 2) Core integrity repair (HP + SHP) to complement Core Maintenance
        float healPct = switch (effectiveStage) {
            case 1 -> 0.12F;
            case 2 -> 0.16F;
            case 3 -> 0.22F;
            default -> 0.28F;
        };
        entity.heal(entity.getMaxHealth() * healPct);
        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        double maxShp = entity.getAttributeValue(TensuraAttributes.MAX_SPIRITUAL_HEALTH);
        if (maxShp > 0.0D && existence.getSpiritualHealth() < maxShp) {
            existence.setSpiritualHealth(Math.min(maxShp, existence.getSpiritualHealth() + maxShp * healPct));
            existence.markDirty();
        }

        // 3) Partial durability repair on all equipped armor pieces
        double armorRepairFraction = switch (effectiveStage) {
            case 1 -> 0.10D;
            case 2 -> 0.15D;
            case 3 -> 0.22D;
            default -> 0.30D;
        };
        int repairedPieces = 0;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack armor = entity.getItemBySlot(slot);
            if (!armor.isEmpty() && armor.isDamageableItem() && armor.getDamageValue() > 0) {
                int repairAmount = Math.max(1, (int) Math.round(armor.getMaxDamage() * armorRepairFraction));
                armor.setDamageValue(Math.max(0, armor.getDamageValue() - repairAmount));
                repairedPieces++;
            }
        }

        // 4) Native Tensura skill cooldown & mastery progression
        int baseCd = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CONSTRUCT_OVERLOAD_COOLDOWN_SECONDS.get() : 45;
        int finalCd = mastered ? Math.max(5, (int) Math.round(baseCd * 0.80D)) : baseCd;
        instance.setCoolDown(finalCd, mode);
        if (!mastered) {
            addMasteryPoint(instance, entity, 5);
        }
        instance.markDirty();

        if (entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.ELECTRIC_SPARK,
                    entity.getX(),
                    entity.getY() + entity.getBbHeight() * 0.55D,
                    entity.getZ(),
                    16 + effectiveStage * 6,
                    0.5D,
                    0.55D,
                    0.5D,
                    0.12D
            );
        }

        entity.level().playSound(
                null,
                entity.blockPosition(),
                SoundEvents.ANVIL_USE,
                SoundSource.PLAYERS,
                0.70F,
                1.15F + (effectiveStage * 0.10F)
        );
        entity.level().playSound(
                null,
                entity.blockPosition(),
                SoundEvents.BEACON_ACTIVATE,
                SoundSource.PLAYERS,
                0.65F,
                1.30F
        );
        if (raceStage > 0) {
            ModNetwork.syncConstructCore(entity, true);
        }

        if (entity instanceof ServerPlayer player) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.construct_overload_activated", repairedPieces)
                            .withStyle(ChatFormatting.AQUA),
                    true
            );
        }
    }

    private static boolean hasForgeLineSkill(LivingEntity entity) {
        return SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_ARTIFICE.get())
                || SkillUtils.hasSkillFully(entity, UniqueSkills.GODLY_CRAFTSMAN.get())
                || SkillUtils.hasSkillFully(entity, UniqueSkills.RESEARCHER.get());
    }
}
