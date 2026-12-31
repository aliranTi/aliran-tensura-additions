package com.ali.tensuraaliaddon.item;

import com.ali.tensuraaliaddon.client.geo.ChimericShieldItemRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

/**
 * Symbiotic Living Flesh Shield ("Rib Aegis") manifested directly in the Offhand via Shifting Flesh (Mode 3).
 * Features passive thorns-like bone spikes on every melee block and a timed Perfect Parry window
 * that bursts articulated spikes forward for high reflected damage, stun, and MP/AP recovery.
 * Remains safely equipped when morphing to two-handed Living Weapons (e.g. Bonebreaker),
 * temporarily disabling blocking until a one-handed weapon or empty hand is held.
 */
public class ChimericShieldItem extends Item implements GeoItem {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.chimeric_shield.idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ChimericShieldItem() {
        super(new Properties()
                .stacksTo(1)
                .durability(320)
                .rarity(Rarity.RARE)
                .fireResistant());
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private ChimericShieldItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new ChimericShieldItemRenderer();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "shield_controller", 0, state -> state.setAndContinue(IDLE_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.tensura_ali_addon.chimeric_shield");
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
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return false;
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
        return ItemAbilities.SHIELD_BLOCK.equals(itemAbility);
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
        InteractionHand otherHand = (usedHand == InteractionHand.OFF_HAND)
                ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (ChimericArmamentHelper.isTwoHandedLivingWeapon(player.getItemInHand(otherHand))) {
            if (!level.isClientSide()) {
                player.displayClientMessage(
                        Component.translatable("message.tensura_ali_addon.rib_aegis_blocked_two_handed")
                                .withStyle(ChatFormatting.YELLOW),
                        true
                );
            }
            return InteractionResultHolder.pass(stack);
        }
        player.startUsingItem(usedHand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int stage = ChimericArmamentHelper.getStoredStage(stack);
        int tier = ChimericArmamentHelper.getStoredTier(stack);
        int parryPct = (int) Math.round(ChimericArmamentHelper.computeParrySpikeRatio(stage, tier) * 100.0D);

        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_shield.tier", tier, stage)
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_shield.parry_burst", parryPct)
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_armament.bound")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
