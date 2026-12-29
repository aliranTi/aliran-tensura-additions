package com.ali.tensuraaliaddon.chimera;

import com.ali.tensuraaliaddon.item.ChimericArmamentHelper;
import com.ali.tensuraaliaddon.race.chimera.ChimeraBranch;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraFusion;
import com.ali.tensuraaliaddon.race.chimera.ChimeraGenomeEffects;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRacialActive;
import com.ali.tensuraaliaddon.race.chimera.ChimeraTrait;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.world.item.ArmorItem;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ChimeraLogicTest {

    @Test
    void passiveRegenProgressionMatchesZeroToGodDesign() {
        assertEquals(0.0D, ChimeraData.getPassiveRegenFactorForStage(1), 1.0e-6D);
        assertEquals(0.0D, ChimeraData.getPassiveRegenFactorForStage(2), 1.0e-6D);
        assertEquals(0.0D, ChimeraData.getPassiveRegenFactorForStage(3), 1.0e-6D);
        assertEquals(0.5D, ChimeraData.getPassiveRegenFactorForStage(4), 1.0e-6D);
        assertEquals(1.0D, ChimeraData.getPassiveRegenFactorForStage(5), 1.0e-6D);
    }

    @Test
    void absorptionProgressUnlocksTraitAndRespectsMobilityToggle() {
        ChimeraData data = new ChimeraData();
        assertFalse(data.isTraitUnlocked(ChimeraTrait.AQUATIC));
        assertFalse(data.isMobilityTraitActive(ChimeraTrait.AQUATIC));

        int req = ChimeraTrait.AQUATIC.getRequiredAbsorptions();
        for (int i = 0; i < req - 1; i++) {
            assertFalse(data.addAbsorptionProgress(ChimeraTrait.AQUATIC, 1));
        }
        assertTrue(data.addAbsorptionProgress(ChimeraTrait.AQUATIC, 1));
        assertTrue(data.isTraitUnlocked(ChimeraTrait.AQUATIC));
        assertTrue(data.isMobilityTraitActive(ChimeraTrait.AQUATIC));

        // Toggle OFF -> ON
        assertFalse(data.toggleMobilityTrait(ChimeraTrait.AQUATIC));
        assertFalse(data.isMobilityTraitActive(ChimeraTrait.AQUATIC));
        assertTrue(data.toggleMobilityTrait(ChimeraTrait.AQUATIC));
        assertTrue(data.isMobilityTraitActive(ChimeraTrait.AQUATIC));
    }

    @Test
    void genomeSlotsEnforceStageCapAndClampOnDowngrade() {
        ChimeraData data = new ChimeraData();
        data.unlockTraitDirectly(ChimeraTrait.TITAN_CARAPACE);
        data.unlockTraitDirectly(ChimeraTrait.VENOMOUS_FANGS);
        data.unlockTraitDirectly(ChimeraTrait.ARCANE_CORE);

        // Stage 1 allows only 1 Genome slot
        assertTrue(data.toggleGenomeTrait(ChimeraTrait.TITAN_CARAPACE, 1));
        assertFalse(data.toggleGenomeTrait(ChimeraTrait.VENOMOUS_FANGS, 1));
        assertEquals(1, data.getEquippedGenomeTraitsView().size());

        // Stage 3 allows up to 3 Genome slots
        assertTrue(data.toggleGenomeTrait(ChimeraTrait.VENOMOUS_FANGS, 3));
        assertTrue(data.toggleGenomeTrait(ChimeraTrait.ARCANE_CORE, 3));
        assertEquals(3, data.getEquippedGenomeTraitsView().size());

        // Clamping back to Stage 2 trims down to 2 slots
        data.clampEquippedSlots(2);
        assertEquals(2, data.getEquippedGenomeTraitsView().size());
    }

    @Test
    void fusionsResolveAutomaticallyWithinStageLimit() {
        ChimeraData data = new ChimeraData();
        data.unlockTraitDirectly(ChimeraTrait.UMBRAL_ECHO);
        data.unlockTraitDirectly(ChimeraTrait.ASTRAL_ECHO);
        data.unlockTraitDirectly(ChimeraTrait.ADAPTIVE_ECHO);
        data.unlockTraitDirectly(ChimeraTrait.VAMPIRIC_HUNGER);

        data.toggleGenomeTrait(ChimeraTrait.UMBRAL_ECHO, 5);
        data.toggleGenomeTrait(ChimeraTrait.ASTRAL_ECHO, 5);
        data.toggleGenomeTrait(ChimeraTrait.ADAPTIVE_ECHO, 5);
        data.toggleGenomeTrait(ChimeraTrait.VAMPIRIC_HUNGER, 5);

        assertTrue(data.getActiveFusions(1).isEmpty());
        assertEquals(1, data.getActiveFusions(2).size());
        assertEquals(2, data.getActiveFusions(3).size());
        List<ChimeraFusion> stage4Fusions = data.getActiveFusions(4);
        assertEquals(2, stage4Fusions.size());
        assertTrue(stage4Fusions.contains(ChimeraFusion.ECLIPSE_RESONANCE));
        assertTrue(stage4Fusions.contains(ChimeraFusion.PREDATORY_EVOLUTION));
    }

    @Test
    void racialActiveSelectionRequiresUnlockExceptDefault() {
        ChimeraData data = new ChimeraData();
        assertEquals(ChimeraRacialActive.PREDATORY_LUNGE, data.getSelectedRacialActive());
        assertFalse(data.selectRacialActive(ChimeraRacialActive.ABYSSAL_SURGE));

        data.unlockTraitDirectly(ChimeraTrait.AQUATIC);
        assertTrue(data.selectRacialActive(ChimeraRacialActive.ABYSSAL_SURGE));
        assertEquals(ChimeraRacialActive.ABYSSAL_SURGE, data.getSelectedRacialActive());
    }

    @Test
    void weaponKillScalingIsMonotonicBoundedAndAdvancingTiers() {
        assertEquals(1, ChimeraData.computeWeaponTier(0));
        assertEquals(1, ChimeraData.computeWeaponTier(49));
        assertEquals(2, ChimeraData.computeWeaponTier(50));
        assertEquals(3, ChimeraData.computeWeaponTier(200));
        assertEquals(4, ChimeraData.computeWeaponTier(500));
        assertEquals(5, ChimeraData.computeWeaponTier(1200));

        // Effective tier is capped by current Chimera evolution stage while kills keep accumulating
        assertEquals(1, ChimeraData.computeEffectiveWeaponTier(1, 500));
        assertEquals(2, ChimeraData.computeEffectiveWeaponTier(2, 500));
        assertEquals(3, ChimeraData.computeEffectiveWeaponTier(3, 500));
        assertEquals(4, ChimeraData.computeEffectiveWeaponTier(4, 1500));
        assertEquals(5, ChimeraData.computeEffectiveWeaponTier(5, 1500));

        double prev = 0.0D;
        for (int k : new int[]{1, 25, 100, 350, 800, 1600, 5000}) {
            double bonus = ChimeraData.computeWeaponDamageBonus(k, 32.0D);
            assertTrue(bonus >= prev, "Weapon damage curve must be monotonic");
            assertTrue(bonus <= 32.0D, "Weapon damage curve must respect cap");
            prev = bonus;
        }
        assertEquals(32.0D, ChimeraData.computeWeaponDamageBonus(5000, 32.0D), 1.0e-6D);
    }

    @Test
    void entityPathClassifierMatchesExpectedTraits() {
        Set<ChimeraTrait> dolphin = ChimeraTrait.classifyByPath("dolphin");
        assertTrue(dolphin.contains(ChimeraTrait.AQUATIC));

        Set<ChimeraTrait> phantom = ChimeraTrait.classifyByPath("phantom");
        assertTrue(phantom.contains(ChimeraTrait.WINGED));
        assertTrue(phantom.contains(ChimeraTrait.NOCTURNAL));

        Set<ChimeraTrait> colossus = ChimeraTrait.classifyByPath("elemental_colossus");
        assertTrue(colossus.contains(ChimeraTrait.TITAN_CARAPACE));
        assertTrue(colossus.contains(ChimeraTrait.ARCANE_CORE));
        assertTrue(colossus.contains(ChimeraTrait.DRAGONIC_MIGHT));

        assertEquals(ChimeraBranch.FERAL, ChimeraBranch.fromId("feral"));
        assertEquals(ChimeraBranch.NONE, ChimeraBranch.fromId("unknown"));
    }

    @Test
    void dataDrivenDevourItemTagsAreValidCompleteAndExcludeNonMonsterFood() throws IOException {
        Path tagsDir = Path.of("src/main/resources/data/tensura_ali_addon/tags/item");
        List<String> expectedTags = List.of(
                "chimera_devourable.json",
                "chimera_devour_raw_meat.json",
                "chimera_devour_monster_drops.json",
                "chimera_devour_magic_fuel.json",
                "chimera_devour_gateway_essences.json",
                "chimera_echo_adaptive.json",
                "chimera_echo_magisteel.json",
                "chimera_echo_umbral.json",
                "chimera_echo_astral.json"
        );

        Set<String> allReferencedIds = new HashSet<>();
        for (String file : expectedTags) {
            Path p = tagsDir.resolve(file);
            assertTrue(Files.exists(p), () -> "Missing data-driven Devour tag: " + file);
            JsonObject obj = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonArray values = obj.getAsJsonArray("values");
            assertNotNull(values, () -> "Missing values array in " + file);
            assertFalse(values.isEmpty(), () -> "Empty values array in " + file);
            for (JsonElement elem : values) {
                String id = elem.isJsonPrimitive() ? elem.getAsString() : elem.getAsJsonObject().get("id").getAsString();
                allReferencedIds.add(id);
            }
        }

        // Key data-driven common & Tensura tags are included
        assertTrue(allReferencedIds.contains("#c:foods/raw_meat"));
        assertTrue(allReferencedIds.contains("#c:foods/raw_fish"));
        assertTrue(allReferencedIds.contains("#tensura:raw_monster_consumables"));
        assertTrue(allReferencedIds.contains("#tensura:monster_leathers"));
        assertTrue(allReferencedIds.contains("#tensura:evolution_essences"));
        assertTrue(allReferencedIds.contains("#tensura:elemental_cores"));
        assertTrue(allReferencedIds.contains("tensura_ali_addon:adaptive_essence"));
        assertTrue(allReferencedIds.contains("tensura_ali_addon:artifice_core"));
        assertTrue(allReferencedIds.contains("tensura_ali_addon:umbral_shard"));
        assertTrue(allReferencedIds.contains("tensura_ali_addon:raw_magicule_crystal"));

        // Cooked food / bread / apples must NOT be present in any Chimera Devour tag
        assertFalse(allReferencedIds.contains("minecraft:bread"));
        assertFalse(allReferencedIds.contains("minecraft:cooked_beef"));
        assertFalse(allReferencedIds.contains("minecraft:golden_apple"));
        assertFalse(allReferencedIds.contains("minecraft:apple"));
    }

    @Test
    void symbioticArmamentScalingProgressesMonotonicallyAcrossStagesAndTiers() {
        // Living Blade damage & attack speed progression (contained cap 32.0 -> 42.0 total bonus at Stage 5)
        double d1 = ChimericArmamentHelper.computeBladeAttackDamage(1, 0, 32.0D);
        double d3 = ChimericArmamentHelper.computeBladeAttackDamage(3, 250, 32.0D);
        double d5 = ChimericArmamentHelper.computeBladeAttackDamage(5, 2000, 32.0D);
        assertEquals(4.0D, d1, 1.0e-6D);
        assertTrue(d3 > d1 && d5 > d3);
        assertEquals(42.0D, d5, 1.0e-6D);

        assertTrue(ChimericArmamentHelper.computeBladeAttackSpeed(5, 5)
                > ChimericArmamentHelper.computeBladeAttackSpeed(1, 1));
        assertEquals(50, ChimericArmamentHelper.getNextWeaponTierKills(1));
        assertEquals(200, ChimericArmamentHelper.getNextWeaponTierKills(2));
        assertEquals(500, ChimericArmamentHelper.getNextWeaponTierKills(3));
        assertEquals(1200, ChimericArmamentHelper.getNextWeaponTierKills(4));
        assertEquals(0, ChimericArmamentHelper.getNextWeaponTierKills(5));

        // Living Carapace 4-piece total armor (6.5 -> 22.0), toughness (0.0 -> 10.0) & knockback resistance (0 -> 0.25)
        double totalArmorLow = ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.HELMET, 1, 1)
                + ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.CHESTPLATE, 1, 1)
                + ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.LEGGINGS, 1, 1)
                + ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.BOOTS, 1, 1);
        double totalArmorHigh = ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.HELMET, 5, 5)
                + ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.CHESTPLATE, 5, 5)
                + ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.LEGGINGS, 5, 5)
                + ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.BOOTS, 5, 5);
        assertEquals(6.5D, totalArmorLow, 1.0e-6D);
        assertEquals(22.0D, totalArmorHigh, 1.0e-6D);

        double totalToughLow = ChimericArmamentHelper.computeCarapaceToughness(ArmorItem.Type.HELMET, 1, 1)
                + ChimericArmamentHelper.computeCarapaceToughness(ArmorItem.Type.CHESTPLATE, 1, 1)
                + ChimericArmamentHelper.computeCarapaceToughness(ArmorItem.Type.LEGGINGS, 1, 1)
                + ChimericArmamentHelper.computeCarapaceToughness(ArmorItem.Type.BOOTS, 1, 1);
        double totalToughHigh = ChimericArmamentHelper.computeCarapaceToughness(ArmorItem.Type.HELMET, 5, 5)
                + ChimericArmamentHelper.computeCarapaceToughness(ArmorItem.Type.CHESTPLATE, 5, 5)
                + ChimericArmamentHelper.computeCarapaceToughness(ArmorItem.Type.LEGGINGS, 5, 5)
                + ChimericArmamentHelper.computeCarapaceToughness(ArmorItem.Type.BOOTS, 5, 5);
        assertEquals(0.0D, totalToughLow, 1.0e-6D);
        assertEquals(10.0D, totalToughHigh, 1.0e-6D);

        assertEquals(0.0D, ChimericArmamentHelper.computeCarapaceKnockbackResistance(ArmorItem.Type.CHESTPLATE, 2, 2), 1.0e-6D);
        double totalKbHigh = ChimericArmamentHelper.computeCarapaceKnockbackResistance(ArmorItem.Type.HELMET, 5, 5)
                + ChimericArmamentHelper.computeCarapaceKnockbackResistance(ArmorItem.Type.CHESTPLATE, 5, 5)
                + ChimericArmamentHelper.computeCarapaceKnockbackResistance(ArmorItem.Type.LEGGINGS, 5, 5)
                + ChimericArmamentHelper.computeCarapaceKnockbackResistance(ArmorItem.Type.BOOTS, 5, 5);
        assertEquals(0.25D, totalKbHigh, 1.0e-6D);

        // Living Excavator Claw harvest level strictly bound to Stage (1=Stone -> 4=Netherite)
        assertEquals(1, ChimericArmamentHelper.computeClawHarvestLevel(1));
        assertEquals(2, ChimericArmamentHelper.computeClawHarvestLevel(2));
        assertEquals(3, ChimericArmamentHelper.computeClawHarvestLevel(3));
        assertEquals(4, ChimericArmamentHelper.computeClawHarvestLevel(4));
        assertEquals(4, ChimericArmamentHelper.computeClawHarvestLevel(5));
        assertTrue(ChimericArmamentHelper.computeClawMiningSpeed(5, 5)
                > ChimericArmamentHelper.computeClawMiningSpeed(1, 1));
    }

    @Test
    void diversifiedTensuraArmamentAttributesScaleMonotonically() {
        // Living Blade: reach, dodge negate, physical resistance degradation
        assertEquals(0.0D, ChimericArmamentHelper.computeBladeEntityReach(1), 1.0e-6D);
        assertEquals(1.20D, ChimericArmamentHelper.computeBladeEntityReach(5), 1.0e-6D);
        assertEquals(5.0D, ChimericArmamentHelper.computeBladeDodgeNegate(1), 1.0e-6D);
        assertEquals(25.0D, ChimericArmamentHelper.computeBladeDodgeNegate(5), 1.0e-6D);
        assertEquals(0.0D, ChimericArmamentHelper.computeBladePhysicalResistDegradation(2), 1.0e-6D);
        assertEquals(0.5D, ChimericArmamentHelper.computeBladePhysicalResistDegradation(3), 1.0e-6D);
        assertEquals(1.5D, ChimericArmamentHelper.computeBladePhysicalResistDegradation(5), 1.0e-6D);

        // Living Carapace piece-specific Tensura attributes
        assertEquals(20.0D, ChimericArmamentHelper.computeCarapaceHelmetShp(1, 1), 1.0e-6D);
        assertEquals(120.0D, ChimericArmamentHelper.computeCarapaceHelmetShp(5, 5), 1.0e-6D);
        assertEquals(1.0D, ChimericArmamentHelper.computeCarapaceHelmetMagicBarrier(1, 1), 1.0e-6D);
        assertEquals(5.0D, ChimericArmamentHelper.computeCarapaceHelmetMagicBarrier(5, 5), 1.0e-6D);
        assertEquals(1.5D, ChimericArmamentHelper.computeCarapaceChestPhysicalBarrier(1, 1), 1.0e-6D);
        assertEquals(7.0D, ChimericArmamentHelper.computeCarapaceChestPhysicalBarrier(5, 5), 1.0e-6D);
        assertEquals(0.03D, ChimericArmamentHelper.computeCarapaceLegsAuraBonus(1, 1), 1.0e-6D);
        assertEquals(0.12D, ChimericArmamentHelper.computeCarapaceLegsAuraBonus(5, 5), 1.0e-6D);
        assertEquals(0.02D, ChimericArmamentHelper.computeCarapaceLegsSpeedBonus(1, 1), 1.0e-6D);
        assertEquals(0.08D, ChimericArmamentHelper.computeCarapaceLegsSpeedBonus(5, 5), 1.0e-6D);
        assertEquals(2.0D, ChimericArmamentHelper.computeCarapaceBootsMeleeDodge(1, 1), 1.0e-6D);
        assertEquals(8.0D, ChimericArmamentHelper.computeCarapaceBootsMeleeDodge(5, 5), 1.0e-6D);
        assertEquals(1.5D, ChimericArmamentHelper.computeCarapaceBootsSafeFall(1, 1), 1.0e-6D);
        assertEquals(5.0D, ChimericArmamentHelper.computeCarapaceBootsSafeFall(5, 5), 1.0e-6D);

        // Excavator Claw extra block reach
        assertEquals(0.5D, ChimericArmamentHelper.computeClawBlockReach(1, 1), 1.0e-6D);
        assertEquals(2.0D, ChimericArmamentHelper.computeClawBlockReach(5, 5), 1.0e-6D);
    }

    @Test
    void shiftingFleshProportionalMpCostMasteryDiscountAndAntiExploitRefund() {
        // 35% of 1000 Max MP = 350; mastered (-25%) = 263
        assertEquals(350.0D, ChimericArmamentHelper.computeManifestMpCost(1000.0D, 0.35D, 80.0D, false, 0.25D), 1.0e-6D);
        assertEquals(263.0D, ChimericArmamentHelper.computeManifestMpCost(1000.0D, 0.35D, 80.0D, true, 0.25D), 1.0e-6D);

        // Floor respected when Max MP is very low
        assertEquals(80.0D, ChimericArmamentHelper.computeManifestMpCost(100.0D, 0.35D, 80.0D, false, 0.25D), 1.0e-6D);

        // 15% per carapace piece = 1500 on 10,000 Max MP (60% full set = 6000)
        assertEquals(1500.0D, ChimericArmamentHelper.computeManifestMpCost(10000.0D, 0.15D, 40.0D, false, 0.25D), 1.0e-6D);

        // 50% refund on manual retract, bounded by min(paidMp, currentManifestCost) to prevent Max MP inflation exploits
        assertEquals(175.0D, ChimericArmamentHelper.computeRetractRefund(350.0D, 350.0D, 0.50D), 1.0e-6D);
        assertEquals(175.0D, ChimericArmamentHelper.computeRetractRefund(350.0D, 5000.0D, 0.50D), 1.0e-6D);
        assertEquals(100.0D, ChimericArmamentHelper.computeRetractRefund(350.0D, 200.0D, 0.50D), 1.0e-6D);

        // Stage-capped effective kills cap Living Blade kill damage until the Chimera evolves
        assertEquals(50, ChimeraData.computeEffectiveKills(1, 367));
        assertEquals(200, ChimeraData.computeEffectiveKills(2, 367));
        assertEquals(367, ChimeraData.computeEffectiveKills(3, 367));
        assertEquals(
                ChimericArmamentHelper.computeBladeAttackDamage(2, 200, 32.0D),
                ChimericArmamentHelper.computeBladeAttackDamage(2, 1000, 32.0D),
                1.0e-6D
        );
        assertTrue(ChimericArmamentHelper.computeBladeAttackDamage(3, 500, 32.0D)
                > ChimericArmamentHelper.computeBladeAttackDamage(2, 500, 32.0D));

        // Native Tensura Item EP & real durability linked to Magicules spent
        assertEquals(80.0D, ChimericArmamentHelper.computeItemEpFromSpentMp(0.0D), 1.0e-6D);
        assertEquals(26250.0D, ChimericArmamentHelper.computeItemEpFromSpentMp(26250.0D), 1.0e-6D);
        int durLow = ChimericArmamentHelper.computeSymbioticMaxDurability(false, 1, 1, 175.0D);
        int durMid = ChimericArmamentHelper.computeSymbioticMaxDurability(false, 3, 3, 25000.0D);
        int durHigh = ChimericArmamentHelper.computeSymbioticMaxDurability(false, 5, 5, 420000.0D);
        assertTrue(durLow >= 220 && durMid > durLow && durHigh > durMid && durHigh <= 4000);

        // Remaining durability fraction scales manual retract refund linearly
        assertEquals(1.0D, ChimericArmamentHelper.computeRemainingDurabilityFraction(0, 500), 1.0e-6D);
        assertEquals(0.5D, ChimericArmamentHelper.computeRemainingDurabilityFraction(250, 500), 1.0e-6D);
        assertEquals(0.0D, ChimericArmamentHelper.computeRemainingDurabilityFraction(500, 500), 1.0e-6D);
    }

    @Test
    void sharedGenomeFusionDiscountStacksAndAutoTrimsOnHubUnequip() {
        ChimeraData data = new ChimeraData();
        for (ChimeraTrait trait : ChimeraTrait.values()) {
            data.unlockTraitDirectly(trait);
        }

        // Stage 3 has 3 slots and max 2 fusions:
        // Equipping Umbral + Astral + Venomous activates Eclipse + Abyssal Stalker sharing Umbral (-1 slot -> 2/3 used!)
        assertTrue(data.toggleGenomeTrait(ChimeraTrait.UMBRAL_ECHO, 3));
        assertTrue(data.toggleGenomeTrait(ChimeraTrait.ASTRAL_ECHO, 3));
        assertTrue(data.toggleGenomeTrait(ChimeraTrait.VENOMOUS_FANGS, 3));
        assertEquals(1, data.getSharedGenomeSlotDiscount(3));
        assertEquals(2, data.getEffectiveSlotUsage(3));

        // Because effective usage is 2/3, a 4th trait fits into Stage 3's 3 slots!
        assertTrue(data.toggleGenomeTrait(ChimeraTrait.TITAN_CARAPACE, 3));
        assertEquals(4, data.getEquippedGenomeTraitsView().size());
        assertEquals(3, data.getEffectiveSlotUsage(3));

        // Attempting a 5th unrelated trait is rejected (would use 4/3 slots)
        assertFalse(data.toggleGenomeTrait(ChimeraTrait.DRAGONIC_MIGHT, 3));

        // Unequipping the shared hub (UMBRAL_ECHO) breaks the -1 discount (leaving 3 traits -> 3/3 fits, 0 trimmed)
        assertTrue(data.toggleGenomeTrait(ChimeraTrait.UMBRAL_ECHO, 3));
        assertTrue(data.clampEquippedSlots(3).isEmpty());
        assertEquals(3, data.getEquippedGenomeTraitsView().size());

        // Stage 5 (5 slots, 4 max fusions): verify stacking -2 discount with 2 distinct shared hubs
        // (Umbral shared by Eclipse + Abyssal Stalker, AND Adaptive shared by Predatory Evolution + Fluid Nullifier)
        ChimeraData stage5 = new ChimeraData();
        for (ChimeraTrait trait : ChimeraTrait.values()) {
            stage5.unlockTraitDirectly(trait);
        }
        assertTrue(stage5.toggleGenomeTrait(ChimeraTrait.UMBRAL_ECHO, 5));
        assertTrue(stage5.toggleGenomeTrait(ChimeraTrait.ASTRAL_ECHO, 5));
        assertTrue(stage5.toggleGenomeTrait(ChimeraTrait.VENOMOUS_FANGS, 5));
        assertTrue(stage5.toggleGenomeTrait(ChimeraTrait.ADAPTIVE_ECHO, 5));
        assertTrue(stage5.toggleGenomeTrait(ChimeraTrait.VAMPIRIC_HUNGER, 5));
        assertTrue(stage5.toggleGenomeTrait(ChimeraTrait.SLIME_ELASTICITY, 5)); // 6 traits, -2 discount = 4/5 slots
        assertEquals(2, stage5.getSharedGenomeSlotDiscount(5));
        assertEquals(4, stage5.getEffectiveSlotUsage(5));

        // 7th trait fits into the remaining 5th slot (7 - 2 = 5/5)!
        assertTrue(stage5.toggleGenomeTrait(ChimeraTrait.ARCANE_CORE, 5));
        assertEquals(7, stage5.getEquippedGenomeTraitsView().size());
        assertEquals(5, stage5.getEffectiveSlotUsage(5));

        // Unequipping a shared hub (UMBRAL_ECHO) drops discount from -2 to -1 -> 6 traits - 1 = 5/5 (0 trimmed),
        // then unequipping ADAPTIVE_ECHO drops discount from -1 to 0 -> 5 traits = 5/5;
        // downgrading to Stage 4 (4 slots) auto-trims trailing excess cleanly
        assertTrue(stage5.toggleGenomeTrait(ChimeraTrait.UMBRAL_ECHO, 5));
        assertEquals(1, stage5.getSharedGenomeSlotDiscount(5));
        assertTrue(stage5.clampEquippedSlots(5).isEmpty());

        List<String> trimmed = stage5.clampEquippedSlots(4); // 6 traits, 2 maxFusions at Stage 4 -> 1 hub (Adaptive) -> 5 > 4 -> trims 1
        assertEquals(1, trimmed.size());
        assertEquals(ChimeraTrait.ARCANE_CORE.getId(), trimmed.get(0));
        assertEquals(4, stage5.getEffectiveSlotUsage(4));
    }

    @Test
    void genomeSwapCombatLockEnforcesConfiguredOutOfCombatWindow() {
        // 10s lock = 200 ticks
        assertTrue(ChimeraData.isGenomeSwapLocked(1000L, 1000L, 10));
        assertTrue(ChimeraData.isGenomeSwapLocked(1199L, 1000L, 10));
        assertFalse(ChimeraData.isGenomeSwapLocked(1200L, 1000L, 10));
        assertFalse(ChimeraData.isGenomeSwapLocked(1500L, 1000L, 10));

        // Disabled lock (0 seconds) or never in combat (< 0)
        assertFalse(ChimeraData.isGenomeSwapLocked(1005L, 1000L, 0));
        assertFalse(ChimeraData.isGenomeSwapLocked(1005L, -1L, 10));
    }

    @Test
    void fusionDiscoveryRevealsAfterUnlockingAtLeastOneComponent() {
        ChimeraFusion eclipse = ChimeraFusion.ECLIPSE_RESONANCE; // UMBRAL_ECHO + ASTRAL_ECHO
        assertFalse(eclipse.isDiscovered(Set.of()));
        assertFalse(eclipse.isDiscovered(Set.of(ChimeraTrait.TITAN_CARAPACE.getId())));

        // Unlocking 1 of the 2 component traits discovers the Fusion (replaces ??? in GUI)
        assertTrue(eclipse.isDiscovered(Set.of(ChimeraTrait.UMBRAL_ECHO.getId())));
        assertTrue(eclipse.isDiscovered(Set.of(ChimeraTrait.ASTRAL_ECHO.getId())));
        assertTrue(eclipse.isDiscovered(Set.of(ChimeraTrait.UMBRAL_ECHO.getId(), ChimeraTrait.ASTRAL_ECHO.getId())));
    }

    @Test
    void genomeEffectsAndFusionsScaleWithStageEpAndSurgeOverclock() {
        assertEquals(1.0D, ChimeraGenomeEffects.overclockMultiplier(false), 1.0e-6D);
        assertEquals(1.25D, ChimeraGenomeEffects.overclockMultiplier(true), 1.0e-6D);

        // Titan Carapace armor scaling + 25% Surge overclock
        assertEquals(4.0D, ChimeraGenomeEffects.computeTitanArmor(1, false), 1.0e-6D);
        assertEquals(12.0D, ChimeraGenomeEffects.computeTitanArmor(5, false), 1.0e-6D);
        assertEquals(15.0D, ChimeraGenomeEffects.computeTitanArmor(5, true), 1.0e-6D);

        // Dragonic Might & Arcane Core scaling
        assertTrue(ChimeraGenomeEffects.computeDragonAttackBonus(5, false)
                > ChimeraGenomeEffects.computeDragonAttackBonus(1, false));
        assertEquals(ChimeraGenomeEffects.computeDragonAttackBonus(3, false) * 1.25D,
                ChimeraGenomeEffects.computeDragonAttackBonus(3, true), 1.0e-6D);

        assertEquals(0.25D, ChimeraGenomeEffects.computeArcaneMagiculeBonus(1, false), 1.0e-6D);
        assertEquals(0.45D, ChimeraGenomeEffects.computeArcaneMagiculeBonus(5, false), 1.0e-6D);

        // Living Fortress flat reduction
        assertEquals(2.5D, ChimeraGenomeEffects.computeLivingFortressFlatReduction(1, false), 1.0e-6D);
        assertEquals(4.5D, ChimeraGenomeEffects.computeLivingFortressFlatReduction(5, false), 1.0e-6D);
        assertEquals(4.5D * 1.25D, ChimeraGenomeEffects.computeLivingFortressFlatReduction(5, true), 1.0e-6D);

        // Calamity Sovereign hybrid spiritual ratio scales monotonically with EP and caps cleanly
        double lowEp = ChimeraGenomeEffects.computeCalamitySovereignBonusRatio(1_000.0D, false);
        double midEp = ChimeraGenomeEffects.computeCalamitySovereignBonusRatio(250_000.0D, false);
        double highEp = ChimeraGenomeEffects.computeCalamitySovereignBonusRatio(5_000_000.0D, false);
        assertEquals(0.12D, lowEp, 1.0e-6D);
        assertTrue(midEp > lowEp && highEp >= midEp);
        assertEquals(0.25D, highEp, 1.0e-6D);
        assertEquals(0.25D * 1.25D, ChimeraGenomeEffects.computeCalamitySovereignBonusRatio(5_000_000.0D, true), 1.0e-6D);

        // Fluid Nullifier halves debuff durations down to a 20-tick floor
        assertEquals(15, ChimeraGenomeEffects.computeFluidNullifierDuration(15));
        assertEquals(20, ChimeraGenomeEffects.computeFluidNullifierDuration(30));
        assertEquals(100, ChimeraGenomeEffects.computeFluidNullifierDuration(200));
    }
}
