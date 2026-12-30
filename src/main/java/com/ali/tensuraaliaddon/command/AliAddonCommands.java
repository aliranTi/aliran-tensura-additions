package com.ali.tensuraaliaddon.command;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.compat.CuriosCompat;
import com.ali.tensuraaliaddon.compat.PatchouliCompat;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.gateway.GatewayAdvancementLockHandler;
import com.ali.tensuraaliaddon.gateway.GatewayAdvancementLockManager;
import com.ali.tensuraaliaddon.gateway.GatewayCompletionTracker;
import com.ali.tensuraaliaddon.network.HudStatusSyncHandler;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.ResistCountEvolutionRequirement;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import com.ali.tensuraaliaddon.race.astral.AstralRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraBranch;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraFusion;
import com.ali.tensuraaliaddon.race.chimera.ChimeraPredationHelper;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraTrait;
import com.ali.tensuraaliaddon.race.construct.ConstructRaceHandler;
import com.ali.tensuraaliaddon.race.shadowborn.ShadowbornRaceHandler;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import com.ali.tensuraaliaddon.registry.ModItems;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.ali.tensuraaliaddon.skill.adaptation.AdaptationTriggerHandler;
import com.ali.tensuraaliaddon.skill.adaptation.ResistanceAdaptationHelper;
import com.ali.tensuraaliaddon.skill.artifice.ArtificeEvolutionHelper;
import com.ali.tensuraaliaddon.skill.possession.PossessionEvolutionHelper;
import com.mojang.brigadier.CommandDispatcher;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.registry.skill.ExtraSkills;
import io.github.manasmods.tensura.registry.skill.IntrinsicSkills;
import io.github.manasmods.tensura.registry.skill.ResistanceSkills;
import io.github.manasmods.tensura.registry.skill.UniqueSkills;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public final class AliAddonCommands {
    private AliAddonCommands() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(AliAddonCommands::onRegisterCommands);
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(
                Commands.literal("aliran")
                        .then(Commands.literal("progress")
                                .executes(ctx -> showAllProgress(ctx.getSource().getPlayerOrException()))
                                .then(Commands.literal("all")
                                        .executes(ctx -> showAllProgress(ctx.getSource().getPlayerOrException())))
                                .then(Commands.literal("adaptation")
                                        .executes(ctx -> showAdaptationProgress(ctx.getSource().getPlayerOrException(), true)))
                                .then(Commands.literal("possession")
                                        .executes(ctx -> showPossessionProgress(ctx.getSource().getPlayerOrException(), true)))
                                .then(Commands.literal("command")
                                        .executes(ctx -> showCommandProgress(ctx.getSource().getPlayerOrException(), true)))
                                .then(Commands.literal("shadow")
                                        .executes(ctx -> showShadowProgress(ctx.getSource().getPlayerOrException(), true)))
                                .then(Commands.literal("artifice")
                                        .executes(ctx -> showArtificeProgress(ctx.getSource().getPlayerOrException(), true)))
                                .then(Commands.literal("gateways")
                                        .executes(ctx -> showGatewaysProgress(ctx.getSource().getPlayerOrException(), true)))
                                .then(Commands.literal("relics")
                                        .executes(ctx -> showRelicsProgress(ctx.getSource().getPlayerOrException(), true)))
                                .then(Commands.literal("race")
                                        .executes(ctx -> showRaceProgress(ctx.getSource().getPlayerOrException(), true)))
                        )
                        .then(Commands.literal("gui")
                                .executes(ctx -> openProgressGui(ctx.getSource().getPlayerOrException(), 0))
                                .then(Commands.literal("gateways")
                                        .executes(ctx -> openProgressGui(ctx.getSource().getPlayerOrException(), 1)))
                                .then(Commands.literal("relics")
                                        .executes(ctx -> openProgressGui(ctx.getSource().getPlayerOrException(), 1)))
                        )
                        .then(Commands.literal("chimera")
                                .executes(ctx -> openChimeraGui(ctx.getSource().getPlayerOrException()))
                                .then(Commands.literal("evolve_predator")
                                        .executes(ctx -> evolveChimericPredatorCommand(ctx.getSource().getPlayerOrException())))
                        )
                        .then(Commands.literal("guide")
                                .executes(ctx -> openOrGiveGuideBook(ctx.getSource().getPlayerOrException(), false))
                                .then(Commands.literal("item")
                                        .executes(ctx -> openOrGiveGuideBook(ctx.getSource().getPlayerOrException(), true)))
                        )
                        .then(AliAdminCommands.buildAdminNode())
        );
    }

    private static int openOrGiveGuideBook(ServerPlayer player, boolean giveItem) {
        if (!PatchouliCompat.isPatchouliLoaded()) {
            player.sendSystemMessage(Component.translatable("message.tensura_ali_addon.guide_patchouli_missing")
                    .withStyle(ChatFormatting.YELLOW));
            return 0;
        }
        if (!giveItem && PatchouliCompat.openGuideBookFor(player)) {
            return 1;
        }
        ItemStack book = PatchouliCompat.createGuideBookStack();
        if (book.isEmpty()) {
            player.sendSystemMessage(Component.translatable("message.tensura_ali_addon.guide_patchouli_missing")
                    .withStyle(ChatFormatting.YELLOW));
            return 0;
        }
        if (!player.getInventory().add(book)) {
            player.drop(book, false);
        }
        player.sendSystemMessage(Component.translatable("message.tensura_ali_addon.guide_book_given")
                .withStyle(ChatFormatting.AQUA));
        return 1;
    }

    private static int openChimeraGui(ServerPlayer player) {
        if (!ChimeraRaceHandler.isChimeraRace(player)) {
            player.sendSystemMessage(Component.translatable("message.tensura_ali_addon.chimera_not_chimera")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        ModNetwork.syncChimeraData(player, true);
        return 1;
    }

    private static int evolveChimericPredatorCommand(ServerPlayer player) {
        if (!ChimeraRaceHandler.isChimeraRace(player)) {
            player.sendSystemMessage(Component.translatable("message.tensura_ali_addon.chimera_not_chimera")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        return ChimeraPredationHelper.tryConvertToChimericPredator(player) ? 1 : 0;
    }

    private static int openProgressGui(ServerPlayer player, int initialTab) {
        ModNetwork.syncGatewayProgress(player);
        ModNetwork.syncAdaptationTriggers(player);
        if (ChimeraRaceHandler.isChimeraRace(player)) {
            ModNetwork.syncChimeraData(player, false);
        }
        HudStatusSyncHandler.pushNow(player, true);
        ModNetwork.sendOpenProgressGui(player, initialTab);
        return 1;
    }

    private static int showAllProgress(ServerPlayer player) {
        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.banner")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        if (AdapterRaceHandler.isAdapterRace(player)
                || ConstructRaceHandler.isConstructRace(player)
                || ShadowbornRaceHandler.isShadowbornRace(player)
                || AstralRaceHandler.isAstralRace(player)
                || ChimeraRaceHandler.isChimeraRace(player)) {
            showRaceProgress(player, false);
        }
        showAdaptationProgress(player, false);
        showPossessionProgress(player, false);
        showCommandProgress(player, false);
        showShadowProgress(player, false);
        showArtificeProgress(player, false);
        showRelicsSummary(player);
        showGatewaysSummary(player);
        return 1;
    }

    private static int showAdaptationProgress(ServerPlayer player, boolean includeBanner) {
        if (includeBanner) {
            player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.banner")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        }

        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.adaptation")
                .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));

        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        Optional<ManasSkillInstance> ultimateOpt = storage.getSkill(ModSkills.LORD_OF_ADAPTATION.get());
        if (ultimateOpt.isPresent() && ultimateOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance ultInst = ultimateOpt.get();
            sendChecklistLine(player, true, Component.translatable(
                    "command.tensura_ali_addon.progress.completed_mastery",
                    ModSkills.LORD_OF_ADAPTATION.get().getName(),
                    (int) Math.max(0.0D, ultInst.getMastery()),
                    ultInst.getMaxMastery()
            ));
            ResistanceAdaptationHelper.sendAdaptationStatus(player, ultInst, true);
            return 1;
        }

        Optional<ManasSkillInstance> uniqueOpt = storage.getSkill(ModSkills.ADAPTIVE_RESISTANCE.get());
        if (uniqueOpt.isPresent() && uniqueOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance uniqueInst = uniqueOpt.get();
            IExistence existence = TensuraStorages.getExistenceFrom(player);
            boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
            boolean mastered = uniqueInst.isMastered(player);
            boolean eitherAllowed = AliAddonConfig.UNIQUE_REQUIRE_AWAKENED_OR_MASTERED_TO_EVOLVE.get();

            player.sendSystemMessage(Component.translatable(
                    "command.tensura_ali_addon.progress.next_goal",
                    ModSkills.LORD_OF_ADAPTATION.get().getName()
            ).withStyle(ChatFormatting.YELLOW));

            sendChecklistLine(player, mastered, Component.translatable(
                    "command.tensura_ali_addon.progress.req.skill_mastery",
                    ModSkills.ADAPTIVE_RESISTANCE.get().getName(),
                    (int) Math.max(0.0D, uniqueInst.getMastery()),
                    uniqueInst.getMaxMastery()
            ));
            sendChecklistLine(player, awakened, Component.translatable(
                    eitherAllowed
                            ? "command.tensura_ali_addon.progress.req.awakened_or"
                            : "command.tensura_ali_addon.progress.req.awakened"
            ));

            double minEp = AliAddonConfig.UNIQUE_EVOLVE_MIN_EP.get();
            if (minEp > 0.0D) {
                double currentEp = existence.getEP();
                sendChecklistLine(player, currentEp >= minEp, Component.translatable(
                        "message.tensura_ali_addon.possession_req_ep",
                        formatNumber((long) currentEp),
                        formatNumber((long) minEp)
                ));
            }
            int minResists = AliAddonConfig.UNIQUE_EVOLVE_MIN_RESISTANCES.get();
            if (minResists > 0) {
                int currentResists = ResistCountEvolutionRequirement.countUnlocked(player, false);
                sendChecklistLine(player, currentResists >= minResists, Component.translatable(
                        "evolution.tensura_ali_addon.requirement.resistances",
                        currentResists,
                        minResists
                ));
            }
            sendSkillMasteryLine(player, storage, ModSkills.ADAPTIVE_PULSE.get(), true);

            ResistanceAdaptationHelper.sendAdaptationStatus(player, uniqueInst, false);
            return 1;
        }

        // Neither Adaptive Resistance nor Lord of Adaptation yet
        if (AdapterRaceHandler.isAdapterRace(player) && AdapterRaceHandler.getAdapterStage(player) < 3) {
            player.sendSystemMessage(Component.translatable(
                    "command.tensura_ali_addon.progress.adapter_stage3_unlock",
                    ModSkills.ADAPTIVE_RESISTANCE.get().getName()
            ).withStyle(ChatFormatting.YELLOW));
        } else if (!AliAddonConfig.TRIGGERS_ENABLED.get()) {
            player.sendSystemMessage(Component.translatable(
                    "command.tensura_ali_addon.progress.reincarnation_only",
                    ModSkills.ADAPTIVE_RESISTANCE.get().getName()
            ).withStyle(ChatFormatting.GOLD));
            return 1;
        } else {
            player.sendSystemMessage(Component.translatable(
                    "command.tensura_ali_addon.progress.next_goal_all_triggers",
                    ModSkills.ADAPTIVE_RESISTANCE.get().getName()
            ).withStyle(ChatFormatting.YELLOW));
        }

        sendSkillMasteryLine(player, storage, ModSkills.ADAPTIVE_PULSE.get(), true);

        if (AliAddonConfig.TRIGGER_RESISTANCE_COUNT_ENABLED.get()) {
            int current = AdaptationTriggerHandler.getUnlockedResistanceCount(player);
            int required = AliAddonConfig.TRIGGER_RESISTANCE_COUNT_REQUIRED.get();
            sendChecklistLine(player, current >= required, Component.translatable(
                    "command.tensura_ali_addon.progress.req.trigger_resistances", current, required
            ));
        }
        if (AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_ENABLED.get()) {
            int current = AdaptationTriggerHandler.getSurvivedDamageTypeCount(player);
            int required = AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_TYPES_REQUIRED.get();
            sendChecklistLine(player, current >= required, Component.translatable(
                    "command.tensura_ali_addon.progress.req.trigger_damage_types", current, required
            ));
        }
        if (AliAddonConfig.TRIGGER_NEAR_DEATH_ENABLED.get()) {
            int current = AdaptationTriggerHandler.getNearDeathCount(player);
            int required = AliAddonConfig.TRIGGER_NEAR_DEATH_COUNT_REQUIRED.get();
            int hpPct = (int) Math.round(AliAddonConfig.TRIGGER_NEAR_DEATH_HP_THRESHOLD.get() * 100.0D);
            sendChecklistLine(player, current >= required, Component.translatable(
                    "command.tensura_ali_addon.progress.req.trigger_near_death", current, required, hpPct
            ));
        }
        if (AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_ENABLED.get()) {
            int current = AdaptationTriggerHandler.getPeakHarmfulDebuffCount(player);
            int required = AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_REQUIRED.get();
            sendChecklistLine(player, current >= required, Component.translatable(
                    "command.tensura_ali_addon.progress.req.trigger_debuffs", current, required
            ));
        }

        return 1;
    }

    private static int showPossessionProgress(ServerPlayer player, boolean includeBanner) {
        if (includeBanner) {
            player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.banner")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        }

        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.possession")
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));

        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        Optional<ManasSkillInstance> ultimateOpt = storage.getSkill(ModSkills.LORD_OF_POSSESSION.get());
        if (ultimateOpt.isPresent() && ultimateOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance ultInst = ultimateOpt.get();
            sendChecklistLine(player, true, Component.translatable(
                    "command.tensura_ali_addon.progress.completed_mastery",
                    ModSkills.LORD_OF_POSSESSION.get().getName(),
                    (int) Math.max(0.0D, ultInst.getMastery()),
                    ultInst.getMaxMastery()
            ));
            return 1;
        }

        IExistence existence = TensuraStorages.getExistenceFrom(player);
        double currentEp = PossessionEvolutionHelper.getEffectiveEp(player);

        Optional<ManasSkillInstance> uniqueOpt = storage.getSkill(ModSkills.USURPING_POSSESSION.get());
        if (uniqueOpt.isPresent() && uniqueOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance uniqueInst = uniqueOpt.get();
            player.sendSystemMessage(Component.translatable(
                    "command.tensura_ali_addon.progress.next_goal",
                    ModSkills.LORD_OF_POSSESSION.get().getName()
            ).withStyle(ChatFormatting.YELLOW));

            boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
            sendChecklistLine(player, awakened, Component.translatable("message.tensura_ali_addon.possession_req_awakened"));

            if (AliAddonConfig.POSSESSION_EVO_REQUIRE_UNIQUE_MASTERED.get()) {
                sendChecklistLine(player, uniqueInst.isMastered(player), Component.translatable(
                        "message.tensura_ali_addon.possession_req_mastery",
                        (int) Math.max(0.0D, uniqueInst.getMastery()),
                        uniqueInst.getMaxMastery()
                ));
            }

            double minEp = AliAddonConfig.POSSESSION_EVO_MIN_EP.get();
            if (minEp > 0.0D) {
                sendChecklistLine(player, currentEp >= minEp, Component.translatable(
                        "message.tensura_ali_addon.possession_req_ep",
                        formatNumber((long) currentEp),
                        formatNumber((long) minEp)
                ));
            }

            int minAbsorbed = AliAddonConfig.POSSESSION_EVO_MIN_ABSORBED_SKILLS.get();
            if (minAbsorbed > 0) {
                int absorbed = PossessionEvolutionHelper.getAbsorbedSkillsCount(player);
                sendChecklistLine(player, absorbed >= minAbsorbed, Component.translatable(
                        "message.tensura_ali_addon.possession_req_absorbed", absorbed, minAbsorbed
                ));
            }

            List<ManasSkill> reqSkills = PossessionEvolutionHelper.resolveConfiguredSkills(
                    AliAddonConfig.POSSESSION_EVO_REQUIRED_SKILLS.get()
            );
            for (ManasSkill req : reqSkills) {
                sendChecklistLine(player, SkillUtils.hasSkillFully(player, req), Component.translatable(
                        "message.tensura_ali_addon.possession_req_skill", req.getName()
                ));
            }
            return 1;
        }

        // Neither Usurping Possession nor Lord of Possession: show Unique requirements
        player.sendSystemMessage(Component.translatable(
                "command.tensura_ali_addon.progress.next_goal",
                ModSkills.USURPING_POSSESSION.get().getName()
        ).withStyle(ChatFormatting.YELLOW));

        sendSkillMasteryLine(player, storage, IntrinsicSkills.POSSESSION.get(), true);
        sendSkillMasteryLine(player, storage, IntrinsicSkills.ABSORB_DISSOLVE.get(),
                AliAddonConfig.USURPING_POSSESSION_REQUIRE_ABSORB_MASTERED.get());

        if (AliAddonConfig.USURPING_POSSESSION_REQUIRE_SEED_OR_EGG.get()) {
            boolean hasSeedOrEgg = existence.isDemonLordSeed()
                    || existence.isHeroEgg()
                    || existence.isTrueDemonLord()
                    || existence.isTrueHero();
            sendChecklistLine(player, hasSeedOrEgg,
                    Component.translatable("command.tensura_ali_addon.progress.req.seed_or_egg"));
        }

        double minEp = AliAddonConfig.USURPING_POSSESSION_MIN_EP.get();
        if (minEp > 0.0D) {
            sendChecklistLine(player, currentEp >= minEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep",
                    formatNumber((long) currentEp),
                    formatNumber((long) minEp)
            ));
        }

        List<ManasSkill> reqSkills = PossessionEvolutionHelper.resolveConfiguredSkills(
                AliAddonConfig.USURPING_POSSESSION_REQUIRED_SKILLS.get()
        );
        for (ManasSkill req : reqSkills) {
            sendChecklistLine(player, SkillUtils.hasSkillFully(player, req), Component.translatable(
                    "message.tensura_ali_addon.possession_req_skill", req.getName()
            ));
        }

        return 1;
    }

    private static int showCommandProgress(ServerPlayer player, boolean includeBanner) {
        if (includeBanner) {
            player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.banner")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        }

        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.command")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));

        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        Optional<ManasSkillInstance> ultimateOpt = storage.getSkill(ModSkills.LORD_OF_COMMAND.get());
        if (ultimateOpt.isPresent() && ultimateOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance ultInst = ultimateOpt.get();
            sendChecklistLine(player, true, Component.translatable(
                    "command.tensura_ali_addon.progress.completed_mastery",
                    ModSkills.LORD_OF_COMMAND.get().getName(),
                    (int) Math.max(0.0D, ultInst.getMastery()),
                    ultInst.getMaxMastery()
            ));
            return 1;
        }

        player.sendSystemMessage(Component.translatable(
                "command.tensura_ali_addon.progress.next_goal",
                ModSkills.LORD_OF_COMMAND.get().getName()
        ).withStyle(ChatFormatting.YELLOW));

        sendSkillMasteryLine(player, storage, UniqueSkills.COMMANDER.get(), true);
        sendSkillMasteryLine(player, storage, UniqueSkills.SPEARHEAD.get(), false);

        IExistence existence = TensuraStorages.getExistenceFrom(player);
        if (AliAddonConfig.COMMAND_EVO_REQUIRE_AWAKENING.get()) {
            boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
            sendChecklistLine(player, awakened,
                    Component.translatable("command.tensura_ali_addon.progress.req.awakened"));
        }
        double minEp = AliAddonConfig.COMMAND_EVO_MIN_EP.get();
        if (minEp > 0.0D) {
            double currentEp = existence.getEP();
            sendChecklistLine(player, currentEp >= minEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep",
                    formatNumber((long) currentEp),
                    formatNumber((long) minEp)
            ));
        }
        return 1;
    }

    private static int showShadowProgress(ServerPlayer player, boolean includeBanner) {
        if (includeBanner) {
            player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.banner")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        }

        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.shadow")
                .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));

        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        IExistence existence = TensuraStorages.getExistenceFrom(player);
        double currentEp = existence.getEP();

        Optional<ManasSkillInstance> ultimateOpt = storage.getSkill(ModSkills.LORD_OF_SHADOWS.get());
        if (ultimateOpt.isPresent() && ultimateOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance ultInst = ultimateOpt.get();
            sendChecklistLine(player, true, Component.translatable(
                    "command.tensura_ali_addon.progress.completed_mastery",
                    ModSkills.LORD_OF_SHADOWS.get().getName(),
                    (int) Math.max(0.0D, ultInst.getMastery()),
                    ultInst.getMaxMastery()
            ));
            return 1;
        }

        Optional<ManasSkillInstance> uniqueOpt = storage.getSkill(ModSkills.SHADOW_SOVEREIGN.get());
        if (uniqueOpt.isPresent() && uniqueOpt.get().getMastery() >= 0.0D) {
            player.sendSystemMessage(Component.translatable(
                    "command.tensura_ali_addon.progress.next_goal",
                    ModSkills.LORD_OF_SHADOWS.get().getName()
            ).withStyle(ChatFormatting.YELLOW));

            sendSkillMasteryLine(player, storage, ModSkills.SHADOW_SOVEREIGN.get(), true);
            sendSkillMasteryLine(player, storage, ExtraSkills.SPATIAL_DOMINATION.get(),
                    AliAddonConfig.SHADOW_ULTIMATE_REQUIRE_SPATIAL_DOMINATION_MASTERED.get());

            boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
            sendChecklistLine(player, awakened,
                    Component.translatable("command.tensura_ali_addon.progress.req.awakened"));

            double minEp = AliAddonConfig.SHADOW_ULTIMATE_MIN_EP.get();
            if (minEp > 0.0D) {
                sendChecklistLine(player, currentEp >= minEp, Component.translatable(
                        "message.tensura_ali_addon.possession_req_ep",
                        formatNumber((long) currentEp),
                        formatNumber((long) minEp)
                ));
            }
            return 1;
        }

        // Neither Shadow Sovereign nor Lord of Shadows yet
        player.sendSystemMessage(Component.translatable(
                "command.tensura_ali_addon.progress.next_goal",
                ModSkills.SHADOW_SOVEREIGN.get().getName()
        ).withStyle(ChatFormatting.YELLOW));

        sendSkillMasteryLine(player, storage, ExtraSkills.SHADOW_MOTION.get(), true);
        sendSkillMasteryLine(player, storage, ExtraSkills.SPATIAL_MOTION.get(), true);
        if (AliAddonConfig.SHADOW_UNIQUE_REQUIRE_BLACK_FLAME.get()) {
            sendSkillMasteryLine(player, storage, ExtraSkills.BLACK_FLAME.get(), false);
        }
        if (AliAddonConfig.SHADOW_UNIQUE_REQUIRE_SEED_OR_EGG.get()) {
            boolean hasSeedOrEgg = existence.isDemonLordSeed()
                    || existence.isHeroEgg()
                    || existence.isTrueDemonLord()
                    || existence.isTrueHero();
            sendChecklistLine(player, hasSeedOrEgg,
                    Component.translatable("command.tensura_ali_addon.progress.req.seed_or_egg"));
        }
        double minEp = AliAddonConfig.SHADOW_UNIQUE_MIN_EP.get();
        if (minEp > 0.0D) {
            sendChecklistLine(player, currentEp >= minEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep",
                    formatNumber((long) currentEp),
                    formatNumber((long) minEp)
            ));
        }
        return 1;
    }

    private static int showArtificeProgress(ServerPlayer player, boolean includeBanner) {
        if (includeBanner) {
            player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.banner")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        }

        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.artifice")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));

        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        Optional<ManasSkillInstance> ultimateOpt = storage.getSkill(ModSkills.LORD_OF_ARTIFICE.get());
        if (ultimateOpt.isPresent() && ultimateOpt.get().getMastery() >= 0.0D) {
            ManasSkillInstance ultInst = ultimateOpt.get();
            ArtificeEvolutionHelper.syncEnchantmentMastery(player, ultInst, false);
            ArtificeEvolutionHelper.EnchantmentProgress progress =
                    ArtificeEvolutionHelper.getEnchantmentProgress(player, ultInst);
            sendChecklistLine(player, true, Component.translatable(
                    "command.tensura_ali_addon.progress.completed_mastery",
                    ModSkills.LORD_OF_ARTIFICE.get().getName(),
                    (int) Math.max(0.0D, ultInst.getMastery()),
                    ultInst.getMaxMastery()
            ));
            sendChecklistLine(player, progress.masteryPercent() >= 100.0D, Component.translatable(
                    "command.tensura_ali_addon.progress.artifice_enchantments",
                    progress.unlockedCount(),
                    progress.totalPool(),
                    (int) progress.masteryPercent()
            ));
            return 1;
        }

        player.sendSystemMessage(Component.translatable(
                "command.tensura_ali_addon.progress.next_goal",
                ModSkills.LORD_OF_ARTIFICE.get().getName()
        ).withStyle(ChatFormatting.YELLOW));

        if (AliAddonConfig.ARTIFICE_REQUIRE_GODLY_CRAFTSMAN_MASTERED.get()) {
            sendSkillMasteryLine(player, storage, UniqueSkills.GODLY_CRAFTSMAN.get(), true);
        } else {
            boolean hasCraftsman = SkillUtils.hasSkillFully(player, UniqueSkills.GODLY_CRAFTSMAN.get());
            boolean hasMasteredResearcher = SkillUtils.isSkillMastered(player, UniqueSkills.RESEARCHER.get());
            if (hasCraftsman) {
                sendChecklistLine(player, true, Component.translatable(
                        "command.tensura_ali_addon.progress.req.skill_unlocked",
                        UniqueSkills.GODLY_CRAFTSMAN.get().getName()
                ));
            } else if (hasMasteredResearcher) {
                sendSkillMasteryLine(player, storage, UniqueSkills.RESEARCHER.get(), true);
            } else {
                sendSkillMasteryLine(player, storage, UniqueSkills.RESEARCHER.get(), true);
            }
        }

        IExistence existence = TensuraStorages.getExistenceFrom(player);
        if (AliAddonConfig.ARTIFICE_REQUIRE_AWAKENING.get()) {
            boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
            sendChecklistLine(player, awakened,
                    Component.translatable("command.tensura_ali_addon.progress.req.awakened"));
        }

        double minEp = AliAddonConfig.ARTIFICE_MIN_EP.get();
        if (minEp > 0.0D) {
            double currentEp = existence.getEP();
            sendChecklistLine(player, currentEp >= minEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep",
                    formatNumber((long) currentEp),
                    formatNumber((long) minEp)
            ));
        }
        return 1;
    }

    private static void showRelicsSummary(ServerPlayer player) {
        List<Item> allRelics = List.of(
                ModItems.ADAPTATION_CHARM.get(),
                ModItems.USURPER_SEAL.get(),
                ModItems.SOVEREIGN_INSIGNIA.get(),
                ModItems.CONDENSED_MAGICULE_CORE.get(),
                ModItems.UMBRAL_CLOAK.get(),
                ModItems.ARTIFICE_GAUNTLETS.get(),
                ModItems.ECLIPSE_RELIQUARY.get(),
                ModItems.SOVEREIGN_FORGE_RELIQUARY.get(),
                ModItems.GATEWAY_SOVEREIGN_CROWN.get()
        );
        int owned = 0;
        int equipped = 0;
        for (Item relic : allRelics) {
            boolean isEq = CuriosCompat.isRelicEquipped(player, relic);
            boolean inInv = countItemInInventory(player, relic) > 0;
            if (isEq) {
                equipped++;
                owned++;
            } else if (inInv) {
                owned++;
            }
        }
        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.relics")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        player.sendSystemMessage(Component.translatable(
                "command.tensura_ali_addon.progress.relics_summary", owned, allRelics.size(), equipped
        ).withStyle(ChatFormatting.GRAY));
    }

    private static int showRelicsProgress(ServerPlayer player, boolean includeBanner) {
        if (includeBanner) {
            player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.banner")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        }
        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.relics")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));

        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.relics_tier_basic")
                .withStyle(ChatFormatting.YELLOW));
        sendRelicStatusLine(player, ModItems.ADAPTATION_CHARM.get());
        sendRelicStatusLine(player, ModItems.USURPER_SEAL.get());
        sendRelicStatusLine(player, ModItems.SOVEREIGN_INSIGNIA.get());
        sendRelicStatusLine(player, ModItems.CONDENSED_MAGICULE_CORE.get());
        sendRelicStatusLine(player, ModItems.UMBRAL_CLOAK.get());
        sendRelicStatusLine(player, ModItems.ARTIFICE_GAUNTLETS.get());

        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.relics_tier_intermediate")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        sendRelicStatusLine(player, ModItems.ECLIPSE_RELIQUARY.get());
        sendRelicStatusLine(player, ModItems.SOVEREIGN_FORGE_RELIQUARY.get());

        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.relics_tier_advanced")
                .withStyle(ChatFormatting.GOLD));
        sendRelicStatusLine(player, ModItems.GATEWAY_SOVEREIGN_CROWN.get());

        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.relics_materials_header")
                .withStyle(ChatFormatting.AQUA));
        sendMaterialSourceLine(player, ModItems.ADAPTIVE_ESSENCE.get(),
                List.of("forest_hunt", "spider_swarm", "direwolf_pack", "creature_horde", "venom_nest"));
        sendMaterialSourceLine(player, ModItems.USURPER_FRAGMENT.get(),
                List.of("goblin_patrol", "orc_raiders", "barghest_pack", "lizardman_warband", "orc_disaster_trial"));
        sendMaterialSourceLine(player, ModItems.SOVEREIGN_CREST.get(),
                List.of("dwargon_trial", "otherworlder_gauntlet", "hinata_judgment"));
        sendMaterialSourceLine(player, ModItems.RAW_MAGICULE_CRYSTAL.get(),
                List.of("slime_surge", "elemental_sanctum", "colossus_forge_trial"));
        sendMaterialSourceLine(player, ModItems.UMBRAL_SHARD.get(),
                List.of("spider_swarm", "barghest_pack", "direwolf_pack", "venom_nest", "otherworlder_gauntlet", "luminous_nightmare"));
        sendMaterialSourceLine(player, ModItems.ARTIFICE_CORE.get(),
                List.of("dwargon_trial", "colossus_forge_trial", "orc_disaster_trial", "elemental_sanctum", "otherworlder_gauntlet", "hinata_judgment", "rimuru_challenge"));
        sendMaterialSourceLine(player, ModItems.CHIMERIC_MARROW.get(),
                List.of("chimera_trial", "creature_horde", "venom_nest"));
        sendMaterialSourceLine(player, ModItems.GATEWAY_HEART.get(),
                List.of("chimera_trial", "colossus_forge_trial", "hinata_judgment", "carrion_hunt", "rimuru_challenge", "luminous_nightmare"));

        return 1;
    }

    private static void sendRelicStatusLine(ServerPlayer player, Item relic) {
        boolean equipped = CuriosCompat.isRelicEquipped(player, relic);
        int invCount = countItemInInventory(player, relic);
        MutableComponent name = relic.getDescription().copy();
        if (equipped) {
            player.sendSystemMessage(Component.literal(" [★] ").withStyle(ChatFormatting.GOLD)
                    .append(name.withStyle(ChatFormatting.GOLD))
                    .append(Component.literal(" "))
                    .append(Component.translatable("command.tensura_ali_addon.progress.relic_equipped")
                            .withStyle(ChatFormatting.GREEN)));
        } else if (invCount > 0) {
            player.sendSystemMessage(Component.literal(" [✔] ").withStyle(ChatFormatting.GREEN)
                    .append(name.withStyle(ChatFormatting.GREEN))
                    .append(Component.literal(" "))
                    .append(Component.translatable("command.tensura_ali_addon.progress.relic_owned")
                            .withStyle(ChatFormatting.GRAY)));
        } else {
            player.sendSystemMessage(Component.literal(" [✘] ").withStyle(ChatFormatting.RED)
                    .append(name.withStyle(ChatFormatting.GRAY)));
        }
    }

    private static void sendMaterialSourceLine(ServerPlayer player, Item material, List<String> gatewayIds) {
        int count = countItemInInventory(player, material);
        MutableComponent sources = Component.empty();
        for (int i = 0; i < gatewayIds.size(); i++) {
            if (i > 0) {
                sources.append(Component.literal(", ").withStyle(ChatFormatting.DARK_GRAY));
            }
            sources.append(Component.translatable(TensuraAliAddon.MOD_ID + "." + gatewayIds.get(i))
                    .withStyle(ChatFormatting.GRAY));
        }
        player.sendSystemMessage(Component.literal(" - ").withStyle(ChatFormatting.DARK_AQUA)
                .append(material.getDescription().copy().withStyle(count > 0 ? ChatFormatting.GREEN : ChatFormatting.WHITE))
                .append(Component.literal(" (x" + count + "): ").withStyle(count > 0 ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY))
                .append(sources));
    }

    private static int countItemInInventory(ServerPlayer player, Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static void showGatewaysSummary(ServerPlayer player) {
        if (!GatewayCompletionTracker.isGatewaysModLoaded()) {
            return;
        }
        List<String> active = GatewayCompletionTracker.getActiveGatewayIds();
        Set<String> completed = GatewayCompletionTracker.getCompletedGateways(player);
        boolean lockEnabled = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.GATEWAY_ADVANCEMENT_LOCK_ENABLED.get();

        int done = 0;
        int unlocked = 0;
        int locked = 0;
        for (String id : active) {
            if (completed.contains(id)) {
                done++;
                continue;
            }
            GatewayAdvancementLockManager.LockDecision decision = GatewayAdvancementLockManager.evaluateAccess(
                    lockEnabled,
                    TensuraAliAddon.MOD_ID + ":" + id,
                    adv -> {
                        net.minecraft.resources.ResourceLocation rl = net.minecraft.resources.ResourceLocation.tryParse(adv);
                        return rl != null && GatewayAdvancementLockHandler.hasServerAdvancement(player, rl);
                    },
                    completed::contains
            );
            if (decision.allowed()) {
                unlocked++;
            } else {
                locked++;
            }
        }

        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.gateways")
                .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
        player.sendSystemMessage(Component.translatable(
                "command.tensura_ali_addon.progress.gateways_summary_detailed",
                done, active.size(), unlocked, locked
        ).withStyle(ChatFormatting.GRAY));
    }

    private static int showGatewaysProgress(ServerPlayer player, boolean includeBanner) {
        if (includeBanner) {
            player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.banner")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        }
        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.gateways")
                .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));

        if (!GatewayCompletionTracker.isGatewaysModLoaded()) {
            player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.gateways_not_loaded")
                    .withStyle(ChatFormatting.GRAY));
            return 1;
        }

        List<String> active = GatewayCompletionTracker.getActiveGatewayIds();
        Set<String> completed = GatewayCompletionTracker.getCompletedGateways(player);
        int done = (int) active.stream().filter(completed::contains).count();

        player.sendSystemMessage(Component.translatable(
                "command.tensura_ali_addon.progress.gateways_header", done, active.size()
        ).withStyle(ChatFormatting.YELLOW));

        boolean lockEnabled = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.GATEWAY_ADVANCEMENT_LOCK_ENABLED.get();

        for (String id : active) {
            boolean cleared = completed.contains(id);
            MutableComponent name = Component.translatable(TensuraAliAddon.MOD_ID + "." + id);
            if (cleared) {
                sendChecklistLine(player, true, name);
                continue;
            }
            GatewayAdvancementLockManager.LockDecision decision = GatewayAdvancementLockManager.evaluateAccess(
                    lockEnabled,
                    TensuraAliAddon.MOD_ID + ":" + id,
                    adv -> {
                        net.minecraft.resources.ResourceLocation rl = net.minecraft.resources.ResourceLocation.tryParse(adv);
                        return rl != null && GatewayAdvancementLockHandler.hasServerAdvancement(player, rl);
                    },
                    completed::contains
            );
            if (decision.allowed()) {
                MutableComponent line = Component.literal(" [○] ").withStyle(ChatFormatting.AQUA)
                        .append(name.withStyle(ChatFormatting.WHITE))
                        .append(Component.literal(" "))
                        .append(Component.translatable("command.tensura_ali_addon.progress.gateway_unlocked")
                                .withStyle(ChatFormatting.AQUA));
                player.sendSystemMessage(line);
            } else {
                MutableComponent missingList = Component.empty();
                boolean first = true;
                for (String advStr : decision.missingAdvancements()) {
                    if (!first) {
                        missingList.append(Component.literal(", ").withStyle(ChatFormatting.DARK_GRAY));
                    }
                    first = false;
                    net.minecraft.resources.ResourceLocation rl = net.minecraft.resources.ResourceLocation.tryParse(advStr);
                    missingList.append(GatewayAdvancementLockHandler.resolveAdvancementTitle(player.getServer(), rl, advStr)
                            .copy().withStyle(ChatFormatting.RED));
                }
                for (String reqGw : decision.missingGateways()) {
                    if (!first) {
                        missingList.append(Component.literal(", ").withStyle(ChatFormatting.DARK_GRAY));
                    }
                    first = false;
                    missingList.append(Component.translatable(TensuraAliAddon.MOD_ID + "." + reqGw)
                            .withStyle(ChatFormatting.GOLD));
                }
                MutableComponent line = Component.literal(" [✘] ").withStyle(ChatFormatting.RED)
                        .append(name.withStyle(ChatFormatting.GRAY))
                        .append(Component.literal(" "))
                        .append(Component.translatable("command.tensura_ali_addon.progress.gateway_locked", missingList)
                                .withStyle(ChatFormatting.DARK_RED));
                player.sendSystemMessage(line);
            }
        }
        return 1;
    }

    private static int showRaceProgress(ServerPlayer player, boolean includeBanner) {
        if (includeBanner) {
            player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.banner")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        }

        int constructStage = ConstructRaceHandler.getConstructStage(player);
        if (constructStage > 0) {
            return showConstructRaceProgress(player, constructStage);
        }

        int shadowbornStage = ShadowbornRaceHandler.getShadowbornStage(player);
        if (shadowbornStage > 0) {
            return showShadowbornRaceProgress(player, shadowbornStage);
        }

        int astralStage = AstralRaceHandler.getAstralStage(player);
        if (astralStage > 0) {
            return showAstralRaceProgress(player, astralStage);
        }

        int chimeraStage = ChimeraRaceHandler.getChimeraStage(player);
        if (chimeraStage > 0) {
            return showChimeraRaceProgress(player, chimeraStage);
        }

        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.race")
                .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));

        int stage = AdapterRaceHandler.getAdapterStage(player);
        Optional<ManasRaceInstance> raceOpt = RaceAPI.getRaceFrom(player).getRace();
        if (stage <= 0 || raceOpt.isEmpty()) {
            player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.race_not_addon")
                    .withStyle(ChatFormatting.GRAY));
            return 1;
        }

        ManasRace currentRace = raceOpt.get().getRace();
        int hitRedPct = (int) Math.round(AdapterRaceHandler.getRacialHitReduction(player) * 100.0D);
        player.sendSystemMessage(Component.translatable(
                "command.tensura_ali_addon.progress.race_current",
                currentRace.getName(), stage, hitRedPct
        ).withStyle(ChatFormatting.GOLD));

        if (stage >= 4) {
            sendChecklistLine(player, true, Component.translatable("command.tensura_ali_addon.progress.race_maxed"));
            return 1;
        }

        ManasRace nextRace = AdapterRaceHandler.getNextAdapterStage(stage);
        if (nextRace != null) {
            player.sendSystemMessage(Component.translatable(
                    "command.tensura_ali_addon.progress.next_goal", nextRace.getName()
            ).withStyle(ChatFormatting.YELLOW));
        }

        double currentEp = EnergyHelper.getBaseMaxEP(player);
        int resists = ResistCountEvolutionRequirement.countUnlocked(player, false);
        int nulls = ResistCountEvolutionRequirement.countUnlocked(player, true);
        IExistence existence = TensuraStorages.getExistenceFrom(player);

        if (stage == 1) {
            double reqEp = AliAddonConfig.ADAPTER_EVO2_EP.get();
            int reqRes = AliAddonConfig.ADAPTER_EVO2_RESISTANCES.get();
            SkillStorage storage = SkillAPI.getSkillsFrom(player);
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendChecklistLine(player, resists >= reqRes, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.resistances", resists, reqRes));
            sendSkillMasteryLine(player, storage, ModSkills.ADAPTIVE_PULSE.get(), true);
        } else if (stage == 2) {
            double reqEp = AliAddonConfig.ADAPTER_EVO3_EP.get();
            int reqRes = AliAddonConfig.ADAPTER_EVO3_RESISTANCES.get();
            int dmgTypes = AdaptationTriggerHandler.getSurvivedDamageTypeCount(player);
            int reqDmgTypes = AliAddonConfig.TRIGGER_DISTINCT_DAMAGE_TYPES_REQUIRED.get();
            int nearDeaths = AdaptationTriggerHandler.getNearDeathCount(player);
            int reqNearDeaths = AliAddonConfig.TRIGGER_NEAR_DEATH_COUNT_REQUIRED.get();
            int hpPct = (int) Math.round(AliAddonConfig.TRIGGER_NEAR_DEATH_HP_THRESHOLD.get() * 100.0D);
            int debuffs = AdaptationTriggerHandler.getPeakHarmfulDebuffCount(player);
            int reqDebuffs = AliAddonConfig.TRIGGER_SIMULTANEOUS_DEBUFFS_REQUIRED.get();

            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendChecklistLine(player, resists >= reqRes, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.resistances", resists, reqRes));
            sendChecklistLine(player, dmgTypes >= reqDmgTypes, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.damage_types", dmgTypes, reqDmgTypes));
            sendChecklistLine(player, nearDeaths >= reqNearDeaths, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.near_death", nearDeaths, reqNearDeaths, hpPct));
            sendChecklistLine(player, debuffs >= reqDebuffs, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.simultaneous_debuffs", debuffs, reqDebuffs));
        } else if (stage == 3) {
            double reqEp = AliAddonConfig.ADAPTER_EVO4_EP.get();
            int reqNulls = AliAddonConfig.ADAPTER_EVO4_NULLIFICATIONS.get();
            boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
            boolean hasLord = SkillUtils.hasSkillFully(player, ModSkills.LORD_OF_ADAPTATION.get());
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendChecklistLine(player, awakened, Component.translatable(
                    "command.tensura_ali_addon.progress.req.awakened"));
            sendChecklistLine(player, hasLord, Component.translatable(
                    "command.tensura_ali_addon.progress.req.skill_unlocked", ModSkills.LORD_OF_ADAPTATION.get().getName()));
            sendChecklistLine(player, nulls >= reqNulls, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.nullifications", nulls, reqNulls));
        }
        return 1;
    }

    private static int showConstructRaceProgress(ServerPlayer player, int stage) {
        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.construct_race")
                .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));

        Optional<ManasRaceInstance> raceOpt = RaceAPI.getRaceFrom(player).getRace();
        if (raceOpt.isEmpty()) {
            return 1;
        }
        ManasRace currentRace = raceOpt.get().getRace();
        int forgePct = (int) Math.round(ConstructRaceHandler.getForgeSynergyReduction(player) * 100.0D);
        int physPct = (int) Math.round(ConstructRaceHandler.getPhysicalMitigation(stage) * 100.0D);
        player.sendSystemMessage(Component.translatable(
                "command.tensura_ali_addon.progress.construct_current",
                currentRace.getName(), stage, forgePct, physPct
        ).withStyle(ChatFormatting.GOLD));

        if (stage >= 4) {
            sendChecklistLine(player, true, Component.translatable("command.tensura_ali_addon.progress.construct_maxed"));
            return 1;
        }

        ManasRace nextRace = ConstructRaceHandler.getNextConstructStage(stage);
        if (nextRace != null) {
            player.sendSystemMessage(Component.translatable(
                    "command.tensura_ali_addon.progress.next_goal", nextRace.getName()
            ).withStyle(ChatFormatting.YELLOW));
        }

        double currentEp = EnergyHelper.getBaseMaxEP(player);
        int resists = ResistCountEvolutionRequirement.countUnlocked(player, false);
        IExistence existence = TensuraStorages.getExistenceFrom(player);
        SkillStorage storage = SkillAPI.getSkillsFrom(player);

        if (stage == 1) {
            double reqEp = AliAddonConfig.CONSTRUCT_EVO2_EP.get();
            int reqRes = AliAddonConfig.CONSTRUCT_EVO2_RESISTANCES.get();
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendChecklistLine(player, resists >= reqRes, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.resistances", resists, reqRes));
        } else if (stage == 2) {
            double reqEp = AliAddonConfig.CONSTRUCT_EVO3_EP.get();
            int reqRes = AliAddonConfig.CONSTRUCT_EVO3_RESISTANCES.get();
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendSkillMasteryLine(player, storage, ExtraSkills.STRENGTHEN_BODY.get(), true);
            sendChecklistLine(player, resists >= reqRes, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.resistances", resists, reqRes));
        } else if (stage == 3) {
            double reqEp = AliAddonConfig.CONSTRUCT_EVO4_EP.get();
            int reqRes = AliAddonConfig.CONSTRUCT_EVO4_RESISTANCES.get();
            boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendChecklistLine(player, awakened, Component.translatable(
                    "command.tensura_ali_addon.progress.req.awakened"));
            sendSkillMasteryLine(player, storage, ExtraSkills.STEEL_STRENGTH.get(), true);
            sendChecklistLine(player, resists >= reqRes, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.resistances", resists, reqRes));
        }
        return 1;
    }

    private static int showShadowbornRaceProgress(ServerPlayer player, int stage) {
        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.shadowborn_race")
                .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));

        Optional<ManasRaceInstance> raceOpt = RaceAPI.getRaceFrom(player).getRace();
        if (raceOpt.isEmpty()) {
            return 1;
        }
        ManasRace currentRace = raceOpt.get().getRace();
        int dodgePct = (int) Math.round(ShadowbornRaceHandler.getRacialDodgeChance(stage) * 100.0D);
        int shadowSynPct = (int) Math.round(ShadowbornRaceHandler.getShadowSynergyReduction(player) * 100.0D);
        int ambushPct = (int) Math.round(ShadowbornRaceHandler.getShadowAmbushRacialBonus(player) * 100.0D);
        player.sendSystemMessage(Component.translatable(
                "command.tensura_ali_addon.progress.shadowborn_current",
                currentRace.getName(), stage, dodgePct, shadowSynPct, ambushPct
        ).withStyle(ChatFormatting.LIGHT_PURPLE));

        if (stage >= 4) {
            sendChecklistLine(player, true, Component.translatable("command.tensura_ali_addon.progress.shadowborn_maxed"));
            return 1;
        }

        ManasRace nextRace = ShadowbornRaceHandler.getNextShadowbornStage(stage);
        if (nextRace != null) {
            player.sendSystemMessage(Component.translatable(
                    "command.tensura_ali_addon.progress.next_goal", nextRace.getName()
            ).withStyle(ChatFormatting.YELLOW));
        }

        double currentEp = EnergyHelper.getBaseMaxEP(player);
        int resists = ResistCountEvolutionRequirement.countUnlocked(player, false);
        IExistence existence = TensuraStorages.getExistenceFrom(player);
        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        boolean hasShadowLine = SkillUtils.hasSkillFully(player, ModSkills.SHADOW_SOVEREIGN.get())
                || SkillUtils.hasSkillFully(player, ModSkills.LORD_OF_SHADOWS.get());

        if (stage == 1) {
            double reqEp = AliAddonConfig.SHADOWBORN_EVO2_EP.get();
            int reqRes = AliAddonConfig.SHADOWBORN_EVO2_RESISTANCES.get();
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendSkillMasteryLine(player, storage, ModSkills.UMBRAL_DOMAIN.get(), true);
            sendChecklistLine(player, resists >= reqRes, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.resistances", resists, reqRes));
        } else if (stage == 2) {
            double reqEp = AliAddonConfig.SHADOWBORN_EVO3_EP.get();
            int reqRes = AliAddonConfig.SHADOWBORN_EVO3_RESISTANCES.get();
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            if (hasShadowLine) {
                sendChecklistLine(player, true, Component.translatable(
                        "command.tensura_ali_addon.progress.req.skill_unlocked",
                        SkillUtils.hasSkillFully(player, ModSkills.LORD_OF_SHADOWS.get())
                                ? ModSkills.LORD_OF_SHADOWS.get().getName()
                                : ModSkills.SHADOW_SOVEREIGN.get().getName()));
            } else {
                sendSkillMasteryLine(player, storage, ExtraSkills.SHADOW_MOTION.get(), true);
            }
            sendChecklistLine(player, resists >= reqRes, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.resistances", resists, reqRes));
        } else if (stage == 3) {
            double reqEp = AliAddonConfig.SHADOWBORN_EVO4_EP.get();
            int reqRes = AliAddonConfig.SHADOWBORN_EVO4_RESISTANCES.get();
            boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendChecklistLine(player, awakened, Component.translatable(
                    "command.tensura_ali_addon.progress.req.awakened"));
            if (hasShadowLine) {
                sendChecklistLine(player, true, Component.translatable(
                        "command.tensura_ali_addon.progress.req.skill_unlocked",
                        SkillUtils.hasSkillFully(player, ModSkills.LORD_OF_SHADOWS.get())
                                ? ModSkills.LORD_OF_SHADOWS.get().getName()
                                : ModSkills.SHADOW_SOVEREIGN.get().getName()));
            } else {
                sendSkillMasteryLine(player, storage, ExtraSkills.SPATIAL_MOTION.get(), true);
            }
            sendChecklistLine(player, resists >= reqRes, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.resistances", resists, reqRes));
        }
        return 1;
    }

    private static int showAstralRaceProgress(ServerPlayer player, int stage) {
        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.astral_race")
                .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));

        Optional<ManasRaceInstance> raceOpt = RaceAPI.getRaceFrom(player).getRace();
        if (raceOpt.isEmpty()) {
            return 1;
        }
        ManasRace currentRace = raceOpt.get().getRace();
        int maxMagPct = switch (stage) {
            case 1 -> 25;
            case 2 -> 40;
            case 3 -> 60;
            default -> 85;
        };
        int chantPct = switch (stage) {
            case 1 -> 35;
            case 2 -> 60;
            case 3 -> 95;
            default -> 140;
        };
        int costRedPct = switch (stage) {
            case 1 -> 8;
            case 2 -> 14;
            case 3 -> 20;
            default -> 28;
        };
        player.sendSystemMessage(Component.translatable(
                "command.tensura_ali_addon.progress.astral_current",
                currentRace.getName(), stage, maxMagPct, chantPct, costRedPct
        ).withStyle(ChatFormatting.GOLD));

        if (stage >= 4) {
            sendChecklistLine(player, true, Component.translatable("command.tensura_ali_addon.progress.astral_maxed"));
            return 1;
        }

        ManasRace nextRace = AstralRaceHandler.getNextAstralStage(stage);
        if (nextRace != null) {
            player.sendSystemMessage(Component.translatable(
                    "command.tensura_ali_addon.progress.next_goal", nextRace.getName()
            ).withStyle(ChatFormatting.YELLOW));
        }

        double currentEp = EnergyHelper.getBaseMaxEP(player);
        int resists = ResistCountEvolutionRequirement.countUnlocked(player, false);
        IExistence existence = TensuraStorages.getExistenceFrom(player);
        SkillStorage storage = SkillAPI.getSkillsFrom(player);

        if (stage == 1) {
            double reqEp = AliAddonConfig.ASTRAL_EVO2_EP.get();
            int reqRes = AliAddonConfig.ASTRAL_EVO2_RESISTANCES.get();
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendSkillMasteryLine(player, storage, ModSkills.CELESTIAL_SEAL.get(), true);
            sendChecklistLine(player, resists >= reqRes, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.resistances", resists, reqRes));
        } else if (stage == 2) {
            double reqEp = AliAddonConfig.ASTRAL_EVO3_EP.get();
            int reqRes = AliAddonConfig.ASTRAL_EVO3_RESISTANCES.get();
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendSkillMasteryLine(player, storage, ExtraSkills.THOUGHT_ACCELERATION.get(), true);
            sendChecklistLine(player, resists >= reqRes, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.resistances", resists, reqRes));
        } else if (stage == 3) {
            double reqEp = AliAddonConfig.ASTRAL_EVO4_EP.get();
            int reqRes = AliAddonConfig.ASTRAL_EVO4_RESISTANCES.get();
            boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
            boolean hasMagicRes = SkillUtils.hasSkillFully(player, ResistanceSkills.MAGIC_RESISTANCE.get())
                    || SkillUtils.hasSkillFully(player, ResistanceSkills.MAGIC_NULLIFICATION.get());
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendChecklistLine(player, awakened, Component.translatable(
                    "command.tensura_ali_addon.progress.req.awakened"));
            sendChecklistLine(player, hasMagicRes, Component.translatable(
                    "command.tensura_ali_addon.progress.req.skill_unlocked", ResistanceSkills.MAGIC_RESISTANCE.get().getName()));
            sendChecklistLine(player, resists >= reqRes, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.resistances", resists, reqRes));
        }
        return 1;
    }

    private static int showChimeraRaceProgress(ServerPlayer player, int stage) {
        player.sendSystemMessage(Component.translatable("command.tensura_ali_addon.progress.section.chimera_race")
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));

        Optional<ManasRaceInstance> raceOpt = RaceAPI.getRaceFrom(player).getRace();
        if (raceOpt.isEmpty()) {
            return 1;
        }
        ManasRace currentRace = raceOpt.get().getRace();
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        ChimeraBranch branch = ChimeraRaceHandler.getEffectiveBranch(player);
        int regenPct = (int) Math.round(ChimeraData.getPassiveRegenFactorForStage(stage) * 100.0D);

        player.sendSystemMessage(Component.translatable(
                "command.tensura_ali_addon.progress.chimera_current",
                currentRace.getName(),
                stage,
                data.getUnlockedTraitCount(),
                data.getWeaponKills(),
                regenPct,
                Component.translatable(branch.getTranslationKey())
        ).withStyle(ChatFormatting.GOLD));

        if (stage >= 5) {
            sendChecklistLine(player, true, Component.translatable("command.tensura_ali_addon.progress.chimera_maxed"));
            return 1;
        }

        double currentEp = EnergyHelper.getBaseMaxEP(player);
        int unlockedTraits = data.getUnlockedTraitCount();
        int kills = data.getWeaponKills();
        IExistence existence = TensuraStorages.getExistenceFrom(player);
        SkillStorage storage = SkillAPI.getSkillsFrom(player);

        if (stage == 1) {
            double reqEp = AliAddonConfig.CHIMERA_EVO2_EP.get();
            int reqTraits = AliAddonConfig.CHIMERA_EVO2_TRAITS.get();
            int reqKills = AliAddonConfig.CHIMERA_EVO2_KILLS.get();
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendChecklistLine(player, unlockedTraits >= reqTraits, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_traits", unlockedTraits, reqTraits));
            sendChecklistLine(player, kills >= reqKills, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_kills", kills, reqKills));
        } else if (stage == 2) {
            double reqEp = AliAddonConfig.CHIMERA_EVO3_EP.get();
            int reqTraits = AliAddonConfig.CHIMERA_EVO3_TRAITS.get();
            int reqKills = AliAddonConfig.CHIMERA_EVO3_KILLS.get();
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendChecklistLine(player, unlockedTraits >= reqTraits, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_traits", unlockedTraits, reqTraits));
            sendChecklistLine(player, kills >= reqKills, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_kills", kills, reqKills));
            sendSkillMasteryLine(player, storage, ModSkills.CHIMERIC_SYNTHESIS.get(), true);
            sendSkillMasteryLine(player, storage, ModSkills.SHIFTING_FLESH.get(), true);
            sendChecklistLine(player, data.isTraitUnlocked(ChimeraTrait.NOCTURNAL), Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_specific_trait",
                    Component.translatable(ChimeraTrait.NOCTURNAL.getNameKey()),
                    data.isTraitUnlocked(ChimeraTrait.NOCTURNAL) ? "✔" : "✘"));
            sendChecklistLine(player, data.isTraitUnlocked(ChimeraTrait.ARCANE_CORE), Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_specific_trait",
                    Component.translatable(ChimeraTrait.ARCANE_CORE.getNameKey()),
                    data.isTraitUnlocked(ChimeraTrait.ARCANE_CORE) ? "✔" : "✘"));
        } else if (stage == 3) {
            double reqEp = AliAddonConfig.CHIMERA_EVO4_EP.get();
            int reqTraits = AliAddonConfig.CHIMERA_EVO4_TRAITS.get();
            int reqKills = AliAddonConfig.CHIMERA_EVO4_KILLS.get();
            int fusions = ChimeraFusion.countAvailableFusions(data.getUnlockedTraitsView());
            boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendChecklistLine(player, awakened, Component.translatable("command.tensura_ali_addon.progress.req.awakened"));
            sendChecklistLine(player, unlockedTraits >= reqTraits, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_traits", unlockedTraits, reqTraits));
            sendChecklistLine(player, fusions >= 1, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_fusions", fusions, 1));
            sendChecklistLine(player, kills >= reqKills, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_kills", kills, reqKills));
        } else if (stage == 4) {
            double reqEp = AliAddonConfig.CHIMERA_EVO5_EP.get();
            int reqTraits = AliAddonConfig.CHIMERA_EVO5_TRAITS.get();
            int reqKills = AliAddonConfig.CHIMERA_EVO5_KILLS.get();
            int fusions = ChimeraFusion.countAvailableFusions(data.getUnlockedTraitsView());
            boolean awakened = existence.isTrueDemonLord() || existence.isTrueHero();
            sendChecklistLine(player, currentEp >= reqEp, Component.translatable(
                    "message.tensura_ali_addon.possession_req_ep", formatNumber((long) currentEp), formatNumber((long) reqEp)));
            sendChecklistLine(player, awakened, Component.translatable("command.tensura_ali_addon.progress.req.awakened"));
            sendChecklistLine(player, unlockedTraits >= reqTraits, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_traits", unlockedTraits, reqTraits));
            sendChecklistLine(player, fusions >= 2, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_fusions", fusions, 2));
            sendChecklistLine(player, kills >= reqKills, Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_kills", kills, reqKills));
        }

        // Predator / Chimeric Predator progression checklist
        int mimics = data.getMimickedSkillsCount();
        if (ChimeraPredationHelper.hasChimericPredator(player)) {
            sendChecklistLine(player, true, Component.translatable(
                    "command.tensura_ali_addon.progress.chimera_predator_done",
                    ModSkills.CHIMERIC_PREDATOR.get().getName(), mimics));
        } else if (ChimeraPredationHelper.hasNativePredator(player)) {
            int reqMimics = AliAddonConfig.CHIMERA_CHIMERIC_PREDATOR_MIN_MIMICS.get();
            sendChecklistLine(player, ChimeraPredationHelper.canConvertToChimericPredator(player),
                    Component.translatable("command.tensura_ali_addon.progress.chimera_predator_convert",
                            mimics, reqMimics));
        } else {
            int reqMimics = AliAddonConfig.CHIMERA_PREDATOR_UNLOCK_MIN_MIMICS.get();
            sendChecklistLine(player, mimics >= reqMimics && data.isTraitUnlocked(ChimeraTrait.MIMIC_CELL),
                    Component.translatable("command.tensura_ali_addon.progress.chimera_predator_unlock",
                            mimics, reqMimics));
        }

        // Racial Milestones & Ritual summary
        boolean milestonesOn = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.CHIMERA_MILESTONES_ENABLED.get();
        int killSteps = ChimeraData.computeKillMilestoneCount(stage, kills);
        double totalHp = ChimeraData.CHIMERA_BASE_HP + ChimeraData.computeTotalChimeraHpModifier(
                stage, kills, milestonesOn,
                data.isRitualMutated(), data.getRitualStartingHpBonus(), data.isRitualEmpowered());
        int bossTier = milestonesOn ? ChimeraData.computeBossMilestoneTier(data.getBossKills()) : 0;
        int traitTier = milestonesOn ? ChimeraData.computeTraitMilestoneTier(unlockedTraits) : 0;
        int mimicTier = milestonesOn ? ChimeraData.computeMimicMilestoneTier(mimics) : 0;
        player.sendSystemMessage(Component.translatable(
                "command.tensura_ali_addon.progress.chimera_milestones_summary",
                killSteps, (int) Math.round(totalHp), bossTier, traitTier, mimicTier
        ).withStyle(ChatFormatting.GOLD));
        if (data.isRitualEmpowered()) {
            player.sendSystemMessage(Component.translatable("gui.tensura_ali_addon.chimera.milestones.ritual_2x")
                    .withStyle(ChatFormatting.YELLOW));
        } else if (data.isRitualMutated()) {
            player.sendSystemMessage(Component.translatable("gui.tensura_ali_addon.chimera.milestones.ritual_mutated",
                    (int) Math.round(ChimeraData.CHIMERA_BASE_HP + data.getRitualStartingHpBonus()))
                    .withStyle(ChatFormatting.YELLOW));
        }
        return 1;
    }

    private static void sendSkillMasteryLine(ServerPlayer player, SkillStorage storage, ManasSkill skill, boolean requireMastery) {
        Optional<ManasSkillInstance> opt = storage.getSkill(skill);
        boolean unlocked = opt.isPresent() && opt.get().getMastery() >= 0.0D;
        if (requireMastery) {
            boolean mastered = unlocked && opt.get().isMastered(player);
            int cur = unlocked ? (int) Math.max(0.0D, opt.get().getMastery()) : 0;
            int max = opt.map(ManasSkillInstance::getMaxMastery).orElse(100);
            sendChecklistLine(player, mastered, Component.translatable(
                    "command.tensura_ali_addon.progress.req.skill_mastery",
                    skill.getName(), cur, max
            ));
        } else {
            sendChecklistLine(player, unlocked, Component.translatable(
                    "command.tensura_ali_addon.progress.req.skill_unlocked",
                    skill.getName()
            ));
        }
    }

    private static void sendChecklistLine(ServerPlayer player, boolean done, MutableComponent label) {
        MutableComponent prefix = Component.literal(done ? " [✔] " : " [✘] ")
                .withStyle(done ? ChatFormatting.GREEN : ChatFormatting.RED);
        player.sendSystemMessage(prefix.append(label.withStyle(done ? ChatFormatting.GREEN : ChatFormatting.GRAY)));
    }

    private static String formatNumber(long value) {
        return NumberFormat.getIntegerInstance(Locale.US).format(value);
    }
}
