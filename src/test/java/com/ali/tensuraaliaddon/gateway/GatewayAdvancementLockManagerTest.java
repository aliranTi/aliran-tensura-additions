package com.ali.tensuraaliaddon.gateway;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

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
    void defaultLocksMatchTier1SpecExactlyAndExcludeTier2AndTier3() {
        Map<String, String> defaults = GatewayAdvancementLockManager.getDefaultLocks();

        assertEquals(3, defaults.size());
        assertEquals("tensura:spirit_protector", defaults.get("tensura_ali_addon:colossus_forge_trial"));
        assertEquals("tensura:master_smith", defaults.get("tensura_ali_addon:dwargon_trial"));
        assertEquals("tensura:labyrinth", defaults.get("tensura_ali_addon:elemental_sanctum"));

        // Tier 2 & Tier 3 gateways must NOT be locked in v1.8.0
        for (String unlockedGateway : Set.of(
                "tensura_ali_addon:goblin_patrol",
                "tensura_ali_addon:orc_raiders",
                "tensura_ali_addon:orc_disaster_trial",
                "tensura_ali_addon:otherworlder_gauntlet",
                "tensura_ali_addon:hinata_judgment",
                "tensura_ali_addon:carrion_hunt",
                "tensura_ali_addon:rimuru_challenge",
                "tensura_ali_addon:luminous_nightmare"
        )) {
            assertFalse(defaults.containsKey(unlockedGateway), () -> "Unexpected lock for " + unlockedGateway);
            assertTrue(GatewayAdvancementLockManager.getRequiredAdvancement(unlockedGateway).isEmpty());
        }
    }

    @Test
    void defaultLocksMapIsImmutable() {
        Map<String, String> defaults = GatewayAdvancementLockManager.getDefaultLocks();
        assertThrows(UnsupportedOperationException.class,
                () -> defaults.put("tensura_ali_addon:orc_disaster_trial", "tensura:conqueror_of_flames"));
        assertThrows(UnsupportedOperationException.class,
                () -> defaults.remove("tensura_ali_addon:colossus_forge_trial"));
        assertThrows(UnsupportedOperationException.class, defaults::clear);
    }

    @Test
    void configGlobalToggleDefaultsToTrue() {
        assertTrue(AliAddonConfig.GATEWAY_ADVANCEMENT_LOCK_ENABLED.getDefault());
    }

    @ParameterizedTest
    @CsvSource({
            "tensura_ali_addon:colossus_forge_trial, tensura:spirit_protector",
            "tensura_ali_addon:dwargon_trial, tensura:master_smith",
            "tensura_ali_addon:elemental_sanctum, tensura:labyrinth",
            "'  TENSURA_ALI_ADDON:COLOSSUS_FORGE_TRIAL  ', tensura:spirit_protector"
    })
    void toggleOnAndMissingAdvancementBlocksAccessWithExpectedRequirement(String gatewayId, String expectedAdv) {
        GatewayAdvancementLockManager.LockDecision decision =
                GatewayAdvancementLockManager.evaluateAccess(true, gatewayId, adv -> false);

        assertFalse(decision.allowed());
        assertEquals(expectedAdv, decision.requiredAdvancementId());
    }

    @ParameterizedTest
    @CsvSource({
            "tensura_ali_addon:colossus_forge_trial, tensura:spirit_protector",
            "tensura_ali_addon:dwargon_trial, tensura:master_smith",
            "tensura_ali_addon:elemental_sanctum, tensura:labyrinth"
    })
    void toggleOnAndPlayerHasRequiredAdvancementAllowsAccess(String gatewayId, String expectedAdv) {
        GatewayAdvancementLockManager.LockDecision decision =
                GatewayAdvancementLockManager.evaluateAccess(true, gatewayId, expectedAdv::equals);

        assertTrue(decision.allowed());
        assertEquals(expectedAdv, decision.requiredAdvancementId());
    }

    @Test
    void toggleOnAndPlayerHasWrongAdvancementStillBlocksAccess() {
        GatewayAdvancementLockManager.LockDecision decision =
                GatewayAdvancementLockManager.evaluateAccess(
                        true,
                        "tensura_ali_addon:colossus_forge_trial",
                        "tensura:labyrinth"::equals
                );

        assertFalse(decision.allowed());
        assertEquals("tensura:spirit_protector", decision.requiredAdvancementId());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "tensura_ali_addon:goblin_patrol",
            "tensura_ali_addon:orc_disaster_trial",
            "tensura_ali_addon:otherworlder_gauntlet",
            "tensura_ali_addon:hinata_judgment",
            "tensura_ali_addon:carrion_hunt",
            "tensura_ali_addon:rimuru_challenge",
            "tensura_ali_addon:luminous_nightmare",
            "other_mod:custom_gateway"
    })
    void toggleOnAndUnmappedGatewayAllowsAccessWithNullRequirement(String gatewayId) {
        GatewayAdvancementLockManager.LockDecision decision =
                GatewayAdvancementLockManager.evaluateAccess(true, gatewayId, adv -> false);

        assertTrue(decision.allowed());
        assertNull(decision.requiredAdvancementId());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "tensura_ali_addon:colossus_forge_trial",
            "tensura_ali_addon:dwargon_trial",
            "tensura_ali_addon:elemental_sanctum",
            "tensura_ali_addon:goblin_patrol"
    })
    void toggleOffAllowsEveryGatewayEvenWithoutAdvancements(String gatewayId) {
        GatewayAdvancementLockManager.LockDecision decision =
                GatewayAdvancementLockManager.evaluateAccess(false, gatewayId, adv -> false);

        assertTrue(decision.allowed());
        assertNull(decision.requiredAdvancementId());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void nullOrBlankGatewayIdFailsOpen(String gatewayId) {
        assertTrue(GatewayAdvancementLockManager.getRequiredAdvancement(gatewayId).isEmpty());

        GatewayAdvancementLockManager.LockDecision decision =
                GatewayAdvancementLockManager.evaluateAccess(true, gatewayId, adv -> false);

        assertTrue(decision.allowed());
        assertNull(decision.requiredAdvancementId());
    }

    @Test
    void nullPredicateIsHandledSafely() {
        GatewayAdvancementLockManager.LockDecision lockedDecision =
                GatewayAdvancementLockManager.evaluateAccess(
                        true,
                        "tensura_ali_addon:colossus_forge_trial",
                        (Predicate<String>) null
                );
        assertFalse(lockedDecision.allowed());
        assertEquals("tensura:spirit_protector", lockedDecision.requiredAdvancementId());

        GatewayAdvancementLockManager.LockDecision bypassedDecision =
                GatewayAdvancementLockManager.evaluateAccess(
                        false,
                        "tensura_ali_addon:colossus_forge_trial",
                        (Predicate<String>) null
                );
        assertTrue(bypassedDecision.allowed());
        assertNull(bypassedDecision.requiredAdvancementId());
    }

    @Test
    void resourceLocationOverloadsMatchCanonicalStringBehavior() {
        ResourceLocation colossusId = ResourceLocation.fromNamespaceAndPath("tensura_ali_addon", "colossus_forge_trial");
        ResourceLocation spiritProtectorId = ResourceLocation.fromNamespaceAndPath("tensura", "spirit_protector");
        ResourceLocation unmappedId = ResourceLocation.fromNamespaceAndPath("tensura_ali_addon", "orc_disaster_trial");

        assertEquals(Optional.of(spiritProtectorId), GatewayAdvancementLockManager.getRequiredAdvancement(colossusId));
        assertEquals(Optional.empty(), GatewayAdvancementLockManager.getRequiredAdvancement(unmappedId));
        assertEquals(Optional.empty(), GatewayAdvancementLockManager.getRequiredAdvancement((ResourceLocation) null));

        GatewayAdvancementLockManager.LockDecision blocked =
                GatewayAdvancementLockManager.evaluateAccess(true, colossusId, adv -> false);
        assertFalse(blocked.allowed());
        assertEquals("tensura:spirit_protector", blocked.requiredAdvancementId());

        GatewayAdvancementLockManager.LockDecision allowed =
                GatewayAdvancementLockManager.evaluateAccess(true, colossusId, spiritProtectorId::equals);
        assertTrue(allowed.allowed());
        assertEquals("tensura:spirit_protector", allowed.requiredAdvancementId());

        GatewayAdvancementLockManager.LockDecision nullPredBlocked =
                GatewayAdvancementLockManager.evaluateAccess(true, colossusId, (Predicate<ResourceLocation>) null);
        assertFalse(nullPredBlocked.allowed());
        assertEquals("tensura:spirit_protector", nullPredBlocked.requiredAdvancementId());

        GatewayAdvancementLockManager.LockDecision nullId =
                GatewayAdvancementLockManager.evaluateAccess(true, (ResourceLocation) null, adv -> false);
        assertTrue(nullId.allowed());
        assertNull(nullId.requiredAdvancementId());

        GatewayAdvancementLockManager.LockDecision toggleOff =
                GatewayAdvancementLockManager.evaluateAccess(false, colossusId, adv -> false);
        assertTrue(toggleOff.allowed());
        assertNull(toggleOff.requiredAdvancementId());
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
}
