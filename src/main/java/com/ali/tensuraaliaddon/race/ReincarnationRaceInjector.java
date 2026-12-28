package com.ali.tensuraaliaddon.race;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import io.github.manasmods.manascore.config.ConfigRegistry;
import io.github.manasmods.tensura.config.ReincarnationConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Centralized, config-aware helper for adding Aliran Tensura Additions starter races and skills
 * to Tensura's ReincarnationConfig without duplicating mutation logic across race handlers.
 * Modpack authors can disable all automatic injections via [general].injectCustomRacesIntoReincarnation
 * or individually per race.
 */
public final class ReincarnationRaceInjector {
    private ReincarnationRaceInjector() {
    }

    public static boolean isMasterInjectionEnabled() {
        return !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.INJECT_CUSTOM_RACES_INTO_REINCARNATION.get();
    }

    public static synchronized void injectStartingRace(String raceId, boolean raceToggleEnabled, String displayName) {
        if (!isMasterInjectionEnabled() || !raceToggleEnabled || raceId == null || raceId.isBlank()) {
            return;
        }
        try {
            ReincarnationConfig config = ConfigRegistry.getConfig(ReincarnationConfig.class);
            if (config == null || config.Races == null) {
                return;
            }
            if (config.getConfig() == null) {
                config.load();
            }
            boolean changed = false;

            List<String> updatedStarting = appendUnique(config.Races.startingRaces, raceId);
            if (updatedStarting != config.Races.startingRaces) {
                config.Races.startingRaces = updatedStarting;
                changed = true;
            }
            List<String> updatedRandom = appendUnique(config.Races.randomRaces, raceId);
            if (updatedRandom != config.Races.randomRaces) {
                config.Races.randomRaces = updatedRandom;
                changed = true;
            }
            List<String> updatedReinc = appendUnique(config.Races.reincarnationRaces, raceId);
            if (updatedReinc != config.Races.reincarnationRaces) {
                config.Races.reincarnationRaces = updatedReinc;
                changed = true;
            }
            List<String> updatedReincRandom = appendUnique(config.Races.reincarnationRandomRaces, raceId);
            if (updatedReincRandom != config.Races.reincarnationRandomRaces) {
                config.Races.reincarnationRandomRaces = updatedReincRandom;
                changed = true;
            }
            List<String> updatedMastered = appendUnique(config.Races.reincarnationRacesMastered, raceId);
            if (updatedMastered != config.Races.reincarnationRacesMastered) {
                config.Races.reincarnationRacesMastered = updatedMastered;
                changed = true;
            }
            List<String> updatedMasteredRandom = appendUnique(config.Races.reincarnationRandomRacesMastered, raceId);
            if (updatedMasteredRandom != config.Races.reincarnationRandomRacesMastered) {
                config.Races.reincarnationRandomRacesMastered = updatedMasteredRandom;
                changed = true;
            }

            // Persist to config/tensura/reincarnation_config.toml so ManasCoreConfig's
            // PlayerJoin sync (which reloads from disk before sending to clients) preserves our races!
            if (changed && config.getConfig() != null) {
                config.save();
                TensuraAliAddon.LOGGER.info("Saved {} ({}) into Tensura reincarnation_config.toml.", displayName, raceId);
            }
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Could not inject {} into Tensura reincarnation config.", displayName, t);
        }
    }

    public static synchronized void injectStartingSkill(String skillId, boolean skillToggleEnabled, String displayName) {
        if (!skillToggleEnabled || skillId == null || skillId.isBlank()) {
            return;
        }
        try {
            ReincarnationConfig config = ConfigRegistry.getConfig(ReincarnationConfig.class);
            if (config == null || config.Skills == null) {
                return;
            }
            if (config.getConfig() == null) {
                config.load();
            }
            List<String> updatedSkills = appendUnique(config.Skills.startingSkills, skillId);
            if (updatedSkills != config.Skills.startingSkills) {
                config.Skills.startingSkills = updatedSkills;
                if (config.getConfig() != null) {
                    config.save();
                    TensuraAliAddon.LOGGER.info("Saved {} ({}) into Tensura reincarnation startingSkills.", displayName, skillId);
                }
            }
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Could not inject {} into Tensura reincarnation starting skills.", displayName, t);
        }
    }

    public static List<String> appendUnique(List<String> list, String value) {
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
}
