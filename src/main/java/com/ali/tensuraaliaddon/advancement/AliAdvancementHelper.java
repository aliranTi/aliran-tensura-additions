package com.ali.tensuraaliaddon.advancement;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.gateway.GatewayCompletionTracker;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import com.ali.tensuraaliaddon.race.astral.AstralRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.race.construct.ConstructRaceHandler;
import com.ali.tensuraaliaddon.race.shadowborn.ShadowbornRaceHandler;
import com.ali.tensuraaliaddon.registry.ModSkills;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import io.github.manasmods.tensura.ability.SkillUtils;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class AliAdvancementHelper {
    public static final String CRITERION = "unlocked";

    public static final ResourceLocation ADV_ROOT = id("root");
    public static final ResourceLocation ADV_ADAPTIVE_RESISTANCE = id("adaptive_resistance");
    public static final ResourceLocation ADV_LORD_OF_ADAPTATION = id("lord_of_adaptation");
    public static final ResourceLocation ADV_USURPING_POSSESSION = id("usurping_possession");
    public static final ResourceLocation ADV_LORD_OF_POSSESSION = id("lord_of_possession");
    public static final ResourceLocation ADV_LORD_OF_COMMAND = id("lord_of_command");
    public static final ResourceLocation ADV_FIRST_RELIC = id("first_relic");
    public static final ResourceLocation ADV_INTERMEDIATE_RELIQUARY = id("intermediate_reliquary");
    public static final ResourceLocation ADV_CROWN_OF_GATEWAYS = id("crown_of_gateways");
    public static final ResourceLocation ADV_GATEWAY_CONQUEROR = id("gateway_conqueror");
    public static final ResourceLocation ADV_GATEWAY_MASTER = id("gateway_master");
    public static final ResourceLocation ADV_ADAPTER_ORIGIN = id("adapter_origin");
    public static final ResourceLocation ADV_APEX_ADAPTER = id("apex_adapter");
    public static final ResourceLocation ADV_CONSTRUCT_ORIGIN = id("construct_origin");
    public static final ResourceLocation ADV_DIVINE_AUTOMATON = id("divine_automaton");
    public static final ResourceLocation ADV_SHADOWBORN_ORIGIN = id("shadowborn_origin");
    public static final ResourceLocation ADV_ABYSSAL_SOVEREIGN = id("abyssal_sovereign");
    public static final ResourceLocation ADV_ASTRAL_ORIGIN = id("astral_origin");
    public static final ResourceLocation ADV_CELESTIAL_SOVEREIGN = id("celestial_sovereign");
    public static final ResourceLocation ADV_SHADOW_SOVEREIGN = id("shadow_sovereign");
    public static final ResourceLocation ADV_LORD_OF_SHADOWS = id("lord_of_shadows");
    public static final ResourceLocation ADV_LORD_OF_ARTIFICE = id("lord_of_artifice");
    public static final ResourceLocation ADV_ARTIFICE_GRIMOIRE_COMPLETE = id("artifice_grimoire_complete");
    public static final ResourceLocation ADV_CHIMERA_ORIGIN = id("chimera_origin");
    public static final ResourceLocation ADV_CHIMERIC_PREDATOR = id("chimeric_predator");
    public static final ResourceLocation ADV_ABSOLUTE_BEING = id("absolute_being");

    private AliAdvancementHelper() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(AliAdvancementHelper::onPlayerLoggedIn);

        SkillEvents.UNLOCK_SKILL.register((instance, entity, message) -> {
            if (entity instanceof ServerPlayer player && !player.level().isClientSide() && instance != null) {
                grantForSkill(player, instance.getSkill());
            }
            return EventResult.pass();
        });
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncAll(player);
        }
    }

    public static void syncAll(ServerPlayer player) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        award(player, ADV_ROOT);

        if (SkillUtils.hasSkillFully(player, ModSkills.LORD_OF_ADAPTATION.get())) {
            award(player, ADV_ADAPTIVE_RESISTANCE);
            award(player, ADV_LORD_OF_ADAPTATION);
        } else if (SkillUtils.hasSkillFully(player, ModSkills.ADAPTIVE_RESISTANCE.get())) {
            award(player, ADV_ADAPTIVE_RESISTANCE);
        }

        if (SkillUtils.hasSkillFully(player, ModSkills.LORD_OF_POSSESSION.get())) {
            award(player, ADV_USURPING_POSSESSION);
            award(player, ADV_LORD_OF_POSSESSION);
        } else if (SkillUtils.hasSkillFully(player, ModSkills.USURPING_POSSESSION.get())) {
            award(player, ADV_USURPING_POSSESSION);
        }

        if (SkillUtils.hasSkillFully(player, ModSkills.LORD_OF_COMMAND.get())) {
            award(player, ADV_LORD_OF_COMMAND);
        }

        if (SkillUtils.hasSkillFully(player, ModSkills.LORD_OF_SHADOWS.get())) {
            award(player, ADV_SHADOW_SOVEREIGN);
            award(player, ADV_LORD_OF_SHADOWS);
        } else if (SkillUtils.hasSkillFully(player, ModSkills.SHADOW_SOVEREIGN.get())) {
            award(player, ADV_SHADOW_SOVEREIGN);
        }

        if (SkillUtils.hasSkillFully(player, ModSkills.LORD_OF_ARTIFICE.get())) {
            award(player, ADV_LORD_OF_ARTIFICE);
            if (SkillUtils.isSkillMastered(player, ModSkills.LORD_OF_ARTIFICE.get())) {
                award(player, ADV_ARTIFICE_GRIMOIRE_COMPLETE);
            }
        }

        if (GatewayCompletionTracker.getCompletedCount(player) >= GatewayCompletionTracker.CONQUEROR_ADVANCEMENT_COUNT) {
            award(player, ADV_GATEWAY_CONQUEROR);
        }
        if (GatewayCompletionTracker.hasCompletedAllBaseGateways(player)) {
            award(player, ADV_GATEWAY_MASTER);
        }

        int adapterStage = AdapterRaceHandler.getAdapterStage(player);
        if (adapterStage > 0) {
            award(player, ADV_ADAPTER_ORIGIN);
            if (adapterStage >= 4) {
                award(player, ADV_APEX_ADAPTER);
            }
        }

        int constructStage = ConstructRaceHandler.getConstructStage(player);
        if (constructStage > 0) {
            award(player, ADV_CONSTRUCT_ORIGIN);
            if (constructStage >= 4) {
                award(player, ADV_DIVINE_AUTOMATON);
            }
        }

        int shadowbornStage = ShadowbornRaceHandler.getShadowbornStage(player);
        if (shadowbornStage > 0) {
            award(player, ADV_SHADOWBORN_ORIGIN);
            if (shadowbornStage >= 4) {
                award(player, ADV_ABYSSAL_SOVEREIGN);
            }
        }

        int astralStage = AstralRaceHandler.getAstralStage(player);
        if (astralStage > 0) {
            award(player, ADV_ASTRAL_ORIGIN);
            if (astralStage >= 4) {
                award(player, ADV_CELESTIAL_SOVEREIGN);
            }
        }

        int chimeraStage = ChimeraRaceHandler.getChimeraStage(player);
        if (chimeraStage > 0) {
            award(player, ADV_CHIMERA_ORIGIN);
            if (chimeraStage >= 5) {
                award(player, ADV_ABSOLUTE_BEING);
            }
        }
        if (SkillUtils.hasSkillFully(player, ModSkills.CHIMERIC_PREDATOR.get())) {
            award(player, ADV_CHIMERA_ORIGIN);
            award(player, ADV_CHIMERIC_PREDATOR);
        }
    }

    public static void grantForSkill(ServerPlayer player, ManasSkill skill) {
        if (player == null || skill == null || player.level().isClientSide()) {
            return;
        }
        if (skill.equals(ModSkills.ADAPTIVE_RESISTANCE.get())) {
            award(player, ADV_ROOT);
            award(player, ADV_ADAPTIVE_RESISTANCE);
        } else if (skill.equals(ModSkills.LORD_OF_ADAPTATION.get())) {
            award(player, ADV_ROOT);
            award(player, ADV_ADAPTIVE_RESISTANCE);
            award(player, ADV_LORD_OF_ADAPTATION);
        } else if (skill.equals(ModSkills.USURPING_POSSESSION.get())) {
            award(player, ADV_ROOT);
            award(player, ADV_USURPING_POSSESSION);
        } else if (skill.equals(ModSkills.LORD_OF_POSSESSION.get())) {
            award(player, ADV_ROOT);
            award(player, ADV_USURPING_POSSESSION);
            award(player, ADV_LORD_OF_POSSESSION);
        } else if (skill.equals(ModSkills.LORD_OF_COMMAND.get())) {
            award(player, ADV_ROOT);
            award(player, ADV_LORD_OF_COMMAND);
        } else if (skill.equals(ModSkills.SHADOW_SOVEREIGN.get())) {
            award(player, ADV_ROOT);
            award(player, ADV_SHADOW_SOVEREIGN);
        } else if (skill.equals(ModSkills.LORD_OF_SHADOWS.get())) {
            award(player, ADV_ROOT);
            award(player, ADV_SHADOW_SOVEREIGN);
            award(player, ADV_LORD_OF_SHADOWS);
        } else if (skill.equals(ModSkills.LORD_OF_ARTIFICE.get())) {
            award(player, ADV_ROOT);
            award(player, ADV_LORD_OF_ARTIFICE);
        } else if (skill.equals(ModSkills.CHIMERIC_PREDATOR.get())) {
            award(player, ADV_ROOT);
            award(player, ADV_CHIMERA_ORIGIN);
            award(player, ADV_CHIMERIC_PREDATOR);
        }
    }

    public static boolean isDone(ServerPlayer player, ResourceLocation advancementId) {
        if (player == null || advancementId == null) {
            return false;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        AdvancementHolder holder = server.getAdvancements().get(advancementId);
        if (holder == null) {
            return false;
        }
        return player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    public static void award(ServerPlayer player, ResourceLocation advancementId) {
        if (player == null || advancementId == null) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        AdvancementHolder holder = server.getAdvancements().get(advancementId);
        if (holder == null) {
            return;
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
        if (!progress.isDone()) {
            player.getAdvancements().award(holder, CRITERION);
        }
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, path);
    }
}
