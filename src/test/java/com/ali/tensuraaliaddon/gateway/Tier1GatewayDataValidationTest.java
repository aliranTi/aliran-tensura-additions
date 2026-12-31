package com.ali.tensuraaliaddon.gateway;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tier1GatewayDataValidationTest {

    private static final Path GATEWAYS_DIR = Path.of("src/main/resources/data/tensura_ali_addon/gateways");
    private static final Path COLOSSUS_GATEWAY_JSON = GATEWAYS_DIR.resolve("colossus_forge_trial.json");
    private static final Path COLOSSUS_RECIPE_JSON = Path.of(
            "src/main/resources/data/tensura_ali_addon/recipe/gateway_colossus_forge_trial.json");
    private static final Path PT_BR_JSON = Path.of("src/main/resources/assets/tensura_ali_addon/lang/pt_br.json");
    private static final Path EN_US_JSON = Path.of("src/main/resources/assets/tensura_ali_addon/lang/en_us.json");
    private static final Path GRADLE_PROPERTIES = Path.of("gradle.properties");
    private static final Path ROADMAP_MD = Path.of("docs/ROADMAP.md");

    @Test
    void versionAndGatewayCountMatch180Spec() throws IOException {
        Properties props = new Properties();
        try (var reader = Files.newBufferedReader(GRADLE_PROPERTIES, StandardCharsets.UTF_8)) {
            props.load(reader);
        }
        assertEquals("2.0.1", props.getProperty("mod_version"));
        String desc = props.getProperty("mod_description", "");
        assertTrue(desc.contains("20"), "mod_description should reflect 20 gateways");

        assertTrue(GatewayCompletionTracker.BASE_GATEWAYS.contains("colossus_forge_trial"));
        assertTrue(GatewayCompletionTracker.BASE_GATEWAYS.contains("chimera_trial"));
        assertEquals(17, GatewayCompletionTracker.BASE_GATEWAYS.size());
        assertEquals(3, GatewayCompletionTracker.NEB_GATEWAYS.size());

        List<Path> jsonFiles;
        try (Stream<Path> stream = Files.list(GATEWAYS_DIR)) {
            jsonFiles = stream.filter(p -> p.getFileName().toString().endsWith(".json")).toList();
        }
        assertEquals(20, jsonFiles.size(), "Expected exactly 20 gateway JSON files");

        Set<String> fileIds = jsonFiles.stream()
                .map(p -> p.getFileName().toString().replaceFirst("\\.json$", ""))
                .collect(Collectors.toSet());

        Set<String> trackerIds = new HashSet<>(GatewayCompletionTracker.BASE_GATEWAYS);
        trackerIds.addAll(GatewayCompletionTracker.NEB_GATEWAYS);
        assertEquals(trackerIds, fileIds);
    }

    @Test
    void colossusForgeTrialJsonIsValidAndMatchesEntityAndVariantConstraints() throws IOException {
        JsonObject root = JsonParser.parseString(Files.readString(COLOSSUS_GATEWAY_JSON, StandardCharsets.UTF_8))
                .getAsJsonObject();

        assertEquals("gateways:normal", root.get("type").getAsString());
        assertTrue(hasGatewaysModCondition(root));

        JsonArray waves = root.getAsJsonArray("waves");
        assertNotNull(waves);
        assertEquals(4, waves.size(), "Expected 4-wave progression");

        Set<String> allowedEntities = Set.of(
                "tensura:metal_slime",
                "tensura:dwarf",
                "tensura:armorsaurus",
                "tensura:elemental_colossus"
        );
        Set<String> seenEntities = new HashSet<>();
        boolean sawFinaleTag = false;

        for (JsonElement waveElem : waves) {
            JsonObject wave = waveElem.getAsJsonObject();
            JsonArray entities = wave.getAsJsonArray("entities");
            assertNotNull(entities);
            assertFalse(entities.isEmpty());

            for (JsonElement entElem : entities) {
                JsonObject ent = entElem.getAsJsonObject();
                String entityId = ent.get("entity").getAsString();
                assertTrue(
                        allowedEntities.contains(entityId),
                        () -> "Unexpected entity in colossus_forge_trial: " + entityId
                );
                seenEntities.add(entityId);

                assertTrue(ent.has("finalize_spawn"), "Entity entry must declare finalize_spawn");
                if ("tensura:elemental_colossus".equals(entityId)) {
                    assertFalse(ent.get("finalize_spawn").getAsBoolean(), "elemental_colossus finalize_spawn must be false");
                }

                JsonObject nbt = ent.getAsJsonObject("nbt");
                assertNotNull(nbt, "Entity entry must have nbt object");

                JsonArray tags = nbt.getAsJsonArray("Tags");
                assertNotNull(tags);
                for (JsonElement tagElem : tags) {
                    if ("ali_gateway_finale:colossus_forge_trial".equals(tagElem.getAsString())) {
                        sawFinaleTag = true;
                    }
                }
            }
        }

        assertEquals(allowedEntities, seenEntities,
                "Expected metal_slime, dwarf, armorsaurus, and elemental_colossus in colossus_forge_trial");
        assertTrue(sawFinaleTag, "ali_gateway_finale:colossus_forge_trial tag must be present");
    }

    @Test
    void colossusForgeTrialRecipeJsonIsValid() throws IOException {
        JsonObject recipe = JsonParser.parseString(Files.readString(COLOSSUS_RECIPE_JSON, StandardCharsets.UTF_8))
                .getAsJsonObject();

        assertTrue(hasGatewaysModCondition(recipe));
        assertEquals("gateways:gate_recipe", recipe.get("type").getAsString());
        assertEquals("tensura_ali_addon:colossus_forge_trial", recipe.get("gateway").getAsString());

        JsonObject result = recipe.getAsJsonObject("result");
        assertNotNull(result);
        assertEquals("gateways:gate_pearl", result.get("id").getAsString());
    }

    @Test
    void localizationFilesContainNonEmptyEmojiFreeTier1Keys() throws IOException {
        JsonObject ptBr = JsonParser.parseString(Files.readString(PT_BR_JSON, StandardCharsets.UTF_8))
                .getAsJsonObject();
        JsonObject enUs = JsonParser.parseString(Files.readString(EN_US_JSON, StandardCharsets.UTF_8))
                .getAsJsonObject();

        List<String> requiredKeys = List.of(
                "tensura_ali_addon.configuration.gatewayAdvancementLockEnabled",
                "message.tensura_ali_addon.gateway_locked",
                "message.tensura_ali_addon.gateway_locked_header",
                "message.tensura_ali_addon.gateway_locked_advancement",
                "message.tensura_ali_addon.gateway_locked_prerequisite",
                "tooltip.tensura_ali_addon.gateway.requirements_header",
                "tooltip.tensura_ali_addon.gateway.status_unlocked",
                "tooltip.tensura_ali_addon.gateway.status_locked",
                "tooltip.tensura_ali_addon.gateway.req_advancement",
                "tooltip.tensura_ali_addon.gateway.req_gateway",
                "command.tensura_ali_addon.progress.gateway_unlocked",
                "command.tensura_ali_addon.progress.gateway_locked",
                "command.tensura_ali_addon.progress.gateways_summary_detailed",
                "command.tensura_ali_addon.progress.section.relics",
                "command.tensura_ali_addon.progress.relics_summary",
                "command.tensura_ali_addon.progress.relics_tier_basic",
                "command.tensura_ali_addon.progress.relics_tier_intermediate",
                "command.tensura_ali_addon.progress.relics_tier_advanced",
                "command.tensura_ali_addon.progress.relics_materials_header",
                "command.tensura_ali_addon.progress.relic_equipped",
                "command.tensura_ali_addon.progress.relic_owned",
                "message.tensura_ali_addon.artifice_radar_complete",
                "message.tensura_ali_addon.artifice_radar_header",
                "message.tensura_ali_addon.artifice_radar_samples",
                "message.tensura_ali_addon.artifice_batch_none",
                "message.tensura_ali_addon.artifice_batch_extracted",
                "advancement.tensura_ali_addon.intermediate_reliquary.title",
                "advancement.tensura_ali_addon.intermediate_reliquary.description",
                "advancement.tensura_ali_addon.crown_of_gateways.title",
                "advancement.tensura_ali_addon.crown_of_gateways.description",
                "advancement.tensura_ali_addon.artifice_grimoire_complete.title",
                "advancement.tensura_ali_addon.artifice_grimoire_complete.description",
                "advancement.tensura_ali_addon.gateway_master.title",
                "advancement.tensura_ali_addon.gateway_master.description",
                "tensura_ali_addon.race.magisteel_automaton",
                "tensura_ali_addon.race.magisteel_automaton.description",
                "tensura_ali_addon.race.arcane_golem",
                "tensura_ali_addon.race.arcane_golem.description",
                "tensura_ali_addon.race.sovereign_construct",
                "tensura_ali_addon.race.sovereign_construct.description",
                "tensura_ali_addon.race.divine_automaton",
                "tensura_ali_addon.race.divine_automaton.description",
                "tensura_ali_addon.skill.core_overload",
                "tensura_ali_addon.skill.core_overload.description",
                "tensura_ali_addon.skill.mode.core_overload.activate",
                "tensura_ali_addon.skill.adaptive_pulse",
                "tensura_ali_addon.skill.adaptive_pulse.description",
                "tensura_ali_addon.skill.mode.adaptive_pulse.activate",
                "tensura_ali_addon.skill.mode.default",
                "evolution.tensura_ali_addon.requirement.damage_types",
                "evolution.tensura_ali_addon.requirement.near_death",
                "evolution.tensura_ali_addon.requirement.simultaneous_debuffs",
                "message.tensura_ali_addon.trigger.pulse_evolved",
                "command.tensura_ali_addon.progress.next_goal_all_triggers",
                "command.tensura_ali_addon.progress.adapter_stage3_unlock",
                "wiki.tensura_ali_addon.skill.adaptive_pulse.name",
                "wiki.tensura_ali_addon.skill.core_overload.name",
                "wiki.tensura_ali_addon.evolution.adaptive_resistance.description",
                "message.tensura_ali_addon.construct_overload_cooldown",
                "message.tensura_ali_addon.construct_overload_activated",
                "command.tensura_ali_addon.progress.race_not_addon",
                "command.tensura_ali_addon.progress.section.construct_race",
                "command.tensura_ali_addon.progress.construct_current",
                "command.tensura_ali_addon.progress.construct_maxed",
                "advancement.tensura_ali_addon.construct_origin.title",
                "advancement.tensura_ali_addon.construct_origin.description",
                "advancement.tensura_ali_addon.divine_automaton.title",
                "advancement.tensura_ali_addon.divine_automaton.description",
                "tensura_ali_addon.configuration.construct_race",
                "tensura_ali_addon.configuration.renderConstructCore",
                "tensura_ali_addon.race.shadowkin",
                "tensura_ali_addon.race.shadowkin.description",
                "tensura_ali_addon.race.phantom_stalker",
                "tensura_ali_addon.race.umbral_lord",
                "tensura_ali_addon.race.abyssal_sovereign",
                "tensura_ali_addon.skill.umbral_domain",
                "tensura_ali_addon.skill.umbral_domain.description",
                "tensura_ali_addon.skill.mode.umbral_domain.activate",
                "wiki.tensura_ali_addon.skill.umbral_domain.name",
                "message.tensura_ali_addon.umbral_domain_activated",
                "command.tensura_ali_addon.progress.section.shadowborn_race",
                "command.tensura_ali_addon.progress.shadowborn_current",
                "command.tensura_ali_addon.progress.shadowborn_maxed",
                "advancement.tensura_ali_addon.shadowborn_origin.title",
                "advancement.tensura_ali_addon.abyssal_sovereign.title",
                "tensura_ali_addon.configuration.shadowborn_race",
                "tensura_ali_addon.race.astral_kin",
                "tensura_ali_addon.race.astral_kin.description",
                "tensura_ali_addon.race.starborn",
                "tensura_ali_addon.race.astral_sage",
                "tensura_ali_addon.race.celestial_sovereign",
                "tensura_ali_addon.skill.celestial_seal",
                "tensura_ali_addon.skill.celestial_seal.description",
                "tensura_ali_addon.skill.mode.celestial_seal.activate",
                "wiki.tensura_ali_addon.skill.celestial_seal.name",
                "message.tensura_ali_addon.celestial_seal_hit",
                "command.tensura_ali_addon.progress.section.astral_race",
                "command.tensura_ali_addon.progress.astral_current",
                "command.tensura_ali_addon.progress.astral_maxed",
                "advancement.tensura_ali_addon.astral_origin.title",
                "advancement.tensura_ali_addon.celestial_sovereign.title",
                "tensura_ali_addon.configuration.astral_race",
                "tensura_ali_addon.configuration.renderAstralHalo",
                "tensura_ali_addon.skill.chimeric_synthesis",
                "tensura_ali_addon.skill.shifting_flesh",
                "tensura_ali_addon.skill.mode.shifting_flesh.weapon",
                "tensura_ali_addon.skill.mode.shifting_flesh.carapace",
                "tensura_ali_addon.skill.mode.shifting_flesh.claw",
                "item.tensura_ali_addon.chimeric_blade.tier_1",
                "item.tensura_ali_addon.chimeric_blade.tier_5",
                "item.tensura_ali_addon.chimeric_claw",
                "item.tensura_ali_addon.chimeric_carapace_chestplate",
                "gui.tensura_ali_addon.chimera.title",
                "gui.tensura_ali_addon.chimera.tab.genome",
                "gui.tensura_ali_addon.chimera.tab.mobility_active",
                "gui.tensura_ali_addon.chimera.tooltip.fusion_undiscovered",
                "gui.tensura_ali_addon.open_genome",
                "gui.tensura_ali_addon.race.chimera_summary",
                "hud.tensura_ali_addon.chimera_surge",
                "hud.tensura_ali_addon.chimera_active_cd",
                "message.tensura_ali_addon.chimera_genome_combat_locked",
                "message.tensura_ali_addon.chimera_genome_slots_full",
                "message.tensura_ali_addon.chimera_active_switch_cooldown",
                "message.tensura_ali_addon.chimera_not_chimera",
                "tensura_ali_addon.configuration.genomeSwapCombatLockSeconds",
                "tensura_ali_addon.configuration.hudShowChimeraSurge",
                "tensura_ali_addon.configuration.hudShowChimeraActiveCd",
                "gui.tensura_ali_addon.chimera.slots_header_discount",
                "message.tensura_ali_addon.chimera_genome_auto_trimmed",
                "message.tensura_ali_addon.chimeric_retracted_refund",
                "tooltip.tensura_ali_addon.chimeric_blade.stage_capped",
                "tensura_ali_addon.configuration.weaponMpCostRatio",
                "tensura_ali_addon.configuration.carapacePieceMpCostRatio",
                "tensura_ali_addon.configuration.retractMpRefundRatio",
                "tensura_ali_addon.configuration.shiftingMasteryDiscount",
                "item.tensura_ali_addon.aliran_guide",
                "patchouli.tensura_ali_addon.aliran_guide.landing",
                "message.tensura_ali_addon.guide_patchouli_missing",
                "message.tensura_ali_addon.guide_book_given",
                "chimera.tensura_ali_addon.trait.mimic_cell.name",
                "chimera.tensura_ali_addon.trait.mimic_cell.desc",
                "tensura_ali_addon.skill.mode.chimeric_synthesis.predation",
                "tensura_ali_addon.skill.chimeric_predator",
                "tensura_ali_addon.skill.mode.chimeric_predator.supreme_predation",
                "tensura_ali_addon.skill.mode.chimeric_predator.usurpation",
                "tensura_ali_addon.skill.mode.chimeric_predator.stomach",
                "tensura_ali_addon.skill.mode.chimeric_predator.feast",
                "gui.tensura_ali_addon.chimera.evolve_predator_btn",
                "gui.tensura_ali_addon.chimera.tab.mimicry",
                "gui.tensura_ali_addon.chimera.mimic.active_header",
                "gui.tensura_ali_addon.chimera.mimic.library_header",
                "message.tensura_ali_addon.chimera_mimic_remanifested",
                "wiki.tensura_ali_addon.skill.chimeric_predator.name",
                "tensura_ali_addon.colossus_forge_trial"
        );

        for (String key : requiredKeys) {
            assertValidLangEntry(ptBr, key, "pt_br.json");
            assertValidLangEntry(enUs, key, "en_us.json");
        }
    }

    @Test
    void customAdvancementsFor182AreValidJson() throws IOException {
        Path advDir = Path.of("src/main/resources/data/tensura_ali_addon/advancement");
        List<String> newAdvancements = List.of(
                "intermediate_reliquary.json",
                "crown_of_gateways.json",
                "artifice_grimoire_complete.json",
                "gateway_master.json",
                "construct_origin.json",
                "divine_automaton.json",
                "shadowborn_origin.json",
                "abyssal_sovereign.json",
                "astral_origin.json",
                "celestial_sovereign.json"
        );
        for (String file : newAdvancements) {
            Path path = advDir.resolve(file);
            assertTrue(Files.exists(path), () -> "Missing advancement file: " + file);
            JsonObject obj = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertTrue(obj.has("parent"), () -> "Missing parent in " + file);
            assertTrue(obj.has("display"), () -> "Missing display in " + file);
            assertTrue(obj.has("criteria"), () -> "Missing criteria in " + file);
        }
    }

    @Test
    void intrinsicSkillIconsAndRaceTagsExistAndAreValid() throws IOException {
        for (String skillIconName : List.of(
                "core_overload.png", "adaptive_pulse.png", "umbral_domain.png", "celestial_seal.png",
                "chimeric_synthesis.png", "shifting_flesh.png")) {
            Path skillIcon = Path.of("src/main/resources/assets/tensura_ali_addon/textures/skill/intrinsic/" + skillIconName);
            assertTrue(Files.exists(skillIcon), () -> "Missing intrinsic skill icon: " + skillIconName);
            assertTrue(Files.size(skillIcon) > 0L, () -> "Empty intrinsic skill icon: " + skillIconName);
        }

        Path raceTagsDir = Path.of("src/main/resources/data/tensura/tags/manascore_race/races");
        String humanLike = Files.readString(raceTagsDir.resolve("human_like.json"), StandardCharsets.UTF_8);
        assertTrue(humanLike.contains("tensura_ali_addon:magisteel_automaton"));
        assertTrue(humanLike.contains("tensura_ali_addon:divine_automaton"));
        assertTrue(humanLike.contains("tensura_ali_addon:shadowkin"));
        assertTrue(humanLike.contains("tensura_ali_addon:abyssal_sovereign"));
        assertTrue(humanLike.contains("tensura_ali_addon:astral_kin"));
        assertTrue(humanLike.contains("tensura_ali_addon:celestial_sovereign"));

        for (String tagFile : List.of("spiritual.json", "divine.json", "has_creative_flight.json")) {
            String content = Files.readString(raceTagsDir.resolve(tagFile), StandardCharsets.UTF_8);
            assertTrue(content.contains("tensura_ali_addon:divine_automaton"),
                    () -> "Expected divine_automaton in " + tagFile);
            assertTrue(content.contains("tensura_ali_addon:abyssal_sovereign"),
                    () -> "Expected abyssal_sovereign in " + tagFile);
            assertTrue(content.contains("tensura_ali_addon:celestial_sovereign"),
                    () -> "Expected celestial_sovereign in " + tagFile);
        }
    }

    @Test
    void patchouliGuideBookAndBilingualChaptersAreValidAndInParity() throws IOException {
        Path bookJson = Path.of("src/main/resources/data/tensura_ali_addon/patchouli_books/aliran_guide/book.json");
        assertTrue(Files.exists(bookJson), "Missing Patchouli book.json");
        JsonObject book = JsonParser.parseString(Files.readString(bookJson, StandardCharsets.UTF_8)).getAsJsonObject();
        assertTrue(book.get("use_resource_pack").getAsBoolean(), "Patchouli 1.21.1 requires use_resource_pack=true");
        assertEquals("tensura_ali_addon:main", book.get("creative_tab").getAsString());
        assertFalse(book.get("show_progress").getAsBoolean());

        Path recipeJson = Path.of("src/main/resources/data/tensura_ali_addon/recipe/aliran_guide_book.json");
        assertTrue(Files.exists(recipeJson), "Missing Patchouli guide book recipe");
        JsonObject recipe = JsonParser.parseString(Files.readString(recipeJson, StandardCharsets.UTF_8)).getAsJsonObject();
        JsonArray conds = recipe.getAsJsonArray("neoforge:conditions");
        assertNotNull(conds);
        assertEquals("neoforge:mod_loaded", conds.get(0).getAsJsonObject().get("type").getAsString());
        assertEquals("patchouli", conds.get(0).getAsJsonObject().get("modid").getAsString());
        JsonObject result = recipe.getAsJsonObject("result");
        assertEquals("patchouli:guide_book", result.get("id").getAsString());
        assertEquals("tensura_ali_addon:aliran_guide",
                result.getAsJsonObject("components").get("patchouli:book").getAsString());

        Path bookAssets = Path.of("src/main/resources/assets/tensura_ali_addon/patchouli_books/aliran_guide");
        Path enDir = bookAssets.resolve("en_us");
        Path ptDir = bookAssets.resolve("pt_br");
        assertTrue(Files.isDirectory(enDir), "Missing en_us Patchouli directory");
        assertTrue(Files.isDirectory(ptDir), "Missing pt_br Patchouli directory");

        Set<String> enFiles;
        try (Stream<Path> walk = Files.walk(enDir)) {
            enFiles = walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".json"))
                    .map(p -> enDir.relativize(p).toString().replace('\\', '/'))
                    .collect(Collectors.toSet());
        }
        Set<String> ptFiles;
        try (Stream<Path> walk = Files.walk(ptDir)) {
            ptFiles = walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".json"))
                    .map(p -> ptDir.relativize(p).toString().replace('\\', '/'))
                    .collect(Collectors.toSet());
        }
        assertEquals(39, enFiles.size(), "Expected 7 categories (6 top-level + Chimera subcategory) + 32 entries in en_us");
        assertEquals(enFiles, ptFiles, "en_us and pt_br Patchouli files must stay in strict 1:1 parity");

        Set<String> validCategories = enFiles.stream()
                .filter(f -> f.startsWith("categories/"))
                .map(f -> "tensura_ali_addon:" + f.substring("categories/".length(), f.length() - ".json".length()))
                .collect(Collectors.toSet());
        Set<String> validLinkTargets = enFiles.stream()
                .map(f -> f.startsWith("categories/")
                        ? f.substring("categories/".length(), f.length() - ".json".length())
                        : f.substring("entries/".length(), f.length() - ".json".length()))
                .collect(Collectors.toSet());
        Path recipesDir = Path.of("src/main/resources/data/tensura_ali_addon/recipe");

        for (String rel : enFiles) {
            for (Path base : List.of(enDir, ptDir)) {
                Path file = base.resolve(rel);
                String raw = Files.readString(file, StandardCharsets.UTF_8);
                assertFalse(containsEmojiOrSymbol(raw), () -> "Emoji/symbol found in Patchouli file: " + file);
                JsonObject obj = JsonParser.parseString(raw).getAsJsonObject();
                assertTrue(obj.has("name") && !obj.get("name").getAsString().isBlank(),
                        () -> "Missing name in " + file);
                assertTrue(obj.has("icon") && !obj.get("icon").getAsString().isBlank(),
                        () -> "Missing icon in " + file);
                if (rel.startsWith("entries/")) {
                    assertTrue(obj.has("category"), () -> "Missing category in " + file);
                    String cat = obj.get("category").getAsString();
                    assertTrue(validCategories.contains(cat),
                            () -> "Unknown category '" + cat + "' in " + file);
                    JsonArray pages = obj.getAsJsonArray("pages");
                    assertNotNull(pages, () -> "Missing pages array in " + file);
                    assertFalse(pages.isEmpty(), () -> "Empty pages array in " + file);
                    for (int idx = 0; idx < pages.size(); idx++) {
                        final int pageIdx = idx;
                        JsonObject page = pages.get(idx).getAsJsonObject();
                        String pageType = page.has("type") ? page.get("type").getAsString() : "patchouli:text";
                        if ("patchouli:crafting".equals(pageType) && page.has("recipe")) {
                            String rec = page.get("recipe").getAsString();
                            if (rec.startsWith("tensura_ali_addon:")) {
                                Path recFile = recipesDir.resolve(rec.substring("tensura_ali_addon:".length()) + ".json");
                                assertTrue(Files.exists(recFile),
                                        () -> "Missing crafting recipe '" + rec + "' referenced by " + file + " page " + pageIdx);
                            }
                        }
                        if (page.has("title")) {
                            String title = page.get("title").getAsString();
                            assertTrue(title.length() <= 22,
                                    () -> "Patchouli page title too wide (>22 chars) in " + file + " page " + pageIdx + ": '" + title + "'");
                        }
                        if (page.has("text")) {
                            String rawText = page.get("text").getAsString();
                            java.util.regex.Matcher linkMatcher = java.util.regex.Pattern.compile("\\$\\(l:([^)#]+)(?:#[^)]+)?\\)").matcher(rawText);
                            while (linkMatcher.find()) {
                                String target = linkMatcher.group(1);
                                if (!target.startsWith("http://") && !target.startsWith("https://")) {
                                    assertTrue(validLinkTargets.contains(target),
                                            () -> "Broken Patchouli internal link '$(l:" + target + ")' in " + file + " page " + pageIdx);
                                }
                            }
                            String visible = rawText.replaceAll("\\$\\([^)]*\\)", "");
                            int limit = "patchouli:text".equals(pageType) ? 310 : 210;
                            assertTrue(visible.length() <= limit,
                                    () -> "Patchouli page text risks auto-shrink (" + visible.length() + " > " + limit
                                            + " chars) in " + file + " page " + pageIdx);
                        }
                    }
                } else {
                    assertTrue(obj.has("description") && !obj.get("description").getAsString().isBlank(),
                            () -> "Missing description in " + file);
                    if (obj.has("parent")) {
                        String parent = obj.get("parent").getAsString();
                        assertTrue(validCategories.contains(parent),
                                () -> "Unknown parent category '" + parent + "' in " + file);
                    }
                }
            }
        }
    }

    @Test
    void chimeraV204AssetsGatewaysBetterCombatAndAdvancementsAreValid() throws IOException {
        // 1) Chimera Trial Gateway & Recipe + Chimera Core Recipe
        Path chimeraTrial = GATEWAYS_DIR.resolve("chimera_trial.json");
        assertTrue(Files.exists(chimeraTrial), "Missing chimera_trial.json");
        JsonObject trialJson = JsonParser.parseString(Files.readString(chimeraTrial, StandardCharsets.UTF_8)).getAsJsonObject();
        assertTrue(hasGatewaysModCondition(trialJson));
        assertEquals(4, trialJson.getAsJsonArray("waves").size());
        assertTrue(Files.readString(chimeraTrial, StandardCharsets.UTF_8).contains("ali_gateway_finale:chimera_trial"));

        Path trialRecipe = Path.of("src/main/resources/data/tensura_ali_addon/recipe/gateway_chimera_trial.json");
        assertTrue(Files.exists(trialRecipe), "Missing gateway_chimera_trial.json");
        JsonObject trialRecipeJson = JsonParser.parseString(Files.readString(trialRecipe, StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals("tensura_ali_addon:chimera_trial", trialRecipeJson.get("gateway").getAsString());

        Path coreRecipe = Path.of("src/main/resources/data/tensura_ali_addon/recipe/chimera_core.json");
        assertTrue(Files.exists(coreRecipe), "Missing chimera_core.json recipe");
        String coreRaw = Files.readString(coreRecipe, StandardCharsets.UTF_8);
        assertTrue(coreRaw.contains("tensura_ali_addon:gateway_heart"));
        assertTrue(coreRaw.contains("tensura_ali_addon:chimeric_marrow"));
        assertTrue(coreRaw.contains("tensura_ali_addon:chimera_core"));

        // 2) Better Combat data-driven weapon attributes & weapon tags
        Path bcBlade = Path.of("src/main/resources/data/tensura_ali_addon/weapon_attributes/chimeric_blade.json");
        Path bcGreatsword = Path.of("src/main/resources/data/tensura_ali_addon/weapon_attributes/chimeric_greatsword.json");
        Path bcClaw = Path.of("src/main/resources/data/tensura_ali_addon/weapon_attributes/chimeric_claw.json");
        JsonObject bladeObj = JsonParser.parseString(Files.readString(bcBlade, StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals("bettercombat:katana", bladeObj.get("parent").getAsString());
        assertFalse(bladeObj.getAsJsonObject("attributes").get("two_handed").getAsBoolean(),
                "Flesh Razor must be one-handed in Better Combat so it works with Rib Aegis in offhand");
        assertEquals("bettercombat:claymore", JsonParser.parseString(Files.readString(bcGreatsword, StandardCharsets.UTF_8))
                .getAsJsonObject().get("parent").getAsString());
        assertEquals("bettercombat:claw", JsonParser.parseString(Files.readString(bcClaw, StandardCharsets.UTF_8))
                .getAsJsonObject().get("parent").getAsString());
        assertTrue(Files.readString(Path.of("src/main/resources/data/minecraft/tags/item/swords.json"), StandardCharsets.UTF_8)
                .contains("tensura_ali_addon:chimeric_blade"));

        // 3) GeckoLib 3D Chimera bone exoskeleton model, animation & texture
        Path geo = Path.of("src/main/resources/assets/tensura_ali_addon/geo/chimera_ornament.geo.json");
        Path anim = Path.of("src/main/resources/assets/tensura_ali_addon/animations/chimera_ornament.animation.json");
        Path tex = Path.of("src/main/resources/assets/tensura_ali_addon/textures/entity/chimera_ornament.png");
        assertTrue(Files.exists(geo) && Files.exists(anim) && Files.exists(tex));
        String geoRaw = Files.readString(geo, StandardCharsets.UTF_8);
        assertTrue(geoRaw.contains("\"ribcage_ribs\"") && geoRaw.contains("\"wing_left\"") && geoRaw.contains("\"wing_right\""));
        JsonParser.parseString(Files.readString(anim, StandardCharsets.UTF_8)).getAsJsonObject();

        // 4) 3 Chimera Advancements
        for (String adv : List.of("chimera_origin.json", "chimeric_predator.json", "absolute_being.json")) {
            Path advPath = Path.of("src/main/resources/data/tensura_ali_addon/advancement").resolve(adv);
            assertTrue(Files.exists(advPath), () -> "Missing advancement: " + adv);
            JsonObject advObj = JsonParser.parseString(Files.readString(advPath, StandardCharsets.UTF_8)).getAsJsonObject();
            assertNotNull(advObj.getAsJsonObject("display"));
        }
    }

    @Test
    void geckoLibModelsAvoidSubPixelBoxUvAndZeroAreaFaces() throws IOException {
        Path geoRoot = Path.of("src/main/resources/assets/tensura_ali_addon/geo");
        List<Path> geoFiles;
        try (Stream<Path> stream = Files.walk(geoRoot)) {
            geoFiles = stream.filter(p -> p.getFileName().toString().endsWith(".geo.json")).toList();
        }
        assertFalse(geoFiles.isEmpty(), "Expected GeckoLib .geo.json models");

        for (Path geoPath : geoFiles) {
            JsonObject root = JsonParser.parseString(Files.readString(geoPath, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject geom = root.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            JsonObject desc = geom.getAsJsonObject("description");
            int texW = desc.get("texture_width").getAsInt();
            int texH = desc.get("texture_height").getAsInt();

            for (JsonElement boneEl : geom.getAsJsonArray("bones")) {
                JsonObject bone = boneEl.getAsJsonObject();
                if (!bone.has("cubes")) {
                    continue;
                }
                for (JsonElement cubeEl : bone.getAsJsonArray("cubes")) {
                    JsonObject cube = cubeEl.getAsJsonObject();
                    JsonArray size = cube.getAsJsonArray("size");
                    boolean subPixel = size.get(0).getAsDouble() < 1.0
                            || size.get(1).getAsDouble() < 1.0
                            || size.get(2).getAsDouble() < 1.0;
                    JsonElement uv = cube.get("uv");
                    assertNotNull(uv, () -> "Missing uv in " + geoPath.getFileName());
                    if (subPixel) {
                        assertTrue(uv.isJsonObject(), () ->
                                "Sub-1px cube in " + geoPath.getFileName() + " (" + bone.get("name").getAsString()
                                        + ") must use Per-Face UV to avoid Sodium/Iris seam static");
                    }
                    if (uv.isJsonObject()) {
                        JsonObject faces = uv.getAsJsonObject();
                        for (String faceName : List.of("north", "south", "east", "west", "up", "down")) {
                            assertTrue(faces.has(faceName), () ->
                                    "Missing face '" + faceName + "' in " + geoPath.getFileName());
                            JsonObject face = faces.getAsJsonObject(faceName);
                            JsonArray fUv = face.getAsJsonArray("uv");
                            JsonArray fSize = face.getAsJsonArray("uv_size");
                            double u = fUv.get(0).getAsDouble();
                            double v = fUv.get(1).getAsDouble();
                            double w = fSize.get(0).getAsDouble();
                            double h = fSize.get(1).getAsDouble();
                            assertTrue(w != 0.0 && h != 0.0, () ->
                                    "Zero-area UV face '" + faceName + "' in " + geoPath.getFileName());
                            assertTrue(u >= 0 && u <= texW && (u + w) >= 0 && (u + w) <= texW
                                            && v >= 0 && v <= texH && (v + h) >= 0 && (v + h) <= texH,
                                    () -> "Out-of-bounds UV on '" + faceName + "' in " + geoPath.getFileName());
                        }
                    }
                }
            }
        }
    }

    @Test
    void roadmapDocuments180Tier1AndFutureTier2And3Stages() throws IOException {
        String roadmap = Files.readString(ROADMAP_MD, StandardCharsets.UTF_8);

        assertTrue(roadmap.contains("1.9.3"), "ROADMAP.md should document v1.9.3");
        assertTrue(roadmap.contains("colossus_forge_trial"), "ROADMAP.md should mention colossus_forge_trial");
        assertTrue(roadmap.contains("/aliran progress relics"),
                "ROADMAP.md should document /aliran progress relics");
    }

    private static boolean hasGatewaysModCondition(JsonObject root) {
        JsonArray conditions = root.getAsJsonArray("neoforge:conditions");
        if (conditions == null) {
            return false;
        }
        for (JsonElement elem : conditions) {
            JsonObject cond = elem.getAsJsonObject();
            if ("neoforge:mod_loaded".equals(cond.get("type").getAsString())
                    && "gateways".equals(cond.get("modid").getAsString())) {
                return true;
            }
        }
        return false;
    }

    private static void assertValidLangEntry(JsonObject langJson, String key, String fileName) {
        assertTrue(langJson.has(key), () -> "Missing key '" + key + "' in " + fileName);
        String value = langJson.get(key).getAsString();
        assertFalse(value.isBlank(), () -> "Blank value for '" + key + "' in " + fileName);
        assertFalse(containsEmojiOrSymbol(value),
                () -> "Emoji or disallowed symbol found in '" + key + "' (" + fileName + "): " + value);
    }

    private static boolean containsEmojiOrSymbol(String text) {
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);

            if (Character.isSurrogate((char) cp) || cp > 0xFFFF) {
                return true;
            }
            if ((cp >= 0x2600 && cp <= 0x27BF)
                    || (cp >= 0x2300 && cp <= 0x23FF)
                    || (cp >= 0x2B00 && cp <= 0x2BFF)
                    || cp == 0xFE0F
                    || cp == 0x200D) {
                return true;
            }
        }
        return false;
    }
}
