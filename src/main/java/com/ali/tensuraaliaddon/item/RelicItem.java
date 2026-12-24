package com.ali.tensuraaliaddon.item;

import com.ali.tensuraaliaddon.compat.CuriosCompat;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Base class for Aliran Tensura Additions Gateway Relics.
 * Supports 3 progression tiers:
 * - BASIC (6 individual line relics: full bonus + full drawback)
 * - INTERMEDIATE (2 fused 3-in-1 relics: full bonus + half drawbacks; cannot be worn with BASIC or ADVANCED)
 * - ADVANCED (Crown of Gateways: mild blend of all 6 relics, zero drawbacks)
 */
public class RelicItem extends Item {
    public enum RelicTier {
        BASIC,
        INTERMEDIATE,
        ADVANCED
    }

    public enum RelicType {
        ADAPTATION_CHARM("charm", RelicTier.BASIC),
        USURPER_SEAL("ring", RelicTier.BASIC),
        SOVEREIGN_INSIGNIA("necklace", RelicTier.BASIC),
        CONDENSED_MAGICULE_CORE("charm", RelicTier.BASIC),
        UMBRAL_CLOAK("back", RelicTier.BASIC),
        ARTIFICE_GAUNTLETS("hands", RelicTier.BASIC),
        ECLIPSE_RELIQUARY("belt", RelicTier.INTERMEDIATE),
        SOVEREIGN_FORGE_RELIQUARY("bracelet", RelicTier.INTERMEDIATE),
        GATEWAY_SOVEREIGN_CROWN("head", RelicTier.ADVANCED);

        private final String curioSlot;
        private final RelicTier tier;

        RelicType(String curioSlot, RelicTier tier) {
            this.curioSlot = curioSlot;
            this.tier = tier;
        }

        public String getCurioSlot() {
            return curioSlot;
        }

        public RelicTier getTier() {
            return tier;
        }
    }

    private final RelicType relicType;

    public RelicItem(RelicType relicType, Rarity rarity) {
        super(new Properties().stacksTo(1).rarity(rarity).fireResistant());
        this.relicType = relicType;
    }

    public RelicType getRelicType() {
        return relicType;
    }

    public RelicTier getTier() {
        return relicType.getTier();
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return relicType.getTier() != RelicTier.BASIC || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);

        if (!CuriosCompat.isCuriosLoaded()) {
            tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.slot_offhand", relicType.getCurioSlot())
                    .withStyle(ChatFormatting.DARK_AQUA));
        }

        switch (relicType) {
            case ADAPTATION_CHARM -> {
                int hitRed = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ADAPTATION_HIT_REDUCTION.get() : 0.10D);
                int dmgInc = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ADAPTATION_DAMAGE_TAKEN_BONUS.get() : 1.00D);
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.adaptation_charm.bonus", hitRed)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.adaptation_charm.drawback", dmgInc)
                        .withStyle(ChatFormatting.RED));
            }
            case USURPER_SEAL -> {
                int rangeBonus = (int) Math.round(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_USURPER_RANGE_BONUS.get() : 4.0D);
                int mpBonus = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_USURPER_MP_COST_BONUS.get() : 0.50D);
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.usurper_seal.bonus1")
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.usurper_seal.bonus2", rangeBonus)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.usurper_seal.drawback", mpBonus)
                        .withStyle(ChatFormatting.RED));
            }
            case SOVEREIGN_INSIGNIA -> {
                int radiusBonus = (int) Math.round(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_AURA_RADIUS_BONUS.get() : 15.0D);
                int cdRed = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_RALLY_COOLDOWN_REDUCTION.get() : 0.25D);
                int chantBonus = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_CHANT_SPEED_BONUS.get() : 0.15D);
                int atkPen = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_ATTACK_PENALTY.get() : 0.35D);
                int mpPen = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_RALLY_MP_PENALTY.get() : 0.35D);
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.sovereign_insignia.bonus1", radiusBonus, cdRed)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.sovereign_insignia.bonus2", chantBonus)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.sovereign_insignia.drawback", atkPen, mpPen)
                        .withStyle(ChatFormatting.RED));
            }
            case CONDENSED_MAGICULE_CORE -> {
                int epBonus = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_MAX_EP_BONUS.get() : 0.25D);
                int regenBonus = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_REGEN_BONUS.get() : 0.50D);
                int hpPen = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_HP_PENALTY.get() : 0.50D);
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.condensed_magicule_core.bonus", epBonus, regenBonus)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.condensed_magicule_core.drawback", hpPen)
                        .withStyle(ChatFormatting.RED));
            }
            case UMBRAL_CLOAK -> {
                int storageRange = (int) Math.round(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_STORAGE_RANGE_BONUS.get() : 8.0D);
                int mpRed = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_MP_COST_REDUCTION.get() : 0.15D);
                int cdRed = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_WARP_CD_REDUCTION.get() : 0.20D);
                int ambushDmg = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_AMBUSH_DAMAGE_BONUS.get() : 0.10D);
                int healBonus = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_SHADOW_HEAL_BONUS.get() : 0.35D);
                int sunPen = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_SUNLIGHT_DAMAGE_PENALTY.get() : 0.20D);
                int armorPen = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_ARMOR_PENALTY.get() : 0.15D);
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.umbral_cloak.bonus1", storageRange, mpRed, cdRed)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.umbral_cloak.bonus2", ambushDmg, healBonus)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.umbral_cloak.drawback", sunPen, armorPen)
                        .withStyle(ChatFormatting.RED));
            }
            case ARTIFICE_GAUNTLETS -> {
                int cdRed = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_COOLDOWN_REDUCTION.get() : 0.30D);
                int mpRed = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_MP_REDUCTION.get() : 0.25D);
                int xpBonus = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_XP_BONUS.get() : 0.40D);
                int otherMpPen = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_OTHER_MP_PENALTY.get() : 0.25D);
                int atkSpdPen = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_ATTACK_SPEED_PENALTY.get() : 0.20D);
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.artifice_gauntlets.bonus", cdRed, mpRed, xpBonus)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.artifice_gauntlets.drawback", otherMpPen, atkSpdPen)
                        .withStyle(ChatFormatting.RED));
            }
            case ECLIPSE_RELIQUARY -> {
                int posRange = (int) Math.round(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_USURPER_RANGE_BONUS.get() : 4.0D);
                int storageRange = (int) Math.round(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_STORAGE_RANGE_BONUS.get() : 8.0D);
                int shadowMp = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_MP_COST_REDUCTION.get() : 0.15D);
                int warpCd = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_WARP_CD_REDUCTION.get() : 0.20D);
                int epBonus = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_MAX_EP_BONUS.get() : 0.25D);
                int regenBonus = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_REGEN_BONUS.get() : 0.50D);
                int halfPosMp = pct((AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_USURPER_MP_COST_BONUS.get() : 0.50D) * 0.5D);
                int halfSun = pct((AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_SUNLIGHT_DAMAGE_PENALTY.get() : 0.20D) * 0.5D);
                int halfArmor = pct((AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_UMBRAL_CLOAK_ARMOR_PENALTY.get() : 0.15D) * 0.5D);
                int halfHp = pct((AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_MAGICULE_CORE_HP_PENALTY.get() : 0.50D) * 0.5D);
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.eclipse_reliquary.bonus1", posRange, storageRange, shadowMp, warpCd)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.eclipse_reliquary.bonus2", epBonus, regenBonus)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.eclipse_reliquary.drawback", halfPosMp, halfSun, halfArmor, halfHp)
                        .withStyle(ChatFormatting.RED));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.intermediate_exclusivity")
                        .withStyle(ChatFormatting.GOLD));
            }
            case SOVEREIGN_FORGE_RELIQUARY -> {
                int hitRed = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ADAPTATION_HIT_REDUCTION.get() : 0.10D);
                int auraRad = (int) Math.round(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_AURA_RADIUS_BONUS.get() : 15.0D);
                int rallyCd = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_RALLY_COOLDOWN_REDUCTION.get() : 0.25D);
                int chantBonus = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_CHANT_SPEED_BONUS.get() : 0.15D);
                int artCd = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_COOLDOWN_REDUCTION.get() : 0.30D);
                int artMp = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_MP_REDUCTION.get() : 0.25D);
                int xpBonus = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_XP_BONUS.get() : 0.40D);
                int halfDmg = pct((AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ADAPTATION_DAMAGE_TAKEN_BONUS.get() : 1.00D) * 0.5D);
                int halfAtk = pct((AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_SOVEREIGN_ATTACK_PENALTY.get() : 0.35D) * 0.5D);
                int halfOtherMp = pct((AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_OTHER_MP_PENALTY.get() : 0.25D) * 0.5D);
                int halfAtkSpd = pct((AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_ARTIFICE_ATTACK_SPEED_PENALTY.get() : 0.20D) * 0.5D);
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.sovereign_forge_reliquary.bonus1", hitRed, auraRad, rallyCd, chantBonus)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.sovereign_forge_reliquary.bonus2", artCd, artMp, xpBonus)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.sovereign_forge_reliquary.drawback", halfDmg, halfAtk, halfOtherMp, halfAtkSpd)
                        .withStyle(ChatFormatting.RED));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.intermediate_exclusivity")
                        .withStyle(ChatFormatting.GOLD));
            }
            case GATEWAY_SOVEREIGN_CROWN -> {
                int hitRed = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_ADAPTATION_HIT_REDUCTION.get() : 0.05D);
                int posRange = (int) Math.round(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_POSSESSION_RANGE_BONUS.get() : 2.0D);
                int posThresh = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_POSSESSION_THRESHOLD_BONUS.get() : 0.25D);
                int auraRad = (int) Math.round(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_AURA_RADIUS_BONUS.get() : 8.0D);
                int rallyCd = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_RALLY_COOLDOWN_REDUCTION.get() : 0.12D);
                int epBonus = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_MAX_EP_BONUS.get() : 0.12D);
                int regenBonus = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_REGEN_BONUS.get() : 0.25D);
                int armor = (int) Math.round(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_ARMOR_BONUS.get() : 4.0D);
                int tough = (int) Math.round(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_TOUGHNESS_BONUS.get() : 3.0D);
                int chant = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_CHANT_SPEED_BONUS.get() : 0.10D);
                int shadowRange = (int) Math.round(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_STORAGE_RANGE_BONUS.get() : 4.0D);
                int shadowMp = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_MP_REDUCTION.get() : 0.08D);
                int shadowCd = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_WARP_CD_REDUCTION.get() : 0.10D);
                int shadowAmbush = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_AMBUSH_BONUS.get() : 0.05D);
                int shadowHeal = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_SHADOW_HEAL_BONUS.get() : 0.18D);
                int artCd = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_ARTIFICE_CD_REDUCTION.get() : 0.15D);
                int artMp = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_ARTIFICE_MP_REDUCTION.get() : 0.12D);
                int xpBonus = pct(AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.RELIC_CROWN_XP_BONUS.get() : 0.20D);
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.gateway_sovereign_crown.adapt", hitRed)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.gateway_sovereign_crown.possess", posRange, posThresh)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.gateway_sovereign_crown.command", auraRad, rallyCd, chant)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.gateway_sovereign_crown.shadow", shadowRange, shadowMp, shadowCd, shadowAmbush, shadowHeal)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.gateway_sovereign_crown.artifice", artCd, artMp, xpBonus)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.gateway_sovereign_crown.magicule", epBonus, regenBonus, armor, tough)
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.tensura_ali_addon.relic.no_drawback")
                        .withStyle(ChatFormatting.GOLD));
            }
        }
    }

    private static int pct(double fraction) {
        return (int) Math.round(fraction * 100.0D);
    }
}
