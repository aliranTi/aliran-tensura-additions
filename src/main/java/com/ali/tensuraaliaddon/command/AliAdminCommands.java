package com.ali.tensuraaliaddon.command;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.gateway.GatewayCompletionTracker;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRacialActive;
import com.ali.tensuraaliaddon.race.chimera.ChimeraTrait;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import com.ali.tensuraaliaddon.registry.ModItems;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.ali.tensuraaliaddon.skill.adaptation.AdaptationTriggerHandler;
import com.ali.tensuraaliaddon.skill.artifice.ArtificeEvolutionHelper;
import com.ali.tensuraaliaddon.skill.artifice.LordOfArtificeSkill;
import com.ali.tensuraaliaddon.skill.possession.PossessionEvolutionHelper;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.ability.skill.resist.ResistSkill;
import io.github.manasmods.tensura.ability.subclass.IResearcherEnchanter;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.skill.ExtraSkills;
import io.github.manasmods.tensura.registry.skill.IntrinsicSkills;
import io.github.manasmods.tensura.registry.skill.ResistanceSkills;
import io.github.manasmods.tensura.registry.skill.UniqueSkills;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * OP-only (level 2) administration & testing commands mounted under /aliran admin.
 * Supports completing evolution requirements, manipulating Lord of Artifice's Enchantment Grimoire,
 * granting mod skills, resetting cooldowns, spawning relics/materials, and managing Gateway progress.
 */
public final class AliAdminCommands {
    private static final SuggestionProvider<CommandSourceStack> ENCHANTMENT_SUGGESTIONS = (ctx, builder) -> {
        Registry<Enchantment> reg = ctx.getSource().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        return SharedSuggestionProvider.suggestResource(reg.keySet(), builder);
    };

    private AliAdminCommands() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> buildAdminNode() {
        LiteralArgumentBuilder<CommandSourceStack> admin = Commands.literal("admin")
                .requires(src -> src.hasPermission(2));

        // 1) /aliran admin unlock_reqs <line> [player]
        LiteralArgumentBuilder<CommandSourceStack> unlockReqs = Commands.literal("unlock_reqs");
        String[] lines = {
                "adaptation", "possession_unique", "possession_ultimate",
                "command", "shadow_unique", "shadow_ultimate",
                "artifice", "adapter_race", "construct_race", "shadowborn_race", "astral_race", "chimera_race", "all"
        };
        for (String line : lines) {
            unlockReqs.then(Commands.literal(line)
                    .executes(ctx -> unlockRequirements(ctx.getSource(), ctx.getSource().getPlayerOrException(), line))
                    .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> unlockRequirements(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), line))));
        }
        admin.then(unlockReqs);

        // 2) /aliran admin artifice ...
        LiteralArgumentBuilder<CommandSourceStack> artifice = Commands.literal("artifice")
                .then(Commands.literal("unlock_all")
                        .executes(ctx -> artificeUnlockAll(ctx.getSource(), ctx.getSource().getPlayerOrException(), 1))
                        .then(Commands.argument("level", IntegerArgumentType.integer(1, 255))
                                .executes(ctx -> artificeUnlockAll(ctx.getSource(), ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "level")))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> artificeUnlockAll(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), IntegerArgumentType.getInteger(ctx, "level"))))))
                .then(Commands.literal("max_all")
                        .executes(ctx -> artificeMaxAll(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> artificeMaxAll(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("boost_all")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 20))
                                .executes(ctx -> artificeBoostAll(ctx.getSource(), ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "amount")))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> artificeBoostAll(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), IntegerArgumentType.getInteger(ctx, "amount"))))))
                .then(Commands.literal("add")
                        .then(Commands.argument("enchantment", ResourceLocationArgument.id())
                                .suggests(ENCHANTMENT_SUGGESTIONS)
                                .then(Commands.argument("level", IntegerArgumentType.integer(1, 255))
                                        .executes(ctx -> artificeAddOne(ctx.getSource(), ctx.getSource().getPlayerOrException(), ResourceLocationArgument.getId(ctx, "enchantment"), IntegerArgumentType.getInteger(ctx, "level")))
                                        .then(Commands.argument("player", EntityArgument.player())
                                                .executes(ctx -> artificeAddOne(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), ResourceLocationArgument.getId(ctx, "enchantment"), IntegerArgumentType.getInteger(ctx, "level")))))))
                .then(Commands.literal("clear_cooldowns")
                        .executes(ctx -> clearArtificeCooldowns(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> clearArtificeCooldowns(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))));
        admin.then(artifice);

        // 3) /aliran admin skill ...
        LiteralArgumentBuilder<CommandSourceStack> skillGrant = Commands.literal("grant");
        Map<String, ManasSkill> modSkills = getModSkillMap();
        for (String name : modSkills.keySet()) {
            skillGrant.then(Commands.literal(name)
                    .executes(ctx -> grantAddonSkill(ctx.getSource(), ctx.getSource().getPlayerOrException(), name, false))
                    .then(Commands.argument("mastered", BoolArgumentType.bool())
                            .executes(ctx -> grantAddonSkill(ctx.getSource(), ctx.getSource().getPlayerOrException(), name, BoolArgumentType.getBool(ctx, "mastered")))
                            .then(Commands.argument("player", EntityArgument.player())
                                    .executes(ctx -> grantAddonSkill(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), name, BoolArgumentType.getBool(ctx, "mastered"))))));
        }
        skillGrant.then(Commands.literal("all")
                .executes(ctx -> grantAllAddonSkills(ctx.getSource(), ctx.getSource().getPlayerOrException(), false))
                .then(Commands.argument("mastered", BoolArgumentType.bool())
                        .executes(ctx -> grantAllAddonSkills(ctx.getSource(), ctx.getSource().getPlayerOrException(), BoolArgumentType.getBool(ctx, "mastered")))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> grantAllAddonSkills(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), BoolArgumentType.getBool(ctx, "mastered"))))));

        LiteralArgumentBuilder<CommandSourceStack> skillNode = Commands.literal("skill")
                .then(skillGrant)
                .then(Commands.literal("reset_cooldowns")
                        .executes(ctx -> resetAllModCooldowns(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> resetAllModCooldowns(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))));
        admin.then(skillNode);

        // 4) /aliran admin relics ...
        LiteralArgumentBuilder<CommandSourceStack> relics = Commands.literal("relics")
                .then(Commands.literal("give_all")
                        .executes(ctx -> giveAllRelics(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> giveAllRelics(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("give_materials")
                        .executes(ctx -> giveAllMaterials(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> giveAllMaterials(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))));
        admin.then(relics);

        // 5) /aliran admin gateways ...
        LiteralArgumentBuilder<CommandSourceStack> gateways = Commands.literal("gateways")
                .then(Commands.literal("complete_all")
                        .executes(ctx -> completeAllGateways(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> completeAllGateways(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("reset")
                        .executes(ctx -> resetGateways(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> resetGateways(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))));
        admin.then(gateways);

        // 6) /aliran admin chimera ...
        LiteralArgumentBuilder<CommandSourceStack> selectActive = Commands.literal("select_active");
        for (ChimeraRacialActive active : ChimeraRacialActive.values()) {
            selectActive.then(Commands.literal(active.getId())
                    .executes(ctx -> chimeraSelectActive(ctx.getSource(), ctx.getSource().getPlayerOrException(), active))
                    .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> chimeraSelectActive(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), active))));
        }
        LiteralArgumentBuilder<CommandSourceStack> chimeraNode = Commands.literal("chimera")
                .then(Commands.literal("unlock_all_traits")
                        .executes(ctx -> chimeraUnlockAllTraits(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> chimeraUnlockAllTraits(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("set_kills")
                        .then(Commands.argument("kills", IntegerArgumentType.integer(0, 100000))
                                .executes(ctx -> chimeraSetKills(ctx.getSource(), ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "kills")))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> chimeraSetKills(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), IntegerArgumentType.getInteger(ctx, "kills"))))))
                .then(selectActive);
        admin.then(chimeraNode);

        return admin;
    }

    // ==================== 1) Complete Evolution Requirements ====================

    private static int unlockRequirements(CommandSourceStack source, ServerPlayer target, String line) {
        switch (line) {
            case "adaptation" -> applyAdaptationReqs(target);
            case "possession_unique" -> applyPossessionUniqueReqs(target);
            case "possession_ultimate" -> applyPossessionUltimateReqs(target);
            case "command" -> applyCommandReqs(target);
            case "shadow_unique" -> applyShadowUniqueReqs(target);
            case "shadow_ultimate" -> applyShadowUltimateReqs(target);
            case "artifice" -> applyArtificeReqs(target);
            case "adapter_race" -> applyAdapterRaceReqs(target);
            case "construct_race" -> applyConstructRaceReqs(target);
            case "shadowborn_race" -> applyShadowbornRaceReqs(target);
            case "astral_race" -> applyAstralRaceReqs(target);
            case "chimera_race" -> applyChimeraRaceReqs(target);
            case "all" -> {
                applyAdaptationReqs(target);
                applyPossessionUniqueReqs(target);
                applyPossessionUltimateReqs(target);
                applyCommandReqs(target);
                applyShadowUniqueReqs(target);
                applyShadowUltimateReqs(target);
                applyArtificeReqs(target);
                applyAdapterRaceReqs(target);
                applyConstructRaceReqs(target);
                applyShadowbornRaceReqs(target);
                applyAstralRaceReqs(target);
                applyChimeraRaceReqs(target);
            }
            default -> {
                return 0;
            }
        }
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.reqs_completed", line, target.getName()
        ).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static void applyChimeraRaceReqs(ServerPlayer player) {
        ensureSkill(player, ModSkills.CHIMERIC_SYNTHESIS.get(), true);
        ensureSkill(player, ModSkills.SHIFTING_FLESH.get(), true);
        ensureAwakened(player);
        ensureMinEp(player, AliAddonConfig.CHIMERA_EVO5_EP.get());
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        for (ChimeraTrait trait : ChimeraTrait.values()) {
            data.unlockTraitDirectly(trait);
        }
        data.setWeaponKills(Math.max(data.getWeaponKills(), AliAddonConfig.CHIMERA_EVO5_KILLS.get()));
        ChimeraRaceHandler.refreshPlayerState(player, true);
    }

    private static int chimeraUnlockAllTraits(CommandSourceStack source, ServerPlayer target) {
        ChimeraData data = target.getData(ModAttachments.CHIMERA_DATA);
        for (ChimeraTrait trait : ChimeraTrait.values()) {
            data.unlockTraitDirectly(trait);
        }
        ChimeraRaceHandler.refreshPlayerState(target, true);
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.chimera_traits_unlocked", target.getName()
        ).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int chimeraSetKills(CommandSourceStack source, ServerPlayer target, int kills) {
        ChimeraData data = target.getData(ModAttachments.CHIMERA_DATA);
        data.setWeaponKills(kills);
        ChimeraRaceHandler.refreshPlayerState(target, true);
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.chimera_kills_set", kills, target.getName()
        ).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int chimeraSelectActive(CommandSourceStack source, ServerPlayer target, ChimeraRacialActive active) {
        ChimeraData data = target.getData(ModAttachments.CHIMERA_DATA);
        if (active.getRequiredTrait() != null) {
            data.unlockTraitDirectly(active.getRequiredTrait());
        }
        data.selectRacialActive(active);
        ChimeraRaceHandler.refreshPlayerState(target, true);
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.chimera_active_selected",
                Component.translatable(active.getNameKey()),
                target.getName()
        ).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static void applyAdaptationReqs(ServerPlayer player) {
        ensureSkill(player, ModSkills.ADAPTIVE_PULSE.get(), true);
        AdaptationTriggerHandler.markAllTriggersComplete(player);
        ensureSkill(player, ModSkills.ADAPTIVE_RESISTANCE.get(), true);
        ensureAwakened(player);
        ensureMinEp(player, AliAddonConfig.UNIQUE_EVOLVE_MIN_EP.get());
        grantResistSkills(player, AliAddonConfig.UNIQUE_EVOLVE_MIN_RESISTANCES.get(), false);
    }

    private static void applyPossessionUniqueReqs(ServerPlayer player) {
        ensureSkill(player, IntrinsicSkills.POSSESSION.get(), true);
        ensureSkill(player, IntrinsicSkills.ABSORB_DISSOLVE.get(), AliAddonConfig.USURPING_POSSESSION_REQUIRE_ABSORB_MASTERED.get());
        ensureSeedOrEgg(player);
        ensureMinEp(player, AliAddonConfig.USURPING_POSSESSION_MIN_EP.get());
        for (ManasSkill req : PossessionEvolutionHelper.resolveConfiguredSkills(AliAddonConfig.USURPING_POSSESSION_REQUIRED_SKILLS.get())) {
            ensureSkill(player, req, false);
        }
    }

    private static void applyPossessionUltimateReqs(ServerPlayer player) {
        ensureSkill(player, ModSkills.USURPING_POSSESSION.get(), AliAddonConfig.POSSESSION_EVO_REQUIRE_UNIQUE_MASTERED.get());
        ensureAwakened(player);
        ensureMinEp(player, AliAddonConfig.POSSESSION_EVO_MIN_EP.get());
        int minAbsorbed = AliAddonConfig.POSSESSION_EVO_MIN_ABSORBED_SKILLS.get();
        if (minAbsorbed > 0) {
            PossessionEvolutionHelper.setAbsorbedSkillsCount(player, minAbsorbed);
        }
        for (ManasSkill req : PossessionEvolutionHelper.resolveConfiguredSkills(AliAddonConfig.POSSESSION_EVO_REQUIRED_SKILLS.get())) {
            ensureSkill(player, req, false);
        }
    }

    private static void applyCommandReqs(ServerPlayer player) {
        ensureSkill(player, UniqueSkills.COMMANDER.get(), true);
        ensureSkill(player, UniqueSkills.SPEARHEAD.get(), false);
        if (AliAddonConfig.COMMAND_EVO_REQUIRE_AWAKENING.get()) {
            ensureAwakened(player);
        }
        ensureMinEp(player, AliAddonConfig.COMMAND_EVO_MIN_EP.get());
    }

    private static void applyShadowUniqueReqs(ServerPlayer player) {
        ensureSkill(player, ExtraSkills.SHADOW_MOTION.get(), true);
        ensureSkill(player, ExtraSkills.SPATIAL_MOTION.get(), true);
        if (AliAddonConfig.SHADOW_UNIQUE_REQUIRE_BLACK_FLAME.get()) {
            ensureSkill(player, ExtraSkills.BLACK_FLAME.get(), false);
        }
        if (AliAddonConfig.SHADOW_UNIQUE_REQUIRE_SEED_OR_EGG.get()) {
            ensureSeedOrEgg(player);
        }
        ensureMinEp(player, AliAddonConfig.SHADOW_UNIQUE_MIN_EP.get());
    }

    private static void applyShadowUltimateReqs(ServerPlayer player) {
        ensureSkill(player, ModSkills.SHADOW_SOVEREIGN.get(), true);
        ensureSkill(player, ExtraSkills.SPATIAL_DOMINATION.get(), AliAddonConfig.SHADOW_ULTIMATE_REQUIRE_SPATIAL_DOMINATION_MASTERED.get());
        ensureAwakened(player);
        ensureMinEp(player, AliAddonConfig.SHADOW_ULTIMATE_MIN_EP.get());
    }

    private static void applyArtificeReqs(ServerPlayer player) {
        ensureSkill(player, UniqueSkills.RESEARCHER.get(), true);
        ensureSkill(player, UniqueSkills.GODLY_CRAFTSMAN.get(), AliAddonConfig.ARTIFICE_REQUIRE_GODLY_CRAFTSMAN_MASTERED.get());
        if (AliAddonConfig.ARTIFICE_REQUIRE_AWAKENING.get()) {
            ensureAwakened(player);
        }
        ensureMinEp(player, AliAddonConfig.ARTIFICE_MIN_EP.get());
    }

    private static void applyAdapterRaceReqs(ServerPlayer player) {
        ensureAwakened(player);
        ensureMinEp(player, AliAddonConfig.ADAPTER_EVO4_EP.get());
        ensureSkill(player, ModSkills.ADAPTIVE_PULSE.get(), true);
        AdaptationTriggerHandler.markAllTriggersComplete(player);
        ensureSkill(player, ModSkills.LORD_OF_ADAPTATION.get(), true);
        grantResistSkills(player, Math.max(AliAddonConfig.ADAPTER_EVO3_RESISTANCES.get(), 10), false);
        grantResistSkills(player, AliAddonConfig.ADAPTER_EVO4_NULLIFICATIONS.get(), true);
    }

    private static void applyConstructRaceReqs(ServerPlayer player) {
        ensureAwakened(player);
        ensureMinEp(player, AliAddonConfig.CONSTRUCT_EVO4_EP.get());
        ensureSkill(player, ExtraSkills.STRENGTHEN_BODY.get(), true);
        ensureSkill(player, ExtraSkills.STEEL_STRENGTH.get(), true);
        grantResistSkills(player, Math.max(AliAddonConfig.CONSTRUCT_EVO4_RESISTANCES.get(), 10), false);
    }

    private static void applyShadowbornRaceReqs(ServerPlayer player) {
        ensureAwakened(player);
        ensureMinEp(player, AliAddonConfig.SHADOWBORN_EVO4_EP.get());
        ensureSkill(player, ModSkills.UMBRAL_DOMAIN.get(), true);
        ensureSkill(player, ExtraSkills.SHADOW_MOTION.get(), true);
        ensureSkill(player, ExtraSkills.SPATIAL_MOTION.get(), true);
        grantResistSkills(player, Math.max(AliAddonConfig.SHADOWBORN_EVO4_RESISTANCES.get(), 9), false);
    }

    private static void applyAstralRaceReqs(ServerPlayer player) {
        ensureAwakened(player);
        ensureMinEp(player, AliAddonConfig.ASTRAL_EVO4_EP.get());
        ensureSkill(player, ModSkills.CELESTIAL_SEAL.get(), true);
        ensureSkill(player, ExtraSkills.THOUGHT_ACCELERATION.get(), true);
        ensureSkill(player, ResistanceSkills.MAGIC_RESISTANCE.get(), false);
        grantResistSkills(player, Math.max(AliAddonConfig.ASTRAL_EVO4_RESISTANCES.get(), 9), false);
    }

    // ==================== 2) Artifice Grimoire Enchantment Commands ====================

    private static int artificeUnlockAll(CommandSourceStack source, ServerPlayer target, int level) {
        ManasSkillInstance inst = ensureArtificeInstance(target);
        LordOfArtificeSkill skill = ModSkills.LORD_OF_ARTIFICE.get();
        List<Holder.Reference<Enchantment>> pool = ArtificeEvolutionHelper.getEligibleEnchantmentPool(target);

        ItemEnchantments.Mutable batch = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (Holder.Reference<Enchantment> holder : pool) {
            int clamped = Math.min(level, skill.getMaxLevel(holder));
            batch.set(holder, Math.max(1, clamped));
        }
        IResearcherEnchanter.addEnchantments(target, batch, skill);
        ArtificeEvolutionHelper.syncEnchantmentMastery(target, inst, true);

        ArtificeEvolutionHelper.EnchantmentProgress progress = ArtificeEvolutionHelper.getEnchantmentProgress(target, inst);
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.artifice_unlocked_all",
                progress.unlockedCount(), progress.totalPool(), level, target.getName()
        ).withStyle(ChatFormatting.GOLD), true);
        return 1;
    }

    private static int artificeMaxAll(CommandSourceStack source, ServerPlayer target) {
        ManasSkillInstance inst = ensureArtificeInstance(target);
        LordOfArtificeSkill skill = ModSkills.LORD_OF_ARTIFICE.get();
        List<Holder.Reference<Enchantment>> pool = ArtificeEvolutionHelper.getEligibleEnchantmentPool(target);
        Set<String> bonusBlacklist = new HashSet<>(skill.getBlackListBonusLevelEnchantments());

        ItemEnchantments.Mutable batch = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (Holder.Reference<Enchantment> holder : pool) {
            int maxLvl = bonusBlacklist.contains(holder.getRegisteredName())
                    ? holder.value().getMaxLevel()
                    : skill.getMaxLevel(holder);
            batch.set(holder, Math.max(1, maxLvl));
        }
        IResearcherEnchanter.addEnchantments(target, batch, skill);
        ArtificeEvolutionHelper.syncEnchantmentMastery(target, inst, true);

        ArtificeEvolutionHelper.EnchantmentProgress progress = ArtificeEvolutionHelper.getEnchantmentProgress(target, inst);
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.artifice_maxed_all",
                progress.unlockedCount(), progress.totalPool(), target.getName()
        ).withStyle(ChatFormatting.GOLD), true);
        return 1;
    }

    private static int artificeBoostAll(CommandSourceStack source, ServerPlayer target, int amount) {
        ManasSkillInstance inst = ensureArtificeInstance(target);
        LordOfArtificeSkill skill = ModSkills.LORD_OF_ARTIFICE.get();
        ItemEnchantments stored = IResearcherEnchanter.getAllEnchantments(target, inst);
        Set<String> bonusBlacklist = new HashSet<>(skill.getBlackListBonusLevelEnchantments());

        ItemEnchantments.Mutable updated = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        int boosted = 0;
        for (Holder<Enchantment> holder : stored.keySet()) {
            int cur = stored.getLevel(holder);
            int cap = bonusBlacklist.contains(holder.getRegisteredName())
                    ? holder.value().getMaxLevel()
                    : skill.getMaxLevel(holder);
            int next = Math.min(cap, cur + amount);
            if (next > cur) {
                updated.set(holder, next);
                boosted++;
            }
        }
        if (boosted > 0) {
            IResearcherEnchanter.addEnchantments(target, updated, skill);
            ArtificeEvolutionHelper.syncEnchantmentMastery(target, inst, true);
        }
        final int finalBoosted = boosted;
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.artifice_boosted_all",
                finalBoosted, amount, target.getName()
        ).withStyle(ChatFormatting.AQUA), true);
        return 1;
    }

    private static int artificeAddOne(CommandSourceStack source, ServerPlayer target, ResourceLocation enchId, int level) {
        Registry<Enchantment> reg = target.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        Optional<Holder.Reference<Enchantment>> holderOpt = reg.getHolder(enchId);
        if (holderOpt.isEmpty()) {
            source.sendFailure(Component.translatable("command.tensura_ali_addon.admin.enchantment_not_found", enchId.toString()));
            return 0;
        }
        Holder.Reference<Enchantment> holder = holderOpt.get();
        ManasSkillInstance inst = ensureArtificeInstance(target);

        // Write directly into StoredEnchantments so admin can even set higher/exact levels cleanly
        ItemEnchantments current = IResearcherEnchanter.getAllEnchantments(target, inst);
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(current);
        mutable.set(holder, level);
        inst.getOrCreateTag().put(
                IResearcherEnchanter.STORED_ENCHANTMENTS,
                IResearcherEnchanter.getEnchantmentsTag(mutable.toImmutable(), target.registryAccess())
        );
        inst.markDirty();
        SkillAPI.getSkillsFrom(target).markDirty();
        ArtificeEvolutionHelper.syncEnchantmentMastery(target, inst, true);

        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.artifice_added_one",
                Enchantment.getFullname(holder, level), target.getName()
        ).withStyle(ChatFormatting.GOLD), true);
        return 1;
    }

    private static int clearArtificeCooldowns(CommandSourceStack source, ServerPlayer target) {
        SkillStorage storage = SkillAPI.getSkillsFrom(target);
        storage.getSkill(ModSkills.LORD_OF_ARTIFICE.get()).ifPresent(inst -> {
            for (int mode = 0; mode < 6; mode++) {
                inst.setCoolDown(0, mode);
            }
            inst.markDirty();
            storage.markDirty();
        });
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.cooldowns_cleared", target.getName()
        ).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    // ==================== 3) Skill Grant & Cooldown Reset ====================

    private static int grantAddonSkill(CommandSourceStack source, ServerPlayer target, String name, boolean mastered) {
        ManasSkill skill = getModSkillMap().get(name);
        if (skill == null) {
            return 0;
        }
        ManasSkillInstance inst = ensureSkill(target, skill, mastered);
        if (skill.equals(ModSkills.LORD_OF_ARTIFICE.get()) && mastered) {
            // For Lord of Artifice, mastered=true unlocks the full enchantment pool so mastery stays strictly 100%!
            artificeUnlockAll(source, target, 1);
            return 1;
        }
        if (inst != null) {
            inst.markDirty();
        }
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.skill_granted", skill.getName(), target.getName()
        ).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int grantAllAddonSkills(CommandSourceStack source, ServerPlayer target, boolean mastered) {
        for (ManasSkill skill : getModSkillMap().values()) {
            ensureSkill(target, skill, mastered);
        }
        if (mastered) {
            ManasSkillInstance artInst = ensureArtificeInstance(target);
            LordOfArtificeSkill artSkill = ModSkills.LORD_OF_ARTIFICE.get();
            ItemEnchantments.Mutable batch = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
            for (Holder.Reference<Enchantment> holder : ArtificeEvolutionHelper.getEligibleEnchantmentPool(target)) {
                batch.set(holder, 1);
            }
            IResearcherEnchanter.addEnchantments(target, batch, artSkill);
            ArtificeEvolutionHelper.syncEnchantmentMastery(target, artInst, false);
        }
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.all_skills_granted", target.getName()
        ).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int resetAllModCooldowns(CommandSourceStack source, ServerPlayer target) {
        SkillStorage storage = SkillAPI.getSkillsFrom(target);
        for (ManasSkill skill : getModSkillMap().values()) {
            storage.getSkill(skill).ifPresent(inst -> {
                for (int mode = 0; mode < 8; mode++) {
                    inst.setCoolDown(0, mode);
                }
                inst.markDirty();
            });
        }
        storage.markDirty();
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.cooldowns_cleared", target.getName()
        ).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    // ==================== 4) Relics & Materials ====================

    private static int giveAllRelics(CommandSourceStack source, ServerPlayer target) {
        List<Item> relics = List.of(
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
        for (Item relic : relics) {
            giveStack(target, new ItemStack(relic, 1));
        }
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.relics_given", relics.size(), target.getName()
        ).withStyle(ChatFormatting.GOLD), true);
        return 1;
    }

    private static int giveAllMaterials(CommandSourceStack source, ServerPlayer target) {
        List<Item> mats = List.of(
                ModItems.ADAPTIVE_ESSENCE.get(),
                ModItems.USURPER_FRAGMENT.get(),
                ModItems.SOVEREIGN_CREST.get(),
                ModItems.RAW_MAGICULE_CRYSTAL.get(),
                ModItems.UMBRAL_SHARD.get(),
                ModItems.ARTIFICE_CORE.get(),
                ModItems.GATEWAY_HEART.get()
        );
        for (Item mat : mats) {
            giveStack(target, new ItemStack(mat, 16));
        }
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.materials_given", target.getName()
        ).withStyle(ChatFormatting.GOLD), true);
        return 1;
    }

    // ==================== 5) Gateways ====================

    private static int completeAllGateways(CommandSourceStack source, ServerPlayer target) {
        List<String> ids = GatewayCompletionTracker.getActiveGatewayIds();
        for (String id : ids) {
            GatewayCompletionTracker.recordCompletion(target, id);
        }
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.gateways_completed", ids.size(), target.getName()
        ).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int resetGateways(CommandSourceStack source, ServerPlayer target) {
        GatewayCompletionTracker.clearCompletedGateways(target);
        source.sendSuccess(() -> Component.translatable(
                "command.tensura_ali_addon.admin.gateways_reset", target.getName()
        ).withStyle(ChatFormatting.YELLOW), true);
        return 1;
    }

    // ==================== Internal Helpers ====================

    private static ManasSkillInstance ensureArtificeInstance(ServerPlayer target) {
        LordOfArtificeSkill skill = ModSkills.LORD_OF_ARTIFICE.get();
        ManasSkillInstance inst = ensureSkill(target, skill, false);
        if (inst != null) {
            return inst;
        }
        return SkillAPI.getSkillsFrom(target).getSkill(skill).orElseThrow();
    }

    private static ManasSkillInstance ensureSkill(ServerPlayer player, ManasSkill skill, boolean mastered) {
        SkillStorage storage = SkillAPI.getSkillsFrom(player);
        Optional<ManasSkillInstance> existing = storage.getSkill(skill);
        ManasSkillInstance inst;
        if (existing.isPresent()) {
            inst = existing.get();
            if (inst.getMastery() < 0.0D) {
                inst.setMastery(0.0D);
            }
        } else {
            TensuraSkillInstance fresh = new TensuraSkillInstance(skill);
            fresh.setMastery(0.0D);
            if (!SkillHelper.learnSkill(player, fresh, -1, Component.empty()) && !SkillUtils.hasSkillFully(player, skill)) {
                storage.learnSkill(fresh, Component.empty());
            }
            inst = storage.getSkill(skill).orElse(fresh);
        }
        if (mastered) {
            inst.setMastery(inst.getMaxMastery());
        }
        inst.markDirty();
        storage.markDirty();
        return inst;
    }

    private static void ensureSeedOrEgg(ServerPlayer player) {
        IExistence ex = TensuraStorages.getExistenceFrom(player);
        if (!ex.isDemonLordSeed() && !ex.isHeroEgg() && !ex.isTrueDemonLord() && !ex.isTrueHero()) {
            ex.setDemonLordSeed(true);
            ex.markDirty();
        }
    }

    private static void ensureAwakened(ServerPlayer player) {
        IExistence ex = TensuraStorages.getExistenceFrom(player);
        if (!ex.isTrueDemonLord() && !ex.isTrueHero()) {
            ex.setTrueDemonLord(true);
            ex.markDirty();
        }
    }

    private static void ensureMinEp(ServerPlayer player, double minEp) {
        if (minEp <= 0.0D) {
            return;
        }
        IExistence ex = TensuraStorages.getExistenceFrom(player);
        AttributeInstance maxMag = player.getAttribute(TensuraAttributes.MAX_MAGICULE);
        if (maxMag != null && maxMag.getBaseValue() < minEp) {
            maxMag.setBaseValue(minEp);
        }
        if (ex.getEP() < minEp) {
            ex.setEP(minEp);
        }
        if (ex.getMagicule() < minEp) {
            ex.setMagicule(minEp);
        }
        ex.markDirty();
    }

    private static void grantResistSkills(ServerPlayer player, int count, boolean nullificationsOnly) {
        if (count <= 0) {
            return;
        }
        List<ManasSkill> candidates = new ArrayList<>();
        for (ManasSkill skill : SkillAPI.getSkillRegistry()) {
            if (!(skill instanceof ResistSkill resist)) {
                continue;
            }
            if (nullificationsOnly) {
                if (resist.getResistType() == ResistSkill.ResistType.NULLIFICATION) {
                    candidates.add(skill);
                }
            } else {
                if (resist.getResistType() == ResistSkill.ResistType.RESISTANCE) {
                    candidates.add(skill);
                }
            }
        }
        int granted = 0;
        for (ManasSkill skill : candidates) {
            if (granted >= count) {
                break;
            }
            ensureSkill(player, skill, false);
            granted++;
        }
    }

    private static void giveStack(ServerPlayer player, ItemStack stack) {
        if (!player.addItem(stack)) {
            player.drop(stack, false);
        }
    }

    private static volatile Map<String, ManasSkill> cachedModSkillMap;

    private static Map<String, ManasSkill> getModSkillMap() {
        Map<String, ManasSkill> cached = cachedModSkillMap;
        if (cached != null) {
            return cached;
        }
        Map<String, ManasSkill> map = new LinkedHashMap<>();
        for (var entry : ModSkills.SKILLS.getEntries()) {
            map.put(entry.getId().getPath(), entry.get());
        }
        Map<String, ManasSkill> unmodifiable = java.util.Collections.unmodifiableMap(map);
        cachedModSkillMap = unmodifiable;
        return unmodifiable;
    }
}
