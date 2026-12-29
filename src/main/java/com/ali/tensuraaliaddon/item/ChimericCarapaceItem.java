package com.ali.tensuraaliaddon.item;

import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Symbiotic Living Carapace 4-piece armor manifested by Chimeric Armament (Mode 1).
 * Armor, Toughness, and Knockback Resistance scale dynamically via ItemAttributeModifiers
 * based on Chimera evolution stage and Living Weapon evolutionary tier.
 */
public class ChimericCarapaceItem extends ArmorItem {
    public ChimericCarapaceItem(Holder<ArmorMaterial> material, Type type) {
        super(material, type, new Properties().stacksTo(1).durability(220).rarity(Rarity.RARE).fireResistant());
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return ChimericArmamentHelper.getStoredTier(stack) >= 4;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
        return getType() == Type.CHESTPLATE && ChimeraRaceHandler.canUseChimeraElytraFlight(entity);
    }

    @Override
    public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
        return getType() == Type.CHESTPLATE && ChimeraRaceHandler.canUseChimeraElytraFlight(entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int stage = ChimericArmamentHelper.getStoredStage(stack);
        int tier = ChimericArmamentHelper.getStoredTier(stack);
        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_carapace.scaling", stage, tier)
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_armament.bound")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
