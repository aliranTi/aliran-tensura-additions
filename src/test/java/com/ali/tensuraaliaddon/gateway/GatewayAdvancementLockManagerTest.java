package com.ali.tensuraaliaddon.gateway;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GatewayAdvancementLockManagerTest {

    @Test
    void defaultRulesCoverAll19GatewaysWithExactExpectedLocks() {
        Map<String, GatewayAdvancementLockManager.GatewayLockRule> defaults =
                GatewayAdvancementLockManager.getDefaultRules();

        assertEquals(20, defaults.size(), "All 20 Gateways must have lock rules");

        // Verify exact 1:1 coverage with GatewayCompletionTracker
        Set<String> expectedKeys = new HashSet<>();
        for (String id : GatewayCompletionTracker.BASE_GATEWAYS) {
            expectedKeys.add("tensura_ali_addon:" + id);
        }
        for (String id : GatewayCompletionTracker.NEB_GATEWAYS) {
            expectedKeys.add("tensura_ali_addon:" + id);
        }
        assertEquals(expectedKeys, defaults.keySet());

        // Spot-check key rules across all 3 groups
        assertRule(defaults.get("tensura_ali_addon:goblin_patrol"),
                List.of("tensura:empowerment"), List.of());
        assertRule(defaults.get("tensura_ali_addon:lizardman_warband"),
                List.of("tensura:a_rank"), List.of("orc_raiders"));
        assertRule(defaults.get("tensura_ali_addon:chimera_trial"),
                List.of("tensura:a_rank"), List.of("creature_horde"));
        assertRule(defaults.get("tensura_ali_addon:slime_surge"),
                List.of("tensura:tamed_a_slime", "tensura:a_rank"), List.of());
        assertRule(defaults.get("tensura_ali_addon:dwargon_trial"),
                List.of("tensura:high_magisteel"), List.of());
        assertRule(defaults.get("tensura_ali_addon:colossus_forge_trial"),
                List.of("tensura:spirit_protector"), List.of());
        assertRule(defaults.get("tensura_ali_addon:orc_disaster_trial"),
                List.of("tensura:eat_or_be_eaten"), List.of("orc_raiders"));
        assertRule(defaults.get("tensura_ali_addon:elemental_sanctum"),
                List.of("tensura:conqueror_of_flames", "tensura:labyrinth"), List.of());
        assertRule(defaults.get("tensura_ali_addon:otherworlder_gauntlet"),
                List.of("tensura:master_unique_skill", "tensura:s_rank"),
                List.of("orc_disaster_trial", "dwargon_trial"));
        assertRule(defaults.get("tensura_ali_addon:hinata_judgment"),
                List.of("tensura:great_saint_of_the_west", "tensura:higher_form", "tensura:s_rank"),
                List.of("otherworlder_gauntlet", "elemental_sanctum"));
        assertRule(defaults.get("tensura_ali_addon:carrion_hunt"),
                List.of("tensura:higher_form", "tensura:ruler_of_the_skies"),
                List.of("hinata_judgment"));
        assertRule(defaults.get("tensura_ali_addon:rimuru_challenge"),
                List.of("tensura:higher_form", "tensura:ss_rank", "tensura:ruler_of_monster"),
                List.of("slime_surge", "hinata_judgment"));
        assertRule(defaults.get("tensura_ali_addon:luminous_nightmare"),
                List.of("tensura:higher_form", "tensura:ss_rank", "tensura:hell"),
                List.of("hinata_judgment", "carrion_hunt"));
    }

    @Test
    void gatewayPrerequisiteChainIsAcyclicAndReferencesExistingGateways() {
        Map<String, GatewayAdvancementLockManager.GatewayLockRule> defaults =
                GatewayAdvancementLockManager.getDefaultRules();

        Map<String, Integer> inDegree = new HashMap<>();
        Map<String, Set<String>> dependents = new HashMap<>();
        for (String fullId : defaults.keySet()) {
            String shortId = fullId.substring("tensura_ali_addon:".length());
            inDegree.put(shortId, 0);
            dependents.put(shortId, new HashSet<>());
        }

        for (Map.Entry<String, GatewayAdvancementLockManager.GatewayLockRule> entry : defaults.entrySet()) {
            String shortId = entry.getKey().substring("tensura_ali_addon:".length());
            for (String prereq : entry.getValue().requiredGateways()) {
                assertTrue(inDegree.containsKey(prereq),
                        () -> "Prerequisite gateway '" + prereq + "' of '" + shortId + "' does not exist");
                dependents.get(prereq).add(shortId);
                inDegree.put(shortId, inDegree.get(shortId) + 1);
            }
        }

        // Kahn's topological sort to guarantee zero cycles
        Deque<String> queue = new ArrayDeque<>();
        for (Map.Entry<String, Integer> e : inDegree.entrySet()) {
            if (e.getValue() == 0) {
                queue.add(e.getKey());
            }
        }
        int visited = 0;
        while (!queue.isEmpty()) {
            String cur = queue.poll();
            visited++;
            for (String next : dependents.get(cur)) {
                int deg = inDegree.get(next) - 1;
                inDegree.put(next, deg);
                if (deg == 0) {
                    queue.add(next);
                }
            }
        }
        assertEquals(defaults.size(), visited, "Gateway prerequisite chain contains a cycle!");
    }

    @Test
    void defaultRulesMapIsImmutable() {
        Map<String, GatewayAdvancementLockManager.GatewayLockRule> defaults =
                GatewayAdvancementLockManager.getDefaultRules();
        assertThrows(UnsupportedOperationException.class,
                () -> defaults.put("tensura_ali_addon:fake", new GatewayAdvancementLockManager.GatewayLockRule(List.of(), List.of())));
        assertThrows(UnsupportedOperationException.class,
                () -> defaults.remove("tensura_ali_addon:colossus_forge_trial"));
        assertThrows(UnsupportedOperationException.class, defaults::clear);
    }

    @Test
    void configGlobalToggleDefaultsToTrue() {
        assertTrue(AliAddonConfig.GATEWAY_ADVANCEMENT_LOCK_ENABLED.getDefault());
    }

    @Test
    void multiRequirementAndChainedGatewayEnforcesAllConditions() {
        String id = "tensura_ali_addon:hinata_judgment";
        Set<String> allAdvs = Set.of("tensura:great_saint_of_the_west", "tensura:higher_form", "tensura:s_rank");
        Set<String> allGws = Set.of("otherworlder_gauntlet", "elemental_sanctum");

        // Missing everything
        GatewayAdvancementLockManager.LockDecision none =
                GatewayAdvancementLockManager.evaluateAccess(true, id, adv -> false, gw -> false);
        assertFalse(none.allowed());
        assertEquals(3, none.missingAdvancements().size());
        assertEquals(2, none.missingGateways().size());

        // Has all advancements, missing 1 prerequisite gateway
        GatewayAdvancementLockManager.LockDecision missingGw =
                GatewayAdvancementLockManager.evaluateAccess(true, id, allAdvs::contains, "otherworlder_gauntlet"::equals);
        assertFalse(missingGw.allowed());
        assertTrue(missingGw.missingAdvancements().isEmpty());
        assertEquals(List.of("elemental_sanctum"), missingGw.missingGateways());

        // Has all gateways, missing 1 advancement
        GatewayAdvancementLockManager.LockDecision missingAdv =
                GatewayAdvancementLockManager.evaluateAccess(
                        true,
                        id,
                        Set.of("tensura:great_saint_of_the_west", "tensura:s_rank")::contains,
                        allGws::contains
                );
        assertFalse(missingAdv.allowed());
        assertEquals(List.of("tensura:higher_form"), missingAdv.missingAdvancements());
        assertTrue(missingAdv.missingGateways().isEmpty());

        // Has all advancements and all prerequisite gateways -> ALLOWED
        GatewayAdvancementLockManager.LockDecision ok =
                GatewayAdvancementLockManager.evaluateAccess(true, id, allAdvs::contains, allGws::contains);
        assertTrue(ok.allowed());
        assertTrue(ok.missingAdvancements().isEmpty());
        assertTrue(ok.missingGateways().isEmpty());
        assertNull(ok.requiredAdvancementId());
    }

    @Test
    void toggleOffAllowsAll19GatewaysWithoutRequirements() {
        for (String id : GatewayAdvancementLockManager.getDefaultRules().keySet()) {
            GatewayAdvancementLockManager.LockDecision decision =
                    GatewayAdvancementLockManager.evaluateAccess(false, id, adv -> false, gw -> false);
            assertTrue(decision.allowed(), () -> "Toggle OFF should allow " + id);
            assertTrue(decision.missingAdvancements().isEmpty());
            assertTrue(decision.missingGateways().isEmpty());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"other_mod:custom_gateway", "gateways:basic/zombie"})
    void unmappedExternalGatewaysFailOpen(String gatewayId) {
        GatewayAdvancementLockManager.LockDecision decision =
                GatewayAdvancementLockManager.evaluateAccess(true, gatewayId, adv -> false, gw -> false);
        assertTrue(decision.allowed());
        assertTrue(decision.missingAdvancements().isEmpty());
        assertTrue(decision.missingGateways().isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void nullOrBlankGatewayIdFailsOpen(String gatewayId) {
        assertTrue(GatewayAdvancementLockManager.getLockRule(gatewayId).isEmpty());
        GatewayAdvancementLockManager.LockDecision decision =
                GatewayAdvancementLockManager.evaluateAccess(true, gatewayId, adv -> false, gw -> false);
        assertTrue(decision.allowed());
    }

    @Test
    void nullPredicatesAreHandledSafely() {
        GatewayAdvancementLockManager.LockDecision blocked =
                GatewayAdvancementLockManager.evaluateAccess(
                        true,
                        "tensura_ali_addon:orc_disaster_trial",
                        (Predicate<String>) null,
                        (Predicate<String>) null
                );
        assertFalse(blocked.allowed());
        assertEquals(List.of("tensura:eat_or_be_eaten"), blocked.missingAdvancements());
        assertEquals(List.of("orc_raiders"), blocked.missingGateways());

        GatewayAdvancementLockManager.LockDecision bypassed =
                GatewayAdvancementLockManager.evaluateAccess(
                        false,
                        "tensura_ali_addon:orc_disaster_trial",
                        (Predicate<String>) null,
                        (Predicate<String>) null
                );
        assertTrue(bypassed.allowed());
    }

    @Test
    void resourceLocationOverloadsMatchCanonicalStringBehavior() {
        ResourceLocation colossusId = ResourceLocation.fromNamespaceAndPath("tensura_ali_addon", "colossus_forge_trial");
        ResourceLocation spiritProtectorId = ResourceLocation.fromNamespaceAndPath("tensura", "spirit_protector");

        assertTrue(GatewayAdvancementLockManager.getLockRule(colossusId).isPresent());
        assertEquals(Optional.empty(), GatewayAdvancementLockManager.getLockRule((ResourceLocation) null));

        GatewayAdvancementLockManager.LockDecision blocked =
                GatewayAdvancementLockManager.evaluateAccess(true, colossusId, adv -> false, gw -> false);
        assertFalse(blocked.allowed());
        assertEquals("tensura:spirit_protector", blocked.requiredAdvancementId());

        GatewayAdvancementLockManager.LockDecision allowed =
                GatewayAdvancementLockManager.evaluateAccess(true, colossusId, spiritProtectorId::equals, gw -> false);
        assertTrue(allowed.allowed());

        GatewayAdvancementLockManager.LockDecision toggleOff =
                GatewayAdvancementLockManager.evaluateAccess(false, colossusId, adv -> false, gw -> false);
        assertTrue(toggleOff.allowed());
    }

    @Test
    void extractGatewayIdFromTagSupportsStringAndCompoundFormsAndRejectsInvalidTags() {
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("tensura_ali_addon", "colossus_forge_trial"),
                GatewayAdvancementLockHandler.extractGatewayIdFromTag(
                        StringTag.valueOf("tensura_ali_addon:colossus_forge_trial")
                )
        );

        CompoundTag compoundWithId = new CompoundTag();
        compoundWithId.putString("id", "tensura_ali_addon:dwargon_trial");
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("tensura_ali_addon", "dwargon_trial"),
                GatewayAdvancementLockHandler.extractGatewayIdFromTag(compoundWithId)
        );

        assertNull(GatewayAdvancementLockHandler.extractGatewayIdFromTag(StringTag.valueOf("INVALID PATH !!")));

        CompoundTag compoundMissingId = new CompoundTag();
        compoundMissingId.putString("other", "tensura_ali_addon:dwargon_trial");
        assertNull(GatewayAdvancementLockHandler.extractGatewayIdFromTag(compoundMissingId));

        CompoundTag compoundNumericId = new CompoundTag();
        compoundNumericId.putInt("id", 42);
        assertNull(GatewayAdvancementLockHandler.extractGatewayIdFromTag(compoundNumericId));

        assertNull(GatewayAdvancementLockHandler.extractGatewayIdFromTag(IntTag.valueOf(7)));
        assertNull(GatewayAdvancementLockHandler.extractGatewayIdFromTag(null));
    }

    private static void assertRule(
            GatewayAdvancementLockManager.GatewayLockRule actual,
            List<String> expectedAdvs,
            List<String> expectedGws
    ) {
        assertEquals(expectedAdvs, actual.requiredAdvancements());
        assertEquals(expectedGws, actual.requiredGateways());
    }
}
