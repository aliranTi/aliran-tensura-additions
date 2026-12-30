package com.ali.tensuraaliaddon.gateway;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Pure Java decision engine and full 19-Gateway lock registry supporting multiple Tensura
 * advancements and chained Gateway completion prerequisites under a single global toggle.
 * Keeps no runtime MinecraftServer/Level/Player state so it can be unit tested directly.
 */
public final class GatewayAdvancementLockManager {
    public record GatewayLockRule(List<String> requiredAdvancements, List<String> requiredGateways) {
        public GatewayLockRule {
            requiredAdvancements = requiredAdvancements == null ? List.of() : List.copyOf(requiredAdvancements);
            requiredGateways = requiredGateways == null ? List.of() : List.copyOf(requiredGateways);
        }

        public boolean isEmpty() {
            return requiredAdvancements.isEmpty() && requiredGateways.isEmpty();
        }
    }

    public record LockDecision(boolean allowed, List<String> missingAdvancements, List<String> missingGateways) {
        public LockDecision {
            missingAdvancements = missingAdvancements == null ? List.of() : List.copyOf(missingAdvancements);
            missingGateways = missingGateways == null ? List.of() : List.copyOf(missingGateways);
        }

        public static LockDecision allow() {
            return new LockDecision(true, List.of(), List.of());
        }

        /**
         * First missing advancement ID, or null if none are missing.
         */
        public String requiredAdvancementId() {
            return missingAdvancements.isEmpty() ? null : missingAdvancements.get(0);
        }
    }

    private static final Map<String, GatewayLockRule> DEFAULT_RULES;
    private static final Set<ResourceLocation> TRACKED_ADVANCEMENT_IDS;
    private static final Set<String> TRACKED_ADVANCEMENT_STRINGS;

    static {
        Map<String, GatewayLockRule> rules = new LinkedHashMap<>();

        // Group 1: 9 Horde Gateways
        rules.put("tensura_ali_addon:goblin_patrol", rule(
                List.of("tensura:empowerment"),
                List.of()
        ));
        rules.put("tensura_ali_addon:forest_hunt", rule(
                List.of("tensura:getcha_better_leathers"),
                List.of()
        ));
        rules.put("tensura_ali_addon:direwolf_pack", rule(
                List.of("tensura:hear_me_direwolves"),
                List.of()
        ));
        rules.put("tensura_ali_addon:spider_swarm", rule(
                List.of("tensura:arachnophobic"),
                List.of()
        ));
        rules.put("tensura_ali_addon:orc_raiders", rule(
                List.of("tensura:b_rank"),
                List.of()
        ));
        rules.put("tensura_ali_addon:barghest_pack", rule(
                List.of("tensura:monster_tamer"),
                List.of()
        ));
        rules.put("tensura_ali_addon:lizardman_warband", rule(
                List.of("tensura:a_rank"),
                List.of("orc_raiders")
        ));
        rules.put("tensura_ali_addon:creature_horde", rule(
                List.of("tensura:vigilant"),
                List.of()
        ));
        rules.put("tensura_ali_addon:venom_nest", rule(
                List.of("tensura:hiss_tory"),
                List.of()
        ));
        rules.put("tensura_ali_addon:chimera_trial", rule(
                List.of("tensura:a_rank"),
                List.of("creature_horde")
        ));

        // Group 2: 7 Tensura Base Boss & Faction Gateways
        rules.put("tensura_ali_addon:slime_surge", rule(
                List.of("tensura:tamed_a_slime", "tensura:a_rank"),
                List.of()
        ));
        rules.put("tensura_ali_addon:dwargon_trial", rule(
                List.of("tensura:high_magisteel"),
                List.of()
        ));
        rules.put("tensura_ali_addon:colossus_forge_trial", rule(
                List.of("tensura:spirit_protector"),
                List.of()
        ));
        rules.put("tensura_ali_addon:orc_disaster_trial", rule(
                List.of("tensura:eat_or_be_eaten"),
                List.of("orc_raiders")
        ));
        rules.put("tensura_ali_addon:elemental_sanctum", rule(
                List.of("tensura:conqueror_of_flames", "tensura:labyrinth"),
                List.of()
        ));
        rules.put("tensura_ali_addon:otherworlder_gauntlet", rule(
                List.of("tensura:master_unique_skill", "tensura:s_rank"),
                List.of("orc_disaster_trial", "dwargon_trial")
        ));
        rules.put("tensura_ali_addon:hinata_judgment", rule(
                List.of("tensura:great_saint_of_the_west", "tensura:higher_form", "tensura:s_rank"),
                List.of("otherworlder_gauntlet", "elemental_sanctum")
        ));

        // Group 3: 3 Endgame Gateways (tensura_neb)
        rules.put("tensura_ali_addon:carrion_hunt", rule(
                List.of("tensura:higher_form", "tensura:ruler_of_the_skies"),
                List.of("hinata_judgment")
        ));
        rules.put("tensura_ali_addon:rimuru_challenge", rule(
                List.of("tensura:higher_form", "tensura:ss_rank", "tensura:ruler_of_monster"),
                List.of("slime_surge", "hinata_judgment")
        ));
        rules.put("tensura_ali_addon:luminous_nightmare", rule(
                List.of("tensura:higher_form", "tensura:ss_rank", "tensura:hell"),
                List.of("hinata_judgment", "carrion_hunt")
        ));

        DEFAULT_RULES = Collections.unmodifiableMap(rules);

        Set<ResourceLocation> trackedIds = new LinkedHashSet<>();
        Set<String> trackedStrings = new LinkedHashSet<>();
        for (GatewayLockRule r : rules.values()) {
            for (String adv : r.requiredAdvancements()) {
                trackedStrings.add(adv);
                ResourceLocation parsed = ResourceLocation.tryParse(adv);
                if (parsed != null) {
                    trackedIds.add(parsed);
                }
            }
        }
        TRACKED_ADVANCEMENT_IDS = Collections.unmodifiableSet(trackedIds);
        TRACKED_ADVANCEMENT_STRINGS = Collections.unmodifiableSet(trackedStrings);
    }

    private GatewayAdvancementLockManager() {
    }

    private static GatewayLockRule rule(List<String> advancements, List<String> gateways) {
        return new GatewayLockRule(advancements, gateways);
    }

    public static Map<String, GatewayLockRule> getDefaultRules() {
        return DEFAULT_RULES;
    }

    public static Set<String> getTrackedAdvancementStrings() {
        return TRACKED_ADVANCEMENT_STRINGS;
    }

    public static boolean isTrackedAdvancement(ResourceLocation advancementId) {
        return advancementId != null && TRACKED_ADVANCEMENT_IDS.contains(advancementId);
    }

    public static Optional<GatewayLockRule> getLockRule(String gatewayId) {
        if (gatewayId == null || gatewayId.isBlank()) {
            return Optional.empty();
        }
        String normalized = gatewayId.trim().toLowerCase(Locale.ROOT);
        GatewayLockRule found = DEFAULT_RULES.get(normalized);
        if (found != null) {
            return Optional.of(found);
        }
        // Also accept short addon gateway IDs (e.g. "orc_disaster_trial") only if valid path without colon
        if (!normalized.contains(":")) {
            GatewayLockRule shortFound = DEFAULT_RULES.get("tensura_ali_addon:" + normalized);
            if (shortFound != null) {
                return Optional.of(shortFound);
            }
        }
        return Optional.empty();
    }

    public static Optional<GatewayLockRule> getLockRule(ResourceLocation gatewayId) {
        if (gatewayId == null) {
            return Optional.empty();
        }
        return getLockRule(gatewayId.toString());
    }

    /**
     * Evaluates full Gateway access for string IDs, checking all required advancements
     * and all chained prerequisite Gateways. Short-circuits immediately when the global
     * toggle is disabled.
     */
    public static LockDecision evaluateAccess(
            boolean lockToggleEnabled,
            String gatewayId,
            Predicate<String> hasAdvancement,
            Predicate<String> hasCompletedGateway
    ) {
        if (!lockToggleEnabled) {
            return LockDecision.allow();
        }
        if (gatewayId == null || gatewayId.isBlank()) {
            return LockDecision.allow();
        }
        // Require explicit namespace on raw string gateway IDs for canonical fail-open on malformed strings
        String normalized = gatewayId.trim().toLowerCase(Locale.ROOT);
        GatewayLockRule rule = DEFAULT_RULES.get(normalized);
        if (rule == null || rule.isEmpty()) {
            return LockDecision.allow();
        }

        List<String> missingAdvs = new ArrayList<>();
        for (String advId : rule.requiredAdvancements()) {
            if (hasAdvancement == null || !hasAdvancement.test(advId)) {
                missingAdvs.add(advId);
            }
        }

        List<String> missingGateways = new ArrayList<>();
        for (String reqGateway : rule.requiredGateways()) {
            if (hasCompletedGateway == null || !hasCompletedGateway.test(reqGateway)) {
                missingGateways.add(reqGateway);
            }
        }

        boolean allowed = missingAdvs.isEmpty() && missingGateways.isEmpty();
        return new LockDecision(allowed, missingAdvs, missingGateways);
    }

    /**
     * ResourceLocation overload for runtime server/client checks.
     */
    public static LockDecision evaluateAccess(
            boolean lockToggleEnabled,
            ResourceLocation gatewayId,
            Predicate<ResourceLocation> hasAdvancement,
            Predicate<String> hasCompletedGateway
    ) {
        String rawGatewayId = gatewayId != null ? gatewayId.toString() : null;
        return evaluateAccess(
                lockToggleEnabled,
                rawGatewayId,
                advId -> {
                    if (hasAdvancement == null) {
                        return false;
                    }
                    ResourceLocation parsed = ResourceLocation.tryParse(advId);
                    return parsed != null && hasAdvancement.test(parsed);
                },
                hasCompletedGateway
        );
    }
}
