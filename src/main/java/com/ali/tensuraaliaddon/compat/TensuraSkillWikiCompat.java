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
    private static final String MARKER_KEY = TensuraAliAddon.MOD_ID + ":adaptive_resistance";

    private static volatile boolean failed = false;

    private TensuraSkillWikiCompat() {
    }

    public static void registerIfLoaded(IEventBus forgeBus) {
        if (!ModList.get().isLoaded(WIKI_MOD_ID)) {
            return;
        }
        forgeBus.addListener(TensuraSkillWikiCompat::onClientLoggingIn);
        forgeBus.addListener(TensuraSkillWikiCompat::onScreenOpening);
        forgeBus.addListener(TensuraSkillWikiCompat::onScreenInit);
        TensuraAliAddon.LOGGER.info("Detected {} — enabled optional Tensura Skill Wiki & Skill Tree integration.", WIKI_MOD_ID);
    }

    private static void onClientLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        ensureInjected();
    }

    private static void onScreenOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() == null) {
            return;
        }
        String className = event.getNewScreen().getClass().getName();
        if (className.startsWith("com.foxablazeaqzl.wiki.")) {
            ensureInjected();
        }
    }

    private static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() == null) {
            return;
        }
        String className = event.getScreen().getClass().getName();
        if (className.startsWith("com.foxablazeaqzl.wiki.")) {
            ensureInjected();
        }
    }

    public static void ensureInjected() {
        if (failed || !ModList.get().isLoaded(WIKI_MOD_ID)) {
            return;
        }
        try {
            injectSkillDescriptions();
            injectSkillEvolutions();
        } catch (Throwable t) {
            failed = true;
            TensuraAliAddon.LOGGER.warn(
                    "Could not inject entries into {} (API may have changed). Skipping optional wiki compat.",
                    WIKI_MOD_ID,
                    t
            );
        }
    }

    @SuppressWarnings("unchecked")
    private static void injectSkillDescriptions() throws Exception {
        Class<?> wikiDataClass = Class.forName("com.foxablazeaqzl.wiki.client.FoxWikiData");
        Method loadMethod = wikiDataClass.getDeclaredMethod("load");
        loadMethod.setAccessible(true);
        Map<String, Object> existing = (Map<String, Object>) loadMethod.invoke(null);
        if (existing == null || existing.isEmpty()) {
            return;
        }
        if (existing.containsKey(MARKER_KEY)) {
            return;
        }

        Class<?> entryClass = Class.forName("com.foxablazeaqzl.wiki.client.FoxWikiData$Entry");
        Constructor<?> entryCtor = entryClass.getDeclaredConstructor(String.class, String.class);
        entryCtor.setAccessible(true);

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

        Field entriesField = wikiDataClass.getDeclaredField("entries");
        entriesField.setAccessible(true);
        entriesField.set(null, Map.copyOf(merged));
    }

    private static void putSkillEntry(Map<String, Object> target, Constructor<?> entryCtor, String skillPath) throws Exception {
        String key = TensuraAliAddon.MOD_ID + ":" + skillPath;
        String nameKey = "wiki.tensura_ali_addon.skill." + skillPath + ".name";
        String descKey = "wiki.tensura_ali_addon.skill." + skillPath + ".description";
        target.put(key, entryCtor.newInstance(nameKey, descKey));
    }

    @SuppressWarnings("unchecked")
    private static void injectSkillEvolutions() throws Exception {
        Class<?> evoClass = Class.forName("com.foxablazeaqzl.wiki.client.FoxSkillEvolutionData");

        Field loadedField = evoClass.getDeclaredField("loaded");
        loadedField.setAccessible(true);
        if (!loadedField.getBoolean(null)) {
            Method reloadMethod = evoClass.getMethod("reload");
            reloadMethod.invoke(null);
        } else {
            // Trigger any pending language/resource reload BEFORE checking RAW_ROUTES so our routes are never wiped
            try {
                Method revisionMethod = evoClass.getMethod("revision");
                revisionMethod.invoke(null);
            } catch (NoSuchMethodException ignored) {
            }
        }

        Field rawRoutesField = evoClass.getDeclaredField("RAW_ROUTES");
        rawRoutesField.setAccessible(true);
        List<Object> rawRoutes = (List<Object>) rawRoutesField.get(null);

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

        if (changed) {
            Method rebuildMethod = evoClass.getDeclaredMethod("rebuildVisibleRoutes");
            rebuildMethod.setAccessible(true);
            rebuildMethod.invoke(null);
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
    ) throws Exception {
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
