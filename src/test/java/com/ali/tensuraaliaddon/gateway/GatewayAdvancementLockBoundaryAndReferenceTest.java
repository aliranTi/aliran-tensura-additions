package com.ali.tensuraaliaddon.gateway;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Predicate;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GatewayAdvancementLockBoundaryAndReferenceTest {

    private static final Path TENSURA_JAR = Path.of("libs/tensura-neoforge-2.0.1.5.jar");
    private static final Path COLOSSUS_GATEWAY_JSON = Path.of(
            "src/main/resources/data/tensura_ali_addon/gateways/colossus_forge_trial.json");
    private static final Path LOOT_TABLES_DIR = Path.of(
            "src/main/resources/data/tensura_ali_addon/loot_table/gateways");
    private static final Path PT_BR_JSON = Path.of("src/main/resources/assets/tensura_ali_addon/lang/pt_br.json");
    private static final Path EN_US_JSON = Path.of("src/main/resources/assets/tensura_ali_addon/lang/en_us.json");

    @ParameterizedTest
    @ValueSource(strings = {
            "invalid",
            "minecraft:foo",
            "tensura_ali_addon:",
            ":colossus_forge_trial",
            "colossus_forge_trial",
            "tensura_ali_addon:nonexistent_gateway",
            "INVALID UPPERCASE !!"
    })
    void malformedOrUnknownGatewayIdsFailOpen(String gatewayId) {
        assertTrue(GatewayAdvancementLockManager.getRequiredAdvancement(gatewayId).isEmpty());
        GatewayAdvancementLockManager.LockDecision decision =
                GatewayAdvancementLockManager.evaluateAccess(true, gatewayId, adv -> false);
        assertTrue(decision.allowed());
        assertNull(decision.requiredAdvancementId());
    }

    @Test
    void toggleDisabledShortCircuitsWithoutInvokingAdvancementPredicate() {
        Predicate<String> throwingPredicate = adv -> {
            throw new AssertionError("Predicate should not be evaluated when global toggle is disabled");
        };
        Predicate<ResourceLocation> throwingRlPredicate = adv -> {
            throw new AssertionError("ResourceLocation predicate should not be evaluated when global toggle is disabled");
        };

        for (String id : GatewayAdvancementLockManager.getDefaultLocks().keySet()) {
            GatewayAdvancementLockManager.LockDecision strDecision =
                    GatewayAdvancementLockManager.evaluateAccess(false, id, throwingPredicate);
            assertTrue(strDecision.allowed());
            assertNull(strDecision.requiredAdvancementId());

            ResourceLocation rl = ResourceLocation.tryParse(id);
            assertNotNull(rl);
            GatewayAdvancementLockManager.LockDecision rlDecision =
                    GatewayAdvancementLockManager.evaluateAccess(false, rl, throwingRlPredicate);
            assertTrue(rlDecision.allowed());
            assertNull(rlDecision.requiredAdvancementId());
        }
    }

    @Test
    void extractGatewayIdFromTagRejectsMalformedUppercaseAndWhitespaceInputs() {
        assertNull(GatewayAdvancementLockHandler.extractGatewayIdFromTag(
                StringTag.valueOf("TENSURA_ALI_ADDON:colossus_forge_trial")
        ));
        assertNull(GatewayAdvancementLockHandler.extractGatewayIdFromTag(
                StringTag.valueOf("tensura_ali_addon:colossus_forge_trial ")
        ));

        CompoundTag uppercaseCompound = new CompoundTag();
        uppercaseCompound.putString("id", "TENSURA_ALI_ADDON:colossus_forge_trial");
        assertNull(GatewayAdvancementLockHandler.extractGatewayIdFromTag(uppercaseCompound));

        CompoundTag whitespaceCompound = new CompoundTag();
        whitespaceCompound.putString("id", " tensura_ali_addon:dwargon_trial ");
        assertNull(GatewayAdvancementLockHandler.extractGatewayIdFromTag(whitespaceCompound));

        ResourceLocation emptyTagResult =
                GatewayAdvancementLockHandler.extractGatewayIdFromTag(StringTag.valueOf(""));
        if (emptyTagResult != null) {
            GatewayAdvancementLockManager.LockDecision decision =
                    GatewayAdvancementLockManager.evaluateAccess(true, emptyTagResult, adv -> false);
            assertTrue(decision.allowed(), "Empty gateway ID must fail-open if parsed");
            assertNull(decision.requiredAdvancementId());
        }
    }

    @Test
    void concurrentEvaluateAccessAndGetRequiredAdvancementAreThreadSafe() throws Exception {
        int threads = 8;
        int iterationsPerThread = 2000;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Callable<Void>> tasks = new ArrayList<>();
            for (int t = 0; t < threads; t++) {
                tasks.add(() -> {
                    for (int i = 0; i < iterationsPerThread; i++) {
                        GatewayAdvancementLockManager.LockDecision blocked =
                                GatewayAdvancementLockManager.evaluateAccess(
                                        true,
                                        "  TENSURA_ALI_ADDON:colossus_forge_trial ",
                                        adv -> false
                                );
                        assertFalse(blocked.allowed());
                        assertEquals("tensura:spirit_protector", blocked.requiredAdvancementId());

                        GatewayAdvancementLockManager.LockDecision allowed =
                                GatewayAdvancementLockManager.evaluateAccess(
                                        true,
                                        "tensura_ali_addon:dwargon_trial",
                                        "tensura:master_smith"::equals
                                );
                        assertTrue(allowed.allowed());

                        GatewayAdvancementLockManager.LockDecision bypassed =
                                GatewayAdvancementLockManager.evaluateAccess(
                                        false,
                                        "tensura_ali_addon:elemental_sanctum",
                                        adv -> false
                                );
                        assertTrue(bypassed.allowed());
                        assertNull(bypassed.requiredAdvancementId());
                    }
                    return null;
                });
            }
            List<Future<Void>> futures = pool.invokeAll(tasks);
            for (Future<Void> future : futures) {
                future.get();
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void colossusLootTablesAndLangKeysMatchWorkspaceResourcesAndTensuraJar() throws Exception {
        JsonObject colossusJson = JsonParser.parseString(
                Files.readString(COLOSSUS_GATEWAY_JSON, StandardCharsets.UTF_8)
        ).getAsJsonObject();

        JsonObject ptBr = JsonParser.parseString(
                Files.readString(PT_BR_JSON, StandardCharsets.UTF_8)
        ).getAsJsonObject();
        JsonObject enUs = JsonParser.parseString(
                Files.readString(EN_US_JSON, StandardCharsets.UTF_8)
        ).getAsJsonObject();

        List<String> addonLootTables = new ArrayList<>();
        List<String> tensuraLootTables = new ArrayList<>();
        collectLootTables(colossusJson.getAsJsonArray("rewards"), addonLootTables, tensuraLootTables);
        for (JsonElement waveElem : colossusJson.getAsJsonArray("waves")) {
            collectLootTables(waveElem.getAsJsonObject().getAsJsonArray("rewards"), addonLootTables, tensuraLootTables);
        }

        for (String tableId : addonLootTables) {
            String path = tableId.substring("tensura_ali_addon:gateways/".length()) + ".json";
            assertTrue(Files.isRegularFile(LOOT_TABLES_DIR.resolve(path)),
                    () -> "Missing addon loot table referenced by colossus_forge_trial: " + tableId);
        }

        for (String lockedGateway : GatewayAdvancementLockManager.getDefaultLocks().keySet()) {
            ResourceLocation rl = ResourceLocation.parse(lockedGateway);
            String langKey = rl.getNamespace() + "." + rl.getPath();
            assertTrue(ptBr.has(langKey), () -> "Missing pt_br.json key for locked gateway: " + langKey);
            assertTrue(enUs.has(langKey), () -> "Missing en_us.json key for locked gateway: " + langKey);
            assertFalse(ptBr.get(langKey).getAsString().contains("\uFFFD"),
                    () -> "Replacement char in pt_br.json for " + langKey);
        }

        assertTrue(Files.isRegularFile(TENSURA_JAR), "Expected tensura-neoforge-2.0.1.5.jar in libs/");
        try (ZipFile zip = new ZipFile(TENSURA_JAR.toFile())) {
            for (Map.Entry<String, String> entry : GatewayAdvancementLockManager.getDefaultLocks().entrySet()) {
                ResourceLocation advId = ResourceLocation.parse(entry.getValue());
                String advEntry = "data/" + advId.getNamespace() + "/advancement/" + advId.getPath() + ".json";
                assertNotNull(zip.getEntry(advEntry),
                        () -> "Advancement " + advId + " missing in Tensura jar: " + advEntry);
            }
            for (String tableId : tensuraLootTables) {
                ResourceLocation rl = ResourceLocation.parse(tableId);
                String lootEntry = "data/" + rl.getNamespace() + "/loot_table/" + rl.getPath() + ".json";
                assertNotNull(zip.getEntry(lootEntry),
                        () -> "Loot table " + rl + " missing in Tensura jar: " + lootEntry);
            }

            var colossusEntry = zip.getEntry("io/github/manasmods/tensura/entity/monster/ElementalColossusEntity.class");
            assertNotNull(colossusEntry, "ElementalColossusEntity.class missing in Tensura jar");
            try (InputStream is = zip.getInputStream(colossusEntry)) {
                String classBytesLatin1 = new String(is.readAllBytes(), StandardCharsets.ISO_8859_1);
                assertTrue(classBytesLatin1.contains("setSleeping"), "ElementalColossusEntity missing setSleeping");
                assertTrue(classBytesLatin1.contains("(Z)V"), "ElementalColossusEntity missing (Z)V descriptor");
            }
            assertNotNull(zip.getEntry("io/github/manasmods/tensura/entity/human/golem/BoneGolemEntity.class"),
                    "BoneGolemEntity.class missing in Tensura jar");
            assertNotNull(zip.getEntry("io/github/manasmods/tensura/entity/variant/BoneGolemVariant.class"),
                    "BoneGolemVariant.class missing in Tensura jar");
        }
    }

    private static void collectLootTables(
            JsonArray rewards,
            List<String> addonLootTables,
            List<String> tensuraLootTables
    ) {
        if (rewards == null) {
            return;
        }
        for (JsonElement rewardElem : rewards) {
            JsonObject reward = rewardElem.getAsJsonObject();
            if ("gateways:loot_table".equals(reward.get("type").getAsString())) {
                String lootTable = reward.get("loot_table").getAsString();
                if (lootTable.startsWith("tensura_ali_addon:gateways/")) {
                    addonLootTables.add(lootTable);
                } else if (lootTable.startsWith("tensura:")) {
                    tensuraLootTables.add(lootTable);
                }
            }
        }
    }
}
