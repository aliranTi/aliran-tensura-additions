package com.ali.tensuraaliaddon.compat;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Optional client-side integration with "foxablazeaqzl's Built-in Tensura Skill Wiki" (foxablazeaqzl_wiki).
 * Injects Aliran Tensura Additions skill descriptions and skill evolution routes cleanly in memory
 * without overwriting the wiki's bundled JSON files or requiring a hard dependency.
 */
public final class TensuraSkillWikiCompat {
    public static final String WIKI_MOD_ID = "foxablazeaqzl_wiki";
    private static final ResourceLocation MARKER_RL = ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "adaptive_resistance");
    private static final String MARKER_KEY = MARKER_RL.toString();

    private static volatile boolean descriptionsFailed = false;
    private static volatile boolean evolutionsFailed = false;
    private static volatile long lastInjectedEvoRevision = Long.MIN_VALUE;

    private static volatile Method wikiLoadMethod;
    private static volatile Constructor<?> wikiEntryCtor;
    private static volatile Field wikiEntriesField;

    private static volatile Field evoLoadedField;
    private static volatile Method evoReloadMethod;
    private static volatile Method evoRevisionMethod;
    private static volatile Method evoHasRoutesMethod;
    private static volatile Method evoRebuildVisibleMethod;
    private static volatile Field evoRawRoutesField;
    private static volatile Constructor<?> evoRouteCtor;

    private TensuraSkillWikiCompat() {
    }

    public static void registerIfLoaded(IEventBus forgeBus) {
        if (!ModList.get().isLoaded(WIKI_MOD_ID)) {
            return;
        }
        forgeBus.addListener(TensuraSkillWikiCompat::onClientLoggingIn);
        forgeBus.addListener(TensuraSkillWikiCompat::onScreenOpening);
        // Required: FoxWikiScreen.init() unconditionally calls FoxSkillEvolutionData.reload(), which clears RAW_ROUTES
        // on every screen open and every rebuildEvolutionLayout()/rebuildWidgets() toggle.
        forgeBus.addListener(TensuraSkillWikiCompat::onScreenInitPost);
        TensuraAliAddon.LOGGER.info("Detected {} — enabled optional Tensura Skill Wiki & Skill Tree integration.", WIKI_MOD_ID);
    }

    private static void onClientLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        ensureInjected();
    }

    private static void onScreenOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() == null) {
            return;
        }
        if (event.getNewScreen().getClass().getName().startsWith("com.foxablazeaqzl.wiki.")) {
            ensureInjected();
        }
    }

    private static void onScreenInitPost(ScreenEvent.Init.Post event) {
        if (event.getScreen() == null) {
            return;
        }
        if (event.getScreen().getClass().getName().startsWith("com.foxablazeaqzl.wiki.")) {
            ensureInjected();
        }
    }

    public static void ensureInjected() {
        if (!ModList.get().isLoaded(WIKI_MOD_ID)) {
            return;
        }
        if (!descriptionsFailed) {
            try {
                injectSkillDescriptions();
            } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
                descriptionsFailed = true;
                TensuraAliAddon.LOGGER.warn("Could not inject skill descriptions into {} (API may have changed).", WIKI_MOD_ID, e);
            }
        }
        if (!evolutionsFailed) {
            try {
                injectSkillEvolutions();
            } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
                evolutionsFailed = true;
                TensuraAliAddon.LOGGER.warn("Could not inject skill evolution trees into {} (API may have changed).", WIKI_MOD_ID, e);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void injectSkillDescriptions() throws ReflectiveOperationException {
        if (wikiLoadMethod == null) {
            Class<?> wikiDataClass = Class.forName("com.foxablazeaqzl.wiki.client.FoxWikiData");
            Method load = wikiDataClass.getDeclaredMethod("load");
            load.setAccessible(true);
            Class<?> entryClass = Class.forName("com.foxablazeaqzl.wiki.client.FoxWikiData$Entry");
            Constructor<?> ctor = entryClass.getDeclaredConstructor(String.class, String.class);
            ctor.setAccessible(true);
            Field entries = wikiDataClass.getDeclaredField("entries");
            entries.setAccessible(true);
            wikiEntryCtor = ctor;
            wikiEntriesField = entries;
            wikiLoadMethod = load;
        }
        Map<String, Object> existing = (Map<String, Object>) wikiLoadMethod.invoke(null);
        if (existing == null || existing.isEmpty() || existing.containsKey(MARKER_KEY)) {
            return;
        }

        Constructor<?> entryCtor = wikiEntryCtor;
        Map<String, Object> merged = new HashMap<>(existing);
        putSkillEntry(merged, entryCtor, "adaptive_pulse");
        putSkillEntry(merged, entryCtor, "core_overload");
        putSkillEntry(merged, entryCtor, "umbral_domain");
        putSkillEntry(merged, entryCtor, "celestial_seal");
        putSkillEntry(merged, entryCtor, "adaptive_resistance");
        putSkillEntry(merged, entryCtor, "lord_of_adaptation");
        putSkillEntry(merged, entryCtor, "usurping_possession");
        putSkillEntry(merged, entryCtor, "lord_of_possession");
        putSkillEntry(merged, entryCtor, "lord_of_command");
        putSkillEntry(merged, entryCtor, "shadow_sovereign");
        putSkillEntry(merged, entryCtor, "lord_of_shadows");
        putSkillEntry(merged, entryCtor, "lord_of_artifice");
        putSkillEntry(merged, entryCtor, "chimeric_synthesis");
        putSkillEntry(merged, entryCtor, "shifting_flesh");
        putSkillEntry(merged, entryCtor, "chimeric_predator");

        wikiEntriesField.set(null, Map.copyOf(merged));
    }

    private static void putSkillEntry(Map<String, Object> target, Constructor<?> entryCtor, String skillPath) throws ReflectiveOperationException {
        String key = TensuraAliAddon.MOD_ID + ":" + skillPath;
        String nameKey = "wiki.tensura_ali_addon.skill." + skillPath + ".name";
        String descKey = "wiki.tensura_ali_addon.skill." + skillPath + ".description";
        target.put(key, entryCtor.newInstance(nameKey, descKey));
    }

    @SuppressWarnings("unchecked")
    private static void injectSkillEvolutions() throws ReflectiveOperationException {
        if (evoRawRoutesField == null) {
            Class<?> evoClass = Class.forName("com.foxablazeaqzl.wiki.client.FoxSkillEvolutionData");
            Field loaded = evoClass.getDeclaredField("loaded");
            loaded.setAccessible(true);
            Method reload = evoClass.getMethod("reload");
            Method rev = null;
            try {
                rev = evoClass.getMethod("revision");
            } catch (NoSuchMethodException ignored) {
            }
            Method hasRoutes = null;
            try {
                hasRoutes = evoClass.getMethod("hasRoutes", ResourceLocation.class);
            } catch (NoSuchMethodException ignored) {
            }
            Method rebuild = evoClass.getDeclaredMethod("rebuildVisibleRoutes");
            rebuild.setAccessible(true);
            Field rawRoutes = evoClass.getDeclaredField("RAW_ROUTES");
            rawRoutes.setAccessible(true);
            Class<?> routeClass = Class.forName("com.foxablazeaqzl.wiki.client.FoxSkillEvolutionData$Route");
            Constructor<?> routeCtor = routeClass.getDeclaredConstructor(
                    ResourceLocation.class,
                    ResourceLocation.class,
                    String.class,
                    String.class,
                    String.class,
                    boolean.class,
                    boolean.class,
                    String.class
            );
            routeCtor.setAccessible(true);
            evoLoadedField = loaded;
            evoReloadMethod = reload;
            evoRevisionMethod = rev;
            evoHasRoutesMethod = hasRoutes;
            evoRebuildVisibleMethod = rebuild;
            evoRouteCtor = routeCtor;
            evoRawRoutesField = rawRoutes;
        }

        if (!evoLoadedField.getBoolean(null)) {
            evoReloadMethod.invoke(null);
            lastInjectedEvoRevision = Long.MIN_VALUE;
        } else if (evoRevisionMethod != null) {
            long currentRev = ((Number) evoRevisionMethod.invoke(null)).longValue();
            boolean markerPresent = evoHasRoutesMethod == null || Boolean.TRUE.equals(evoHasRoutesMethod.invoke(null, MARKER_RL));
            if (currentRev == lastInjectedEvoRevision && markerPresent) {
                return;
            }
        }

        List<Object> rawRoutes = (List<Object>) evoRawRoutesField.get(null);
        Constructor<?> routeCtor = evoRouteCtor;

        boolean changed = false;

        // 1A) Adaptive Pulse -> Adaptive Resistance
        changed |= addRoute(rawRoutes, routeCtor,
                rl(TensuraAliAddon.MOD_ID, "adaptive_pulse"),
                rl(TensuraAliAddon.MOD_ID, "adaptive_resistance"),
                "wiki.tensura_ali_addon.evolution.adaptive_resistance.description",
                "", "", false, false);

        // 1B) Adaptive Resistance (+ mastered Adaptive Pulse) -> Lord of Adaptation
        changed |= addRoute(rawRoutes, routeCtor,
                rl(TensuraAliAddon.MOD_ID, "adaptive_resistance"),
                rl(TensuraAliAddon.MOD_ID, "lord_of_adaptation"),
                "wiki.tensura_ali_addon.evolution.lord_of_adaptation.description",
                "adaptive_resistance", "lord_of_adaptation", false, false);
        changed |= addRoute(rawRoutes, routeCtor,
                rl(TensuraAliAddon.MOD_ID, "adaptive_pulse"),
                rl(TensuraAliAddon.MOD_ID, "lord_of_adaptation"),
                "wiki.tensura_ali_addon.evolution.lord_of_adaptation.description",
                "adaptive_pulse", "lord_of_adaptation", true, true);

        // 2) Possession + Absorb & Dissolve (+ Extra skills) -> Usurping Possession
        String usurpingDesc = "wiki.tensura_ali_addon.evolution.usurping_possession.description";
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "possession"),
                rl(TensuraAliAddon.MOD_ID, "usurping_possession"),
                usurpingDesc, "possession", "usurping_possession", false, false);
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "absorb_dissolve"),
                rl(TensuraAliAddon.MOD_ID, "usurping_possession"),
                usurpingDesc, "absorb_dissolve", "usurping_possession", false, false);
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "sage"),
                rl(TensuraAliAddon.MOD_ID, "usurping_possession"),
                usurpingDesc, "sage", "usurping_possession", true, true);
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "paralysing_breath"),
                rl(TensuraAliAddon.MOD_ID, "usurping_possession"),
                usurpingDesc, "paralysing_breath", "usurping_possession", true, true);
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "poisonous_breath"),
                rl(TensuraAliAddon.MOD_ID, "usurping_possession"),
                usurpingDesc, "poisonous_breath", "usurping_possession", true, true);

        // 3) Usurping Possession + Body Double -> Lord of Possession (full sequential tree)
        String lordPossDesc = "wiki.tensura_ali_addon.evolution.lord_of_possession.description";
        changed |= addRoute(rawRoutes, routeCtor,
                rl(TensuraAliAddon.MOD_ID, "usurping_possession"),
                rl(TensuraAliAddon.MOD_ID, "lord_of_possession"),
                lordPossDesc, "usurping_possession", "lord_of_possession", false, false);
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "body_double"),
                rl(TensuraAliAddon.MOD_ID, "lord_of_possession"),
                lordPossDesc, "body_double", "lord_of_possession", true, false);

        // 4) Commander + Spearhead -> Lord of Command
        String lordCmdDesc = "wiki.tensura_ali_addon.evolution.lord_of_command.description";
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "commander"),
                rl(TensuraAliAddon.MOD_ID, "lord_of_command"),
                lordCmdDesc, "commander", "lord_of_command", false, false);
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "spearhead"),
                rl(TensuraAliAddon.MOD_ID, "lord_of_command"),
                lordCmdDesc, "spearhead", "lord_of_command", false, false);

        // 5) Shadow Motion + Spatial Motion + Black Flame -> Shadow Sovereign (full sequential tree)
        String shadowUniqueDesc = "wiki.tensura_ali_addon.evolution.shadow_sovereign.description";
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "shadow_motion"),
                rl(TensuraAliAddon.MOD_ID, "shadow_sovereign"),
                shadowUniqueDesc, "shadow_motion", "shadow_sovereign", false, false);
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "spatial_motion"),
                rl(TensuraAliAddon.MOD_ID, "shadow_sovereign"),
                shadowUniqueDesc, "spatial_motion", "shadow_sovereign", false, false);
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "black_flame"),
                rl(TensuraAliAddon.MOD_ID, "shadow_sovereign"),
                shadowUniqueDesc, "black_flame", "shadow_sovereign", true, false);

        // 6) Shadow Sovereign + Spatial Domination -> Lord of Shadows (connects Spatial tree to Lord of Shadows)
        String lordShadowDesc = "wiki.tensura_ali_addon.evolution.lord_of_shadows.description";
        changed |= addRoute(rawRoutes, routeCtor,
                rl(TensuraAliAddon.MOD_ID, "shadow_sovereign"),
                rl(TensuraAliAddon.MOD_ID, "lord_of_shadows"),
                lordShadowDesc, "shadow_sovereign", "lord_of_shadows", false, false);
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "spatial_domination"),
                rl(TensuraAliAddon.MOD_ID, "lord_of_shadows"),
                lordShadowDesc, "spatial_domination", "lord_of_shadows", true, false);

        // 7) Researcher -> Godly Craftsman -> Lord of Artifice (complete 3-step Forge sequential tree)
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "researcher"),
                rl("tensura", "godly_craftsman"),
                "wiki.tensura_ali_addon.evolution.godly_craftsman.description",
                "", "godly_craftsman_from_researcher", true, false);
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "godly_craftsman"),
                rl(TensuraAliAddon.MOD_ID, "lord_of_artifice"),
                "wiki.tensura_ali_addon.evolution.lord_of_artifice.description",
                "", "lord_of_artifice", false, false);

        // 8) Chimeric Synthesis -> Predator -> Chimeric Predator (Spiritual Chimera predation tree)
        changed |= addRoute(rawRoutes, routeCtor,
                rl(TensuraAliAddon.MOD_ID, "chimeric_synthesis"),
                rl("tensura", "predator"),
                "wiki.tensura_ali_addon.evolution.chimera_predator_unlock.description",
                "", "chimera_predator_unlock", true, false);
        String chimericPredDesc = "wiki.tensura_ali_addon.evolution.chimeric_predator.description";
        changed |= addRoute(rawRoutes, routeCtor,
                rl("tensura", "predator"),
                rl(TensuraAliAddon.MOD_ID, "chimeric_predator"),
                chimericPredDesc, "predator", "chimeric_predator", false, false);
        changed |= addRoute(rawRoutes, routeCtor,
                rl(TensuraAliAddon.MOD_ID, "chimeric_synthesis"),
                rl(TensuraAliAddon.MOD_ID, "chimeric_predator"),
                chimericPredDesc, "chimeric_synthesis", "chimeric_predator", true, true);

        if (changed) {
            evoRebuildVisibleMethod.invoke(null);
        }
        if (evoRevisionMethod != null) {
            lastInjectedEvoRevision = ((Number) evoRevisionMethod.invoke(null)).longValue();
        }
    }

    private static boolean addRoute(
            List<Object> rawRoutes,
            Constructor<?> routeCtor,
            ResourceLocation source,
            ResourceLocation target,
            String descKey,
            String inputGroup,
            String recipeId,
            boolean optionalIfUnregistered,
            boolean requirementOnly
    ) throws ReflectiveOperationException {
        Object route = routeCtor.newInstance(
                source,
                target,
                descKey,
                inputGroup,
                recipeId,
                optionalIfUnregistered,
                requirementOnly,
                TensuraAliAddon.MOD_ID
        );
        if (!rawRoutes.contains(route)) {
            rawRoutes.add(route);
            return true;
        }
        return false;
    }

    private static ResourceLocation rl(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }
}
