package com.ali.tensuraaliaddon.skill.artifice;

import com.ali.tensuraaliaddon.advancement.AliAdvancementHelper;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.ali.tensuraaliaddon.relic.RelicEffectHandler;
import dev.architectury.event.EventResult;
import dev.architectury.registry.menu.MenuRegistry;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.TensuraSkill;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.ability.subclass.IResearcherEnchanter;
import io.github.manasmods.tensura.ability.subclass.ISpatialStorage;
import io.github.manasmods.tensura.block.SmithingBenchBlock;
import io.github.manasmods.tensura.data.TensuraTags;
import io.github.manasmods.tensura.event.TensuraEntityEvents;
import io.github.manasmods.tensura.menu.ResearcherEnchantingMenu;
import io.github.manasmods.tensura.menu.SmithingBenchMenu;
import io.github.manasmods.tensura.menu.container.SpatialStorageContainer;
import io.github.manasmods.tensura.registry.skill.UniqueSkills;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.ItemHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core evolution, mastery sync, and active mode logic for the Forge & Creation line:
 * Researcher -> Godly Craftsman -> Lord of Artifice (Ultimate).
 */
public final class ArtificeEvolutionHelper {
    private static final int PERIODIC_CHECK_INTERVAL_TICKS = 40;
    private static final int MASTERY_SYNC_INTERVAL_TICKS = 20;

    private static final Set<UUID> PENDING_CHECKS = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> IN_EVOLUTION = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> IN_MASTERY_SYNC = ConcurrentHashMap.newKeySet();

    private static volatile Registry<Enchantment> cachedPoolRegistry;
    private static volatile Set<String> cachedPoolBlacklist;
    private static volatile List<Holder.Reference<Enchantment>> cachedEligiblePool;

    private ArtificeEvolutionHelper() {
    }

    public static void registerEvents(IEventBus forgeBus) {
        SkillEvents.SKILL_MASTERY.register((instance, entity, newMastery) -> {
            if (!(entity instanceof ServerPlayer player) || player.level().isClientSide() || instance == null) {
                return EventResult.pass();
            }
            ManasSkill skill = instance.getSkill();
            if (skill.equals(UniqueSkills.GODLY_CRAFTSMAN.get()) || skill.equals(UniqueSkills.RESEARCHER.get())) {
                if (newMastery != null && newMastery.get() != null && newMastery.get() >= instance.getMaxMastery()) {
                    PENDING_CHECKS.add(player.getUUID());
                }
            } else if (skill.equals(ModSkills.LORD_OF_ARTIFICE.get())) {
                // Strictly tie Lord of Artifice mastery to unlocked enchantments only:
                // intercept any external mastery increments (e.g. ResearcherEnchantingMenu.addSkillMastery).
                if (!IN_MASTERY_SYNC.contains(player.getUUID()) && newMastery != null) {
                    double exact = computeEnchantmentMastery(player, instance);
                    newMastery.set(exact);
                }
            }
            return EventResult.pass();
        });

        SkillEvents.UNLOCK_SKILL.register((instance, entity, message) -> {
            if (entity instanceof ServerPlayer player && !player.level().isClientSide() && instance != null) {
                ManasSkill skill = instance.getSkill();
                if (skill.equals(UniqueSkills.GODLY_CRAFTSMAN.get()) || skill.equals(UniqueSkills.RESEARCHER.get())) {
                    PENDING_CHECKS.add(player.getUUID());
                } else if (skill.equals(ModSkills.LORD_OF_ARTIFICE.get())) {
                    syncEnchantmentMastery(player, instance, false);
                }
            }
            return EventResult.pass();
        });

        TensuraEntityEvents.AWAKENING_EVENT.register((entity, canAwaken) -> {
            if (entity instanceof ServerPlayer player && !player.level().isClientSide()) {
                PENDING_CHECKS.add(player.getUUID());
            }
            return EventResult.pass();
        });

        forgeBus.addListener(ArtificeEvolutionHelper::onPlayerTick);
        forgeBus.addListener(ArtificeEvolutionHelper::onContainerClosed);
        forgeBus.addListener(ArtificeEvolutionHelper::onPlayerLoggedOut);
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() != null) {
            UUID id = event.getEntity().getUUID();
            PENDING_CHECKS.remove(id);
            IN_EVOLUTION.remove(id);
            IN_MASTERY_SYNC.remove(id);
        }
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }

        // Only poll enchantment mastery while the player actually has the Researcher Enchanting Menu open
        // and hasn't mastered the grimoire yet (container close, active modes, and unlock events already sync).
        if ((player.tickCount % MASTERY_SYNC_INTERVAL_TICKS) == 0
                && player.containerMenu instanceof ResearcherEnchantingMenu) {
            SkillStorage storage = SkillAPI.getSkillsFrom(player);
            storage.getSkill(ModSkills.LORD_OF_ARTIFICE.get()).ifPresent(inst -> {
                if (inst.getMastery() >= 0.0D && inst.getMastery() < 100.0D) {
                    syncEnchantmentMastery(player, inst, true);
                }
            });
        }

        boolean pending = PENDING_CHECKS.remove(player.getUUID());
        if (!pending && (player.tickCount % PERIODIC_CHECK_INTERVAL_TICKS) != 0) {
            return;
        }
        if (meetsUltimateRequirements(player)) {
            tryAcquireLordOfArtifice(player);
        }
    }

    private static void onContainerClosed(PlayerContainerEvent.Close event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        storage.getSkill(ModSkills.LORD_OF_ARTIFICE.get()).ifPresent(inst -> {
            if (inst.getMastery() >= 0.0D) {
                syncEnchantmentMastery(player, inst, true);
            }
        });
    }

    // ==================== Evolution Requirements & Acquisition ====================

    public static boolean meetsUltimateRequirements(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        if (SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_ARTIFICE.get())) {
            return false;
        }

        if (AliAddonConfig.ARTIFICE_REQUIRE_GODLY_CRAFTSMAN_MASTERED.get()) {
            if (!SkillUtils.isSkillMastered(entity, UniqueSkills.GODLY_CRAFTSMAN.get())) {
                return false;
            }
        } else {
            boolean researcherMastered = SkillUtils.isSkillMastered(entity, UniqueSkills.RESEARCHER.get());
            boolean hasGodly = SkillUtils.hasSkillFully(entity, UniqueSkills.GODLY_CRAFTSMAN.get());
            if (!researcherMastered && !hasGodly) {
                return false;
            }
        }

        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        if (AliAddonConfig.ARTIFICE_REQUIRE_AWAKENING.get()) {
            if (!(existence.isTrueDemonLord() || existence.isTrueHero())) {
                return false;
            }
        }

        double minEp = AliAddonConfig.ARTIFICE_MIN_EP.get();
        return !(minEp > 0.0D && existence.getEP() < minEp);
    }

    public static boolean tryAcquireLordOfArtifice(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return false;
        }
        UUID uuid = entity.getUUID();
        if (!IN_EVOLUTION.add(uuid)) {
            return false;
        }
        try {
            if (!meetsUltimateRequirements(entity)) {
                return false;
            }
            SkillStorage storage = SkillAPI.getSkillsFrom(entity);
            LordOfArtificeSkill ultimateSkill = ModSkills.LORD_OF_ARTIFICE.get();

            // Snapshot Researcher & Godly Craftsman instances before replacement
            Optional<ManasSkillInstance> researcherOpt = storage.getSkill(UniqueSkills.RESEARCHER.get());
            Optional<ManasSkillInstance> godlyOpt = storage.getSkill(UniqueSkills.GODLY_CRAFTSMAN.get());

            ItemEnchantments.Mutable mergedEnchants = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
            researcherOpt.ifPresent(inst -> mergeEnchantmentsInto(
                    mergedEnchants, IResearcherEnchanter.getAllEnchantments(entity, inst)));
            godlyOpt.ifPresent(inst -> mergeEnchantmentsInto(
                    mergedEnchants, IResearcherEnchanter.getAllEnchantments(entity, inst)));

            TensuraSkillInstance newInst = new TensuraSkillInstance(ultimateSkill);
            newInst.setMastery(0.0D);

            boolean learned = SkillHelper.learnSkill(entity, newInst, -1, Component.empty());
            if (!learned && !SkillUtils.hasSkillFully(entity, ultimateSkill)) {
                storage.learnSkill(newInst, Component.empty());
            }
            Optional<ManasSkillInstance> finalOpt = storage.getSkill(ultimateSkill);
            if (finalOpt.isEmpty()) {
                return false;
            }
            ManasSkillInstance learnedInst = finalOpt.get();

            // 1) Migrate all stored enchantments from Researcher & Godly Craftsman
            if (!mergedEnchants.keySet().isEmpty()) {
                IResearcherEnchanter.addEnchantments(entity, mergedEnchants, ultimateSkill);
            }

            // 2) Migrate all Spatial Storage items from Researcher & Godly Craftsman
            boolean replaceBase = AliAddonConfig.ARTIFICE_REPLACE_BASE_SKILLS.get();
            researcherOpt.ifPresent(fromInst -> migrateSpatialItems(entity, fromInst, learnedInst, ultimateSkill, replaceBase));
            godlyOpt.ifPresent(fromInst -> migrateSpatialItems(entity, fromInst, learnedInst, ultimateSkill, replaceBase));

            if (replaceBase) {
                storage.forgetSkill(UniqueSkills.RESEARCHER.get());
                storage.forgetSkill(UniqueSkills.GODLY_CRAFTSMAN.get());
            }

            // 3) Synchronize Mastery strictly from unlocked enchantments
            syncEnchantmentMastery(entity, learnedInst, false);
            learnedInst.markDirty();
            storage.markDirty();

            MutableComponent msg = Component.translatable("message.tensura_ali_addon.artifice_evolved", ultimateSkill.getName())
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
            sendChat(entity, msg);
            sendActionBar(entity, msg);
            entity.level().playSound(
                    null,
                    entity.getX(),
                    entity.getY(),
                    entity.getZ(),
                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                    SoundSource.PLAYERS,
                    1.0F,
                    1.0F
            );
            return true;
        } finally {
            IN_EVOLUTION.remove(uuid);
        }
    }

    private static void mergeEnchantmentsInto(ItemEnchantments.Mutable target, ItemEnchantments source) {
        if (source == null || source.isEmpty()) {
            return;
        }
        for (Holder<Enchantment> holder : source.keySet()) {
            int level = source.getLevel(holder);
            if (level > target.getLevel(holder)) {
                target.set(holder, level);
            }
        }
    }

    private static void migrateSpatialItems(
            LivingEntity entity,
            ManasSkillInstance fromInst,
            ManasSkillInstance toInst,
            LordOfArtificeSkill toSkill,
            boolean clearSource
    ) {
        if (!(fromInst.getSkill() instanceof ISpatialStorage fromStorage)) {
            return;
        }
        SpatialStorageContainer src = fromStorage.getSpatialStorage(fromInst, entity.registryAccess());
        SpatialStorageContainer dst = toSkill.getSpatialStorage(toInst, entity.registryAccess());
        boolean changedDst = false;
        boolean changedSrc = false;

        for (int i = 0; i < src.getContainerSize(); i++) {
            ItemStack stack = src.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack remaining = dst.addItem(stack.copy());
            changedDst = true;
            if (!remaining.isEmpty()) {
                if (!(entity instanceof Player p) || !p.addItem(remaining)) {
                    ItemHelper.dropItem(entity, entity.getRandom(), remaining, 10, 0.4F);
                }
            }
            if (clearSource) {
                src.setItem(i, ItemStack.EMPTY);
                changedSrc = true;
            }
        }

        if (changedDst) {
            toSkill.saveContainer(toInst, entity, dst);
        }
        if (changedSrc) {
            fromStorage.saveContainer(fromInst, entity, src);
        }
    }

    // ==================== Enchantment Pool & Strict Mastery Sync ====================

    public record EnchantmentProgress(int unlockedCount, int totalPool, double masteryPercent) {
    }

    public static List<Holder.Reference<Enchantment>> getEligibleEnchantmentPool(LivingEntity entity) {
        Registry<Enchantment> registry = entity.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        Set<String> blacklist = Set.copyOf(ModSkills.LORD_OF_ARTIFICE.get().getBlacklistEnchantments());
        List<Holder.Reference<Enchantment>> cached = cachedEligiblePool;
        if (cached != null && cachedPoolRegistry == registry && blacklist.equals(cachedPoolBlacklist)) {
            return cached;
        }
        List<Holder.Reference<Enchantment>> pool = new ArrayList<>();
        registry.holders().forEach(holder -> {
            if (holder.is(EnchantmentTags.CURSE) || holder.is(TensuraTags.Enchantments.SEALING_CURSE)) {
                return;
            }
            if (blacklist.contains(holder.getRegisteredName())) {
                return;
            }
            pool.add(holder);
        });
        List<Holder.Reference<Enchantment>> immutable = List.copyOf(pool);
        cachedPoolRegistry = registry;
        cachedPoolBlacklist = blacklist;
        cachedEligiblePool = immutable;
        return immutable;
    }

    public static EnchantmentProgress getEnchantmentProgress(LivingEntity entity, ManasSkillInstance instance) {
        List<Holder.Reference<Enchantment>> pool = getEligibleEnchantmentPool(entity);
        int total = pool.size();
        if (total <= 0) {
            return new EnchantmentProgress(0, 0, 100.0D);
        }
        ItemEnchantments stored = IResearcherEnchanter.getAllEnchantments(entity, instance);
        int unlocked = 0;
        for (Holder.Reference<Enchantment> holder : pool) {
            if (stored.getLevel(holder) > 0) {
                unlocked++;
            }
        }
        double mastery;
        if (unlocked >= total) {
            mastery = 100.0D;
        } else {
            mastery = Math.min(99.0D, Math.floor((unlocked * 100.0D) / total));
        }
        return new EnchantmentProgress(unlocked, total, mastery);
    }

    public static double computeEnchantmentMastery(LivingEntity entity, ManasSkillInstance instance) {
        return getEnchantmentProgress(entity, instance).masteryPercent();
    }

    public static EnchantmentProgress syncEnchantmentMastery(LivingEntity entity, ManasSkillInstance instance, boolean announceOnMastered) {
        if (entity == null || instance == null || entity.level().isClientSide()) {
            return new EnchantmentProgress(0, 0, 0.0D);
        }
        UUID uuid = entity.getUUID();
        if (!IN_MASTERY_SYNC.add(uuid)) {
            return getEnchantmentProgress(entity, instance);
        }
        try {
            double oldMastery = instance.getMastery();
            EnchantmentProgress progress = getEnchantmentProgress(entity, instance);
            double targetMastery = progress.masteryPercent();
            if (Math.abs(oldMastery - targetMastery) >= 0.001D) {
                instance.setMastery(targetMastery);
                instance.markDirty();
                SkillAPI.getSkillsFrom(entity).markDirty();

                if (targetMastery >= 100.0D && entity instanceof ServerPlayer sp) {
                    AliAdvancementHelper.award(sp, AliAdvancementHelper.ADV_ARTIFICE_GRIMOIRE_COMPLETE);
                }

                if (announceOnMastered && oldMastery < 100.0D && targetMastery >= 100.0D) {
                    MutableComponent msg = Component.translatable(
                            "message.tensura_ali_addon.artifice_mastered",
                            ModSkills.LORD_OF_ARTIFICE.get().getName()
                    ).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                    sendChat(entity, msg);
                    sendActionBar(entity, msg);
                    entity.level().playSound(
                            null,
                            entity.getX(),
                            entity.getY(),
                            entity.getZ(),
                            SoundEvents.PLAYER_LEVELUP,
                            SoundSource.PLAYERS,
                            1.0F,
                            1.1F
                    );
                }
            }
            return progress;
        } finally {
            IN_MASTERY_SYNC.remove(uuid);
        }
    }

    // ==================== Mode 3: Enchantment Discovery ====================

    public static void handleEnchantmentDiscovery(ServerPlayer player, ManasSkillInstance instance, int modeIndex) {
        if (player.isShiftKeyDown()) {
            showGrimoireMissingRadar(player, instance);
            return;
        }
        LordOfArtificeSkill skill = ModSkills.LORD_OF_ARTIFICE.get();
        boolean mastered = instance.isMastered(player);

        double baseMp = AliAddonConfig.ARTIFICE_DISCOVERY_MP_COST.get();
        double mpCost = RelicEffectHandler.getAdjustedArtificeMpCost(player, mastered ? (baseMp * 0.5D) : baseMp);
        int baseCd = AliAddonConfig.ARTIFICE_DISCOVERY_COOLDOWN_SECONDS.get();
        int cooldownSeconds = RelicEffectHandler.getAdjustedArtificeCooldownSeconds(player, mastered ? Math.max(5, baseCd / 2) : baseCd);

        List<Holder.Reference<Enchantment>> pool = getEligibleEnchantmentPool(player);
        ItemEnchantments stored = IResearcherEnchanter.getAllEnchantments(player, instance);

        List<Holder.Reference<Enchantment>> missing = new ArrayList<>();
        for (Holder.Reference<Enchantment> holder : pool) {
            if (stored.getLevel(holder) <= 0) {
                missing.add(holder);
            }
        }

        if (!missing.isEmpty()) {
            if (!consumeMagicules(player, mpCost)) {
                sendActionBar(player, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost)
                        .withStyle(ChatFormatting.RED));
                return;
            }
            Holder.Reference<Enchantment> chosen = missing.get(player.getRandom().nextInt(missing.size()));
            ItemEnchantments.Mutable addition = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
            addition.set(chosen, 1);

            IResearcherEnchanter.addEnchantments(player, addition, skill);
            syncEnchantmentMastery(player, instance, true);
            EnchantmentProgress progress = getEnchantmentProgress(player, instance);

            instance.setCoolDown(cooldownSeconds, modeIndex);
            instance.markDirty();

            Component enchName = Enchantment.getFullname(chosen, 1);
            MutableComponent msg = Component.translatable(
                    "message.tensura_ali_addon.artifice_discovered",
                    enchName,
                    progress.unlockedCount(),
                    progress.totalPool(),
                    (int) progress.masteryPercent()
            ).withStyle(ChatFormatting.GOLD);
            sendChat(player, msg);
            sendActionBar(player, msg);
            playForgeFX(player, SoundEvents.ENCHANTMENT_TABLE_USE, 1.15F);
            return;
        }

        // 100% pool complete: upgrade a random stored enchantment by +1 level up to the native GUI bonus cap!
        Set<String> bonusBlacklist = new HashSet<>(skill.getBlackListBonusLevelEnchantments());
        List<Holder.Reference<Enchantment>> upgradeable = new ArrayList<>();
        for (Holder.Reference<Enchantment> holder : pool) {
            if (bonusBlacklist.contains(holder.getRegisteredName())) {
                continue;
            }
            int currentLevel = stored.getLevel(holder);
            int cap = skill.getMaxLevel(holder);
            if (currentLevel > 0 && currentLevel < cap) {
                upgradeable.add(holder);
            }
        }

        if (upgradeable.isEmpty()) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.artifice_all_maxed")
                    .withStyle(ChatFormatting.GREEN));
            return;
        }

        if (!consumeMagicules(player, mpCost)) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost)
                    .withStyle(ChatFormatting.RED));
            return;
        }

        Holder.Reference<Enchantment> chosen = upgradeable.get(player.getRandom().nextInt(upgradeable.size()));
        int oldLevel = stored.getLevel(chosen);
        int newLevel = oldLevel + 1;

        ItemEnchantments.Mutable upgrade = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        upgrade.set(chosen, newLevel);
        IResearcherEnchanter.addEnchantments(player, upgrade, skill);

        instance.setCoolDown(cooldownSeconds, modeIndex);
        instance.markDirty();

        MutableComponent msg = Component.translatable(
                "message.tensura_ali_addon.artifice_upgraded",
                Enchantment.getFullname(chosen, newLevel)
        ).withStyle(ChatFormatting.AQUA);
        sendChat(player, msg);
        sendActionBar(player, msg);
        playForgeFX(player, SoundEvents.ANVIL_USE, 1.2F);
    }

    private static void showGrimoireMissingRadar(ServerPlayer player, ManasSkillInstance instance) {
        List<Holder.Reference<Enchantment>> pool = getEligibleEnchantmentPool(player);
        ItemEnchantments stored = IResearcherEnchanter.getAllEnchantments(player, instance);
        List<Holder.Reference<Enchantment>> missing = new ArrayList<>();
        for (Holder.Reference<Enchantment> holder : pool) {
            if (stored.getLevel(holder) <= 0) {
                missing.add(holder);
            }
        }
        EnchantmentProgress progress = getEnchantmentProgress(player, instance);
        if (missing.isEmpty()) {
            sendChat(player, Component.translatable(
                    "message.tensura_ali_addon.artifice_radar_complete",
                    progress.unlockedCount(), progress.totalPool()
            ).withStyle(ChatFormatting.GOLD));
            return;
        }

        sendChat(player, Component.translatable(
                "message.tensura_ali_addon.artifice_radar_header",
                progress.unlockedCount(), progress.totalPool(), (int) progress.masteryPercent(), missing.size()
        ).withStyle(ChatFormatting.GOLD));

        int limit = Math.min(5, missing.size());
        MutableComponent samples = Component.empty();
        for (int i = 0; i < limit; i++) {
            if (i > 0) {
                samples.append(Component.literal(", ").withStyle(ChatFormatting.DARK_GRAY));
            }
            samples.append(Enchantment.getFullname(missing.get(i), 1).copy().withStyle(ChatFormatting.AQUA));
        }
        sendChat(player, Component.translatable(
                "message.tensura_ali_addon.artifice_radar_samples", samples
        ).withStyle(ChatFormatting.GRAY));
    }

    // ==================== Mode 4: Arcane Repair & Supreme Overforge ====================

    public static void handleArcaneRepairOrOverforge(ServerPlayer player, ManasSkillInstance instance, int modeIndex) {
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.artifice_no_item")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        if (player.isShiftKeyDown()) {
            handleSupremeOverforge(player, instance, held, modeIndex);
            return;
        }

        boolean needsRepair = held.isDamageableItem() && held.getDamageValue() > 0;
        int repairCost = held.getOrDefault(DataComponents.REPAIR_COST, 0);
        boolean hasAnvilPenalty = repairCost > 0;

        if (!needsRepair && !hasAnvilPenalty) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.artifice_already_pristine")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        boolean mastered = instance.isMastered(player);
        double baseMp = AliAddonConfig.ARTIFICE_REPAIR_MP_COST.get();
        double mpCost = RelicEffectHandler.getAdjustedArtificeMpCost(player, mastered ? (baseMp * 0.5D) : baseMp);

        if (!consumeMagicules(player, mpCost)) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost)
                    .withStyle(ChatFormatting.RED));
            return;
        }

        if (needsRepair) {
            held.setDamageValue(0);
        }
        if (hasAnvilPenalty) {
            held.remove(DataComponents.REPAIR_COST);
        }

        instance.setCoolDown(AliAddonConfig.ARTIFICE_REPAIR_COOLDOWN_SECONDS.get(), modeIndex);
        instance.markDirty();

        sendActionBar(player, Component.translatable("message.tensura_ali_addon.artifice_repaired", held.getHoverName())
                .withStyle(ChatFormatting.GREEN));
        playForgeFX(player, SoundEvents.ANVIL_USE, 1.3F);
    }

    private static void handleSupremeOverforge(ServerPlayer player, ManasSkillInstance instance, ItemStack held, int modeIndex) {
        if (!instance.isMastered(player)) {
            EnchantmentProgress progress = getEnchantmentProgress(player, instance);
            sendActionBar(player, Component.translatable(
                    "message.tensura_ali_addon.artifice_overforge_requires_mastery",
                    progress.unlockedCount(),
                    progress.totalPool(),
                    (int) progress.masteryPercent()
            ).withStyle(ChatFormatting.RED));
            return;
        }

        LordOfArtificeSkill skill = ModSkills.LORD_OF_ARTIFICE.get();
        Set<String> blacklist = new HashSet<>(skill.getBlacklistEnchantments());
        Set<String> bonusBlacklist = new HashSet<>(skill.getBlackListBonusLevelEnchantments());
        int overforgeBonus = AliAddonConfig.ARTIFICE_OVERFORGE_MAX_BONUS_LEVEL.get();

        boolean isBook = held.is(Items.ENCHANTED_BOOK);
        ItemEnchantments current = isBook
                ? held.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY)
                : EnchantmentHelper.getEnchantmentsForCrafting(held);

        ItemEnchantments.Mutable updated = new ItemEnchantments.Mutable(current);
        int cleansed = 0;
        int upgraded = 0;

        List<Holder<Enchantment>> keys = new ArrayList<>(current.keySet());
        for (Holder<Enchantment> holder : keys) {
            if (holder.is(EnchantmentTags.CURSE) || holder.is(TensuraTags.Enchantments.SEALING_CURSE)) {
                updated.set(holder, 0);
                cleansed++;
                continue;
            }
            String id = holder.getRegisteredName();
            if (blacklist.contains(id) || bonusBlacklist.contains(id)) {
                continue;
            }
            int lvl = current.getLevel(holder);
            int cap = holder.value().getMaxLevel() + overforgeBonus;
            if (lvl > 0 && lvl < cap) {
                updated.set(holder, lvl + 1);
                upgraded++;
            }
        }

        boolean needsRepair = held.isDamageableItem() && held.getDamageValue() > 0;
        boolean hasAnvilPenalty = held.getOrDefault(DataComponents.REPAIR_COST, 0) > 0;

        if (upgraded == 0 && cleansed == 0 && !needsRepair && !hasAnvilPenalty) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.artifice_overforge_nothing")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        double mpCost = RelicEffectHandler.getAdjustedArtificeMpCost(player, AliAddonConfig.ARTIFICE_OVERFORGE_MP_COST.get());
        if (!consumeMagicules(player, mpCost)) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost)
                    .withStyle(ChatFormatting.RED));
            return;
        }

        if (needsRepair) {
            held.setDamageValue(0);
        }
        if (hasAnvilPenalty) {
            held.remove(DataComponents.REPAIR_COST);
        }
        if (upgraded > 0 || cleansed > 0) {
            ItemEnchantments result = updated.toImmutable();
            if (isBook) {
                held.set(DataComponents.STORED_ENCHANTMENTS, result);
            } else {
                EnchantmentHelper.setEnchantments(held, result);
            }
        }

        instance.setCoolDown(
                RelicEffectHandler.getAdjustedArtificeCooldownSeconds(player, AliAddonConfig.ARTIFICE_OVERFORGE_COOLDOWN_SECONDS.get()),
                modeIndex
        );
        instance.markDirty();

        MutableComponent msg = Component.translatable(
                "message.tensura_ali_addon.artifice_overforged",
                held.getHoverName(),
                upgraded,
                cleansed
        ).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
        sendChat(player, msg);
        sendActionBar(player, msg);
        playForgeFX(player, SoundEvents.SMITHING_TABLE_USE, 0.9F);
    }

    // ==================== Mode 5: Forge Analysis (Quick Extraction) ====================

    public static void handleQuickExtraction(ServerPlayer player, ManasSkillInstance instance, int modeIndex) {
        if (player.isShiftKeyDown()) {
            handleBatchBookExtraction(player, instance, modeIndex);
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.artifice_no_item")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        LordOfArtificeSkill skill = ModSkills.LORD_OF_ARTIFICE.get();
        if (!skill.isAllowedToCopyEnchantments(player, held)) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.artifice_sealed_item")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        boolean isBook = held.is(Items.ENCHANTED_BOOK);
        ItemEnchantments current = isBook
                ? held.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY)
                : EnchantmentHelper.getEnchantmentsForCrafting(held);

        if (current.isEmpty()) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.artifice_no_enchantments")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        // Check MP before mutating the Grimoire or item
        boolean mastered = instance.isMastered(player);
        double baseMp = AliAddonConfig.ARTIFICE_EXTRACT_MP_COST.get();
        double mpCost = RelicEffectHandler.getAdjustedArtificeMpCost(player, mastered ? (baseMp * 0.5D) : baseMp);

        // Dry-run check: is there at least one enchantment that will actually be learned/upgraded?
        ItemEnchantments stored = IResearcherEnchanter.getAllEnchantments(player, instance);
        Set<String> blacklist = new HashSet<>(skill.getBlacklistEnchantments());
        int eligibleToAbsorb = 0;
        for (Holder<Enchantment> holder : current.keySet()) {
            if (blacklist.contains(holder.getRegisteredName())) {
                continue;
            }
            int itemLvl = current.getLevel(holder);
            int maxLvl = player.hasInfiniteMaterials() ? 255 : skill.getMaxLevel(holder);
            int clamped = Math.min(itemLvl, maxLvl);
            if (clamped > stored.getLevel(holder)) {
                eligibleToAbsorb++;
            }
        }

        if (eligibleToAbsorb <= 0) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.artifice_nothing_new")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        if (!hasEnoughMagicules(player, mpCost)) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpCost)
                    .withStyle(ChatFormatting.RED));
            return;
        }

        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(current);
        boolean added = IResearcherEnchanter.addEnchantments(player, mutable, skill);
        if (!added) {
            sendActionBar(player, Component.translatable("message.tensura_ali_addon.artifice_nothing_new")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }
        consumeMagicules(player, mpCost);

        // Strip absorbed enchantments from the held item (matching Researcher GUI slot behavior)
        ItemEnchantments remaining = mutable.toImmutable();
        if (isBook) {
            if (remaining.isEmpty()) {
                ItemStack plainBook = new ItemStack(Items.BOOK, held.getCount());
                player.setItemInHand(InteractionHand.MAIN_HAND, plainBook);
            } else {
                held.set(DataComponents.STORED_ENCHANTMENTS, remaining);
            }
        } else {
            EnchantmentHelper.setEnchantments(held, remaining);
        }

        EnchantmentProgress progress = syncEnchantmentMastery(player, instance, true);

        instance.setCoolDown(AliAddonConfig.ARTIFICE_EXTRACT_COOLDOWN_SECONDS.get(), modeIndex);
        instance.markDirty();

        sendActionBar(player, Component.translatable(
                "message.tensura_ali_addon.artifice_extracted",
                eligibleToAbsorb,
                progress.unlockedCount(),
                progress.totalPool(),
                (int) progress.masteryPercent()
        ).withStyle(ChatFormatting.AQUA));
        player.playNotifySound(SoundEvents.GRINDSTONE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void handleBatchBookExtraction(ServerPlayer player, ManasSkillInstance instance, int modeIndex) {
        LordOfArtificeSkill skill = ModSkills.LORD_OF_ARTIFICE.get();
        boolean mastered = instance.isMastered(player);
        double baseMp = AliAddonConfig.ARTIFICE_EXTRACT_MP_COST.get();
        double mpPerBook = RelicEffectHandler.getAdjustedArtificeMpCost(player, mastered ? (baseMp * 0.5D) : baseMp);
        Set<String> blacklist = new HashSet<>(skill.getBlacklistEnchantments());

        int booksProcessed = 0;
        int totalEnchantsAbsorbed = 0;
        boolean stoppedByMp = false;
        ItemEnchantments stored = IResearcherEnchanter.getAllEnchantments(player, instance);

        int invSize = player.getInventory().items.size();
        for (int slot = 0; slot < invSize; slot++) {
            ItemStack stack = player.getInventory().items.get(slot);
            if (stack.isEmpty() || !stack.is(Items.ENCHANTED_BOOK)) {
                continue;
            }
            if (!skill.isAllowedToCopyEnchantments(player, stack)) {
                continue;
            }
            ItemEnchantments current = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
            if (current.isEmpty()) {
                continue;
            }

            int eligible = 0;
            for (Holder<Enchantment> holder : current.keySet()) {
                if (blacklist.contains(holder.getRegisteredName())) {
                    continue;
                }
                int itemLvl = current.getLevel(holder);
                int maxLvl = player.hasInfiniteMaterials() ? 255 : skill.getMaxLevel(holder);
                int clamped = Math.min(itemLvl, maxLvl);
                if (clamped > stored.getLevel(holder)) {
                    eligible++;
                }
            }
            if (eligible <= 0) {
                continue;
            }

            if (!hasEnoughMagicules(player, mpPerBook)) {
                stoppedByMp = true;
                break;
            }

            ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(current);
            if (IResearcherEnchanter.addEnchantments(player, mutable, skill)) {
                consumeMagicules(player, mpPerBook);
                ItemEnchantments remaining = mutable.toImmutable();
                if (remaining.isEmpty()) {
                    player.getInventory().items.set(slot, new ItemStack(Items.BOOK, stack.getCount()));
                } else {
                    stack.set(DataComponents.STORED_ENCHANTMENTS, remaining);
                }
                booksProcessed++;
                totalEnchantsAbsorbed += eligible;
                stored = IResearcherEnchanter.getAllEnchantments(player, instance);
            }
        }

        if (booksProcessed == 0) {
            if (stoppedByMp) {
                sendActionBar(player, Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) mpPerBook)
                        .withStyle(ChatFormatting.RED));
            } else {
                sendActionBar(player, Component.translatable("message.tensura_ali_addon.artifice_batch_none")
                        .withStyle(ChatFormatting.GRAY));
            }
            return;
        }

        EnchantmentProgress progress = syncEnchantmentMastery(player, instance, true);
        instance.setCoolDown(AliAddonConfig.ARTIFICE_EXTRACT_COOLDOWN_SECONDS.get(), modeIndex);
        instance.markDirty();

        MutableComponent msg = Component.translatable(
                "message.tensura_ali_addon.artifice_batch_extracted",
                totalEnchantsAbsorbed,
                booksProcessed,
                progress.unlockedCount(),
                progress.totalPool(),
                (int) progress.masteryPercent()
        ).withStyle(ChatFormatting.AQUA);
        sendChat(player, msg);
        sendActionBar(player, msg);
        playForgeFX(player, SoundEvents.GRINDSTONE_USE, 1.05F);
    }

    // ==================== Mode 6: Portable Workshop ====================

    public static void handlePortableWorkshop(ServerPlayer player) {
        if (player.isShiftKeyDown()) {
            // Sneak + Press: Vanilla Smithing Table
            player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new SmithingMenu(id, inv, ContainerLevelAccess.create(p.level(), p.blockPosition())) {
                        @Override
                        public boolean stillValid(Player user) {
                            return user.isAlive();
                        }
                    },
                    Component.translatable("container.upgrade")
            ));
            player.playNotifySound(SoundEvents.SMITHING_TABLE_USE, TensuraSkill.ABILITY_SOUND, 0.85F, 1.1F);
        } else {
            // Normal Press: Tensura Smithing Bench
            MenuRegistry.openExtendedMenu(
                    player,
                    new SimpleMenuProvider(
                            (id, inv, p) -> new SmithingBenchMenu(id, inv, ContainerLevelAccess.create(p.level(), p.blockPosition())) {
                                @Override
                                public boolean stillValid(Player user) {
                                    return user.isAlive();
                                }
                            },
                            SmithingBenchBlock.TITLE
                    ),
                    buf -> {
                    }
            );
            player.playNotifySound(SoundEvents.ANVIL_PLACE, TensuraSkill.ABILITY_SOUND, 0.7F, 1.15F);
        }
    }

    // ==================== Utility ====================

    private static boolean hasEnoughMagicules(LivingEntity entity, double amount) {
        if (amount <= 0.0D) {
            return true;
        }
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return true;
        }
        return TensuraStorages.getExistenceFrom(entity).getMagicule() >= amount;
    }

    private static boolean consumeMagicules(LivingEntity entity, double amount) {
        if (amount <= 0.0D) {
            return true;
        }
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return true;
        }
        IExistence existence = TensuraStorages.getExistenceFrom(entity);
        if (existence.getMagicule() < amount) {
            return false;
        }
        existence.setMagicule(Math.max(0.0D, existence.getMagicule() - amount));
        existence.markDirty();
        return true;
    }

    private static void playForgeFX(ServerPlayer player, net.minecraft.sounds.SoundEvent sound, float pitch) {
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.ENCHANT,
                    player.getX(),
                    player.getY() + 1.1D,
                    player.getZ(),
                    20,
                    0.5D,
                    0.5D,
                    0.5D,
                    0.2D
            );
        }
        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                sound,
                SoundSource.PLAYERS,
                0.9F,
                pitch
        );
    }

    private static void sendChat(LivingEntity entity, Component msg) {
        if (entity instanceof ServerPlayer player) {
            player.sendSystemMessage(msg);
        }
    }

    private static void sendActionBar(LivingEntity entity, Component msg) {
        if (entity instanceof ServerPlayer player) {
            player.displayClientMessage(msg, true);
        }
    }
}
