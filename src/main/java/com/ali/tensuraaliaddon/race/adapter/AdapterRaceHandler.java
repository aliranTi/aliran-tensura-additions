package com.ali.tensuraaliaddon.race.adapter;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.advancement.AliAdvancementHelper;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.registry.ModRaces;
import com.ali.tensuraaliaddon.registry.ModSkills;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.config.ConfigRegistry;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.config.ReincarnationConfig;
import io.github.manasmods.tensura.data.TensuraSkillTags;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handles the Adapter race line's core identity:
 * 1) Automatically registers tensura_ali_addon:adapter in Tensura's Reincarnation starting races.
 * 2) Enforces the Pure Adaptation Restriction (blocks non-Adaptation Unique and Ultimate Skills).
 * 3) Provides racial Adaptation hit acceleration and extra damage mitigation per evolution stage.
 */
public final class AdapterRaceHandler {
    private static final String ADAPTER_RACE_ID = TensuraAliAddon.MOD_ID + ":adapter";
    private static final String ADAPTIVE_RESISTANCE_SKILL_ID = TensuraAliAddon.MOD_ID + ":adaptive_resistance";

    private AdapterRaceHandler() {
    }

    public static void register(IEventBus modBus, IEventBus forgeBus) {
        modBus.addListener(AdapterRaceHandler::onCommonSetup);
        forgeBus.addListener(AdapterRaceHandler::onServerAboutToStart);
        forgeBus.addListener(AdapterRaceHandler::onPlayerLoggedIn);
        forgeBus.addListener(AdapterRaceHandler::onStartTracking);
        forgeBus.addListener(AdapterRaceHandler::onPlayerTickSync);

        // Block learning any non-Adaptation Unique or Ultimate Skill for Adapter races
        SkillEvents.UNLOCK_SKILL.register((instance, entity, message) -> {
            if (shouldBlockSkill(entity, instance)) {
                notifyBlocked(entity, instance.getSkill());
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });

        // Block activating any non-Adaptation Unique or Ultimate Skill
        SkillEvents.ACTIVATE_SKILL.register((changeableInstance, entity, keyNumber, mode) -> {
            ManasSkillInstance instance = changeableInstance != null ? changeableInstance.get() : null;
            if (shouldBlockSkill(entity, instance)) {
                notifyBlocked(entity, instance.getSkill());
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });

        // Block toggling any non-Adaptation Unique or Ultimate Skill
        SkillEvents.TOGGLE_SKILL.register((changeableInstance, entity) -> {
            ManasSkillInstance instance = changeableInstance != null ? changeableInstance.get() : null;
            if (shouldBlockSkill(entity, instance)) {
                notifyBlocked(entity, instance.getSkill());
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(AdapterRaceHandler::injectIntoStartingRaces);
    }

    private static void onServerAboutToStart(ServerAboutToStartEvent event) {
        injectIntoStartingRaces();
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        int stage = getAdapterStage(player);
        if (stage > 0) {
            enforcePureSkillPool(player);
            // Ensure existing Adapter saves automatically receive the Adaptive Pulse Intrinsic Skill
            RaceAPI.getRaceFrom(player).getRace().ifPresent(inst -> {
                if (inst.getRace() instanceof AbstractAdapterRace adapterRace) {
                    adapterRace.ensureAdapterIntrinsicSkills(player);
                }
            });
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_ADAPTER_ORIGIN);
            if (stage >= 4) {
                AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_APEX_ADAPTER);
            }
        }
        ModNetwork.syncWheelTier(player);
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof LivingEntity target) {
            ModNetwork.syncWheelTierTo(target, viewer);
        }
    }

    private static void onPlayerTickSync(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        // Lightweight 1-second sync to keep multiplayer wheel visibility & tier accurate after toggles/evolutions
        if ((player.tickCount % 20) == 0) {
            int tier = getWheelVisualTier(player);
            int prev = player.getPersistentData().getInt("AliLastSyncedWheelTier");
            if (tier != prev) {
                player.getPersistentData().putInt("AliLastSyncedWheelTier", tier);
                ModNetwork.syncWheelTier(player);
            }
        }
    }

    public static void injectIntoStartingRaces() {
        boolean addRace = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.ADAPTER_ADD_TO_STARTING_RACES.get();
        boolean addSkill = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.ADD_ADAPTIVE_RESISTANCE_TO_REINCARNATION.get();
        if (!addRace && !addSkill) {
            return;
        }
        try {
            ReincarnationConfig config = ConfigRegistry.getConfig(ReincarnationConfig.class);
            if (config == null) {
                return;
            }
            if (addRace && config.Races != null) {
                config.Races.startingRaces = appendUnique(config.Races.startingRaces, ADAPTER_RACE_ID);
                config.Races.reincarnationRaces = appendUnique(config.Races.reincarnationRaces, ADAPTER_RACE_ID);
                config.Races.reincarnationRacesMastered = appendUnique(config.Races.reincarnationRacesMastered, ADAPTER_RACE_ID);
            }
            if (addSkill && config.Skills != null) {
                config.Skills.startingSkills = appendUnique(config.Skills.startingSkills, ADAPTIVE_RESISTANCE_SKILL_ID);
            }
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Could not inject Adapter race / Adaptive Resistance into Tensura reincarnation config.", t);
        }
    }

    private static List<String> appendUnique(List<String> list, String value) {
        if (list == null) {
            List<String> created = new ArrayList<>();
            created.add(value);
            return created;
        }
        if (list.contains(value)) {
            return list;
        }
        List<String> copy = new ArrayList<>(list);
        copy.add(value);
        return copy;
    }

    public static boolean isAdapterRace(LivingEntity entity) {
        return getAdapterStage(entity) > 0;
    }

    public static int getAdapterStage(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        Optional<ManasRaceInstance> raceOpt = RaceAPI.getRaceFrom(entity).getRace();
        if (raceOpt.isEmpty()) {
            return 0;
        }
        ManasRace race = raceOpt.get().getRace();
        if (race instanceof AbstractAdapterRace adapterRace) {
            return adapterRace.getAdapterStage();
        }
        return 0;
    }

    /**
     * Resolves the 3D Adaptation Wheel visual tier (0 = hidden, 1..4 = bronze -> divine).
     * Active by default for anyone with Adaptive Resistance or Lord of Adaptation (toggled ON)
     * on ANY race, as well as players of the Adapter race line.
     */
    public static int getWheelVisualTier(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        int raceStage = getAdapterStage(entity);
        int skillTier = 0;

        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        Optional<ManasSkillInstance> ultimate = storage.getSkill(ModSkills.LORD_OF_ADAPTATION.get());
        if (ultimate.isPresent() && ultimate.get().getMastery() >= 0.0D && ultimate.get().isToggled()) {
            skillTier = ultimate.get().isMastered(entity) ? 4 : 3;
        } else {
            Optional<ManasSkillInstance> unique = storage.getSkill(ModSkills.ADAPTIVE_RESISTANCE.get());
            if (unique.isPresent() && unique.get().getMastery() >= 0.0D && unique.get().isToggled()) {
                skillTier = unique.get().isMastered(entity) ? 2 : 1;
            }
        }

        return Math.max(raceStage, skillTier);
    }

    public static double getRacialHitReduction(LivingEntity entity) {
        int stage = getAdapterStage(entity);
        if (stage <= 0) {
            return 0.0D;
        }
        if (!AliAddonConfig.SPEC.isLoaded()) {
            return switch (stage) {
                case 1 -> 0.10D;
                case 2 -> 0.15D;
                case 3 -> 0.22D;
                default -> 0.30D;
            };
        }
        return switch (stage) {
            case 1 -> AliAddonConfig.ADAPTER_STAGE1_HIT_REDUCTION.get();
            case 2 -> AliAddonConfig.ADAPTER_STAGE2_HIT_REDUCTION.get();
            case 3 -> AliAddonConfig.ADAPTER_STAGE3_HIT_REDUCTION.get();
            default -> AliAddonConfig.ADAPTER_STAGE4_HIT_REDUCTION.get();
        };
    }

    public static double getRacialAdaptingDamageReduction(LivingEntity entity) {
        int stage = getAdapterStage(entity);
        return switch (stage) {
            case 2 -> 0.05D;
            case 3 -> 0.08D;
            case 4 -> 0.12D;
            default -> 0.0D;
        };
    }

    public static boolean isDisallowedSkill(ManasSkill skill, ManasSkillInstance instance) {
        if (skill == null) {
            return false;
        }
        // Adaptation line is always allowed!
        if (skill.equals(ModSkills.ADAPTIVE_RESISTANCE.get()) || skill.equals(ModSkills.LORD_OF_ADAPTATION.get())) {
            return false;
        }
        if (skill instanceof Skill tensuraSkill) {
            Skill.SkillType type = tensuraSkill.getType();
            if (type == Skill.SkillType.UNIQUE || type == Skill.SkillType.ULTIMATE) {
                return true;
            }
        }
        if (instance != null) {
            if (instance.is(TensuraSkillTags.UNIQUE_SKILLS) || instance.is(TensuraSkillTags.ULTIMATE_SKILLS)) {
                return true;
            }
        }
        return false;
    }

    private static boolean shouldBlockSkill(LivingEntity entity, ManasSkillInstance instance) {
        if (entity == null || entity.level().isClientSide() || instance == null) {
            return false;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.ADAPTER_ENFORCE_PURE_RESTRICTION.get()) {
            return false;
        }
        if (!isAdapterRace(entity)) {
            return false;
        }
        return isDisallowedSkill(instance.getSkill(), instance);
    }

    /**
     * Strips any disallowed Unique or Ultimate skills (such as a random starting Unique rolled
     * during reincarnation) when a player assumes or evolves within the Adapter race line.
     */
    public static void enforcePureSkillPool(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.ADAPTER_ENFORCE_PURE_RESTRICTION.get()) {
            return;
        }
        if (!isAdapterRace(entity)) {
            return;
        }
        SkillStorage storage = SkillAPI.getSkillsFrom(entity);
        boolean modified = false;
        for (ManasSkillInstance inst : List.copyOf(storage.getLearnedSkills())) {
            if (isDisallowedSkill(inst.getSkill(), inst)) {
                if (inst.isToggled()) {
                    inst.setToggled(false);
                    inst.onToggleOff(entity);
                }
                storage.forgetSkill(inst);
                modified = true;
            }
        }
        if (modified) {
            storage.markDirty();
        }
        if (entity instanceof ServerPlayer player) {
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_ADAPTER_ORIGIN);
            if (getAdapterStage(player) >= 4) {
                AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_APEX_ADAPTER);
            }
        }
    }

    public static ManasRace getNextAdapterStage(int currentStage) {
        return switch (currentStage) {
            case 1 -> ModRaces.EVOLVED_ADAPTER.get();
            case 2 -> ModRaces.TRUE_ADAPTER.get();
            case 3 -> ModRaces.APEX_ADAPTER.get();
            default -> null;
        };
    }

    private static void notifyBlocked(LivingEntity entity, ManasSkill skill) {
        if (entity instanceof ServerPlayer player) {
            Component name = skill != null ? skill.getName() : Component.literal("Skill");
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.adapter_skill_blocked", name)
                            .withStyle(ChatFormatting.RED),
                    true
            );
        }
    }
}
