package com.ali.tensuraaliaddon.item;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import com.ali.tensuraaliaddon.registry.ModItems;
import com.ali.tensuraaliaddon.registry.ModSkills;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.item.misc.TensuraDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.UUID;

/**
 * Pure stat calculation, live ItemAttributeModifiers stamping, ownership binding,
 * and anti-dupe cleanup for all Spiritual Chimera Symbiotic Armament items
 * (Living Weapon, Living Carapace 4-piece Armor, and Living Paxel).
 */
public final class ChimericArmamentHelper {
    public static final String TAG_OWNER = "ChimeraOwner";
    public static final String TAG_STAGE = "ChimeraStage";
    public static final String TAG_KILLS = "ChimeraKills";
    public static final String TAG_TIER = "ChimeraTier";
    public static final String TAG_KILL_TIER = "ChimeraKillTier";
    public static final String TAG_PAID_MP = "ChimeraPaidMp";

    private static final ResourceLocation BLADE_REACH_ID = rl("chimeric_blade_reach");
    private static final ResourceLocation BLADE_DODGE_NEGATE_ID = rl("chimeric_blade_dodge_negate");
    private static final ResourceLocation BLADE_PHYS_DEG_ID = rl("chimeric_blade_phys_deg");
    private static final ResourceLocation GREATSWORD_REACH_ID = rl("chimeric_greatsword_reach");
    private static final ResourceLocation GREATSWORD_KNOCKBACK_ID = rl("chimeric_greatsword_knockback");
    private static final ResourceLocation GREATSWORD_DODGE_NEGATE_ID = rl("chimeric_greatsword_dodge_negate");
    private static final ResourceLocation GREATSWORD_PHYS_DEG_ID = rl("chimeric_greatsword_phys_deg");
    private static final ResourceLocation CLAW_BLOCK_REACH_ID = rl("chimeric_claw_block_reach");

    private ChimericArmamentHelper() {
    }

    public static boolean isSymbioticItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return item instanceof ChimericBladeItem
                || item instanceof ChimericGreatswordItem
                || item instanceof ChimericShieldItem
                || item instanceof ChimericClawItem
                || item instanceof ChimericCarapaceItem;
    }

    public static boolean isLivingOffensiveWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return item instanceof ChimericBladeItem || item instanceof ChimericGreatswordItem;
    }

    public static Item getWeaponItem(ChimericWeaponForm form) {
        if (form == null) {
            return null;
        }
        return switch (form) {
            case FLESH_RAZOR -> ModItems.CHIMERIC_BLADE.asItem();
            case BONEBREAKER -> ModItems.CHIMERIC_GREATSWORD.asItem();
            default -> null;
        };
    }

    public static ChimericWeaponForm getWeaponForm(Item item) {
        if (item instanceof ChimericBladeItem) {
            return ChimericWeaponForm.FLESH_RAZOR;
        }
        if (item instanceof ChimericGreatswordItem) {
            return ChimericWeaponForm.BONEBREAKER;
        }
        return null;
    }

    public static boolean isTwoHandedLivingWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ChimericWeaponForm form = getWeaponForm(stack.getItem());
        return form != null && form.isTwoHanded();
    }

    public static boolean isRibAegis(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof ChimericShieldItem;
    }

    public static boolean isCarapaceItem(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof ChimericCarapaceItem;
    }

    // ==================== Pure Testable Scaling Formulas ====================

    /**
     * Living Weapon total attack damage bonus (on top of player's 1.0 base fist damage).
     * Scales smoothly with Chimera evolution stage (1..5) and stage-capped effective kills.
     */
    public static double computeBladeAttackDamage(int stage, int kills, double maxBonusCap) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        int effectiveKills = ChimeraData.computeEffectiveKills(clampedStage, kills);
        double base = 4.0D + (clampedStage - 1) * 1.5D;
        return base + ChimeraData.computeWeaponDamageBonus(effectiveKills, maxBonusCap);
    }

    /**
     * Living Weapon attack speed modifier (player base is 4.0; -2.4 gives standard 1.6 sword speed).
     * Grows quicker as evolutionary tier (1..5) and stage rise.
     */
    public static double computeBladeAttackSpeed(int stage, int tier) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        int clampedTier = Math.max(1, Math.min(5, tier));
        double bonus = Math.min(0.65D, (clampedTier - 1) * 0.14D + (clampedStage - 1) * 0.03D);
        return -2.40D + bonus;
    }

    /**
     * Extra Predatory Siphon HP ratio granted while striking with the Living Weapon.
     */
    public static double computeBladeSiphonBonus(int tier, double bonusPerTier) {
        int clampedTier = Math.max(1, Math.min(5, tier));
        return Math.max(0.0D, clampedTier * Math.max(0.0D, bonusPerTier));
    }

    /**
     * Extra entity interaction reach for Living Blade (Tiers 2..5: +0.30 .. +1.20 blocks).
     */
    public static double computeBladeEntityReach(int effectiveTier) {
        int t = Math.max(1, Math.min(5, effectiveTier));
        return t >= 2 ? (t - 1) * 0.30D : 0.0D;
    }

    /**
     * Dodge Negation Chance granted by Living Blade (+5% .. +25% across effective tiers 1..5).
     */
    public static double computeBladeDodgeNegate(int effectiveTier) {
        int t = Math.max(1, Math.min(5, effectiveTier));
        return t * 5.0D;
    }

    /**
     * Physical Resistance Degradation granted by Living Blade at higher tiers (Tiers 3..5: +0.5 / +1.0 / +1.5).
     */
    public static double computeBladePhysicalResistDegradation(int effectiveTier) {
        int t = Math.max(1, Math.min(5, effectiveTier));
        return t >= 3 ? (t - 2) * 0.5D : 0.0D;
    }

    // ==================== Bonebreaker (Greatsword) & Rib Aegis (Shield) Pure Formulas ====================

    /**
     * Bonebreaker total attack damage bonus (1.38x Flesh Razor damage, preserving base DPS while hitting much harder).
     */
    public static double computeGreatswordAttackDamage(int stage, int kills, double maxBonusCap) {
        return roundHalf(computeBladeAttackDamage(stage, kills, maxBonusCap) * 1.38D);
    }

    /**
     * Bonebreaker heavy attack speed modifier (-3.15 -> -2.85, i.e. 0.85 -> 1.15 attacks/s across Tiers 1..5).
     */
    public static double computeGreatswordAttackSpeed(int stage, int tier) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        int clampedTier = Math.max(1, Math.min(5, tier));
        double bonus = Math.min(0.30D, (clampedTier - 1) * 0.065D + (clampedStage - 1) * 0.01D);
        return Math.round((-3.15D + bonus) * 100.0D) / 100.0D;
    }

    /**
     * Bonebreaker extended melee reach (Tiers 2..5: +0.45 / +0.80 / +1.15 / +1.50 blocks).
     */
    public static double computeGreatswordEntityReach(int effectiveTier) {
        int t = Math.max(1, Math.min(5, effectiveTier));
        return t >= 2 ? Math.round((0.45D + (t - 2) * 0.35D) * 100.0D) / 100.0D : 0.0D;
    }

    /**
     * Bonebreaker extra knockback power (+0.40 .. +1.20 across Tiers 1..5).
     */
    public static double computeGreatswordKnockback(int effectiveTier) {
        int t = Math.max(1, Math.min(5, effectiveTier));
        return Math.round((0.40D + (t - 1) * 0.20D) * 100.0D) / 100.0D;
    }

    /**
     * Bonebreaker amplified Physical Resistance Degradation (Tiers 2..5: +0.5 / +1.0 / +1.5 / +2.0).
     */
    public static double computeGreatswordPhysicalResistDegradation(int effectiveTier) {
        int t = Math.max(1, Math.min(5, effectiveTier));
        return t >= 2 ? (t - 1) * 0.5D : 0.0D;
    }

    /**
     * Bonebreaker Heavy Sweep cleave damage (65% of charged primary hit).
     */
    public static float computeBonebreakerHeavySweepDamage(float primaryDamage) {
        return Math.max(1.0F, primaryDamage * 0.65F);
    }

    /**
     * Bonebreaker Crush bonus damage (+15% on full-charged >= 0.95 or critical hits).
     */
    public static float computeBonebreakerCrushBonus(float baseDamage) {
        return Math.max(0.0F, baseDamage * 0.15F);
    }

    /**
     * Non-lethal Flesh Sacrifice HP cost when morphing between Living Weapons in-hand (default 5% current HP).
     * Never reduces HP below 1.0F.
     */
    public static float computeMorphHpSacrifice(float currentHp, double hpRatio) {
        if (currentHp <= 1.0F || hpRatio <= 0.0D) {
            return 0.0F;
        }
        double clampedRatio = Math.max(0.0D, Math.min(0.50D, hpRatio));
        float raw = (float) (currentHp * clampedRatio);
        return Math.max(0.0F, Math.min(currentHp - 1.0F, raw));
    }

    /**
     * Converts an existing weapon's damage value into the equivalent damage value for a new max durability,
     * preserving the exact remaining durability percentage across in-hand weapon morphs.
     */
    public static int computePreservedDamageValue(int oldDamage, int oldMaxDamage, int newMaxDamage) {
        if (newMaxDamage <= 1) {
            return 0;
        }
        double remFrac = computeRemainingDurabilityFraction(oldDamage, oldMaxDamage);
        int newDamage = (int) Math.round((1.0D - remFrac) * newMaxDamage);
        return Math.max(0, Math.min(newMaxDamage - 1, newDamage));
    }

    /**
     * Real durability for Rib Aegis (Offhand Flesh Shield), scaling from ~260 up to 4200 with stage, tier, and EP.
     */
    public static int computeShieldMaxDurability(int stage, int effectiveTier, double itemEp) {
        int s = Math.max(1, Math.min(5, stage));
        int t = Math.max(1, Math.min(5, effectiveTier));
        int base = 260 + (s - 1) * 320 + (t - 1) * 160;
        int epBonus = (int) Math.min(1800L, Math.round(Math.sqrt(Math.max(0.0D, itemEp)) * 1.5D));
        return Math.max(150, Math.min(4200, base + epBonus));
    }

    /**
     * Rib Aegis passive thorns-like bone spike reflection on any melee block (default 20% blocked damage).
     */
    public static float computePassiveSpikeDamage(float blockedDamage, int stage, double ratio, double cap) {
        int s = Math.max(1, Math.min(5, stage));
        double minFloor = 2.0D + s;
        double raw = Math.max(minFloor, Math.max(0.0F, blockedDamage) * Math.max(0.0D, ratio));
        return (float) (cap > 0.0D ? Math.min(cap, raw) : raw);
    }

    /**
     * Rib Aegis Perfect Parry spike reflection ratio (65% at Stage 1/Tier 1 up to 115% at Stage 5/Tier 5).
     */
    public static double computeParrySpikeRatio(int stage, int effectiveTier) {
        double progress = computeCarapaceProgress(stage, effectiveTier);
        return Math.round((0.65D + progress * 0.50D) * 100.0D) / 100.0D;
    }

    /**
     * Rib Aegis Perfect Parry Spike Burst reflected damage.
     */
    public static float computeParrySpikeDamage(float blockedDamage, int stage, int effectiveTier, double cap) {
        int s = Math.max(1, Math.min(5, stage));
        int t = Math.max(1, Math.min(5, effectiveTier));
        double minFloor = 4.0D + s * 2.0D + t;
        double raw = Math.max(minFloor, Math.max(0.0F, blockedDamage) * computeParrySpikeRatio(s, t));
        return (float) (cap > 0.0D ? Math.min(cap, raw) : raw);
    }

    /**
     * Checks whether a Rib Aegis block occurred within the Perfect Parry timing window (default 8 ticks = 0.4s)
     * and outside the anti-spam parry cooldown.
     */
    public static boolean isWithinParryWindow(long blockTick, long shieldRaiseTick, int windowTicks, long parryCooldownUntilTick) {
        if (shieldRaiseTick < 0L || blockTick < parryCooldownUntilTick) {
            return false;
        }
        long elapsed = blockTick - shieldRaiseTick;
        return elapsed >= 0L && elapsed <= Math.max(1, windowTicks);
    }

    /**
     * Checks whether a timed shield reflection cooldown has elapsed.
     */
    public static boolean isShieldReflectionReady(long nowTick, long cooldownUntilTick) {
        return nowTick >= cooldownUntilTick;
    }

    /**
     * Next kill threshold for Living Weapon evolutionary tiers (0 when already at Tier 5).
     */
    public static int getNextWeaponTierKills(int tier) {
        return switch (tier) {
            case 1 -> 50;
            case 2 -> 200;
            case 3 -> 500;
            case 4 -> 1200;
            default -> 0;
        };
    }

    private static double computeCarapaceProgress(int stage, int effectiveTier) {
        int s = Math.max(1, Math.min(5, stage));
        int t = Math.max(1, Math.min(5, effectiveTier));
        return ((s - 1) / 4.0D) * 0.65D + ((t - 1) / 4.0D) * 0.35D;
    }

    /**
     * Living Carapace armor rating for a single piece (rebalanced to 6.5 .. 22.0 total armor
     * to balance the new diversified Tensura piece attributes).
     */
    public static double computeCarapaceArmor(ArmorItem.Type type, int stage, int effectiveTier) {
        double progress = computeCarapaceProgress(stage, effectiveTier);
        return switch (type) {
            case HELMET -> roundHalf(1.5D + progress * 2.5D);      // 1.5 -> 4.0
            case CHESTPLATE -> roundHalf(2.5D + progress * 5.0D);  // 2.5 -> 7.5
            case LEGGINGS -> roundHalf(1.5D + progress * 5.0D);    // 1.5 -> 6.5
            case BOOTS -> roundHalf(1.0D + progress * 3.0D);       // 1.0 -> 4.0
            default -> 1.5D;
        };
    }

    /**
     * Living Carapace per-piece Armor Toughness (0.0 at Stage 1/Tier 1 up to 10.0 total at Stage 5/Tier 5).
     */
    public static double computeCarapaceToughness(ArmorItem.Type type, int stage, int effectiveTier) {
        double progress = computeCarapaceProgress(stage, effectiveTier);
        return switch (type) {
            case HELMET -> roundHalf(progress * 2.5D);
            case CHESTPLATE -> roundHalf(progress * 3.0D);
            case LEGGINGS -> roundHalf(progress * 2.5D);
            case BOOTS -> roundHalf(progress * 2.0D);
            default -> 0.0D;
        };
    }

    /**
     * Living Carapace per-piece Knockback Resistance (starts at Stage 3+, up to 0.25 total across Chest/Legs/Boots).
     */
    public static double computeCarapaceKnockbackResistance(ArmorItem.Type type, int stage, int effectiveTier) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        int clampedTier = Math.max(1, Math.min(5, effectiveTier));
        if (clampedStage < 3 && clampedTier < 3) {
            return 0.0D;
        }
        double frac = Math.min(1.0D, Math.max(0.35D, (Math.max(clampedStage, clampedTier) - 2) / 3.0D));
        return switch (type) {
            case CHESTPLATE -> Math.round(0.12D * frac * 100.0D) / 100.0D;
            case LEGGINGS -> Math.round(0.08D * frac * 100.0D) / 100.0D;
            case BOOTS -> Math.round(0.05D * frac * 100.0D) / 100.0D;
            default -> 0.0D;
        };
    }

    public static double computeCarapaceHelmetShp(int stage, int effectiveTier) {
        return Math.round(20.0D + computeCarapaceProgress(stage, effectiveTier) * 100.0D);
    }

    public static double computeCarapaceHelmetMagicResist(int stage, int effectiveTier) {
        return roundHalf(0.5D + computeCarapaceProgress(stage, effectiveTier) * 2.0D);
    }

    public static double computeCarapaceChestMaxHealthBonus(int stage, int effectiveTier) {
        return Math.round((0.06D + computeCarapaceProgress(stage, effectiveTier) * 0.12D) * 100.0D) / 100.0D;
    }

    public static double computeCarapaceChestShpRegen(int stage, int effectiveTier) {
        return roundHalf(0.5D + computeCarapaceProgress(stage, effectiveTier) * 2.0D);
    }

    public static double computeCarapaceLegsAuraBonus(int stage, int effectiveTier) {
        return Math.round((0.03D + computeCarapaceProgress(stage, effectiveTier) * 0.09D) * 100.0D) / 100.0D;
    }

    public static double computeCarapaceLegsSpeedBonus(int stage, int effectiveTier) {
        return Math.round((0.02D + computeCarapaceProgress(stage, effectiveTier) * 0.06D) * 100.0D) / 100.0D;
    }

    public static double computeCarapaceBootsMeleeDodge(int stage, int effectiveTier) {
        return roundHalf(2.0D + computeCarapaceProgress(stage, effectiveTier) * 6.0D);
    }

    public static double computeCarapaceBootsSafeFall(int stage, int effectiveTier) {
        return roundHalf(1.5D + computeCarapaceProgress(stage, effectiveTier) * 3.5D);
    }

    /**
     * Living Excavator Claw mining harvest level is strictly bound to Chimera evolution stage:
     * 1 = Stone (Stage 1) | 2 = Iron (Stage 2) | 3 = Diamond (Stage 3) | 4 = Netherite (Stage 4+)
     */
    public static int computeClawHarvestLevel(int stage) {
        return Math.max(1, Math.min(4, stage));
    }

    /**
     * Living Excavator Claw extra block reach (+0.5 .. +2.0 blocks).
     */
    public static double computeClawBlockReach(int stage, int effectiveTier) {
        return roundHalf(0.5D + computeCarapaceProgress(stage, effectiveTier) * 1.5D);
    }

    /**
     * Living Excavator Claw block breaking speed (scales smoothly from 5.0F at Stage 1/Tier 1 up to 14.0F at Stage 5/Tier 5).
     */
    public static float computeClawMiningSpeed(int stage, int effectiveTier) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        int clampedTier = Math.max(1, Math.min(5, effectiveTier));
        return (float) (5.0D + (clampedStage - 1) * 1.4D + (clampedTier - 1) * 0.85D);
    }

    public static double computeClawAttackDamage(int stage, int kills, double maxBonusCap) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        int effectiveKills = ChimeraData.computeEffectiveKills(clampedStage, kills);
        return 3.0D + (clampedStage - 1) * 1.0D + ChimeraData.computeWeaponDamageBonus(effectiveKills, maxBonusCap) * 0.35D;
    }

    /**
     * Native Tensura Item EP stamped on a manifested Symbiotic item, directly derived from the Magicules spent.
     */
    public static double computeItemEpFromSpentMp(double spentMp) {
        return Math.max(80.0D, Math.round(Math.max(0.0D, spentMp)));
    }

    /**
     * Real durability bound to Chimera stage, effective tier, and invested Magicule EP.
     * Scales cleanly from ~250 (Stage 1) up to 4000 (Stage 5 high-EP manifestations).
     */
    public static int computeSymbioticMaxDurability(boolean isArmor, int stage, int effectiveTier, double itemEp) {
        int s = Math.max(1, Math.min(5, stage));
        int t = Math.max(1, Math.min(5, effectiveTier));
        int base = isArmor
                ? (160 + (s - 1) * 280 + (t - 1) * 140)
                : (220 + (s - 1) * 340 + (t - 1) * 180);
        int epBonus = (int) Math.min(1800L, Math.round(Math.sqrt(Math.max(0.0D, itemEp)) * 1.5D));
        return Math.max(100, Math.min(4000, base + epBonus));
    }

    /**
     * Remaining durability fraction (0.0 .. 1.0) used to scale manual retraction MP refund.
     */
    public static double computeRemainingDurabilityFraction(int damageValue, int maxDamage) {
        if (maxDamage <= 0) {
            return 1.0D;
        }
        int remaining = Math.max(0, maxDamage - Math.max(0, damageValue));
        return Math.min(1.0D, remaining / (double) maxDamage);
    }

    /**
     * Proportional Magicule cost to manifest a Symbiotic item, with floor and mastery discount (-25% when mastered).
     */
    public static double computeManifestMpCost(
            double maxMagicule,
            double costRatio,
            double minFloor,
            boolean mastered,
            double masteryDiscount
    ) {
        double raw = Math.max(Math.max(0.0D, minFloor), Math.max(0.0D, maxMagicule) * Math.max(0.0D, costRatio));
        double mult = mastered ? Math.max(0.10D, 1.0D - Math.max(0.0D, masteryDiscount)) : 1.0D;
        return Math.round(raw * mult);
    }

    /**
     * Anti-exploit Magicule refund on manual retraction: refunds refundRatio (default 50%) of
     * min(paidMp, currentManifestCost) so changing Max MP between summon & retract can never mint free MP.
     */
    public static double computeRetractRefund(double paidMp, double currentManifestCost, double refundRatio) {
        double bounded = Math.min(Math.max(0.0D, paidMp), Math.max(0.0D, currentManifestCost));
        return Math.floor(bounded * Math.max(0.0D, Math.min(1.0D, refundRatio)));
    }

    // ==================== Stack Stamping & Data Readers ====================

    public static ItemStack createBoundStack(Item item, Player owner) {
        return createBoundStack(item, owner, 0.0D);
    }

    public static ItemStack createBoundStack(Item item, Player owner, double paidMp) {
        ItemStack stack = new ItemStack(item);
        if (paidMp > 0.0D) {
            setStoredPaidMp(stack, paidMp);
        }
        syncStackFromOwner(stack, owner);
        return stack;
    }

    /**
     * Morphs an existing Living Offensive Weapon into another implemented ChimericWeaponForm,
     * preserving exact paid MP / Tensura EP and remaining durability percentage.
     */
    public static ItemStack morphLivingWeaponStack(ItemStack oldWeapon, ChimericWeaponForm targetForm, Player owner) {
        Item targetItem = getWeaponItem(targetForm);
        if (targetItem == null || owner == null) {
            return ItemStack.EMPTY;
        }
        double paidMp = getStoredPaidMp(oldWeapon);
        int oldDamage = oldWeapon != null && !oldWeapon.isEmpty() ? oldWeapon.getDamageValue() : 0;
        int oldMax = oldWeapon != null && !oldWeapon.isEmpty() ? oldWeapon.getMaxDamage() : 0;

        ItemStack morphed = createBoundStack(targetItem, owner, paidMp);
        if (oldMax > 0 && morphed.getMaxDamage() > 0) {
            morphed.setDamageValue(computePreservedDamageValue(oldDamage, oldMax, morphed.getMaxDamage()));
        }
        return morphed;
    }

    public static void syncStackFromOwner(ItemStack stack, Player owner) {
        if (!isSymbioticItem(stack) || owner == null) {
            return;
        }
        int stage = Math.max(1, ChimeraRaceHandler.getChimeraStage(owner));
        ChimeraData data = owner.getData(ModAttachments.CHIMERA_DATA);
        int kills = data.getWeaponKills();
        double maxBonus = AliAddonConfig.SPEC.isLoaded()
                ? AliAddonConfig.CHIMERA_WEAPON_MAX_DAMAGE_BONUS.get() : 32.0D;
        stampSymbioticStack(stack, owner.getUUID(), stage, kills, maxBonus);
    }

    public static void stampSymbioticStack(ItemStack stack, UUID ownerUuid, int stage, int kills, double maxBonusCap) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        int clampedKills = Math.max(0, kills);
        int killTier = ChimeraData.computeWeaponTier(clampedKills);
        int tier = ChimeraData.computeEffectiveWeaponTier(clampedStage, clampedKills);

        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        double paidMp = Math.max(0.0D, tag.getDouble(TAG_PAID_MP));
        double itemEp = computeItemEpFromSpentMp(paidMp);
        boolean isArmor = stack.getItem() instanceof ChimericCarapaceItem;
        boolean isShield = stack.getItem() instanceof ChimericShieldItem;
        int maxDurability = isShield
                ? computeShieldMaxDurability(clampedStage, tier, itemEp)
                : computeSymbioticMaxDurability(isArmor, clampedStage, tier, itemEp);

        boolean hasNativeEp = stack.has(TensuraDataComponents.MAX_EP.get())
                && Math.abs(stack.getOrDefault(TensuraDataComponents.MAX_EP.get(), 0.0D) - itemEp) < 1.0D;
        boolean hasDurability = !stack.has(DataComponents.UNBREAKABLE)
                && stack.getOrDefault(DataComponents.MAX_DAMAGE, 0) == maxDurability;
        boolean hasBaseWeaponIds = isArmor || isShield
                || stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
                .modifiers().stream()
                .anyMatch(e -> Item.BASE_ATTACK_DAMAGE_ID.equals(e.modifier().id()));
        boolean hasUpdatedArmorAttrs = !isArmor
                || (stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
                .modifiers().stream()
                .noneMatch(e -> e.attribute().equals(TensuraAttributes.MAGIC_BARRIER)
                        || e.attribute().equals(TensuraAttributes.PHYSICAL_BARRIER))
                && (!(stack.getItem() instanceof ChimericCarapaceItem c)
                || (c.getType() != ArmorItem.Type.HELMET && c.getType() != ArmorItem.Type.CHESTPLATE)
                || stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
                .modifiers().stream()
                .anyMatch(e -> e.attribute().equals(TensuraAttributes.MAGIC_RESISTANCE)
                        || e.attribute().equals(Attributes.MAX_HEALTH))));

        boolean unchanged = tag.hasUUID(TAG_OWNER)
                && ownerUuid.equals(tag.getUUID(TAG_OWNER))
                && tag.getInt(TAG_STAGE) == clampedStage
                && tag.getInt(TAG_KILLS) == clampedKills
                && tag.getInt(TAG_TIER) == tier
                && tag.getInt(TAG_KILL_TIER) == killTier
                && hasNativeEp
                && hasDurability
                && hasBaseWeaponIds
                && hasUpdatedArmorAttrs
                && stack.has(DataComponents.ATTRIBUTE_MODIFIERS);
        if (unchanged) {
            return;
        }

        tag.putUUID(TAG_OWNER, ownerUuid);
        tag.putInt(TAG_STAGE, clampedStage);
        tag.putInt(TAG_KILLS, clampedKills);
        tag.putInt(TAG_TIER, tier);
        tag.putInt(TAG_KILL_TIER, killTier);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

        // Real durability bound to stage/tier/EP (no longer unbreakable)
        stack.remove(DataComponents.UNBREAKABLE);
        int prevDamage = stack.getDamageValue();
        stack.set(DataComponents.MAX_DAMAGE, maxDurability);
        if (prevDamage >= maxDurability) {
            stack.setDamageValue(Math.max(0, maxDurability - 1));
        }

        // Native Tensura Gear EP derived directly from the Magicules spent on manifestation
        stack.set(TensuraDataComponents.MAX_EP.get(), itemEp);
        stack.set(TensuraDataComponents.EP.get(), itemEp);
        stack.set(TensuraDataComponents.EP_DURABILITY.get(), itemEp);
        stack.set(TensuraDataComponents.EP_GAIN.get(), 0.0D);

        Item item = stack.getItem();
        if (item instanceof ChimericBladeItem) {
            double dmg = computeBladeAttackDamage(clampedStage, clampedKills, maxBonusCap);
            double spd = computeBladeAttackSpeed(clampedStage, tier);
            double reach = computeBladeEntityReach(tier);
            double dodgeNeg = computeBladeDodgeNegate(tier);
            double physDeg = computeBladePhysicalResistDegradation(tier);

            ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE,
                            new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, dmg, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_SPEED,
                            new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, spd, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(TensuraAttributes.DODGE_NEGATE_CHANCE,
                            new AttributeModifier(BLADE_DODGE_NEGATE_ID, dodgeNeg, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND);
            if (reach > 0.0D) {
                builder.add(Attributes.ENTITY_INTERACTION_RANGE,
                        new AttributeModifier(BLADE_REACH_ID, reach, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND);
            }
            if (physDeg > 0.0D) {
                builder.add(TensuraAttributes.PHYSICAL_RESIST_DEGRADATION,
                        new AttributeModifier(BLADE_PHYS_DEG_ID, physDeg, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND);
            }
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, builder.build());
        } else if (item instanceof ChimericGreatswordItem) {
            double dmg = computeGreatswordAttackDamage(clampedStage, clampedKills, maxBonusCap);
            double spd = computeGreatswordAttackSpeed(clampedStage, tier);
            double reach = computeGreatswordEntityReach(tier);
            double kb = computeGreatswordKnockback(tier);
            double dodgeNeg = computeBladeDodgeNegate(tier);
            double physDeg = computeGreatswordPhysicalResistDegradation(tier);

            ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE,
                            new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, dmg, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_SPEED,
                            new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, spd, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_KNOCKBACK,
                            new AttributeModifier(GREATSWORD_KNOCKBACK_ID, kb, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(TensuraAttributes.DODGE_NEGATE_CHANCE,
                            new AttributeModifier(GREATSWORD_DODGE_NEGATE_ID, dodgeNeg, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND);
            if (reach > 0.0D) {
                builder.add(Attributes.ENTITY_INTERACTION_RANGE,
                        new AttributeModifier(GREATSWORD_REACH_ID, reach, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND);
            }
            if (physDeg > 0.0D) {
                builder.add(TensuraAttributes.PHYSICAL_RESIST_DEGRADATION,
                        new AttributeModifier(GREATSWORD_PHYS_DEG_ID, physDeg, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND);
            }
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, builder.build());
        } else if (item instanceof ChimericShieldItem) {
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        } else if (item instanceof ChimericClawItem) {
            double dmg = computeClawAttackDamage(clampedStage, clampedKills, maxBonusCap);
            double blockReach = computeClawBlockReach(clampedStage, tier);
            ItemAttributeModifiers mods = ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE,
                            new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, dmg, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_SPEED,
                            new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.8D, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.BLOCK_INTERACTION_RANGE,
                            new AttributeModifier(CLAW_BLOCK_REACH_ID, blockReach, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .build();
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, mods);
        } else if (item instanceof ChimericCarapaceItem carapace) {
            ArmorItem.Type type = carapace.getType();
            EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(type.getSlot());
            String slotKey = type.getName();
            double armor = computeCarapaceArmor(type, clampedStage, tier);
            double toughness = computeCarapaceToughness(type, clampedStage, tier);
            double kbRes = computeCarapaceKnockbackResistance(type, clampedStage, tier);

            ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
                    .add(Attributes.ARMOR,
                            new AttributeModifier(rl("chimeric_carapace_armor_" + slotKey), armor, AttributeModifier.Operation.ADD_VALUE),
                            slotGroup);
            if (toughness > 0.0D) {
                builder.add(Attributes.ARMOR_TOUGHNESS,
                        new AttributeModifier(rl("chimeric_carapace_toughness_" + slotKey), toughness, AttributeModifier.Operation.ADD_VALUE),
                        slotGroup);
            }
            if (kbRes > 0.0D) {
                builder.add(Attributes.KNOCKBACK_RESISTANCE,
                        new AttributeModifier(rl("chimeric_carapace_kb_" + slotKey), kbRes, AttributeModifier.Operation.ADD_VALUE),
                        slotGroup);
            }
            switch (type) {
                case HELMET -> {
                    builder.add(TensuraAttributes.MAX_SPIRITUAL_HEALTH,
                            new AttributeModifier(rl("chimeric_carapace_shp"), computeCarapaceHelmetShp(clampedStage, tier), AttributeModifier.Operation.ADD_VALUE),
                            slotGroup);
                    builder.add(TensuraAttributes.MAGIC_RESISTANCE,
                            new AttributeModifier(rl("chimeric_carapace_mres"), computeCarapaceHelmetMagicResist(clampedStage, tier), AttributeModifier.Operation.ADD_VALUE),
                            slotGroup);
                }
                case CHESTPLATE -> {
                    builder.add(Attributes.MAX_HEALTH,
                            new AttributeModifier(rl("chimeric_carapace_hp"), computeCarapaceChestMaxHealthBonus(clampedStage, tier), AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                            slotGroup);
                    builder.add(TensuraAttributes.SPIRITUAL_HEALTH_REGENERATION,
                            new AttributeModifier(rl("chimeric_carapace_shpregen"), computeCarapaceChestShpRegen(clampedStage, tier), AttributeModifier.Operation.ADD_VALUE),
                            slotGroup);
                }
                case LEGGINGS -> {
                    builder.add(TensuraAttributes.MAX_AURA,
                            new AttributeModifier(rl("chimeric_carapace_aura"), computeCarapaceLegsAuraBonus(clampedStage, tier), AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                            slotGroup);
                    builder.add(Attributes.MOVEMENT_SPEED,
                            new AttributeModifier(rl("chimeric_carapace_speed"), computeCarapaceLegsSpeedBonus(clampedStage, tier), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
                            slotGroup);
                }
                case BOOTS -> {
                    builder.add(TensuraAttributes.AUTO_MELEE_DODGE_CHANCE,
                            new AttributeModifier(rl("chimeric_carapace_dodge"), computeCarapaceBootsMeleeDodge(clampedStage, tier), AttributeModifier.Operation.ADD_VALUE),
                            slotGroup);
                    builder.add(Attributes.SAFE_FALL_DISTANCE,
                            new AttributeModifier(rl("chimeric_carapace_safefall"), computeCarapaceBootsSafeFall(clampedStage, tier), AttributeModifier.Operation.ADD_VALUE),
                            slotGroup);
                }
                default -> {
                }
            }
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, builder.build());
        }
    }

    public static double getStoredPaidMp(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0.0D;
        }
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return Math.max(0.0D, tag.getDouble(TAG_PAID_MP));
    }

    public static void setStoredPaidMp(ItemStack stack, double paidMp) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putDouble(TAG_PAID_MP, Math.max(0.0D, paidMp));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static int getStoredKillTier(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        int stored = tag.getInt(TAG_KILL_TIER);
        return stored >= 1 && stored <= 5 ? stored : ChimeraData.computeWeaponTier(getStoredKills(stack));
    }

    public static int getStoredStage(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return Math.max(1, tag.getInt(TAG_STAGE));
    }

    public static int getStoredKills(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return Math.max(0, tag.getInt(TAG_KILLS));
    }

    public static int getStoredTier(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        int stored = tag.getInt(TAG_TIER);
        return stored >= 1 && stored <= 5 ? stored : ChimeraData.computeWeaponTier(getStoredKills(stack));
    }

    public static boolean isOwnedBy(ItemStack stack, Player player) {
        if (player == null || !isSymbioticItem(stack)) {
            return false;
        }
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.hasUUID(TAG_OWNER) && player.getUUID().equals(tag.getUUID(TAG_OWNER));
    }

    public static boolean isWearingAnyCarapace(Player player) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (isCarapaceItem(player.getItemBySlot(slot))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Refreshes all owned symbiotic items in a player's inventory/armor and removes any
     * unbound, stolen, or orphaned symbiotic items if the player lost the skill.
     */
    public static void syncAndPurgePlayerInventory(Player player) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        boolean canHold = SkillUtils.hasSkillFully(player, ModSkills.SHIFTING_FLESH.get());
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!isSymbioticItem(stack)) {
                continue;
            }
            if (!canHold || (!isOwnedBy(stack, player) && !player.isCreative())) {
                inv.setItem(i, ItemStack.EMPTY);
            } else {
                syncStackFromOwner(stack, player);
            }
        }
    }

    /**
     * Removes all symbiotic items from a player (used on death to prevent item drops/dupes).
     */
    public static void purgeAllSymbioticItems(Player player) {
        if (player == null) {
            return;
        }
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (isSymbioticItem(inv.getItem(i))) {
                inv.setItem(i, ItemStack.EMPTY);
            }
        }
    }

    private static double roundHalf(double value) {
        return Math.round(value * 2.0D) / 2.0D;
    }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, path);
    }
}
