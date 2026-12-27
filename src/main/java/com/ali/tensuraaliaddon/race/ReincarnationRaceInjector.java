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

    public static void injectStartingRace(String raceId, boolean raceToggleEnabled, String displayName) {
        if (!isMasterInjectionEnabled() || !raceToggleEnabled || raceId == null || raceId.isBlank()) {
            return;
        }
        try {
            ReincarnationConfig config = ConfigRegistry.getConfig(ReincarnationConfig.class);
            if (config != null && config.Races != null) {
                config.Races.startingRaces = appendUnique(config.Races.startingRaces, raceId);
                config.Races.reincarnationRaces = appendUnique(config.Races.reincarnationRaces, raceId);
                config.Races.reincarnationRacesMastered = appendUnique(config.Races.reincarnationRacesMastered, raceId);
            }
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Could not inject {} into Tensura reincarnation config.", displayName, t);
        }
    }

    public static void injectStartingSkill(String skillId, boolean skillToggleEnabled, String displayName) {
        if (!skillToggleEnabled || skillId == null || skillId.isBlank()) {
            return;
        }
        try {
            ReincarnationConfig config = ConfigRegistry.getConfig(ReincarnationConfig.class);
            if (config != null && config.Skills != null) {
                config.Skills.startingSkills = appendUnique(config.Skills.startingSkills, skillId);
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
