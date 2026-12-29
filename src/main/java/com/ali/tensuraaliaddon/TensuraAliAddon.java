package com.ali.tensuraaliaddon;

import com.ali.tensuraaliaddon.advancement.AliAdvancementHelper;
import com.ali.tensuraaliaddon.command.AliAddonCommands;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.gateway.GatewayAdvancementLockHandler;
import com.ali.tensuraaliaddon.gateway.GatewayCompletionTracker;
import com.ali.tensuraaliaddon.gateway.GatewayUniqueMarkerHandler;
import com.ali.tensuraaliaddon.network.HudStatusSyncHandler;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.adapter.AdapterRaceHandler;
import com.ali.tensuraaliaddon.race.astral.AstralRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.race.construct.ConstructRaceHandler;
import com.ali.tensuraaliaddon.race.shadowborn.ShadowbornRaceHandler;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import com.ali.tensuraaliaddon.registry.ModItems;
import com.ali.tensuraaliaddon.registry.ModRaces;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.ali.tensuraaliaddon.relic.RelicEffectHandler;
import com.ali.tensuraaliaddon.skill.adaptation.AdaptationTriggerHandler;
import com.ali.tensuraaliaddon.skill.adaptation.ResistanceAdaptationHelper;
import com.ali.tensuraaliaddon.skill.artifice.ArtificeEvolutionHelper;
import com.ali.tensuraaliaddon.skill.command.CommandEvolutionHelper;
import com.ali.tensuraaliaddon.skill.possession.PossessionEvolutionHelper;
import com.ali.tensuraaliaddon.skill.shadow.ShadowEvolutionHelper;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.skill.api.EntityEvents;
import io.github.manasmods.tensura.event.TensuraEntityEvents;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(TensuraAliAddon.MOD_ID)
public final class TensuraAliAddon {
    public static final String MOD_ID = "tensura_ali_addon";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public TensuraAliAddon(IEventBus modEventBus, ModContainer modContainer) {
        ModSkills.register(modEventBus);
        ModItems.register(modEventBus);
        ModRaces.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModNetwork.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, AliAddonConfig.SPEC);

        // Hook before ResistSkill.onBeingDamaged so already-unlocked resistances
        // still receive adaptation hits toward Nullification even when damage is blocked.
        EntityEvents.LIVING_PRE_DAMAGED.register((entity, source, amount) -> {
            if (entity != null && !entity.level().isClientSide() && amount > 0.0F) {
                ResistanceAdaptationHelper.handleIncomingDamage(entity, source, amount);
            }
            return EventResult.pass();
        });

        // Hook at HIGH priority before ResistSkill blocks immune effects so status effects
        // also unlock resistances and evolve them into Nullifications.
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, this::onEffectApplicable);

        // Register natural acquisition triggers and deferred awakening evolution for Adaptive Resistance
        AdaptationTriggerHandler.register(NeoForge.EVENT_BUS);
        ResistanceAdaptationHelper.registerEvents(NeoForge.EVENT_BUS);

        // Register evolution triggers for Lord of Possession (mastered Possession + Great Sage + Gluttony)
        PossessionEvolutionHelper.registerEvents(NeoForge.EVENT_BUS);

        // Register evolution triggers for Lord of Command (mastered Commander + Spearhead)
        CommandEvolutionHelper.registerEvents(NeoForge.EVENT_BUS);

        // Register evolution triggers & mechanics for Space & Shadow line (Shadow Sovereign -> Lord of Shadows)
        ShadowEvolutionHelper.registerEvents(NeoForge.EVENT_BUS);

        // Register evolution triggers & strict mastery sync for Forge & Creation line (Lord of Artifice)
        ArtificeEvolutionHelper.registerEvents(NeoForge.EVENT_BUS);

        // Mark Unique-monster gateway finales cleanly when Tensura: Unique Monsters is installed
        GatewayUniqueMarkerHandler.register(NeoForge.EVENT_BUS);

        // Track completed Gateways, enforce Gateway advancement locks, and apply Relic bonuses / drawbacks (Curios optional)
        GatewayCompletionTracker.register(NeoForge.EVENT_BUS);
        GatewayAdvancementLockHandler.register(NeoForge.EVENT_BUS);
        RelicEffectHandler.register(NeoForge.EVENT_BUS);

        // Register The Adapter challenge race handler (starter injection + pure adaptation restriction)
        AdapterRaceHandler.register(modEventBus, NeoForge.EVENT_BUS);

        // Register Construct of Magicule race handler (starter injection + Core Maintenance + Heavy Body + Forge synergy)
        ConstructRaceHandler.register(modEventBus, NeoForge.EVENT_BUS);

        // Register Shadowborn race handler (starter injection + Umbral Domain + evasion + sunlight/holy/fire trade-offs + Shadow synergy)
        ShadowbornRaceHandler.register(modEventBus, NeoForge.EVENT_BUS);

        // Register Astral Kin race handler (starter injection + Sky dependency + melee vulnerability + Celestial Seal vulnerability marks)
        AstralRaceHandler.register(modEventBus, NeoForge.EVENT_BUS);

        // Register Spiritual Chimera race handler (starter injection + predatory sustain + mobility traits + R active)
        ChimeraRaceHandler.register(modEventBus, NeoForge.EVENT_BUS);

        // Register /aliran progress & /aliran gui command, HUD status sync, and mod Advancements sync
        AliAddonCommands.register(NeoForge.EVENT_BUS);
        HudStatusSyncHandler.register(NeoForge.EVENT_BUS);
        AliAdvancementHelper.register(NeoForge.EVENT_BUS);

        // Defer Adaptive Resistance awakening evolution by 1 tick so RaceHelper.awakening
        // applies the post-awakening EP multiplier and checks event cancellation first.
        TensuraEntityEvents.AWAKENING_EVENT.register((entity, canAwaken) -> {
            if (entity != null && !entity.level().isClientSide() && AliAddonConfig.UNIQUE_EVOLVE_ON_AWAKENING.get()) {
                ResistanceAdaptationHelper.scheduleAwakeningCheck(entity);
            }
            return EventResult.pass();
        });

        LOGGER.info("Aliran Tensura Additions initialized.");
    }

    private void onEffectApplicable(MobEffectEvent.Applicable event) {
        LivingEntity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide() || !AliAddonConfig.ADAPT_FROM_STATUS_EFFECTS.get()) {
            return;
        }
        if (event.getEffectInstance() != null) {
            ResistanceAdaptationHelper.handleIncomingEffect(entity, event.getEffectInstance().getEffect());
        }
    }
}
