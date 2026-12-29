package com.ali.tensuraaliaddon.item;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import com.ali.tensuraaliaddon.registry.ModSkills;
import io.github.manasmods.tensura.ability.SkillUtils;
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
import net.minecraft.world.item.component.Unbreakable;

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

    private static final ResourceLocation BLADE_DAMAGE_ID = rl("chimeric_blade_damage");
    private static final ResourceLocation BLADE_SPEED_ID = rl("chimeric_blade_speed");
    private static final ResourceLocation CLAW_DAMAGE_ID = rl("chimeric_claw_damage");
    private static final ResourceLocation CLAW_SPEED_ID = rl("chimeric_claw_speed");

    private ChimericArmamentHelper() {
    }

    public static boolean isSymbioticItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return item instanceof ChimericBladeItem
                || item instanceof ChimericClawItem
                || item instanceof ChimericCarapaceItem;
    }

    public static boolean isCarapaceItem(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof ChimericCarapaceItem;
    }

    // ==================== Pure Testable Scaling Formulas ====================

    /**
     * Living Weapon total attack damage bonus (on top of player's 1.0 base fist damage).
     * Scales smoothly with Chimera evolution stage (1..5) and weapon kills (bounded by maxBonusCap).
     */
    public static double computeBladeAttackDamage(int stage, int kills, double maxBonusCap) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        double base = 4.0D + (clampedStage - 1) * 1.5D;
        return base + ChimeraData.computeWeaponDamageBonus(kills, maxBonusCap);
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
     * Next kill threshold for Living Weapon evolutionary tiers (0 when already at Tier 5).
     */
    public static int getNextWeaponTierKills(int tier) {
        return switch (tier) {
            case 1 -> 15;
            case 2 -> 60;
            case 3 -> 150;
            case 4 -> 350;
            default -> 0;
        };
    }

    /**
     * Living Carapace armor rating for a single piece (scales with stage 1..5 and weapon tier 1..5).
     * Full set ranges from ~8.5 armor (Stage 1 / Tier 1) to ~28.5 armor (Stage 5 / Tier 5).
     */
    public static double computeCarapaceArmor(ArmorItem.Type type, int stage, int tier) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        int clampedTier = Math.max(1, Math.min(5, tier));
        // Normalized 0.0 .. 1.0 progression across stage (60% weight) + tier (40% weight)
        double progress = ((clampedStage - 1) / 4.0D) * 0.60D + ((clampedTier - 1) / 4.0D) * 0.40D;
        return switch (type) {
            case HELMET -> roundHalf(1.5D + progress * 3.5D);      // 1.5 -> 5.0
            case CHESTPLATE -> roundHalf(3.0D + progress * 7.0D);  // 3.0 -> 10.0
            case LEGGINGS -> roundHalf(2.5D + progress * 6.0D);    // 2.5 -> 8.5
            case BOOTS -> roundHalf(1.5D + progress * 3.5D);       // 1.5 -> 5.0
            default -> 2.0D;
        };
    }

    /**
     * Living Carapace per-piece Armor Toughness (0.0 at Stage 1/Tier 1 up to 4.0 per piece at Stage 5/Tier 5).
     */
    public static double computeCarapaceToughness(int stage, int tier) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        int clampedTier = Math.max(1, Math.min(5, tier));
        double progress = ((clampedStage - 1) / 4.0D) * 0.60D + ((clampedTier - 1) / 4.0D) * 0.40D;
        return roundHalf(progress * 4.0D);
    }

    /**
     * Living Carapace per-piece Knockback Resistance (starts at Stage 3+, up to 0.10 per piece / 0.40 total).
     */
    public static double computeCarapaceKnockbackResistance(int stage, int tier) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        int clampedTier = Math.max(1, Math.min(5, tier));
        if (clampedStage < 3 && clampedTier < 3) {
            return 0.0D;
        }
        double score = Math.max(clampedStage, clampedTier);
        if (score >= 5) {
            return 0.10D;
        }
        if (score >= 4) {
            return 0.06D;
        }
        return 0.03D;
    }

    /**
     * Living Excavator Claw mining harvest level:
     * 1 = Stone (Stage 1 / Tier 1)
     * 2 = Iron (Stage 2 or Tier 2)
     * 3 = Diamond (Stage 3 or Tier 3)
     * 4 = Netherite (Stage 4+ or Tier 4+)
     */
    public static int computeClawHarvestLevel(int stage, int tier) {
        int effective = Math.max(Math.max(1, stage), Math.max(1, tier));
        return Math.min(4, effective);
    }

    /**
     * Living Excavator Claw block breaking speed (scales smoothly from 5.0F at level 1 up to 14.0F at Stage 5 / Tier 5).
     */
    public static float computeClawMiningSpeed(int stage, int tier) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        int clampedTier = Math.max(1, Math.min(5, tier));
        return (float) (5.0D + (clampedStage - 1) * 1.4D + (clampedTier - 1) * 0.85D);
    }

    public static double computeClawAttackDamage(int stage, int kills, double maxBonusCap) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        return 3.0D + (clampedStage - 1) * 1.0D + ChimeraData.computeWeaponDamageBonus(kills, maxBonusCap) * 0.45D;
    }

    // ==================== Stack Stamping & Data Readers ====================

    public static ItemStack createBoundStack(Item item, Player owner) {
        ItemStack stack = new ItemStack(item);
        syncStackFromOwner(stack, owner);
        return stack;
    }

    public static void syncStackFromOwner(ItemStack stack, Player owner) {
        if (!isSymbioticItem(stack) || owner == null) {
            return;
        }
        int stage = Math.max(1, ChimeraRaceHandler.getChimeraStage(owner));
        ChimeraData data = owner.getData(ModAttachments.CHIMERA_DATA);
        int kills = data.getWeaponKills();
        double maxBonus = AliAddonConfig.SPEC.isLoaded()
                ? AliAddonConfig.CHIMERA_WEAPON_MAX_DAMAGE_BONUS.get() : 40.0D;
        stampSymbioticStack(stack, owner.getUUID(), stage, kills, maxBonus);
    }

    public static void stampSymbioticStack(ItemStack stack, UUID ownerUuid, int stage, int kills, double maxBonusCap) {
        int clampedStage = Math.max(1, Math.min(5, stage));
        int clampedKills = Math.max(0, kills);
        int tier = ChimeraData.computeWeaponTier(clampedKills);

        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        boolean unchanged = tag.hasUUID(TAG_OWNER)
                && ownerUuid.equals(tag.getUUID(TAG_OWNER))
                && tag.getInt(TAG_STAGE) == clampedStage
                && tag.getInt(TAG_KILLS) == clampedKills
                && tag.getInt(TAG_TIER) == tier
                && stack.has(DataComponents.UNBREAKABLE)
                && stack.has(DataComponents.ATTRIBUTE_MODIFIERS);
        if (unchanged) {
            return;
        }

        tag.putUUID(TAG_OWNER, ownerUuid);
        tag.putInt(TAG_STAGE, clampedStage);
        tag.putInt(TAG_KILLS, clampedKills);
        tag.putInt(TAG_TIER, tier);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        stack.set(DataComponents.UNBREAKABLE, new Unbreakable(false));

        Item item = stack.getItem();
        if (item instanceof ChimericBladeItem) {
            double dmg = computeBladeAttackDamage(clampedStage, clampedKills, maxBonusCap);
            double spd = computeBladeAttackSpeed(clampedStage, tier);
            ItemAttributeModifiers mods = ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE,
                            new AttributeModifier(BLADE_DAMAGE_ID, dmg, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_SPEED,
                            new AttributeModifier(BLADE_SPEED_ID, spd, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .build();
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, mods);
        } else if (item instanceof ChimericClawItem) {
            double dmg = computeClawAttackDamage(clampedStage, clampedKills, maxBonusCap);
            ItemAttributeModifiers mods = ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE,
                            new AttributeModifier(CLAW_DAMAGE_ID, dmg, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_SPEED,
                            new AttributeModifier(CLAW_SPEED_ID, -2.8D, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .build();
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, mods);
        } else if (item instanceof ChimericCarapaceItem carapace) {
            ArmorItem.Type type = carapace.getType();
            EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(type.getSlot());
            String slotKey = type.getName();
            double armor = computeCarapaceArmor(type, clampedStage, tier);
            double toughness = computeCarapaceToughness(clampedStage, tier);
            double kbRes = computeCarapaceKnockbackResistance(clampedStage, tier);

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
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, builder.build());
        }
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
