package com.ali.tensuraaliaddon.item;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Symbiotic Living Weapon manifested by Shifting Flesh (Mode 0).
 * Extends vanilla SwordItem (tagged #minecraft:swords and #c:tools/melee_weapon, with Better Combat katana preset)
 * so Minecraft, Tensura Battlewill/sword checks, and combat mods recognize it as a genuine melee weapon.
 * Evolves smoothly across 5 visual/name tiers as the Chimera racks up weaponKills (capped by stage),
 * scaling Attack Damage, Attack Speed, Predatory Siphon, real Durability, and native Tensura Item EP.
 */
public class ChimericBladeItem extends SwordItem {
    public ChimericBladeItem() {
        super(
                Tiers.NETHERITE,
                new Properties()
                        .stacksTo(1)
                        .durability(250)
                        .rarity(Rarity.RARE)
                        .fireResistant()
                        .attributes(SwordItem.createAttributes(Tiers.NETHERITE, 3, -2.4F))
        );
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
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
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
