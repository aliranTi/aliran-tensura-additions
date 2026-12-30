package com.ali.tensuraaliaddon.item;

import com.ali.tensuraaliaddon.client.geo.ChimericCarapaceArmorRenderer;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

/**
 * Symbiotic Living Carapace 4-piece 3D GeckoLib armor manifested by Shifting Flesh (Mode 1).
 * Armor, Toughness, Knockback Resistance, and piece-specific Tensura attributes scale dynamically
 * via ItemAttributeModifiers based on Chimera evolution stage and Living Weapon evolutionary tier.
 */
public class ChimericCarapaceItem extends ArmorItem implements GeoItem {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.chimeric_carapace.idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ChimericCarapaceItem(Holder<ArmorMaterial> material, Type type) {
        super(material, type, new Properties().stacksTo(1).durability(220).rarity(Rarity.RARE).fireResistant());
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoArmorRenderer<?> renderer;

            @Override
            public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(
                    @Nullable T livingEntity,
                    ItemStack itemStack,
                    @Nullable EquipmentSlot equipmentSlot,
                    @Nullable HumanoidModel<T> original
            ) {
                if (this.renderer == null) {
                    this.renderer = new ChimericCarapaceArmorRenderer();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "carapace_controller", 0, state -> state.setAndContinue(IDLE_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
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
