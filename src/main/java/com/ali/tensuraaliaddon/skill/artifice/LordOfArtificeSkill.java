package com.ali.tensuraaliaddon.skill.artifice;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.networking.NetworkManager;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.TensuraSkill;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.ability.subclass.IResearcherEnchanter;
import io.github.manasmods.tensura.ability.subclass.ISpatialStorage;
import io.github.manasmods.tensura.data.TensuraTags;
import io.github.manasmods.tensura.enchantment.TensuraEnchantmentHelper;
import io.github.manasmods.tensura.menu.ResearcherEnchantingMenu;
import io.github.manasmods.tensura.menu.ResearcherStorageMenu;
import io.github.manasmods.tensura.menu.container.SpatialStorageContainer;
import io.github.manasmods.tensura.network.s2c.OpenSpatialStorageMenuPayload;
import io.github.manasmods.tensura.registry.sound.TensuraSoundEvents;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Ultimate Skill: Lord of Artifice (Senhor da Forja).
 * Evolved from mastered Godly Craftsman + Awakening (TDL/TH) + 1,500,000 EP.
 * Inherits native Researcher Enchanting GUI and Spatial Storage, with 6 active modes
 * and Mastery strictly tied to total unlocked enchantments (100% = full pool).
 */
public class LordOfArtificeSkill extends Skill implements ISpatialStorage, IResearcherEnchanter {
    public static final int MODE_STORAGE = 0;
    public static final int MODE_ENCHANTING = 1;
    public static final int MODE_DISCOVERY = 2;
    public static final int MODE_REPAIR = 3;
    public static final int MODE_EXTRACT = 4;
    public static final int MODE_WORKSHOP = 5;

    public LordOfArtificeSkill() {
        super(SkillType.ULTIMATE);
    }

    @Override
    public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "textures/skill/ultimate/lord_of_artifice.png");
    }

    @Override
    public double getDefaultAcquiringMagiculeCost() {
        return 0.0D;
    }

    @Override
    public int getMaxMastery() {
        return 100;
    }

    @Override
    public boolean canBeToggled(ManasSkillInstance instance, LivingEntity entity) {
        return false;
    }

    @Override
    public int getModes(ManasSkillInstance instance) {
        return 6;
    }

    @Override
    public int nextMode(LivingEntity entity, ManasSkillInstance instance, int mode, boolean reverse) {
        int total = getModes(instance);
        int next = reverse ? mode - 1 : mode + 1;
        if (next < 0) {
            return total - 1;
        }
        return next >= total ? 0 : next;
    }

    @Override
    public String getModeId(ManasSkillInstance instance, int mode) {
        return switch (mode) {
            case MODE_STORAGE -> "lord_of_artifice.storage";
            case MODE_ENCHANTING -> "lord_of_artifice.enchanting";
            case MODE_DISCOVERY -> "lord_of_artifice.discovery";
            case MODE_REPAIR -> "lord_of_artifice.repair";
            case MODE_EXTRACT -> "lord_of_artifice.extract";
            case MODE_WORKSHOP -> "lord_of_artifice.workshop";
            default -> super.getModeId(instance, mode);
        };
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (entity.level().isClientSide()) {
            return;
        }
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }

        switch (mode) {
            case MODE_STORAGE -> {
                IResearcherEnchanter.addSelectedEnchantments(player, ItemEnchantments.EMPTY, this, true);
                this.openSpatialStorage(player, instance);
            }
            case MODE_ENCHANTING -> {
                IResearcherEnchanter.addSelectedEnchantments(player, ItemEnchantments.EMPTY, this, true);
                if (!(player.containerMenu instanceof ResearcherEnchantingMenu)) {
                    player.closeContainer();
                    this.openEnchantingMenu(player, instance);
                    player.playNotifySound(
                            TensuraSoundEvents.SPATIAL_STORAGE.get(),
                            TensuraSkill.ABILITY_SOUND,
                            0.75F,
                            1.0F
                    );
                }
            }
            case MODE_DISCOVERY -> ArtificeEvolutionHelper.handleEnchantmentDiscovery(player, instance, MODE_DISCOVERY);
            case MODE_REPAIR -> ArtificeEvolutionHelper.handleArcaneRepairOrOverforge(player, instance, MODE_REPAIR);
            case MODE_EXTRACT -> ArtificeEvolutionHelper.handleQuickExtraction(player, instance, MODE_EXTRACT);
            case MODE_WORKSHOP -> ArtificeEvolutionHelper.handlePortableWorkshop(player);
            default -> {
            }
        }
    }

    @Override
    public SpatialStorageContainer getSpatialStorage(ManasSkillInstance instance, HolderLookup.Provider provider) {
        int slots = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ARTIFICE_STORAGE_SLOTS.get() : 108;
        int maxStack = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ARTIFICE_STORAGE_MAX_STACK.get() : 512;
        SpatialStorageContainer container = new SpatialStorageContainer(slots, maxStack);
        container.fromTag(instance.getOrCreateTag().getList("SpatialStorage", 10), provider);
        return container;
    }

    private static Method nextContainerCounterMethod;
    private static Field containerCounterField;
    private static Method initMenuMethod;
    private static boolean menuReflectionChecked = false;

    private static void ensureMenuReflection() {
        if (menuReflectionChecked) {
            return;
        }
        menuReflectionChecked = true;
        try {
            nextContainerCounterMethod = ServerPlayer.class.getDeclaredMethod("nextContainerCounter");
            nextContainerCounterMethod.setAccessible(true);
            containerCounterField = ServerPlayer.class.getDeclaredField("containerCounter");
            containerCounterField.setAccessible(true);
            initMenuMethod = ServerPlayer.class.getDeclaredMethod("initMenu", AbstractContainerMenu.class);
            initMenuMethod.setAccessible(true);
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Failed to resolve ServerPlayer menu reflection handles; falling back to default Spatial Storage menu.", t);
            nextContainerCounterMethod = null;
            containerCounterField = null;
            initMenuMethod = null;
        }
    }

    @Override
    public void openSpatialStoragePage(ServerPlayer player, LivingEntity storageOwner, ManasSkillInstance instance, int page) {
        ensureMenuReflection();
        if (nextContainerCounterMethod == null || containerCounterField == null || initMenuMethod == null) {
            ISpatialStorage.super.openSpatialStoragePage(player, storageOwner, instance, page);
            return;
        }
        try {
            nextContainerCounterMethod.invoke(player);
            int counter = containerCounterField.getInt(player);
            ManasSkill skill = instance.getSkill();
            SpatialStorageContainer container = this.getSpatialStorage(instance, storageOwner.registryAccess());
            NetworkManager.sendToPlayer(
                    player,
                    new OpenSpatialStorageMenuPayload(
                            OpenSpatialStorageMenuPayload.StorageType.RESEARCHER,
                            counter,
                            container.getContainerSize(),
                            container.getMaxStackSize(),
                            page,
                            storageOwner.getId(),
                            skill.getRegistryName()
                    )
            );
            player.containerMenu = new ResearcherStorageMenu(
                    counter,
                    player.getInventory(),
                    storageOwner,
                    container,
                    skill,
                    page
            );
            initMenuMethod.invoke(player, player.containerMenu);
            PlayerEvent.OPEN_MENU.invoker().open(player, player.containerMenu);
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Failed to open Researcher storage page for Lord of Artifice; falling back to standard storage.", t);
            ISpatialStorage.super.openSpatialStoragePage(player, storageOwner, instance, page);
        }
    }

    @Override
    public int getMaximumBonusLevel() {
        return AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ARTIFICE_MAX_BONUS_LEVEL.get() : 3;
    }

    @Override
    public List<String> getBlacklistEnchantments() {
        if (!AliAddonConfig.SPEC.isLoaded()) {
            return List.of();
        }
        List<? extends String> raw = AliAddonConfig.ARTIFICE_ENCHANTMENT_BLACKLIST.get();
        List<String> result = new ArrayList<>(raw.size());
        result.addAll(raw);
        return result;
    }

    @Override
    public List<String> getBlackListBonusLevelEnchantments() {
        return TensuraEnchantmentHelper.ENGRAVEMENT_ID_LIST;
    }

    @Override
    public float getCurseChancePerEngraving() {
        return AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ARTIFICE_CURSE_CHANCE.get().floatValue() : 0.01F;
    }

    @Override
    public boolean isAllowedToCopyEnchantments(LivingEntity entity, ItemStack stack) {
        return !EnchantmentHelper.hasTag(stack, TensuraTags.Enchantments.SEALING_CURSE);
    }
}
