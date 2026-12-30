package com.ali.tensuraaliaddon.compat.jei;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.gateway.GatewayAdvancementLockManager;
import com.ali.tensuraaliaddon.gateway.GatewayCompletionTracker;
import com.ali.tensuraaliaddon.gateway.GatewaysTypedBridge;
import com.ali.tensuraaliaddon.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.List;

/**
 * Optional JEI plugin (also auto-loaded by EMI's built-in JEI compatibility on NeoForge 1.21.1).
 * Adds clean Info Pages for all 7 Gateway materials (drop sources), all 9 tiered Curios Relics
 * (tier exclusivity, bonuses, drawbacks), and all 19 Gateway Pearls (unlock advancements & prerequisites).
 */
@JeiPlugin
public final class AliJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_UID =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // 7 Gateway Materials — drop sources & crafting usage
        addInfo(registration, ModItems.ADAPTIVE_ESSENCE.get(), "jei.tensura_ali_addon.info.adaptive_essence");
        addInfo(registration, ModItems.USURPER_FRAGMENT.get(), "jei.tensura_ali_addon.info.usurper_fragment");
        addInfo(registration, ModItems.SOVEREIGN_CREST.get(), "jei.tensura_ali_addon.info.sovereign_crest");
        addInfo(registration, ModItems.RAW_MAGICULE_CRYSTAL.get(), "jei.tensura_ali_addon.info.raw_magicule_crystal");
        addInfo(registration, ModItems.UMBRAL_SHARD.get(), "jei.tensura_ali_addon.info.umbral_shard");
        addInfo(registration, ModItems.ARTIFICE_CORE.get(), "jei.tensura_ali_addon.info.artifice_core");
        addInfo(registration, ModItems.CHIMERIC_MARROW.get(), "jei.tensura_ali_addon.info.chimeric_marrow");
        addInfo(registration, ModItems.GATEWAY_HEART.get(), "jei.tensura_ali_addon.info.gateway_heart");
        addInfo(registration, ModItems.CHIMERA_CORE.get(), "jei.tensura_ali_addon.info.chimera_core");

        // 9 Tiered Curios Relics — slot, tier exclusivity, bonuses & drawbacks
        addInfo(registration, ModItems.ADAPTATION_CHARM.get(), "jei.tensura_ali_addon.info.adaptation_charm");
        addInfo(registration, ModItems.USURPER_SEAL.get(), "jei.tensura_ali_addon.info.usurper_seal");
        addInfo(registration, ModItems.SOVEREIGN_INSIGNIA.get(), "jei.tensura_ali_addon.info.sovereign_insignia");
        addInfo(registration, ModItems.CONDENSED_MAGICULE_CORE.get(), "jei.tensura_ali_addon.info.condensed_magicule_core");
        addInfo(registration, ModItems.UMBRAL_CLOAK.get(), "jei.tensura_ali_addon.info.umbral_cloak");
        addInfo(registration, ModItems.ARTIFICE_GAUNTLETS.get(), "jei.tensura_ali_addon.info.artifice_gauntlets");
        addInfo(registration, ModItems.ECLIPSE_RELIQUARY.get(), "jei.tensura_ali_addon.info.eclipse_reliquary");
        addInfo(registration, ModItems.SOVEREIGN_FORGE_RELIQUARY.get(), "jei.tensura_ali_addon.info.sovereign_forge_reliquary");
        addInfo(registration, ModItems.GATEWAY_SOVEREIGN_CROWN.get(), "jei.tensura_ali_addon.info.gateway_sovereign_crown");

        // Optional: Info Pages for all active Gateway Pearls when Gateways to Eternity is installed
        if (ModList.get().isLoaded("gateways")) {
            registerGatewayPearlInfos(registration);
        }
    }

    private static void addInfo(IRecipeRegistration registration, ItemLike item, String translationKey) {
        registration.addIngredientInfo(item, Component.translatable(translationKey));
    }

    private static void registerGatewayPearlInfos(IRecipeRegistration registration) {
        for (String gwId : GatewayCompletionTracker.getActiveGatewayIds()) {
            ResourceLocation gwRl = ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, gwId);
            ItemStack pearl = GatewaysTypedBridge.createPearlStack(gwRl);
            if (pearl.isEmpty()) {
                continue;
            }
            GatewayAdvancementLockManager.GatewayLockRule rule = GatewayAdvancementLockManager.getLockRule(gwRl).orElse(null);
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("jei.tensura_ali_addon.info.gateway_header",
                    Component.translatable(TensuraAliAddon.MOD_ID + "." + gwId)));
            if (rule != null && (!rule.requiredAdvancements().isEmpty() || !rule.requiredGateways().isEmpty())) {
                lines.add(Component.translatable("jei.tensura_ali_addon.info.gateway_requirements"));
                for (String adv : rule.requiredAdvancements()) {
                    lines.add(Component.literal(" - " + adv));
                }
                for (String reqGw : rule.requiredGateways()) {
                    lines.add(Component.literal(" - ")
                            .append(Component.translatable(TensuraAliAddon.MOD_ID + "." + reqGw)));
                }
            } else {
                lines.add(Component.translatable("jei.tensura_ali_addon.info.gateway_no_lock"));
            }
            registration.addItemStackInfo(pearl, lines.toArray(Component[]::new));
        }
    }
}
