package com.ali.tensuraaliaddon.chimera;

import com.ali.tensuraaliaddon.item.ChimericArmamentHelper;
import com.ali.tensuraaliaddon.race.chimera.ChimeraBranch;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraFusion;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRacialActive;
import com.ali.tensuraaliaddon.race.chimera.ChimeraTrait;
import net.minecraft.world.item.ArmorItem;
import org.junit.jupiter.api.Test;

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
        assertEquals(1, data.getActiveFusions(3).size());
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
        assertEquals(2, ChimeraData.computeWeaponTier(15));
        assertEquals(3, ChimeraData.computeWeaponTier(60));
        assertEquals(4, ChimeraData.computeWeaponTier(150));
        assertEquals(5, ChimeraData.computeWeaponTier(350));

        double prev = 0.0D;
        for (int k : new int[]{1, 10, 50, 150, 500, 1000, 5000}) {
            double bonus = ChimeraData.computeWeaponDamageBonus(k, 40.0D);
            assertTrue(bonus >= prev, "Weapon damage curve must be monotonic");
            assertTrue(bonus <= 40.0D, "Weapon damage curve must respect cap");
            prev = bonus;
        }
        assertEquals(40.0D, ChimeraData.computeWeaponDamageBonus(5000, 40.0D), 1.0e-6D);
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
    void devourFuelAllowListAcceptsOnlyRawMeatMonsterDropsCrystalsMagisteelAndEssences() {
        // Accepted
        assertTrue(ChimeraData.isDevourableFuelId("minecraft", "beef"));
        assertTrue(ChimeraData.isDevourableFuelId("minecraft", "salmon"));
        assertTrue(ChimeraData.isDevourableFuelId("minecraft", "rotten_flesh"));
        assertTrue(ChimeraData.isDevourableFuelId("minecraft", "ghast_tear"));
        assertTrue(ChimeraData.isDevourableFuelId("tensura", "low_quality_magic_crystal"));
        assertTrue(ChimeraData.isDevourableFuelId("tensura", "high_magisteel_ingot"));
        assertTrue(ChimeraData.isDevourableFuelId("tensura", "raw_charybdis_meat"));
        assertTrue(ChimeraData.isDevourableFuelId("tensura_ali_addon", "adaptive_essence"));
        assertTrue(ChimeraData.isDevourableFuelId("tensura_ali_addon", "raw_magicule_crystal"));

        // Rejected (cooked food, plants/bread, blocks, tools, air/empty)
        assertFalse(ChimeraData.isDevourableFuelId("minecraft", "bread"));
        assertFalse(ChimeraData.isDevourableFuelId("minecraft", "apple"));
        assertFalse(ChimeraData.isDevourableFuelId("minecraft", "cooked_beef"));
        assertFalse(ChimeraData.isDevourableFuelId("minecraft", "golden_apple"));
        assertFalse(ChimeraData.isDevourableFuelId("minecraft", "air"));
        assertFalse(ChimeraData.isDevourableFuelId("tensura", "cooked_charybdis_meat"));
        assertFalse(ChimeraData.isDevourableFuelId("tensura", "high_quality_magic_crystal_block"));
        assertFalse(ChimeraData.isDevourableFuelId("tensura", "high_magisteel_great_sword"));
        assertFalse(ChimeraData.isDevourableFuelId("tensura_ali_addon", "adaptation_charm"));
    }

    @Test
    void symbioticArmamentScalingProgressesMonotonicallyAcrossStagesAndTiers() {
        // Living Weapon damage & attack speed progression
        double d1 = ChimericArmamentHelper.computeBladeAttackDamage(1, 0, 40.0D);
        double d3 = ChimericArmamentHelper.computeBladeAttackDamage(3, 60, 40.0D);
        double d5 = ChimericArmamentHelper.computeBladeAttackDamage(5, 1000, 40.0D);
        assertEquals(4.0D, d1, 1.0e-6D);
        assertTrue(d3 > d1 && d5 > d3);
        assertEquals(50.0D, d5, 1.0e-6D);

        assertTrue(ChimericArmamentHelper.computeBladeAttackSpeed(5, 5)
                > ChimericArmamentHelper.computeBladeAttackSpeed(1, 1));
        assertEquals(15, ChimericArmamentHelper.getNextWeaponTierKills(1));
        assertEquals(350, ChimericArmamentHelper.getNextWeaponTierKills(4));
        assertEquals(0, ChimericArmamentHelper.getNextWeaponTierKills(5));

        // Living Carapace 4-piece total armor, toughness & knockback resistance scaling
        double totalArmorLow = ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.HELMET, 1, 1)
                + ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.CHESTPLATE, 1, 1)
                + ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.LEGGINGS, 1, 1)
                + ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.BOOTS, 1, 1);
        double totalArmorHigh = ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.HELMET, 5, 5)
                + ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.CHESTPLATE, 5, 5)
                + ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.LEGGINGS, 5, 5)
                + ChimericArmamentHelper.computeCarapaceArmor(ArmorItem.Type.BOOTS, 5, 5);
        assertEquals(8.5D, totalArmorLow, 1.0e-6D);
        assertEquals(28.5D, totalArmorHigh, 1.0e-6D);
        assertEquals(0.0D, ChimericArmamentHelper.computeCarapaceToughness(1, 1), 1.0e-6D);
        assertEquals(4.0D, ChimericArmamentHelper.computeCarapaceToughness(5, 5), 1.0e-6D);
        assertEquals(0.0D, ChimericArmamentHelper.computeCarapaceKnockbackResistance(2, 2), 1.0e-6D);
        assertEquals(0.10D, ChimericArmamentHelper.computeCarapaceKnockbackResistance(5, 5), 1.0e-6D);

        // Living Excavator Claw harvest level (Stone -> Iron -> Diamond -> Netherite) and speed
        assertEquals(1, ChimericArmamentHelper.computeClawHarvestLevel(1, 1));
        assertEquals(2, ChimericArmamentHelper.computeClawHarvestLevel(2, 1));
        assertEquals(3, ChimericArmamentHelper.computeClawHarvestLevel(3, 2));
        assertEquals(4, ChimericArmamentHelper.computeClawHarvestLevel(4, 3));
        assertTrue(ChimericArmamentHelper.computeClawMiningSpeed(5, 5)
                > ChimericArmamentHelper.computeClawMiningSpeed(1, 1));
    }
}
