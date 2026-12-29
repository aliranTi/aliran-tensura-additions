package com.ali.tensuraaliaddon.item;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

import java.util.List;

/**
 * Symbiotic Living Weapon manifested by Shifting Flesh (Mode 0).
 * Evolves smoothly across 5 visual/name tiers as the Chimera racks up weaponKills (capped by stage),
 * scaling Attack Damage, Attack Speed, Predatory Siphon, real Durability, and native Tensura Item EP.
 */
public class ChimericBladeItem extends Item {
    public ChimericBladeItem() {
        super(new Properties().stacksTo(1).durability(250).rarity(Rarity.RARE).fireResistant());
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(2, miningEntity, EquipmentSlot.MAINHAND);
        }
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        int tier = ChimericArmamentHelper.getStoredTier(stack);
        return Component.translatable("item.tensura_ali_addon.chimeric_blade.tier_" + tier);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return ChimericArmamentHelper.getStoredTier(stack) >= 3;
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
        return itemAbility == ItemAbilities.SWORD_SWEEP;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int stage = ChimericArmamentHelper.getStoredStage(stack);
        int kills = ChimericArmamentHelper.getStoredKills(stack);
        int tier = ChimericArmamentHelper.getStoredTier(stack);
        int killTier = ChimericArmamentHelper.getStoredKillTier(stack);
        int nextKills = ChimericArmamentHelper.getNextWeaponTierKills(tier);
        double siphonPerTier = AliAddonConfig.SPEC.isLoaded()
                ? AliAddonConfig.CHIMERA_WEAPON_SIPHON_BONUS_PER_TIER.get() : 0.03D;
        int siphonBonusPct = (int) Math.round(ChimericArmamentHelper.computeBladeSiphonBonus(tier, siphonPerTier) * 100.0D);

        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_blade.tier", tier, stage)
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        if (killTier > stage && stage < 5) {
            tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_blade.stage_capped", kills, stage + 1)
                    .withStyle(ChatFormatting.YELLOW));
        } else if (nextKills > 0) {
            tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_blade.kills_progress", kills, nextKills)
                    .withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_blade.kills_max", kills)
                    .withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_blade.siphon", siphonBonusPct)
                .withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_armament.bound")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
