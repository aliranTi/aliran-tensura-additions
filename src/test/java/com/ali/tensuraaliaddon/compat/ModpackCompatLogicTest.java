package com.ali.tensuraaliaddon.compat;

import com.ali.tensuraaliaddon.client.AdapterWheelClientState;
import com.ali.tensuraaliaddon.client.AstralHaloClientState;
import com.ali.tensuraaliaddon.client.ConstructCoreClientState;
import com.ali.tensuraaliaddon.client.HudStatusClientState;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.gateway.GatewayAdvancementLockManager;
import com.ali.tensuraaliaddon.gateway.GatewayCompletionTracker;
import com.ali.tensuraaliaddon.race.ReincarnationRaceInjector;
import com.ali.tensuraaliaddon.race.shadowborn.ShadowbornDodgeMath;
import com.ali.tensuraaliaddon.relic.RelicBitmasks;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModpackCompatLogicTest {

    @Test
    void shadowbornDodgeUsesTensuraPercentScaleAndRespectsSunlightAndCap() {
        // Base racial stages (0..100 scale)
        assertEquals(0.0D, ShadowbornDodgeMath.computeDodgeBonusPercent(0, false, false, 0), 1e-6);
        assertEquals(8.0D, ShadowbornDodgeMath.computeDodgeBonusPercent(1, false, false, 0), 1e-6);
        assertEquals(12.0D, ShadowbornDodgeMath.computeDodgeBonusPercent(2, false, false, 0), 1e-6);
        assertEquals(16.0D, ShadowbornDodgeMath.computeDodgeBonusPercent(3, false, false, 0), 1e-6);
        assertEquals(22.0D, ShadowbornDodgeMath.computeDodgeBonusPercent(4, false, false, 0), 1e-6);

        // Direct sunlight halves racial dodge at Stages 1-3, but Stage 4 is immune
        assertEquals(4.0D, ShadowbornDodgeMath.computeDodgeBonusPercent(1, true, false, 0), 1e-6);
        assertEquals(6.0D, ShadowbornDodgeMath.computeDodgeBonusPercent(2, true, false, 0), 1e-6);
        assertEquals(8.0D, ShadowbornDodgeMath.computeDodgeBonusPercent(3, true, false, 0), 1e-6);
        assertEquals(22.0D, ShadowbornDodgeMath.computeDodgeBonusPercent(4, true, false, 0), 1e-6);

        // Umbral Domain negates sunlight halving and adds domain bonus (Stage 4 + Domain 4 = 22 + 24 = 46%)
        assertEquals(18.0D, ShadowbornDodgeMath.computeDodgeBonusPercent(1, true, true, 1), 1e-6);
        assertEquals(46.0D, ShadowbornDodgeMath.computeDodgeBonusPercent(4, true, true, 4), 1e-6);
        assertTrue(ShadowbornDodgeMath.computeDodgeBonusPercent(4, false, true, 4) <= 65.0D);
    }

    @Test
    void gatewayNativeEventPathExtractionFiltersForeignNamespaces() {
        assertEquals("goblin_patrol", GatewayCompletionTracker.extractAddonGatewayPath(
                ResourceLocation.fromNamespaceAndPath("tensura_ali_addon", "goblin_patrol")));
        assertEquals("hinata_judgment", GatewayCompletionTracker.extractAddonGatewayPath(
                ResourceLocation.fromNamespaceAndPath("tensura_ali_addon", "hinata_judgment")));

        assertNull(GatewayCompletionTracker.extractAddonGatewayPath(
                ResourceLocation.fromNamespaceAndPath("gateways", "basic/zombie")));
        assertNull(GatewayCompletionTracker.extractAddonGatewayPath(
                ResourceLocation.fromNamespaceAndPath("tensura_ali_addon", "")));
        assertNull(GatewayCompletionTracker.extractAddonGatewayPath(null));
    }

    @Test
    void reincarnationRaceInjectorAppendsUniquelyWithoutMutatingOriginal() {
        List<String> created = ReincarnationRaceInjector.appendUnique(null, "tensura_ali_addon:shadowkin");
        assertEquals(List.of("tensura_ali_addon:shadowkin"), created);

        List<String> unchanged = ReincarnationRaceInjector.appendUnique(created, "tensura_ali_addon:shadowkin");
        assertEquals(1, unchanged.size());

        List<String> appended = ReincarnationRaceInjector.appendUnique(created, "tensura_ali_addon:astral_kin");
        assertEquals(List.of("tensura_ali_addon:shadowkin", "tensura_ali_addon:astral_kin"), appended);
    }

    @Test
    void clientCachesClearAndRemoveCleanly() {
        assertEquals(0, RelicBitmasks.MASK_BASIC & RelicBitmasks.MASK_INTERMEDIATE);
        assertEquals(0, RelicBitmasks.MASK_INTERMEDIATE & RelicBitmasks.MASK_ADVANCED);

        AdapterWheelClientState.handlePayload(42, 1, false, 3);
        assertEquals(3, AdapterWheelClientState.getSyncedTier(42));
        AdapterWheelClientState.remove(42);
        assertEquals(-1, AdapterWheelClientState.getSyncedTier(42));

        ConstructCoreClientState.handlePayload(43, 2, true);
        assertEquals(2, ConstructCoreClientState.getSyncedStage(43));
        ConstructCoreClientState.remove(43);
        assertEquals(-1, ConstructCoreClientState.getSyncedStage(43));

        AstralHaloClientState.handlePayload(44, 4, true);
        assertEquals(4, AstralHaloClientState.getSyncedStage(44));
        AstralHaloClientState.clear();
        assertEquals(-1, AstralHaloClientState.getSyncedStage(44));
    }

    @Test
    void trackedGatewayAdvancementsFilterUnrelatedVanillaRecipes() {
        assertTrue(GatewayAdvancementLockManager.isTrackedAdvancement(
                ResourceLocation.fromNamespaceAndPath("tensura", "spirit_protector")));
        assertFalse(GatewayAdvancementLockManager.isTrackedAdvancement(
                ResourceLocation.fromNamespaceAndPath("minecraft", "recipes/tools/wooden_pickaxe")));
        assertFalse(GatewayAdvancementLockManager.isTrackedAdvancement(null));
    }

    @Test
    void modpackCompatibilityConfigDefaultsAreSafe() {
        assertNotNull(AliAddonConfig.INJECT_CUSTOM_RACES_INTO_REINCARNATION);
        assertTrue(AliAddonConfig.INJECT_CUSTOM_RACES_INTO_REINCARNATION.getDefault());

        assertNotNull(AliAddonConfig.CONSTRUCT_ALLOW_FOOD_BUFFS);
        assertFalse(AliAddonConfig.CONSTRUCT_ALLOW_FOOD_BUFFS.getDefault());

        assertNotNull(AliAddonConfig.SHADOWBORN_NIGHT_VISION_ENABLED);
        assertTrue(AliAddonConfig.SHADOWBORN_NIGHT_VISION_ENABLED.getDefault());

        assertNotNull(AliAddonConfig.GATEWAY_SCALING_USE_BASE_OPERATION);
        assertFalse(AliAddonConfig.GATEWAY_SCALING_USE_BASE_OPERATION.getDefault());

        assertNotNull(AliAddonConfig.HUD_OVERLAY_ENABLED);
        assertTrue(AliAddonConfig.HUD_OVERLAY_ENABLED.getDefault());
        assertEquals("ABOVE_HOTBAR", AliAddonConfig.HUD_OVERLAY_POSITION.getDefault());
        assertTrue(AliAddonConfig.GUI_SHOW_TENSURA_MENU_BUTTON.getDefault());
    }

    @Test
    void hudStatusClientStateTicksDownAndClearsCleanly() {
        HudStatusClientState.clear();
        int v0 = HudStatusClientState.getVersion();
        assertFalse(HudStatusClientState.hasAnyActiveStatus());

        HudStatusClientState.update(40, 3, 20, true, HudStatusClientState.ENV_ASTRAL_STARLIGHT,
                "Fire Resistance", 15, 60, false, 2, 7);
        assertTrue(HudStatusClientState.getVersion() > v0);
        assertTrue(HudStatusClientState.hasAnyActiveStatus());
        assertEquals(40, HudStatusClientState.getUmbralDomainTicks());
        assertEquals(3, HudStatusClientState.getUmbralDomainStage());
        assertEquals(20, HudStatusClientState.getShadowAmbushTicks());
        assertTrue(HudStatusClientState.isShadowAmbushUltimate());
        assertEquals(HudStatusClientState.ENV_ASTRAL_STARLIGHT, HudStatusClientState.getEnvState());
        assertTrue(HudStatusClientState.hasActiveAdaptationIndicator());
        assertEquals(7, HudStatusClientState.getAbsorbedSkillsCount());

        HudStatusClientState.tickDown();
        assertEquals(39, HudStatusClientState.getUmbralDomainTicks());
        assertEquals(19, HudStatusClientState.getShadowAmbushTicks());
        assertEquals(1, HudStatusClientState.getAdaptDisplayTicks());

        HudStatusClientState.tickDown();
        assertFalse(HudStatusClientState.hasActiveAdaptationIndicator());

        HudStatusClientState.clear();
        assertEquals(0, HudStatusClientState.getUmbralDomainTicks());
        assertEquals(HudStatusClientState.ENV_NONE, HudStatusClientState.getEnvState());
    }

    @Test
    void visualOverhaulAssetsAndAnimatedMcmetaExist() {
        Path assetsRoot = Path.of("src/main/resources/assets/tensura_ali_addon");
        Path texRoot = assetsRoot.resolve("textures");
        assertTrue(Files.exists(texRoot.resolve("gui/progress_gui.png")));
        assertTrue(Files.exists(texRoot.resolve("item/eclipse_reliquary.png.mcmeta")));
        assertTrue(Files.exists(texRoot.resolve("item/sovereign_forge_reliquary.png.mcmeta")));
        assertTrue(Files.exists(texRoot.resolve("item/gateway_sovereign_crown.png.mcmeta")));

        // GeckoLib 4.7.5 Blockbench-compatible models & animations for 3D racial ornaments
        assertTrue(Files.exists(assetsRoot.resolve("geo/adapter_wheel.geo.json")));
        assertTrue(Files.exists(assetsRoot.resolve("animations/adapter_wheel.animation.json")));
        assertTrue(Files.exists(assetsRoot.resolve("geo/construct_core.geo.json")));
        assertTrue(Files.exists(assetsRoot.resolve("animations/construct_core.animation.json")));
        assertTrue(Files.exists(assetsRoot.resolve("geo/astral_halo.geo.json")));
        assertTrue(Files.exists(assetsRoot.resolve("animations/astral_halo.animation.json")));
    }
}
