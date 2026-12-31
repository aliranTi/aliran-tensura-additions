package com.ali.tensuraaliaddon.item;

import com.ali.tensuraaliaddon.client.geo.ChimericGreatswordItemRenderer;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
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
 * Symbiotic Living Greatsword ("Bonebreaker") manifested or morphed via Shifting Flesh (Mode 0 Radial Menu).
 * Two-handed colossal Darkin-inspired flesh-and-bone broadsword with Better Combat claymore support,
 * heavy charged cleave sweep, Bonebreaker impact debuffs, and 5 evolutionary visual tiers.
 */
public class ChimericGreatswordItem extends SwordItem implements GeoItem {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.chimeric_greatsword.idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ChimericGreatswordItem() {
        super(
                Tiers.NETHERITE,
                new Properties()
                        .stacksTo(1)
                        .durability(280)
                        .rarity(Rarity.RARE)
                        .fireResistant()
                        .attributes(SwordItem.createAttributes(Tiers.NETHERITE, 5, -3.1F))
        );
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private ChimericGreatswordItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new ChimericGreatswordItemRenderer();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "greatsword_controller", 0, state -> state.setAndContinue(IDLE_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.tensura_ali_addon.chimeric_greatsword");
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
        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_greatsword.heavy_sweep")
                .withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_greatsword.two_handed")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimeric_armament.bound")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
