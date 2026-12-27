package com.ali.tensuraaliaddon.race.construct;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.advancement.AliAdvancementHelper;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.registry.ModRaces;
import io.github.manasmods.manascore.config.ConfigRegistry;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.skill.resist.ResistSkill;
import io.github.manasmods.tensura.config.ReincarnationConfig;
import io.github.manasmods.tensura.registry.skill.ResistanceSkills;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handles all runtime gameplay mechanics for the Construct of Magicule race line:
 * 1) Injects magisteel_automaton into Tensura's Reincarnation starting races.
 * 2) Applies Heavy Body underwater sinking (Stages 1-3) + Drowning/Poison/Hunger immunities.
 * 3) Applies Lightning & Corrosion vulnerability (Stages 1-2, until resisted/evolved) and extra Physical mitigation (Stages 1-4).
 * 4) Provides Forge-line MP & Cooldown reduction synergy across all stages.
 * 5) Syncs the 3D back-mounted Magicule Core visual across multiplayer.
 */
public final class ConstructRaceHandler {
    private static final String CONSTRUCT_RACE_ID = TensuraAliAddon.MOD_ID + ":magisteel_automaton";
    private static final String TAG_LAST_SYNCED_STAGE = "AliLastSyncedConstructStage";

    private static volatile ManasSkillInstance cachedElectricInst;
    private static volatile ManasSkillInstance cachedCorrosionInst;
    private static volatile ManasSkillInstance cachedPhysicalInst;

    private ConstructRaceHandler() {
    }

    public static void register(IEventBus modBus, IEventBus forgeBus) {
        modBus.addListener(ConstructRaceHandler::onCommonSetup);
        forgeBus.addListener(ConstructRaceHandler::onServerAboutToStart);
        forgeBus.addListener(ConstructRaceHandler::onPlayerLoggedIn);
        forgeBus.addListener(ConstructRaceHandler::onStartTracking);
        forgeBus.addListener(ConstructRaceHandler::onPlayerTick);
        forgeBus.addListener(EventPriority.HIGH, ConstructRaceHandler::onEffectApplicable);
        forgeBus.addListener(EventPriority.NORMAL, ConstructRaceHandler::onLivingIncomingDamage);
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ConstructRaceHandler::injectIntoStartingRaces);
    }

    private static void onServerAboutToStart(ServerAboutToStartEvent event) {
        injectIntoStartingRaces();
    }

    public static void injectIntoStartingRaces() {
        boolean addRace = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.CONSTRUCT_ADD_TO_STARTING_RACES.get();
        if (!addRace) {
            return;
        }
        try {
            ReincarnationConfig config = ConfigRegistry.getConfig(ReincarnationConfig.class);
            if (config != null && config.Races != null) {
                config.Races.startingRaces = appendUnique(config.Races.startingRaces, CONSTRUCT_RACE_ID);
                config.Races.reincarnationRaces = appendUnique(config.Races.reincarnationRaces, CONSTRUCT_RACE_ID);
                config.Races.reincarnationRacesMastered = appendUnique(config.Races.reincarnationRacesMastered, CONSTRUCT_RACE_ID);
            }
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Could not inject Magisteel Automaton into Tensura reincarnation config.", t);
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

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        int stage = getConstructStage(player);
        if (stage > 0) {
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_CONSTRUCT_ORIGIN);
            if (stage >= 4) {
                AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_DIVINE_AUTOMATON);
            }
        }
        ModNetwork.syncConstructCore(player, false);
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof LivingEntity target) {
            ModNetwork.syncConstructCoreTo(target, viewer);
        }
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player == null || !player.isAlive()) {
            return;
        }
        int stage = getConstructStage(player);

        // Heavy Body underwater sinking (Stages 1-3, runs on both sides for smooth client physics)
        if (stage >= 1 && stage <= 3
                && player.isInWater()
                && !player.getAbilities().flying
                && !player.isSpectator()
                && !player.isSwimming()) {
            double sinkPull = switch (stage) {
                case 1 -> 0.024D;
                case 2 -> 0.018D;
                default -> 0.011D;
            };
            Vec3 vel = player.getDeltaMovement();
            if (vel.y > -0.35D) {
                player.setDeltaMovement(vel.x, vel.y - sinkPull, vel.z);
            }
        }

        if (player instanceof ServerPlayer serverPlayer && (serverPlayer.tickCount % 20) == 0) {
            int prev = serverPlayer.getPersistentData().getInt(TAG_LAST_SYNCED_STAGE);
            if (stage != prev) {
                serverPlayer.getPersistentData().putInt(TAG_LAST_SYNCED_STAGE, stage);
                ModNetwork.syncConstructCore(serverPlayer, false);
                if (stage > 0) {
                    AliAdvancementHelper.award(serverPlayer, AliAdvancementHelper.ADV_CONSTRUCT_ORIGIN);
                }
                if (stage >= 4) {
                    AliAdvancementHelper.award(serverPlayer, AliAdvancementHelper.ADV_DIVINE_AUTOMATON);
                }
            }
        }
    }

    private static void onEffectApplicable(MobEffectEvent.Applicable event) {
        LivingEntity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide() || event.getEffectInstance() == null) {
            return;
        }
        if (getConstructStage(entity) <= 0) {
            return;
        }
        // Constructs are immune to natural Poison and Hunger
        if (event.getEffectInstance().is(MobEffects.POISON) || event.getEffectInstance().is(MobEffects.HUNGER)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    private static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim == null || victim.level().isClientSide() || event.getAmount() <= 0.0F) {
            return;
        }
        int stage = getConstructStage(victim);
        if (stage <= 0) {
            return;
        }

        DamageSource source = event.getSource();
        if (source == null) {
            return;
        }

        // 1) Drowning immunity
        if (source.is(DamageTypes.DROWN)) {
            event.setCanceled(true);
            return;
        }

        float amount = event.getAmount();

        // 2) Lightning & Corrosion vulnerability (Stages 1 & 2, negated once the corresponding Resistance/Nullification is acquired)
        if (stage <= 2) {
            double vulnBonus = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CONSTRUCT_VULNERABILITY_BONUS.get() : 0.25D;
            if (vulnBonus > 0.0D) {
                boolean vulnerableHit = false;
                if (isElectricDamage(victim, source) && !hasElectricProtection(victim)) {
                    vulnerableHit = true;
                } else if (isCorrosionDamage(victim, source) && !hasCorrosionProtection(victim)) {
                    vulnerableHit = true;
                }
                if (vulnerableHit) {
                    amount = (float) (amount * (1.0D + vulnBonus));
                    event.setAmount(amount);
                    return;
                }
            }
        }

        // 3) Extra Physical damage mitigation scaling with stage
        double physMitigation = getPhysicalMitigation(stage);
        if (physMitigation > 0.0D && isPhysicalDamage(victim, source)) {
            event.setAmount((float) Math.max(0.1D, amount * (1.0D - physMitigation)));
        }
    }

    // ==================== Query Helpers ====================

    public static int getConstructStage(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        Optional<ManasRaceInstance> opt = RaceAPI.getRaceFrom(entity).getRace();
        if (opt.isEmpty()) {
            return 0;
        }
        ManasRace race = opt.get().getRace();
        if (race instanceof AbstractConstructRace constructRace) {
            return constructRace.getConstructStage();
        }
        return 0;
    }

    public static boolean isConstructRace(LivingEntity entity) {
        return getConstructStage(entity) > 0;
    }

    public static ManasRace getNextConstructStage(int currentStage) {
        return switch (currentStage) {
            case 1 -> ModRaces.ARCANE_GOLEM.get();
            case 2 -> ModRaces.SOVEREIGN_CONSTRUCT.get();
            case 3 -> ModRaces.DIVINE_AUTOMATON.get();
            default -> null;
        };
    }

    /**
     * Forge-line synergy: reduces Lord of Artifice MP costs and Discovery/Overforge cooldowns.
     */
    public static double getForgeSynergyReduction(LivingEntity entity) {
        int stage = getConstructStage(entity);
        if (stage <= 0) {
            return 0.0D;
        }
        if (!AliAddonConfig.SPEC.isLoaded()) {
            return switch (stage) {
                case 1 -> 0.08D;
                case 2 -> 0.14D;
                case 3 -> 0.20D;
                default -> 0.28D;
            };
        }
        return switch (stage) {
            case 1 -> AliAddonConfig.CONSTRUCT_STAGE1_FORGE_REDUCTION.get();
            case 2 -> AliAddonConfig.CONSTRUCT_STAGE2_FORGE_REDUCTION.get();
            case 3 -> AliAddonConfig.CONSTRUCT_STAGE3_FORGE_REDUCTION.get();
            default -> AliAddonConfig.CONSTRUCT_STAGE4_FORGE_REDUCTION.get();
        };
    }

    public static double getPhysicalMitigation(int stage) {
        if (stage <= 0) {
            return 0.0D;
        }
        double base = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CONSTRUCT_PHYSICAL_MITIGATION_PER_STAGE.get() : 0.05D;
        return Math.min(0.45D, switch (stage) {
            case 1 -> base * 1.6D;  // 8%
            case 2 -> base * 2.4D;  // 12%
            case 3 -> base * 3.2D;  // 16%
            default -> base * 4.0D; // 20%
        });
    }

    public static boolean hasElectricProtection(LivingEntity entity) {
        return SkillUtils.hasSkillFully(entity, ResistanceSkills.ELECTRICITY_RESISTANCE.get())
                || SkillUtils.hasSkillFully(entity, ResistanceSkills.ELECTRICITY_NULLIFICATION.get());
    }

    public static boolean hasCorrosionProtection(LivingEntity entity) {
        return SkillUtils.hasSkillFully(entity, ResistanceSkills.CORROSION_RESISTANCE.get())
                || SkillUtils.hasSkillFully(entity, ResistanceSkills.CORROSION_NULLIFICATION.get());
    }

    private static boolean isElectricDamage(LivingEntity victim, DamageSource source) {
        if (source.is(DamageTypes.LIGHTNING_BOLT)) {
            return true;
        }
        ResistSkill skill = ResistanceSkills.ELECTRICITY_RESISTANCE.get();
        if (cachedElectricInst == null) {
            cachedElectricInst = skill.createDefaultInstance();
        }
        return skill.isDamageResisted(victim, source, cachedElectricInst);
    }

    private static boolean isCorrosionDamage(LivingEntity victim, DamageSource source) {
        ResistSkill skill = ResistanceSkills.CORROSION_RESISTANCE.get();
        if (cachedCorrosionInst == null) {
            cachedCorrosionInst = skill.createDefaultInstance();
        }
        return skill.isDamageResisted(victim, source, cachedCorrosionInst);
    }

    private static boolean isPhysicalDamage(LivingEntity victim, DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_ARMOR) || source.is(DamageTypeTags.IS_LIGHTNING)) {
            return false;
        }
        ResistSkill skill = ResistanceSkills.PHYSICAL_ATTACK_RESISTANCE.get();
        if (cachedPhysicalInst == null) {
            cachedPhysicalInst = skill.createDefaultInstance();
        }
        return skill.isDamageResisted(victim, source, cachedPhysicalInst);
    }
}
