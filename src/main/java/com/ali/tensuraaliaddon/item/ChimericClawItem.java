package com.ali.tensuraaliaddon.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

import java.util.List;
import java.util.Set;

/**
 * Symbiotic Living Excavator Claw manifested by Chimeric Armament (Mode 2).
 * Combines Pickaxe, Axe, Shovel, and Hoe capabilities with harvest tier (Stone -> Iron -> Diamond -> Netherite)
 * and mining speed scaling automatically with Chimera evolution stage and weaponKills.
 */
public class ChimericClawItem extends Item {
    private static final Set<ItemAbility> SUPPORTED_ABILITIES = Set.of(
            ItemAbilities.PICKAXE_DIG,
            ItemAbilities.AXE_DIG,
            ItemAbilities.SHOVEL_DIG,
            ItemAbilities.HOE_DIG,
            ItemAbilities.AXE_STRIP,
            ItemAbilities.SHOVEL_FLATTEN,
            ItemAbilities.HOE_TILL,
            ItemAbilities.SHIELD_BLOCK
    );

    public ChimericClawItem() {
        super(new Properties().stacksTo(1).durability(250).rarity(Rarity.RARE).fireResistant());
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(1, miningEntity, EquipmentSlot.MAINHAND);
        }
        return true;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(2, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
        return SUPPORTED_ABILITIES.contains(itemAbility);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (isMineableBlock(state)) {
            int stage = ChimericArmamentHelper.getStoredStage(stack);
            int tier = ChimericArmamentHelper.getStoredTier(stack);
            return ChimericArmamentHelper.computeClawMiningSpeed(stage, tier);
        }
        return 1.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        if (!isMineableBlock(state)) {
            return false;
        }
        int harvestLevel = ChimericArmamentHelper.computeClawHarvestLevel(
                ChimericArmamentHelper.getStoredStage(stack)
        );
        if (state.is(BlockTags.INCORRECT_FOR_NETHERITE_TOOL)) {
            return false;
        }
        if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) {
            return harvestLevel >= 3;
        }
        if (state.is(BlockTags.NEEDS_IRON_TOOL)) {
            return harvestLevel >= 2;
        }
        return true;
    }

    private static boolean isMineableBlock(BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                || state.is(BlockTags.MINEABLE_WITH_AXE)
                || state.is(BlockTags.MINEABLE_WITH_SHOVEL)
                || state.is(BlockTags.MINEABLE_WITH_HOE)
                || state.is(Blocks.COBWEB);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        player.startUsingItem(usedHand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();

        // 1) Axe strip logs
        BlockState modified = state.getToolModifiedState(context, ItemAbilities.AXE_STRIP, false);
        if (modified != null) {
            level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!level.isClientSide()) {
                level.setBlock(pos, modified, 11);
                if (player != null) {
                    context.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        // 2) Shift + right-click: Hoe till farmland; normal right-click: Shovel flatten path
        ItemAbility groundAbility = (player != null && player.isShiftKeyDown())
                ? ItemAbilities.HOE_TILL : ItemAbilities.SHOVEL_FLATTEN;
        modified = state.getToolModifiedState(context, groundAbility, false);
        if (modified != null && level.getBlockState(pos.above()).isAir()) {
            level.playSound(
                    player,
                    pos,
                    groundAbility == ItemAbilities.HOE_TILL ? SoundEvents.HOE_TILL : SoundEvents.SHOVEL_FLATTEN,
                    SoundSource.BLOCKS,
                    1.0F,
                    1.0F
            );
            if (!level.isClientSide()) {
                level.setBlock(pos, modified, 11);
                if (player != null) {
                    context.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int stage = ChimericArmamentHelper.getStoredStage(stack);
        int tier = ChimericArmamentHelper.getStoredTier(stack);
        int harvestLevel = ChimericArmamentHelper.computeClawHarvestLevel(stage);
        float speed = ChimericArmamentHelper.computeClawMiningSpeed(stage, tier);

        tooltip.add(Component.translatable(
                "tooltip.tensura_ali_addon.chimeric_claw.tier",
                Component.translatable("tooltip.tensura_ali_addon.chimeric_claw.level_" + harvestLevel),
                String.format("%.1f", speed)
        ).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_claw.hint")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_armament.bound")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
