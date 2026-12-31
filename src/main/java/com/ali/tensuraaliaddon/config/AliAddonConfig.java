package com.ali.tensuraaliaddon.config;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class AliAddonConfig {
    public static final ModConfigSpec SPEC;

    // General adaptation behavior & modpack compatibility
    public static final ModConfigSpec.IntValue ADAPTATION_COOLDOWN_TICKS;
    public static final ModConfigSpec.BooleanValue ADAPT_FROM_STATUS_EFFECTS;
    public static final ModConfigSpec.BooleanValue INCLUDE_PAIN_RESISTANCE;
    public static final ModConfigSpec.BooleanValue AUTO_TOGGLE_ON_LEARN;
    public static final ModConfigSpec.BooleanValue SEND_PROGRESS_ACTIONBAR;
    public static final ModConfigSpec.BooleanValue INJECT_CUSTOM_RACES_INTO_REINCARNATION;

    // Unique Skill: Adaptive Resistance (Resistances only — Nullifications require Lord of Adaptation)
    public static final ModConfigSpec.IntValue UNIQUE_HITS_TO_UNLOCK_RESISTANCE;
    public static final ModConfigSpec.DoubleValue UNIQUE_ADAPTING_HIT_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue UNIQUE_MP_COST_PER_ADAPTATION;
    public static final ModConfigSpec.IntValue UNIQUE_MAX_MASTERY;
    public static final ModConfigSpec.BooleanValue UNIQUE_EVOLVE_ON_AWAKENING;
    public static final ModConfigSpec.BooleanValue UNIQUE_REQUIRE_AWAKENED_OR_MASTERED_TO_EVOLVE;
    public static final ModConfigSpec.DoubleValue UNIQUE_EVOLVE_MIN_EP;
    public static final ModConfigSpec.IntValue UNIQUE_EVOLVE_MIN_RESISTANCES;

    // Ultimate Skill: Lord of Adaptation
    public static final ModConfigSpec.IntValue ULTIMATE_HITS_TO_UNLOCK_RESISTANCE;
    public static final ModConfigSpec.IntValue ULTIMATE_HITS_TO_EVOLVE_NULLIFICATION;
    public static final ModConfigSpec.DoubleValue ULTIMATE_ADAPTING_HIT_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue ULTIMATE_HEAL_ON_COMPLETE_PERCENT;
    public static final ModConfigSpec.DoubleValue ULTIMATE_MP_COST_PER_ADAPTATION;
    public static final ModConfigSpec.DoubleValue ULTIMATE_SURGE_MP_COST;
    public static final ModConfigSpec.IntValue ULTIMATE_SURGE_COOLDOWN_SECONDS;
    public static final ModConfigSpec.IntValue ULTIMATE_SURGE_MAX_EVOLUTIONS;

    // Unique Skill: Usurping Possession (pre-evolution of Lord of Possession)
    public static final ModConfigSpec.BooleanValue USURPING_POSSESSION_REPLACE_BASE;
    public static final ModConfigSpec.BooleanValue USURPING_POSSESSION_REQUIRE_ABSORB_MASTERED;
    public static final ModConfigSpec.BooleanValue USURPING_POSSESSION_REQUIRE_SEED_OR_EGG;
    public static final ModConfigSpec.DoubleValue USURPING_POSSESSION_MIN_EP;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> USURPING_POSSESSION_REQUIRED_SKILLS;
    public static final ModConfigSpec.DoubleValue USURPING_POSSESSION_RANGE;
    public static final ModConfigSpec.DoubleValue USURPING_POSSESSION_MAX_HEALTH_CAP;
    public static final ModConfigSpec.DoubleValue USURPING_POSSESSION_MAX_ATTACK_CAP;
    public static final ModConfigSpec.DoubleValue USURPING_POSSESSION_MP_COST;
    public static final ModConfigSpec.IntValue USURPING_POSSESSION_COOLDOWN_SECONDS;
    public static final ModConfigSpec.IntValue USURPING_POSSESSION_BODY_DESPAWN_SECONDS;
    public static final ModConfigSpec.BooleanValue USURPING_POSSESSION_ABSORB_RESISTANCES;

    // Ultimate Skill: Lord of Possession
    public static final ModConfigSpec.BooleanValue POSSESSION_EVO_REQUIRE_UNIQUE_MASTERED;
    public static final ModConfigSpec.DoubleValue POSSESSION_EVO_MIN_EP;
    public static final ModConfigSpec.IntValue POSSESSION_EVO_MIN_ABSORBED_SKILLS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> POSSESSION_EVO_REQUIRED_SKILLS;
    public static final ModConfigSpec.BooleanValue POSSESSION_EVO_REPLACE_BASE_SKILL;
    public static final ModConfigSpec.DoubleValue POSSESSION_EVO_RANGE;
    public static final ModConfigSpec.DoubleValue POSSESSION_EVO_HP_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue POSSESSION_EVO_SHP_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue POSSESSION_EVO_EP_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue POSSESSION_EVO_BYPASS_SPIRITUAL_NULLIFICATION;
    public static final ModConfigSpec.DoubleValue POSSESSION_EVO_NULLIFICATION_PENALTY;
    public static final ModConfigSpec.DoubleValue POSSESSION_EVO_MAX_HEALTH_CAP;
    public static final ModConfigSpec.DoubleValue POSSESSION_EVO_MAX_ATTACK_CAP;
    public static final ModConfigSpec.DoubleValue POSSESSION_EVO_MP_COST;
    public static final ModConfigSpec.IntValue POSSESSION_EVO_COOLDOWN_SECONDS;
    public static final ModConfigSpec.IntValue POSSESSION_EVO_BODY_DESPAWN_SECONDS;
    public static final ModConfigSpec.BooleanValue POSSESSION_EVO_RESPECT_NO_PLUNDERING_TAG;
    public static final ModConfigSpec.BooleanValue POSSESSION_EVO_PRESERVE_TARGET_MASTERY;
    public static final ModConfigSpec.BooleanValue POSSESSION_REQUIRE_TARGET_PLAYER_POSSESSION_SKILL;

    // Ultimate Skill: Lord of Command (Commander + Spearhead)
    public static final ModConfigSpec.BooleanValue COMMAND_EVO_REQUIRE_AWAKENING;
    public static final ModConfigSpec.DoubleValue COMMAND_EVO_MIN_EP;
    public static final ModConfigSpec.BooleanValue COMMAND_EVO_REPLACE_BASE_SKILLS;
    public static final ModConfigSpec.DoubleValue COMMAND_EVO_AURA_RADIUS;
    public static final ModConfigSpec.BooleanValue COMMAND_EVO_INSPIRE_ALL_ALLIES;
    public static final ModConfigSpec.DoubleValue COMMAND_EVO_CHANT_SPEED;
    public static final ModConfigSpec.DoubleValue COMMAND_EVO_RESISTANCE_DEGRADATION;
    public static final ModConfigSpec.DoubleValue COMMAND_EVO_MELEE_DODGE;
    public static final ModConfigSpec.DoubleValue COMMAND_EVO_PROJECTILE_DODGE;
    public static final ModConfigSpec.DoubleValue COMMAND_EVO_DODGE_NEGATION;
    public static final ModConfigSpec.DoubleValue COMMAND_EVO_FALLEN_RANGE;
    public static final ModConfigSpec.DoubleValue COMMAND_EVO_RALLY_MP_COST;
    public static final ModConfigSpec.IntValue COMMAND_EVO_RALLY_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue COMMAND_EVO_RALLY_HEAL_PERCENT;
    public static final ModConfigSpec.IntValue COMMAND_EVO_RALLY_DURATION_SECONDS;

    // Acquisition Triggers & Reincarnation Pool for Unique Skill: Adaptive Resistance
    public static final ModConfigSpec.BooleanValue ADD_ADAPTIVE_RESISTANCE_TO_REINCARNATION;
    public static final ModConfigSpec.BooleanValue TRIGGERS_ENABLED;
    public static final ModConfigSpec.BooleanValue TRIGGERS_ALLOW_CREATIVE;
    public static final ModConfigSpec.BooleanValue TRIGGER_RESISTANCE_COUNT_ENABLED;
    public static final ModConfigSpec.IntValue TRIGGER_RESISTANCE_COUNT_REQUIRED;
    public static final ModConfigSpec.BooleanValue TRIGGER_DISTINCT_DAMAGE_ENABLED;
    public static final ModConfigSpec.IntValue TRIGGER_DISTINCT_DAMAGE_TYPES_REQUIRED;
    public static final ModConfigSpec.BooleanValue TRIGGER_NEAR_DEATH_ENABLED;
    public static final ModConfigSpec.IntValue TRIGGER_NEAR_DEATH_COUNT_REQUIRED;
    public static final ModConfigSpec.DoubleValue TRIGGER_NEAR_DEATH_HP_THRESHOLD;
    public static final ModConfigSpec.IntValue TRIGGER_NEAR_DEATH_COOLDOWN_TICKS;
    public static final ModConfigSpec.BooleanValue TRIGGER_SIMULTANEOUS_DEBUFFS_ENABLED;
    public static final ModConfigSpec.IntValue TRIGGER_SIMULTANEOUS_DEBUFFS_REQUIRED;

    // Gateway Mob & Unique / Boss Scaling & Advancement Locks
    public static final ModConfigSpec.BooleanValue GATEWAY_ADVANCEMENT_LOCK_ENABLED;
    public static final ModConfigSpec.BooleanValue GATEWAY_SCALING_ENABLED;
    public static final ModConfigSpec.BooleanValue GATEWAY_SCALING_USE_BASE_OPERATION;
    public static final ModConfigSpec.BooleanValue GATEWAY_GRANT_RESISTANCES;
    public static final ModConfigSpec.BooleanValue GATEWAY_GRANT_COMBAT_SKILLS;
    public static final ModConfigSpec.DoubleValue GATEWAY_COMMON_HP_BONUS_PER_WAVE;
    public static final ModConfigSpec.DoubleValue GATEWAY_COMMON_ATK_BONUS_PER_WAVE;
    public static final ModConfigSpec.DoubleValue GATEWAY_COMMON_EP_BONUS_PER_WAVE;
    public static final ModConfigSpec.DoubleValue GATEWAY_COMMON_ARMOR_PER_WAVE;
    public static final ModConfigSpec.DoubleValue GATEWAY_UNIQUE_HP_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue GATEWAY_UNIQUE_ATK_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue GATEWAY_UNIQUE_EP_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue GATEWAY_UNIQUE_ARMOR_BONUS;
    public static final ModConfigSpec.DoubleValue GATEWAY_UNIQUE_TOUGHNESS_BONUS;
    public static final ModConfigSpec.DoubleValue GATEWAY_UNIQUE_KNOCKBACK_RESIST;
    public static final ModConfigSpec.DoubleValue GATEWAY_UNIQUE_SPEED_BONUS;
    public static final ModConfigSpec.DoubleValue GATEWAY_MID_HP_BONUS_PER_WAVE;
    public static final ModConfigSpec.DoubleValue GATEWAY_MID_ATK_BONUS_PER_WAVE;
    public static final ModConfigSpec.DoubleValue GATEWAY_MID_EP_BONUS_PER_WAVE;
    public static final ModConfigSpec.DoubleValue GATEWAY_BOSS_HP_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue GATEWAY_BOSS_ATK_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue GATEWAY_BOSS_EP_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue GATEWAY_BOSS_ARMOR_BONUS;
    public static final ModConfigSpec.DoubleValue GATEWAY_BOSS_TOUGHNESS_BONUS;

    // Relics & Curios Integration
    public static final ModConfigSpec.BooleanValue RELICS_ENABLED;
    public static final ModConfigSpec.BooleanValue RELICS_OFFHAND_FALLBACK;
    public static final ModConfigSpec.BooleanValue RELICS_RENDER_VISUALS;
    public static final ModConfigSpec.DoubleValue RELIC_ADAPTATION_HIT_REDUCTION;
    public static final ModConfigSpec.DoubleValue RELIC_ADAPTATION_DAMAGE_TAKEN_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_USURPER_RANGE_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_USURPER_MP_COST_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_SOVEREIGN_AURA_RADIUS_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_SOVEREIGN_RALLY_COOLDOWN_REDUCTION;
    public static final ModConfigSpec.DoubleValue RELIC_SOVEREIGN_CHANT_SPEED_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_SOVEREIGN_ATTACK_PENALTY;
    public static final ModConfigSpec.DoubleValue RELIC_SOVEREIGN_RALLY_MP_PENALTY;
    public static final ModConfigSpec.DoubleValue RELIC_MAGICULE_CORE_MAX_EP_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_MAGICULE_CORE_REGEN_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_MAGICULE_CORE_HP_PENALTY;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_MAX_EP_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_REGEN_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_ARMOR_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_TOUGHNESS_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_CHANT_SPEED_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_ADAPTATION_HIT_REDUCTION;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_POSSESSION_RANGE_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_POSSESSION_THRESHOLD_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_AURA_RADIUS_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_RALLY_COOLDOWN_REDUCTION;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_SHADOW_STORAGE_RANGE_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_SHADOW_MP_REDUCTION;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_SHADOW_WARP_CD_REDUCTION;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_SHADOW_AMBUSH_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_SHADOW_HEAL_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_UMBRAL_CLOAK_STORAGE_RANGE_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_UMBRAL_CLOAK_MP_COST_REDUCTION;
    public static final ModConfigSpec.DoubleValue RELIC_UMBRAL_CLOAK_WARP_CD_REDUCTION;
    public static final ModConfigSpec.DoubleValue RELIC_UMBRAL_CLOAK_AMBUSH_DAMAGE_BONUS;
    public static final ModConfigSpec.IntValue RELIC_UMBRAL_CLOAK_AMBUSH_EXTRA_TICKS;
    public static final ModConfigSpec.DoubleValue RELIC_UMBRAL_CLOAK_SHADOW_HEAL_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_UMBRAL_CLOAK_SUNLIGHT_DAMAGE_PENALTY;
    public static final ModConfigSpec.DoubleValue RELIC_UMBRAL_CLOAK_ARMOR_PENALTY;
    public static final ModConfigSpec.DoubleValue RELIC_ARTIFICE_COOLDOWN_REDUCTION;
    public static final ModConfigSpec.DoubleValue RELIC_ARTIFICE_MP_REDUCTION;
    public static final ModConfigSpec.DoubleValue RELIC_ARTIFICE_XP_BONUS;
    public static final ModConfigSpec.DoubleValue RELIC_ARTIFICE_OTHER_MP_PENALTY;
    public static final ModConfigSpec.DoubleValue RELIC_ARTIFICE_ATTACK_SPEED_PENALTY;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_ARTIFICE_CD_REDUCTION;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_ARTIFICE_MP_REDUCTION;
    public static final ModConfigSpec.DoubleValue RELIC_CROWN_XP_BONUS;

    // Space & Shadow Line: Shadow Sovereign (Unique) -> Lord of Shadows (Ultimate)
    public static final ModConfigSpec.BooleanValue SHADOW_UNIQUE_REPLACE_BASE;
    public static final ModConfigSpec.BooleanValue SHADOW_UNIQUE_REQUIRE_SEED_OR_EGG;
    public static final ModConfigSpec.DoubleValue SHADOW_UNIQUE_MIN_EP;
    public static final ModConfigSpec.BooleanValue SHADOW_UNIQUE_REQUIRE_BLACK_FLAME;
    public static final ModConfigSpec.DoubleValue SHADOW_UNIQUE_STEP_MP_COST;
    public static final ModConfigSpec.DoubleValue SHADOW_UNIQUE_STEP_RANGE;
    public static final ModConfigSpec.DoubleValue SHADOW_UNIQUE_STORAGE_RANGE;
    public static final ModConfigSpec.DoubleValue SHADOW_UNIQUE_BLINK_RANGE;
    public static final ModConfigSpec.DoubleValue SHADOW_UNIQUE_AMBUSH_BONUS;
    public static final ModConfigSpec.IntValue SHADOW_UNIQUE_WARP_CHARGE_TICKS;
    public static final ModConfigSpec.IntValue SHADOW_UNIQUE_WARP_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue SHADOW_UNIQUE_WARP_COST_MULTIPLIER;

    public static final ModConfigSpec.BooleanValue SHADOW_ULTIMATE_REPLACE_UNIQUE;
    public static final ModConfigSpec.DoubleValue SHADOW_ULTIMATE_MIN_EP;
    public static final ModConfigSpec.BooleanValue SHADOW_ULTIMATE_REQUIRE_SPATIAL_DOMINATION_MASTERED;
    public static final ModConfigSpec.DoubleValue SHADOW_ULTIMATE_STEP_MP_COST;
    public static final ModConfigSpec.DoubleValue SHADOW_ULTIMATE_STEP_RANGE;
    public static final ModConfigSpec.DoubleValue SHADOW_ULTIMATE_STORAGE_RANGE;
    public static final ModConfigSpec.DoubleValue SHADOW_ULTIMATE_ARMY_AREA_RANGE;
    public static final ModConfigSpec.DoubleValue SHADOW_ULTIMATE_SHADOW_HEAL_PERCENT;
    public static final ModConfigSpec.DoubleValue SHADOW_ULTIMATE_BLINK_RANGE;
    public static final ModConfigSpec.DoubleValue SHADOW_ULTIMATE_AMBUSH_BONUS;
    public static final ModConfigSpec.IntValue SHADOW_ULTIMATE_WARP_CHARGE_TICKS;
    public static final ModConfigSpec.IntValue SHADOW_ULTIMATE_WARP_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue SHADOW_ULTIMATE_WARP_COST_MULTIPLIER;

    // Race: The Adapter (Pure Adaptation Challenge Race)
    public static final ModConfigSpec.BooleanValue ADAPTER_ADD_TO_STARTING_RACES;
    public static final ModConfigSpec.BooleanValue ADAPTER_ENFORCE_PURE_RESTRICTION;
    public static final ModConfigSpec.BooleanValue ADAPTER_RENDER_WHEEL;
    public static final ModConfigSpec.DoubleValue ADAPTER_STAGE1_HIT_REDUCTION;
    public static final ModConfigSpec.DoubleValue ADAPTER_STAGE2_HIT_REDUCTION;
    public static final ModConfigSpec.DoubleValue ADAPTER_STAGE3_HIT_REDUCTION;
    public static final ModConfigSpec.DoubleValue ADAPTER_STAGE4_HIT_REDUCTION;
    public static final ModConfigSpec.IntValue ADAPTER_PULSE_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue ADAPTER_PULSE_MP_COST_PER_STAGE;
    public static final ModConfigSpec.DoubleValue ADAPTER_EVO2_EP;
    public static final ModConfigSpec.IntValue ADAPTER_EVO2_RESISTANCES;
    public static final ModConfigSpec.DoubleValue ADAPTER_EVO3_EP;
    public static final ModConfigSpec.IntValue ADAPTER_EVO3_RESISTANCES;
    public static final ModConfigSpec.DoubleValue ADAPTER_EVO4_EP;
    public static final ModConfigSpec.IntValue ADAPTER_EVO4_NULLIFICATIONS;

    // Race: Construct of Magicule (Magisteel Automaton -> Arcane Golem -> Sovereign Construct -> Divine Automaton)
    public static final ModConfigSpec.BooleanValue CONSTRUCT_ADD_TO_STARTING_RACES;
    public static final ModConfigSpec.BooleanValue CONSTRUCT_RENDER_CORE;
    public static final ModConfigSpec.BooleanValue CONSTRUCT_CORE_MAINTENANCE_ENABLED;
    public static final ModConfigSpec.BooleanValue CONSTRUCT_ALLOW_FOOD_BUFFS;
    public static final ModConfigSpec.DoubleValue CONSTRUCT_VULNERABILITY_BONUS;
    public static final ModConfigSpec.DoubleValue CONSTRUCT_PHYSICAL_MITIGATION_PER_STAGE;
    public static final ModConfigSpec.DoubleValue CONSTRUCT_STAGE1_FORGE_REDUCTION;
    public static final ModConfigSpec.DoubleValue CONSTRUCT_STAGE2_FORGE_REDUCTION;
    public static final ModConfigSpec.DoubleValue CONSTRUCT_STAGE3_FORGE_REDUCTION;
    public static final ModConfigSpec.DoubleValue CONSTRUCT_STAGE4_FORGE_REDUCTION;
    public static final ModConfigSpec.IntValue CONSTRUCT_OVERLOAD_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue CONSTRUCT_OVERLOAD_MP_COST_PER_STAGE;
    public static final ModConfigSpec.DoubleValue CONSTRUCT_EVO2_EP;
    public static final ModConfigSpec.IntValue CONSTRUCT_EVO2_RESISTANCES;
    public static final ModConfigSpec.DoubleValue CONSTRUCT_EVO3_EP;
    public static final ModConfigSpec.IntValue CONSTRUCT_EVO3_RESISTANCES;
    public static final ModConfigSpec.DoubleValue CONSTRUCT_EVO4_EP;
    public static final ModConfigSpec.IntValue CONSTRUCT_EVO4_RESISTANCES;

    // Race: Shadowborn (Shadowkin -> Phantom Stalker -> Umbral Lord -> Abyssal Sovereign)
    public static final ModConfigSpec.BooleanValue SHADOWBORN_ADD_TO_STARTING_RACES;
    public static final ModConfigSpec.BooleanValue SHADOWBORN_NIGHT_VISION_ENABLED;
    public static final ModConfigSpec.DoubleValue SHADOWBORN_SUNLIGHT_DAMAGE_PENALTY;
    public static final ModConfigSpec.DoubleValue SHADOWBORN_HOLY_FIRE_VULNERABILITY;
    public static final ModConfigSpec.DoubleValue SHADOWBORN_STAGE1_SHADOW_REDUCTION;
    public static final ModConfigSpec.DoubleValue SHADOWBORN_STAGE2_SHADOW_REDUCTION;
    public static final ModConfigSpec.DoubleValue SHADOWBORN_STAGE3_SHADOW_REDUCTION;
    public static final ModConfigSpec.DoubleValue SHADOWBORN_STAGE4_SHADOW_REDUCTION;
    public static final ModConfigSpec.IntValue SHADOWBORN_DOMAIN_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue SHADOWBORN_DOMAIN_MP_COST_PER_STAGE;
    public static final ModConfigSpec.DoubleValue SHADOWBORN_EVO2_EP;
    public static final ModConfigSpec.IntValue SHADOWBORN_EVO2_RESISTANCES;
    public static final ModConfigSpec.DoubleValue SHADOWBORN_EVO3_EP;
    public static final ModConfigSpec.IntValue SHADOWBORN_EVO3_RESISTANCES;
    public static final ModConfigSpec.DoubleValue SHADOWBORN_EVO4_EP;
    public static final ModConfigSpec.IntValue SHADOWBORN_EVO4_RESISTANCES;

    // Race: Astral Kin (Astral Kin -> Starborn -> Astral Sage -> Celestial Sovereign)
    public static final ModConfigSpec.BooleanValue ASTRAL_ADD_TO_STARTING_RACES;
    public static final ModConfigSpec.BooleanValue ASTRAL_RENDER_HALO;
    public static final ModConfigSpec.BooleanValue ASTRAL_SKY_DEPENDENCY_ENABLED;
    public static final ModConfigSpec.DoubleValue ASTRAL_MELEE_VULNERABILITY_BONUS;
    public static final ModConfigSpec.IntValue ASTRAL_SEAL_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue ASTRAL_SEAL_MP_COST_PER_STAGE;
    public static final ModConfigSpec.DoubleValue ASTRAL_EVO2_EP;
    public static final ModConfigSpec.IntValue ASTRAL_EVO2_RESISTANCES;
    public static final ModConfigSpec.DoubleValue ASTRAL_EVO3_EP;
    public static final ModConfigSpec.IntValue ASTRAL_EVO3_RESISTANCES;
    public static final ModConfigSpec.DoubleValue ASTRAL_EVO4_EP;
    public static final ModConfigSpec.IntValue ASTRAL_EVO4_RESISTANCES;

    // Forge & Creation Line: Lord of Artifice (Ultimate)
    public static final ModConfigSpec.BooleanValue ARTIFICE_REQUIRE_GODLY_CRAFTSMAN_MASTERED;
    public static final ModConfigSpec.BooleanValue ARTIFICE_REQUIRE_AWAKENING;
    public static final ModConfigSpec.DoubleValue ARTIFICE_MIN_EP;
    public static final ModConfigSpec.BooleanValue ARTIFICE_REPLACE_BASE_SKILLS;
    public static final ModConfigSpec.IntValue ARTIFICE_MAX_BONUS_LEVEL;
    public static final ModConfigSpec.DoubleValue ARTIFICE_CURSE_CHANCE;
    public static final ModConfigSpec.IntValue ARTIFICE_STORAGE_SLOTS;
    public static final ModConfigSpec.IntValue ARTIFICE_STORAGE_MAX_STACK;
    public static final ModConfigSpec.DoubleValue ARTIFICE_DISCOVERY_MP_COST;
    public static final ModConfigSpec.IntValue ARTIFICE_DISCOVERY_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue ARTIFICE_REPAIR_MP_COST;
    public static final ModConfigSpec.IntValue ARTIFICE_REPAIR_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue ARTIFICE_OVERFORGE_MP_COST;
    public static final ModConfigSpec.IntValue ARTIFICE_OVERFORGE_COOLDOWN_SECONDS;
    public static final ModConfigSpec.IntValue ARTIFICE_OVERFORGE_MAX_BONUS_LEVEL;
    public static final ModConfigSpec.DoubleValue ARTIFICE_EXTRACT_MP_COST;
    public static final ModConfigSpec.IntValue ARTIFICE_EXTRACT_COOLDOWN_SECONDS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ARTIFICE_ENCHANTMENT_BLACKLIST;

    // Visual Overhaul, Progress GUI & Dynamic HUD Overlay (v1.10.0)
    public static final ModConfigSpec.BooleanValue HUD_OVERLAY_ENABLED;
    public static final ModConfigSpec.ConfigValue<String> HUD_OVERLAY_POSITION;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_UMBRAL_DOMAIN;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_SHADOW_AMBUSH;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_ENV_STATE;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_ADAPTATION_PROGRESS;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_CHIMERA_SURGE;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_CHIMERA_ACTIVE_CD;
    public static final ModConfigSpec.BooleanValue GUI_SHOW_TENSURA_MENU_BUTTON;

    // Race: Spiritual Chimera (Lesser -> Greater -> Feral / Umbral / Arcane -> Apex -> Absolute Being)
    public static final ModConfigSpec.BooleanValue CHIMERA_ADD_TO_STARTING_RACES;
    public static final ModConfigSpec.BooleanValue CHIMERA_NO_PASSIVE_REGEN_EARLY;
    public static final ModConfigSpec.DoubleValue CHIMERA_SIPHON_HP_RATIO;
    public static final ModConfigSpec.DoubleValue CHIMERA_SIPHON_MP_PER_DAMAGE;
    public static final ModConfigSpec.DoubleValue CHIMERA_KILL_HARVEST_HP_FRACTION;
    public static final ModConfigSpec.DoubleValue CHIMERA_KILL_HARVEST_MP_FACTOR;
    public static final ModConfigSpec.DoubleValue CHIMERA_DEVOUR_EXECUTE_THRESHOLD;
    public static final ModConfigSpec.IntValue CHIMERA_SURGE_COOLDOWN_SECONDS;
    public static final ModConfigSpec.IntValue CHIMERA_GENOME_COMBAT_LOCK_SECONDS;
    public static final ModConfigSpec.DoubleValue CHIMERA_WEAPON_MAX_DAMAGE_BONUS;
    public static final ModConfigSpec.DoubleValue CHIMERA_WEAPON_SIPHON_BONUS_PER_TIER;
    public static final ModConfigSpec.DoubleValue CHIMERA_WEAPON_MP_COST_RATIO;
    public static final ModConfigSpec.DoubleValue CHIMERA_WEAPON_MORPH_HP_COST_RATIO;
    public static final ModConfigSpec.IntValue CHIMERA_WEAPON_MORPH_COOLDOWN_TICKS;
    public static final ModConfigSpec.DoubleValue CHIMERA_SHIELD_MP_COST_RATIO;
    public static final ModConfigSpec.IntValue CHIMERA_SHIELD_PARRY_WINDOW_TICKS;
    public static final ModConfigSpec.IntValue CHIMERA_SHIELD_PARRY_COOLDOWN_TICKS;
    public static final ModConfigSpec.DoubleValue CHIMERA_SHIELD_PARRY_SPIKE_CAP;
    public static final ModConfigSpec.DoubleValue CHIMERA_CARAPACE_PIECE_MP_COST_RATIO;
    public static final ModConfigSpec.DoubleValue CHIMERA_RETRACT_MP_REFUND_RATIO;
    public static final ModConfigSpec.DoubleValue CHIMERA_SHIFTING_MASTERY_DISCOUNT;
    public static final ModConfigSpec.DoubleValue CHIMERA_EVO2_EP;
    public static final ModConfigSpec.IntValue CHIMERA_EVO2_TRAITS;
    public static final ModConfigSpec.IntValue CHIMERA_EVO2_KILLS;
    public static final ModConfigSpec.DoubleValue CHIMERA_EVO3_EP;
    public static final ModConfigSpec.IntValue CHIMERA_EVO3_TRAITS;
    public static final ModConfigSpec.IntValue CHIMERA_EVO3_KILLS;
    public static final ModConfigSpec.DoubleValue CHIMERA_EVO4_EP;
    public static final ModConfigSpec.IntValue CHIMERA_EVO4_TRAITS;
    public static final ModConfigSpec.IntValue CHIMERA_EVO4_KILLS;
    public static final ModConfigSpec.DoubleValue CHIMERA_EVO5_EP;
    public static final ModConfigSpec.IntValue CHIMERA_EVO5_TRAITS;
    public static final ModConfigSpec.IntValue CHIMERA_EVO5_KILLS;

    // Spiritual Chimera Predation, Mimic Cell & Chimeric Predator (v2.0.3.1)
    public static final ModConfigSpec.IntValue CHIMERA_PREDATION_COOLDOWN_SECONDS;
    public static final ModConfigSpec.IntValue CHIMERA_MIMIC_BASE_DURATION_SECONDS;
    public static final ModConfigSpec.IntValue CHIMERA_MIMIC_STAGE_BONUS_SECONDS;
    public static final ModConfigSpec.IntValue CHIMERA_MIMIC_MAX_SIMULTANEOUS;
    public static final ModConfigSpec.IntValue CHIMERA_MIMIC_LIBRARY_MAX_SIZE;
    public static final ModConfigSpec.DoubleValue CHIMERA_MIMIC_REMANIFEST_MP_RATIO;
    public static final ModConfigSpec.IntValue CHIMERA_PREDATOR_UNLOCK_MIN_STAGE;
    public static final ModConfigSpec.DoubleValue CHIMERA_PREDATOR_UNLOCK_MIN_EP;
    public static final ModConfigSpec.IntValue CHIMERA_PREDATOR_UNLOCK_MIN_MIMICS;
    public static final ModConfigSpec.IntValue CHIMERA_CHIMERIC_PREDATOR_MIN_STAGE;
    public static final ModConfigSpec.DoubleValue CHIMERA_CHIMERIC_PREDATOR_MIN_EP;
    public static final ModConfigSpec.IntValue CHIMERA_CHIMERIC_PREDATOR_MIN_MIMICS;
    public static final ModConfigSpec.IntValue CHIMERA_CHIMERIC_PREDATOR_STORAGE_SLOTS;
    public static final ModConfigSpec.IntValue CHIMERA_CHIMERIC_PREDATOR_STORAGE_MAX_STACK;
    public static final ModConfigSpec.DoubleValue CHIMERA_CHIMERIC_PREDATOR_SHIFTING_DISCOUNT;
    public static final ModConfigSpec.BooleanValue CHIMERA_MILESTONES_ENABLED;
    public static final ModConfigSpec.BooleanValue CHIMERA_RENDER_ORNAMENT;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("General settings for Tensura Ali Addon (Adaptive Resistance & Lord of Adaptation)")
                .push("general");

        ADAPTATION_COOLDOWN_TICKS = builder
                .comment("Minimum ticks between adaptation triggers for the same resistance type (20 ticks = 1 second).")
                .defineInRange("adaptationCooldownTicks", 80, 0, 400);

        ADAPT_FROM_STATUS_EFFECTS = builder
                .comment("If true, receiving status effects (Poison, Paralysis, Slowness, etc.) also adapts matching resistances.")
                .define("adaptFromStatusEffects", true);

        INCLUDE_PAIN_RESISTANCE = builder
                .comment("If true, taking any damage also adapts Pain Resistance (and Pain Nullification).")
                .define("includePainResistance", true);

        AUTO_TOGGLE_ON_LEARN = builder
                .comment("If true, Adaptive Resistance and Lord of Adaptation are automatically toggled ON when learned.")
                .define("autoToggleOnLearn", true);

        SEND_PROGRESS_ACTIONBAR = builder
                .comment("If true, shows adaptation progress messages on the action bar.")
                .define("sendProgressActionbar", true);

        INJECT_CUSTOM_RACES_INTO_REINCARNATION = builder
                .comment("Master toggle for modpacks: if false, stops automatically adding Aliran Tensura Additions starter races into Tensura's reincarnation.toml so pack makers can curate starting races manually.")
                .define("injectCustomRacesIntoReincarnation", true);

        builder.pop();

        builder.comment("Settings for the Unique Skill: Adaptive Resistance (unlocks Resistances only; evolve into Lord of Adaptation for Nullifications)")
                .push("unique_skill");

        UNIQUE_HITS_TO_UNLOCK_RESISTANCE = builder
                .comment("Number of hits needed to unlock a real Tensura Resistance skill with Adaptive Resistance.")
                .defineInRange("hitsToUnlockResistance", 60, 1, 500);

        UNIQUE_ADAPTING_HIT_DAMAGE_MULTIPLIER = builder
                .comment("Damage multiplier applied to a hit that triggers adaptation (0.95 = 5% damage reduction, 1.0 = no reduction).")
                .defineInRange("adaptingHitDamageMultiplier", 0.95D, 0.0D, 1.0D);

        UNIQUE_MP_COST_PER_ADAPTATION = builder
                .comment("Magicule cost per adaptation step for Adaptive Resistance (0 = free).")
                .defineInRange("mpCostPerAdaptation", 300.0D, 0.0D, 1000000.0D);

        UNIQUE_MAX_MASTERY = builder
                .comment("Mastery points required to master Adaptive Resistance.")
                .defineInRange("maxMastery", 100, 10, 10000);

        UNIQUE_EVOLVE_ON_AWAKENING = builder
                .comment("If true, awakening as True Demon Lord or True Hero while all evolution requirements are met evolves Adaptive Resistance into Lord of Adaptation.")
                .define("evolveOnAwakening", true);

        UNIQUE_REQUIRE_AWAKENED_OR_MASTERED_TO_EVOLVE = builder
                .comment("If true, using the Evolve mode requires either mastering Adaptive Resistance OR being awakened. If false (default), requires BOTH.")
                .define("allowEvolveWithMasteryAlone", false);

        UNIQUE_EVOLVE_MIN_EP = builder
                .comment("Minimum EP required to evolve Adaptive Resistance into Lord of Adaptation (0 = no EP requirement).")
                .defineInRange("evolveMinEp", 1000000.0D, 0.0D, 1000000000.0D);

        UNIQUE_EVOLVE_MIN_RESISTANCES = builder
                .comment("Minimum number of real Tensura Resistances (including Nullifications) required to evolve Adaptive Resistance into Lord of Adaptation (0 = disabled).")
                .defineInRange("evolveMinResistances", 12, 0, 22);

        builder.pop();

        builder.comment("Settings for the Ultimate Skill: Lord of Adaptation")
                .push("ultimate_skill");

        ULTIMATE_HITS_TO_UNLOCK_RESISTANCE = builder
                .comment("Number of hits needed to unlock a real Tensura Resistance skill with Lord of Adaptation.")
                .defineInRange("hitsToUnlockResistance", 25, 1, 500);

        ULTIMATE_HITS_TO_EVOLVE_NULLIFICATION = builder
                .comment("Number of additional hits needed to evolve an unlocked Resistance into Nullification with Lord of Adaptation.")
                .defineInRange("hitsToEvolveNullification", 65, 1, 500);

        ULTIMATE_ADAPTING_HIT_DAMAGE_MULTIPLIER = builder
                .comment("Damage multiplier applied to a hit that triggers adaptation (0.85 = 15% damage reduction, 1.0 = no reduction).")
                .defineInRange("adaptingHitDamageMultiplier", 0.85D, 0.0D, 1.0D);

        ULTIMATE_HEAL_ON_COMPLETE_PERCENT = builder
                .comment("Fraction of max HP healed whenever Lord of Adaptation completes a Resistance unlock or Nullification evolution (0.02 = 2%).")
                .defineInRange("healOnCompletePercent", 0.02D, 0.0D, 1.0D);

        ULTIMATE_MP_COST_PER_ADAPTATION = builder
                .comment("Magicule cost per adaptation step for Lord of Adaptation (0 = free).")
                .defineInRange("mpCostPerAdaptation", 1000.0D, 0.0D, 1000000.0D);

        ULTIMATE_SURGE_MP_COST = builder
                .comment("Magicule cost to activate Adaptation Surge (instantly evolves in-progress or unlocked resistances to Nullification).")
                .defineInRange("surgeMpCost", 100000.0D, 0.0D, 10000000.0D);

        ULTIMATE_SURGE_COOLDOWN_SECONDS = builder
                .comment("Cooldown in seconds for Adaptation Surge.")
                .defineInRange("surgeCooldownSeconds", 300, 1, 3600);

        ULTIMATE_SURGE_MAX_EVOLUTIONS = builder
                .comment("Maximum number of Resistances evolved into Nullifications per Adaptation Surge cast (0 = all in-progress).")
                .defineInRange("surgeMaxEvolutionsPerCast", 1, 0, 22);

        builder.pop();

        builder.comment("Acquisition settings for Unique Skill: Adaptive Resistance (evolves from mastered Adaptive Pulse + all enabled survival triggers, or rolled in Reincarnation)")
                .push("acquisition_triggers");

        ADD_ADAPTIVE_RESISTANCE_TO_REINCARNATION = builder
                .comment("If true, automatically adds tensura_ali_addon:adaptive_resistance to Tensura's Reincarnation starting Unique Skill pool.")
                .define("addAdaptiveResistanceToReincarnation", true);

        TRIGGERS_ENABLED = builder
                .comment("Master switch for evolving mastered Adaptive Pulse into Adaptive Resistance when all enabled Survival triggers are completed.")
                .define("enabled", true);

        TRIGGERS_ALLOW_CREATIVE = builder
                .comment("If true, acquisition triggers can also fire for players in Creative mode.")
                .define("allowInCreative", false);

        TRIGGER_RESISTANCE_COUNT_ENABLED = builder
                .comment("Trigger 1: Awaken Adaptive Resistance when unlocking a set number of real Tensura Resistances.")
                .define("resistanceCountEnabled", true);

        TRIGGER_RESISTANCE_COUNT_REQUIRED = builder
                .comment("Number of unlocked real Tensura Resistances required for Trigger 1.")
                .defineInRange("resistanceCountRequired", 3, 1, 22);

        TRIGGER_DISTINCT_DAMAGE_ENABLED = builder
                .comment("Trigger 2A: Awaken Adaptive Resistance after surviving damage from multiple distinct resistance damage categories.")
                .define("distinctDamageTypesEnabled", true);

        TRIGGER_DISTINCT_DAMAGE_TYPES_REQUIRED = builder
                .comment("Number of distinct resistance damage types you must survive for Trigger 2A.")
                .defineInRange("distinctDamageTypesRequired", 5, 1, 20);

        TRIGGER_NEAR_DEATH_ENABLED = builder
                .comment("Trigger 2B: Awaken Adaptive Resistance after surviving near-death blows multiple times.")
                .define("nearDeathSurvivalEnabled", true);

        TRIGGER_NEAR_DEATH_COUNT_REQUIRED = builder
                .comment("Number of near-death hits you must survive for Trigger 2B.")
                .defineInRange("nearDeathCountRequired", 3, 1, 50);

        TRIGGER_NEAR_DEATH_HP_THRESHOLD = builder
                .comment("Health fraction (0.20 = 20% max HP) at or below which surviving a hit counts as a near-death survival.")
                .defineInRange("nearDeathHealthPercent", 0.20D, 0.01D, 0.90D);

        TRIGGER_NEAR_DEATH_COOLDOWN_TICKS = builder
                .comment("Minimum ticks between counting separate near-death survivals (200 ticks = 10 seconds).")
                .defineInRange("nearDeathCooldownTicks", 200, 0, 24000);

        TRIGGER_SIMULTANEOUS_DEBUFFS_ENABLED = builder
                .comment("Trigger 3: Awaken Adaptive Resistance when afflicted by multiple harmful status effects simultaneously.")
                .define("simultaneousDebuffsEnabled", true);

        TRIGGER_SIMULTANEOUS_DEBUFFS_REQUIRED = builder
                .comment("Number of simultaneous harmful status effects required for Trigger 3.")
                .defineInRange("simultaneousDebuffsRequired", 3, 1, 20);

        builder.pop();

        builder.comment("Settings for the Unique Skill: Usurping Possession (evolved from mastered Possession + Absorb and Dissolve)")
                .push("usurping_possession");

        USURPING_POSSESSION_REPLACE_BASE = builder
                .comment("If true, acquiring Usurping Possession replaces the base Intrinsic Possession skill (Absorb and Dissolve is kept).")
                .define("replaceBasePossessionUnique", true);

        USURPING_POSSESSION_REQUIRE_ABSORB_MASTERED = builder
                .comment("If true, Absorb and Dissolve must also be mastered (not just unlocked) to acquire Usurping Possession.")
                .define("requireAbsorbDissolveMastered", true);

        USURPING_POSSESSION_REQUIRE_SEED_OR_EGG = builder
                .comment("If true, requires Demon Lord Seed or Hero Egg (or already being True Demon Lord / True Hero) to acquire Usurping Possession.")
                .define("requireSeedOrEgg", true);

        USURPING_POSSESSION_MIN_EP = builder
                .comment("Minimum EP required to acquire Usurping Possession (0 = no EP requirement).")
                .defineInRange("usurpingMinEp", 200000.0D, 0.0D, 1000000000.0D);

        USURPING_POSSESSION_REQUIRED_SKILLS = builder
                .comment("Extra/mob skill IDs that must be unlocked to acquire Usurping Possession (e.g. tensura:sage, tensura:paralysing_breath, tensura:poisonous_breath).")
                .defineListAllowEmpty(
                        "requiredSkillsForUnique",
                        List.of("tensura:sage", "tensura:paralysing_breath", "tensura:poisonous_breath"),
                        () -> "tensura:sage",
                        obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null
                );

        USURPING_POSSESSION_RANGE = builder
                .comment("Maximum targeting range in blocks for Usurping Possession (base Possession is 5.0).")
                .defineInRange("usurpingRange", 8.0D, 3.0D, 32.0D);

        USURPING_POSSESSION_MAX_HEALTH_CAP = builder
                .comment("Maximum copied Max Health for Usurping Possession (base Possession is 1000.0).")
                .defineInRange("usurpingMaxHealthCap", 1500.0D, 100.0D, 100000.0D);

        USURPING_POSSESSION_MAX_ATTACK_CAP = builder
                .comment("Maximum copied Attack Damage for Usurping Possession (base Possession is 100.0).")
                .defineInRange("usurpingMaxAttackCap", 150.0D, 10.0D, 10000.0D);

        USURPING_POSSESSION_MP_COST = builder
                .comment("Magicule cost to possess a target with Usurping Possession (entering Spiritual Form and returning to your Original Body are free).")
                .defineInRange("usurpingMpCost", 1000.0D, 0.0D, 10000000.0D);

        USURPING_POSSESSION_COOLDOWN_SECONDS = builder
                .comment("Cooldown in seconds after possessing a target with Usurping Possession.")
                .defineInRange("usurpingCooldownSeconds", 10, 0, 3600);

        USURPING_POSSESSION_BODY_DESPAWN_SECONDS = builder
                .comment("Despawn timer in seconds for leftover bodies from Usurping Possession (0 = permanent, never despawns).")
                .defineInRange("usurpingBodyDespawnSeconds", 0, 0, 86400);

        USURPING_POSSESSION_ABSORB_RESISTANCES = builder
                .comment("If true, Usurping Possession also permanently absorbs Resistances. If false, absorbs non-Unique/non-Ultimate/non-Resistance skills only.")
                .define("usurpingAbsorbResistances", false);

        builder.pop();

        builder.comment("Settings for the Ultimate Skill: Lord of Possession (evolved from Usurping Possession + True Demon Lord / True Hero)")
                .push("lord_of_possession");

        POSSESSION_EVO_REQUIRE_UNIQUE_MASTERED = builder
                .comment("If true, Usurping Possession must be mastered (in addition to True Demon Lord / True Hero Awakening) to evolve into Lord of Possession.")
                .define("requireUniqueMastered", true);

        POSSESSION_EVO_MIN_EP = builder
                .comment("Minimum EP required to evolve Usurping Possession into Lord of Possession (0 = no EP requirement).")
                .defineInRange("ultimateMinEp", 1000000.0D, 0.0D, 1000000000.0D);

        POSSESSION_EVO_MIN_ABSORBED_SKILLS = builder
                .comment("Minimum number of skills permanently absorbed using Usurping Possession before evolving into Lord of Possession (0 = disabled).")
                .defineInRange("ultimateMinAbsorbedSkills", 10, 0, 500);

        POSSESSION_EVO_REQUIRED_SKILLS = builder
                .comment("Additional skill IDs required to evolve Usurping Possession into Lord of Possession (e.g. tensura:body_double).")
                .defineListAllowEmpty(
                        "requiredSkillsForUltimate",
                        List.of("tensura:body_double"),
                        () -> "tensura:body_double",
                        obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null
                );

        POSSESSION_EVO_REPLACE_BASE_SKILL = builder
                .comment("If true, evolving into Lord of Possession replaces Usurping Possession.")
                .define("replaceBasePossession", true);

        POSSESSION_EVO_RANGE = builder
                .comment("Maximum targeting range in blocks for Lord of Possession.")
                .defineInRange("range", 15.0D, 3.0D, 64.0D);

        POSSESSION_EVO_HP_MULTIPLIER = builder
                .comment("Target can be possessed if current HP is below this fraction of max HP (0.50 = 50%).")
                .defineInRange("hpMultiplier", 0.50D, 0.05D, 1.0D);

        POSSESSION_EVO_SHP_MULTIPLIER = builder
                .comment("Target can be possessed if current Spiritual Health is below this fraction of max SHP (0.50 = 50%).")
                .defineInRange("shpMultiplier", 0.50D, 0.05D, 1.0D);

        POSSESSION_EVO_EP_MULTIPLIER = builder
                .comment("Target can be possessed if target EP is below this multiple of your Max EP (1.0 = equal or lower EP).")
                .defineInRange("epMultiplier", 1.0D, 0.1D, 10.0D);

        POSSESSION_EVO_BYPASS_SPIRITUAL_NULLIFICATION = builder
                .comment("If true, Lord of Possession can still possess targets with Spiritual Attack Nullification (at a reduced threshold).")
                .define("bypassSpiritualNullification", true);

        POSSESSION_EVO_NULLIFICATION_PENALTY = builder
                .comment("Threshold multiplier applied when target has Spiritual Attack Nullification active (0.5 = thresholds halved).")
                .defineInRange("nullificationPenaltyMultiplier", 0.5D, 0.05D, 1.0D);

        POSSESSION_EVO_MAX_HEALTH_CAP = builder
                .comment("Maximum copied Max Health from a possessed target.")
                .defineInRange("maxHealthCap", 5000.0D, 100.0D, 1000000.0D);

        POSSESSION_EVO_MAX_ATTACK_CAP = builder
                .comment("Maximum copied Attack Damage from a possessed target.")
                .defineInRange("maxAttackCap", 500.0D, 10.0D, 100000.0D);

        POSSESSION_EVO_MP_COST = builder
                .comment("Magicule cost to possess a target (entering Spiritual Form and returning to your Original Body are free).")
                .defineInRange("possessionMpCost", 5000.0D, 0.0D, 10000000.0D);

        POSSESSION_EVO_COOLDOWN_SECONDS = builder
                .comment("Cooldown in seconds after possessing a target.")
                .defineInRange("cooldownSeconds", 10, 0, 3600);

        POSSESSION_EVO_BODY_DESPAWN_SECONDS = builder
                .comment("Despawn timer in seconds for leftover bodies from Lord of Possession (0 = permanent, never despawns).")
                .defineInRange("bodyDespawnSeconds", 0, 0, 86400);

        POSSESSION_EVO_RESPECT_NO_PLUNDERING_TAG = builder
                .comment("If true, skips skills in Tensura's no_plundering tag (e.g., Law Manipulation, Anti-Skill). If false, absorbs all non-Resistance, non-Ultimate skills.")
                .define("respectNoPlunderingTag", false);

        POSSESSION_EVO_PRESERVE_TARGET_MASTERY = builder
                .comment("If true, absorbed skills keep the target's positive mastery value instead of starting at 0.")
                .define("preserveTargetMastery", false);

        POSSESSION_REQUIRE_TARGET_PLAYER_POSSESSION_SKILL = builder
                .comment("If true, Usurping Possession and Lord of Possession can only possess another player if that target player also owns a Possession skill/magic (so they are not stranded in Spiritual Form).")
                .define("requireTargetPlayerPossessionSkill", true);

        builder.pop();

        builder.comment("Settings for the Ultimate Skill: Lord of Command (evolved from mastered Commander + Spearhead + Awakening + EP)")
                .push("lord_of_command");

        COMMAND_EVO_REQUIRE_AWAKENING = builder
                .comment("If true, requires True Demon Lord or True Hero Awakening in addition to mastered Commander + Spearhead to fuse into Lord of Command.")
                .define("requireAwakening", true);

        COMMAND_EVO_MIN_EP = builder
                .comment("Minimum EP required to fuse Commander + Spearhead into Lord of Command (0 = no EP requirement).")
                .defineInRange("minEp", 1000000.0D, 0.0D, 1000000000.0D);

        COMMAND_EVO_REPLACE_BASE_SKILLS = builder
                .comment("If true, evolving into Lord of Command replaces Commander and Spearhead (all their abilities are included and upgraded).")
                .define("replaceBaseSkills", true);

        COMMAND_EVO_AURA_RADIUS = builder
                .comment("Radius in blocks for Lord of Command's Spearhead + Inspiration aura, formation orders, and Sovereign Rally.")
                .defineInRange("auraRadius", 35.0D, 8.0D, 128.0D);

        COMMAND_EVO_INSPIRE_ALL_ALLIES = builder
                .comment("If true, Inspiration is granted to all nearby allies in addition to subordinates. If false, only subordinates receive Inspiration (like base Commander).")
                .define("inspireAllAllies", true);

        COMMAND_EVO_CHANT_SPEED = builder
                .comment("Chant speed multiplier granted while Lord of Command is toggled ON (base Commander is 2.0).")
                .defineInRange("chantSpeedMultiplier", 2.5D, 1.0D, 20.0D);

        COMMAND_EVO_RESISTANCE_DEGRADATION = builder
                .comment("Resistance Degradation bonus granted while Lord of Command is toggled ON (base Commander is 1.0).")
                .defineInRange("resistanceDegradation", 2.0D, 0.0D, 10.0D);

        COMMAND_EVO_MELEE_DODGE = builder
                .comment("Auto Melee Dodge Chance bonus granted while Lord of Command is toggled ON (base Commander is 10.0).")
                .defineInRange("meleeDodgeChance", 15.0D, 0.0D, 100.0D);

        COMMAND_EVO_PROJECTILE_DODGE = builder
                .comment("Auto Projectile Dodge Chance bonus granted while Lord of Command is toggled ON (base Commander is 10.0).")
                .defineInRange("projectileDodgeChance", 15.0D, 0.0D, 100.0D);

        COMMAND_EVO_DODGE_NEGATION = builder
                .comment("Dodge Negate Chance bonus granted while Lord of Command is toggled ON (base Commander is 50.0).")
                .defineInRange("dodgeNegationChance", 60.0D, 0.0D, 100.0D);

        COMMAND_EVO_FALLEN_RANGE = builder
                .comment("Maximum range in blocks to inherit skills from fallen subordinates (base Spearhead is 20.0; set to 0 for unlimited same-dimension range).")
                .defineInRange("fallenInheritRange", 35.0D, 0.0D, 512.0D);

        COMMAND_EVO_RALLY_MP_COST = builder
                .comment("Magicule cost to activate Sovereign Rally.")
                .defineInRange("rallyMpCost", 50000.0D, 0.0D, 10000000.0D);

        COMMAND_EVO_RALLY_COOLDOWN_SECONDS = builder
                .comment("Cooldown in seconds for Sovereign Rally.")
                .defineInRange("rallyCooldownSeconds", 90, 1, 3600);

        COMMAND_EVO_RALLY_HEAL_PERCENT = builder
                .comment("Fraction of max HP healed on self and nearby allies/subordinates during Sovereign Rally (0.15 = 15%).")
                .defineInRange("rallyHealPercent", 0.15D, 0.0D, 1.0D);

        COMMAND_EVO_RALLY_DURATION_SECONDS = builder
                .comment("Duration in seconds of the Sovereign Rally surge buffs.")
                .defineInRange("rallyDurationSeconds", 20, 5, 300);

        builder.pop();

        builder.comment("Attribute scaling, resistances, combat skills, and advancement locks for Aliran Tensura Additions Gateways")
                .push("gateways");

        GATEWAY_ADVANCEMENT_LOCK_ENABLED = builder
                .comment("If true, Gateways mapped to a required advancement remain locked until the opening player completes that advancement.")
                .define("gatewayAdvancementLockEnabled", true);

        GATEWAY_SCALING_ENABLED = builder
                .comment("Master switch for guaranteed attribute scaling and HP/EP refill on mod Gateway mobs.")
                .define("enableGatewayScaling", true);

        GATEWAY_SCALING_USE_BASE_OPERATION = builder
                .comment("Modpack compatibility: if true, applies Gateway HP/ATK/EP scaling with ADD_MULTIPLIED_BASE instead of ADD_MULTIPLIED_TOTAL to avoid exponential stacking with difficulty mods like Champions, L2Hostility, or Auto Leveling.")
                .define("gatewayScalingUseBaseOperation", false);

        GATEWAY_GRANT_RESISTANCES = builder
                .comment("If true, grants tiered Tensura Resistances and thematic Nullifications to Gateway elites, Uniques, and bosses.")
                .define("gatewayGrantResistances", true);

        GATEWAY_GRANT_COMBAT_SKILLS = builder
                .comment("If true, grants Tensura combat/regeneration skills (Strength, Steel Strength, Strengthen Body, Self-Regeneration) to Gateway mobs.")
                .define("gatewayGrantCombatSkills", true);

        GATEWAY_COMMON_HP_BONUS_PER_WAVE = builder
                .comment("Additive Max Health multiplier per wave for common Gateways (0.40 = +40% Wave 1, +80% Wave 2, +120% Wave 3, +160% Wave 4).")
                .defineInRange("commonWaveHealthBonusPerWave", 0.40D, 0.0D, 5.0D);

        GATEWAY_COMMON_ATK_BONUS_PER_WAVE = builder
                .comment("Additive Attack Damage multiplier per wave for common Gateways (0.25 = +25% per wave).")
                .defineInRange("commonWaveAttackBonusPerWave", 0.25D, 0.0D, 5.0D);

        GATEWAY_COMMON_EP_BONUS_PER_WAVE = builder
                .comment("Additive Magicule/Aura/SHP multiplier per wave for common Gateways (0.35 = +35% per wave).")
                .defineInRange("commonWaveEpBonusPerWave", 0.35D, 0.0D, 5.0D);

        GATEWAY_COMMON_ARMOR_PER_WAVE = builder
                .comment("Flat Armor bonus added per wave for common Gateways.")
                .defineInRange("commonWaveArmorPerWave", 3.0D, 0.0D, 20.0D);

        GATEWAY_UNIQUE_HP_MULTIPLIER = builder
                .comment("Total Max Health multiplier for Unique-monster Gateway finales (5.0 = 5x HP).")
                .defineInRange("uniqueHealthMultiplier", 5.0D, 1.0D, 50.0D);

        GATEWAY_UNIQUE_ATK_MULTIPLIER = builder
                .comment("Total Attack Damage multiplier for Unique-monster Gateway finales (3.0 = 3x Attack).")
                .defineInRange("uniqueAttackMultiplier", 3.0D, 1.0D, 25.0D);

        GATEWAY_UNIQUE_EP_MULTIPLIER = builder
                .comment("Total Magicule, Aura, and Spiritual Health multiplier for Unique-monster Gateway finales (4.0 = 4x EP/SHP).")
                .defineInRange("uniqueEpMultiplier", 4.0D, 1.0D, 50.0D);

        GATEWAY_UNIQUE_ARMOR_BONUS = builder
                .comment("Flat Armor bonus for Unique-monster Gateway finales.")
                .defineInRange("uniqueArmorBonus", 14.0D, 0.0D, 50.0D);

        GATEWAY_UNIQUE_TOUGHNESS_BONUS = builder
                .comment("Flat Armor Toughness bonus for Unique-monster Gateway finales.")
                .defineInRange("uniqueArmorToughnessBonus", 8.0D, 0.0D, 30.0D);

        GATEWAY_UNIQUE_KNOCKBACK_RESIST = builder
                .comment("Knockback Resistance added to Unique-monster Gateway finales (0.65 = 65%).")
                .defineInRange("uniqueKnockbackResistance", 0.65D, 0.0D, 1.0D);

        GATEWAY_UNIQUE_SPEED_BONUS = builder
                .comment("Movement Speed bonus multiplier for Unique-monster Gateway finales (0.15 = +15%).")
                .defineInRange("uniqueMoveSpeedBonus", 0.15D, 0.0D, 1.5D);

        GATEWAY_MID_HP_BONUS_PER_WAVE = builder
                .comment("Additive Max Health multiplier per wave for mid/late-game Gateway support waves (0.25 = +25% per wave).")
                .defineInRange("midWaveHealthBonusPerWave", 0.25D, 0.0D, 5.0D);

        GATEWAY_MID_ATK_BONUS_PER_WAVE = builder
                .comment("Additive Attack Damage multiplier per wave for mid/late-game Gateway support waves (0.15 = +15% per wave).")
                .defineInRange("midWaveAttackBonusPerWave", 0.15D, 0.0D, 5.0D);

        GATEWAY_MID_EP_BONUS_PER_WAVE = builder
                .comment("Additive Magicule/Aura/SHP multiplier per wave for mid/late-game Gateway support waves (0.25 = +25% per wave).")
                .defineInRange("midWaveEpBonusPerWave", 0.25D, 0.0D, 5.0D);

        GATEWAY_BOSS_HP_MULTIPLIER = builder
                .comment("Total Max Health multiplier for Mid/Late Gateway bosses (2.2 = 2.2x HP).")
                .defineInRange("bossHealthMultiplier", 2.2D, 1.0D, 25.0D);

        GATEWAY_BOSS_ATK_MULTIPLIER = builder
                .comment("Total Attack Damage multiplier for Mid/Late Gateway bosses (1.6 = 1.6x Attack).")
                .defineInRange("bossAttackMultiplier", 1.6D, 1.0D, 15.0D);

        GATEWAY_BOSS_EP_MULTIPLIER = builder
                .comment("Total Magicule, Aura, and Spiritual Health multiplier for Mid/Late Gateway bosses (2.0 = 2x EP/SHP).")
                .defineInRange("bossEpMultiplier", 2.0D, 1.0D, 25.0D);

        GATEWAY_BOSS_ARMOR_BONUS = builder
                .comment("Flat Armor bonus for Mid/Late Gateway bosses.")
                .defineInRange("bossArmorBonus", 10.0D, 0.0D, 50.0D);

        GATEWAY_BOSS_TOUGHNESS_BONUS = builder
                .comment("Flat Armor Toughness bonus for Mid/Late Gateway bosses.")
                .defineInRange("bossArmorToughnessBonus", 6.0D, 0.0D, 30.0D);

        builder.pop();

        builder.comment("Settings for Gateway Relics & Optional Curios API Integration")
                .push("relics");

        RELICS_ENABLED = builder
                .comment("Master switch for all Relic bonuses and drawbacks.")
                .define("relicsEnabled", true);

        RELICS_OFFHAND_FALLBACK = builder
                .comment("If true, Relics also work when held in the Offhand. Disabled by default now that Curios API is required.")
                .define("relicsOffhandFallback", false);

        RELICS_RENDER_VISUALS = builder
                .comment("If true, renders 3D visual models for equipped Curios Relics on players (Crown, Umbral Cloak, Insignia, Seal, Charm, Magicule Core).")
                .define("renderEquippedRelics", true);

        RELIC_ADAPTATION_HIT_REDUCTION = builder
                .comment("Adaptation Charm bonus: fraction of required adaptation hits reduced (0.10 = -10% hits needed).")
                .defineInRange("adaptationCharmHitReduction", 0.10D, 0.0D, 0.75D);

        RELIC_ADAPTATION_DAMAGE_TAKEN_BONUS = builder
                .comment("Adaptation Charm drawback: extra incoming damage multiplier (1.00 = +100% damage taken, i.e. 2x damage).")
                .defineInRange("adaptationCharmDamageTakenBonus", 1.00D, 0.0D, 5.0D);

        RELIC_USURPER_RANGE_BONUS = builder
                .comment("Usurper's Seal bonus: extra targeting range in blocks for Usurping Possession and Lord of Possession.")
                .defineInRange("usurperSealRangeBonus", 4.0D, 0.0D, 32.0D);

        RELIC_USURPER_MP_COST_BONUS = builder
                .comment("Usurper's Seal drawback: extra MP cost multiplier on Possession (0.50 = +50% MP cost).")
                .defineInRange("usurperSealMpCostBonus", 0.50D, 0.0D, 5.0D);

        RELIC_SOVEREIGN_AURA_RADIUS_BONUS = builder
                .comment("Sovereign's Insignia bonus: extra radius in blocks for Lord of Command's War Aura and Rally.")
                .defineInRange("sovereignInsigniaAuraBonus", 15.0D, 0.0D, 64.0D);

        RELIC_SOVEREIGN_RALLY_COOLDOWN_REDUCTION = builder
                .comment("Sovereign's Insignia bonus: Sovereign Rally cooldown reduction fraction (0.25 = -25% cooldown).")
                .defineInRange("sovereignInsigniaRallyCooldownReduction", 0.25D, 0.0D, 0.75D);

        RELIC_SOVEREIGN_CHANT_SPEED_BONUS = builder
                .comment("Sovereign's Insignia bonus: Chant Speed multiplier bonus (0.15 = +15%).")
                .defineInRange("sovereignInsigniaChantSpeedBonus", 0.15D, 0.0D, 5.0D);

        RELIC_SOVEREIGN_ATTACK_PENALTY = builder
                .comment("Sovereign's Insignia drawback: personal melee Attack Damage reduction (0.35 = -35% Attack Damage).")
                .defineInRange("sovereignInsigniaAttackPenalty", 0.35D, 0.0D, 0.90D);

        RELIC_SOVEREIGN_RALLY_MP_PENALTY = builder
                .comment("Sovereign's Insignia drawback: extra MP cost multiplier for Sovereign Rally (0.35 = +35% MP cost).")
                .defineInRange("sovereignInsigniaRallyMpPenalty", 0.35D, 0.0D, 5.0D);

        RELIC_MAGICULE_CORE_MAX_EP_BONUS = builder
                .comment("Condensed Magicule Core bonus: Max Magicule and Max Aura multiplier bonus (0.25 = +25%).")
                .defineInRange("magiculeCoreMaxEpBonus", 0.25D, 0.0D, 5.0D);

        RELIC_MAGICULE_CORE_REGEN_BONUS = builder
                .comment("Condensed Magicule Core bonus: Magicule and Aura Regeneration multiplier bonus (0.50 = +50% regen).")
                .defineInRange("magiculeCoreRegenBonus", 0.50D, 0.0D, 10.0D);

        RELIC_MAGICULE_CORE_HP_PENALTY = builder
                .comment("Condensed Magicule Core drawback: Max Health reduction fraction (0.50 = -50% Max HP).")
                .defineInRange("magiculeCoreHpPenalty", 0.50D, 0.0D, 0.90D);

        RELIC_CROWN_MAX_EP_BONUS = builder
                .comment("Crown of Gateways (Final Relic — no drawback): Max Magicule and Max Aura bonus (0.12 = +12%).")
                .defineInRange("crownMaxEpBonus", 0.12D, 0.0D, 5.0D);

        RELIC_CROWN_REGEN_BONUS = builder
                .comment("Crown of Gateways: Magicule and Aura Regeneration multiplier bonus (0.25 = +25%).")
                .defineInRange("crownRegenBonus", 0.25D, 0.0D, 10.0D);

        RELIC_CROWN_ARMOR_BONUS = builder
                .comment("Crown of Gateways: flat Armor bonus.")
                .defineInRange("crownArmorBonus", 4.0D, 0.0D, 30.0D);

        RELIC_CROWN_TOUGHNESS_BONUS = builder
                .comment("Crown of Gateways: flat Armor Toughness bonus.")
                .defineInRange("crownToughnessBonus", 3.0D, 0.0D, 20.0D);

        RELIC_CROWN_CHANT_SPEED_BONUS = builder
                .comment("Crown of Gateways: Chant Speed multiplier bonus (0.10 = +10%).")
                .defineInRange("crownChantSpeedBonus", 0.10D, 0.0D, 5.0D);

        RELIC_CROWN_ADAPTATION_HIT_REDUCTION = builder
                .comment("Crown of Gateways: mild Adaptation hit reduction (0.05 = -5% hits needed, without taking extra damage).")
                .defineInRange("crownAdaptationHitReduction", 0.05D, 0.0D, 0.75D);

        RELIC_CROWN_POSSESSION_RANGE_BONUS = builder
                .comment("Crown of Gateways: mild Possession targeting range bonus in blocks (without extra MP cost).")
                .defineInRange("crownPossessionRangeBonus", 2.0D, 0.0D, 32.0D);

        RELIC_CROWN_POSSESSION_THRESHOLD_BONUS = builder
                .comment("Crown of Gateways: extra HP/SHP threshold tolerance for Possession (0.25 = +25% higher HP/SHP allowed, without extra MP cost).")
                .defineInRange("crownPossessionThresholdBonus", 0.25D, 0.0D, 1.0D);

        RELIC_CROWN_AURA_RADIUS_BONUS = builder
                .comment("Crown of Gateways: mild Lord of Command aura radius bonus in blocks (without attack or MP penalty).")
                .defineInRange("crownAuraRadiusBonus", 8.0D, 0.0D, 64.0D);

        RELIC_CROWN_RALLY_COOLDOWN_REDUCTION = builder
                .comment("Crown of Gateways: mild Sovereign Rally cooldown reduction (0.12 = -12% cooldown).")
                .defineInRange("crownRallyCooldownReduction", 0.12D, 0.0D, 0.75D);

        RELIC_CROWN_SHADOW_STORAGE_RANGE_BONUS = builder
                .comment("Crown of Gateways: mild Shadow Storage & Army radius bonus in blocks (without sunlight/armor drawbacks).")
                .defineInRange("crownShadowStorageRangeBonus", 4.0D, 0.0D, 32.0D);

        RELIC_CROWN_SHADOW_MP_REDUCTION = builder
                .comment("Crown of Gateways: mild Shadow/Warp MP cost reduction (0.08 = -8% MP cost).")
                .defineInRange("crownShadowMpReduction", 0.08D, 0.0D, 0.75D);

        RELIC_CROWN_SHADOW_WARP_CD_REDUCTION = builder
                .comment("Crown of Gateways: mild Warp cooldown reduction (0.10 = -10% cooldown).")
                .defineInRange("crownShadowWarpCdReduction", 0.10D, 0.0D, 0.75D);

        RELIC_CROWN_SHADOW_AMBUSH_BONUS = builder
                .comment("Crown of Gateways: mild Shadow Ambush damage bonus (0.05 = +5% damage).")
                .defineInRange("crownShadowAmbushBonus", 0.05D, 0.0D, 1.0D);

        RELIC_CROWN_SHADOW_HEAL_BONUS = builder
                .comment("Crown of Gateways: mild Shadow Rest stored army healing rate bonus (0.18 = +18%).")
                .defineInRange("crownShadowHealBonus", 0.18D, 0.0D, 3.0D);

        RELIC_UMBRAL_CLOAK_STORAGE_RANGE_BONUS = builder
                .comment("Umbral Cloak bonus: extra Shadow Storage and Army Recall radius in blocks.")
                .defineInRange("umbralCloakStorageRangeBonus", 8.0D, 0.0D, 32.0D);

        RELIC_UMBRAL_CLOAK_MP_COST_REDUCTION = builder
                .comment("Umbral Cloak bonus: MP cost reduction fraction on Shadow Step / Warp / Portal (0.15 = -15% MP cost).")
                .defineInRange("umbralCloakMpCostReduction", 0.15D, 0.0D, 0.75D);

        RELIC_UMBRAL_CLOAK_WARP_CD_REDUCTION = builder
                .comment("Umbral Cloak bonus: Warp / Portal cooldown reduction fraction (0.20 = -20% cooldown).")
                .defineInRange("umbralCloakWarpCdReduction", 0.20D, 0.0D, 0.75D);

        RELIC_UMBRAL_CLOAK_AMBUSH_DAMAGE_BONUS = builder
                .comment("Umbral Cloak bonus: extra Shadow Ambush damage multiplier (0.10 = +10% bonus damage).")
                .defineInRange("umbralCloakAmbushDamageBonus", 0.10D, 0.0D, 1.0D);

        RELIC_UMBRAL_CLOAK_AMBUSH_EXTRA_TICKS = builder
                .comment("Umbral Cloak bonus: extra ticks added to the Shadow Ambush window after leaving Shadow Step (20 ticks = +1 second).")
                .defineInRange("umbralCloakAmbushExtraTicks", 20, 0, 200);

        RELIC_UMBRAL_CLOAK_SHADOW_HEAL_BONUS = builder
                .comment("Umbral Cloak bonus: extra healing rate multiplier for subordinates resting inside Shadow Storage (0.35 = +35%).")
                .defineInRange("umbralCloakShadowHealBonus", 0.35D, 0.0D, 3.0D);

        RELIC_UMBRAL_CLOAK_SUNLIGHT_DAMAGE_PENALTY = builder
                .comment("Umbral Cloak drawback: extra incoming damage taken while standing under direct daytime sunlight (0.20 = +20% damage).")
                .defineInRange("umbralCloakSunlightDamagePenalty", 0.20D, 0.0D, 3.0D);

        RELIC_UMBRAL_CLOAK_ARMOR_PENALTY = builder
                .comment("Umbral Cloak drawback: personal Armor reduction multiplier while equipped (0.15 = -15% Armor).")
                .defineInRange("umbralCloakArmorPenalty", 0.15D, 0.0D, 0.80D);

        RELIC_ARTIFICE_COOLDOWN_REDUCTION = builder
                .comment("Forge Gauntlets bonus: cooldown reduction fraction for Lord of Artifice Discovery & Supreme Overforge (0.30 = -30%).")
                .defineInRange("artificeGauntletsCooldownReduction", 0.30D, 0.0D, 0.75D);

        RELIC_ARTIFICE_MP_REDUCTION = builder
                .comment("Forge Gauntlets bonus: MP cost reduction fraction for Lord of Artifice active modes (0.25 = -25%).")
                .defineInRange("artificeGauntletsMpReduction", 0.25D, 0.0D, 0.75D);

        RELIC_ARTIFICE_XP_BONUS = builder
                .comment("Forge Gauntlets bonus: extra experience points gained multiplier (0.40 = +40% XP).")
                .defineInRange("artificeGauntletsXpBonus", 0.40D, 0.0D, 3.0D);

        RELIC_ARTIFICE_OTHER_MP_PENALTY = builder
                .comment("Forge Gauntlets drawback: extra MP cost multiplier on non-Artifice addon skills (0.25 = +25% MP cost).")
                .defineInRange("artificeGauntletsOtherMpPenalty", 0.25D, 0.0D, 3.0D);

        RELIC_ARTIFICE_ATTACK_SPEED_PENALTY = builder
                .comment("Forge Gauntlets drawback: Attack Speed reduction multiplier while equipped (0.20 = -20% Attack Speed).")
                .defineInRange("artificeGauntletsAttackSpeedPenalty", 0.20D, 0.0D, 0.80D);

        RELIC_CROWN_ARTIFICE_CD_REDUCTION = builder
                .comment("Crown of Gateways bonus: mild cooldown reduction for Lord of Artifice Discovery & Overforge (0.15 = -15%).")
                .defineInRange("crownArtificeCooldownReduction", 0.15D, 0.0D, 0.75D);

        RELIC_CROWN_ARTIFICE_MP_REDUCTION = builder
                .comment("Crown of Gateways bonus: mild MP cost reduction for Lord of Artifice active modes (0.12 = -12%).")
                .defineInRange("crownArtificeMpReduction", 0.12D, 0.0D, 0.75D);

        RELIC_CROWN_XP_BONUS = builder
                .comment("Crown of Gateways bonus: mild experience gain bonus multiplier (0.20 = +20% XP).")
                .defineInRange("crownXpBonus", 0.20D, 0.0D, 3.0D);

        builder.pop();

        builder.comment("Settings for Space & Shadow Skill Line: Shadow Sovereign (Unique) -> Lord of Shadows (Ultimate)")
                .push("shadow_line");

        SHADOW_UNIQUE_REPLACE_BASE = builder
                .comment("If true, acquiring Shadow Sovereign replaces Shadow Motion and Spatial Motion (Black Flame is kept).")
                .define("shadowUniqueReplaceBase", true);

        SHADOW_UNIQUE_REQUIRE_SEED_OR_EGG = builder
                .comment("If true, requires Demon Lord Seed or Hero Egg (or Awakening) to unlock Shadow Sovereign.")
                .define("shadowUniqueRequireSeedOrEgg", true);

        SHADOW_UNIQUE_MIN_EP = builder
                .comment("Minimum EP required to evolve into Shadow Sovereign (0 = disabled).")
                .defineInRange("shadowUniqueMinEp", 350000.0D, 0.0D, 1000000000.0D);

        SHADOW_UNIQUE_REQUIRE_BLACK_FLAME = builder
                .comment("If true, requires Black Flame unlocked in addition to mastered Shadow Motion + mastered Spatial Motion.")
                .define("shadowUniqueRequireBlackFlame", true);

        SHADOW_UNIQUE_STEP_MP_COST = builder
                .comment("Magicule cost per second of Shadow Walk / per Shadow Step blink for Shadow Sovereign.")
                .defineInRange("shadowUniqueStepMpCost", 60.0D, 0.0D, 100000.0D);

        SHADOW_UNIQUE_STEP_RANGE = builder
                .comment("Maximum targeting range in blocks for Shadow Sovereign's Shadow Step behind target.")
                .defineInRange("shadowUniqueStepRange", 18.0D, 4.0D, 64.0D);

        SHADOW_UNIQUE_STORAGE_RANGE = builder
                .comment("Maximum targeting range in blocks for Shadow Sovereign's Shadow Storage.")
                .defineInRange("shadowUniqueStorageRange", 15.0D, 4.0D, 64.0D);

        SHADOW_UNIQUE_BLINK_RANGE = builder
                .comment("Spatial Blink range in blocks for Shadow Sovereign (mastered multiplies by 1.5x).")
                .defineInRange("shadowUniqueBlinkRange", 24.0D, 5.0D, 128.0D);

        SHADOW_UNIQUE_AMBUSH_BONUS = builder
                .comment("Bonus damage fraction on first attack within 3s after leaving Shadow Step with Shadow Sovereign (0.35 = +35%).")
                .defineInRange("shadowUniqueAmbushBonus", 0.35D, 0.0D, 3.0D);

        SHADOW_UNIQUE_WARP_CHARGE_TICKS = builder
                .comment("Warp charge time in ticks for Shadow Sovereign (20 ticks = 1 second).")
                .defineInRange("shadowUniqueWarpChargeTicks", 30, 0, 200);

        SHADOW_UNIQUE_WARP_COOLDOWN_SECONDS = builder
                .comment("Warp cooldown in seconds for Shadow Sovereign.")
                .defineInRange("shadowUniqueWarpCooldownSeconds", 10, 0, 300);

        SHADOW_UNIQUE_WARP_COST_MULTIPLIER = builder
                .comment("Warp/Portal MP cost multiplier relative to base Spatial Motion for Shadow Sovereign (0.80 = 80%).")
                .defineInRange("shadowUniqueWarpCostMultiplier", 0.80D, 0.05D, 5.0D);

        SHADOW_ULTIMATE_REPLACE_UNIQUE = builder
                .comment("If true, evolving into Lord of Shadows replaces Shadow Sovereign (Spatial Domination is always kept).")
                .define("shadowUltimateReplaceUnique", true);

        SHADOW_ULTIMATE_MIN_EP = builder
                .comment("Minimum EP required to evolve Shadow Sovereign into Lord of Shadows.")
                .defineInRange("shadowUltimateMinEp", 1500000.0D, 0.0D, 1000000000.0D);

        SHADOW_ULTIMATE_REQUIRE_SPATIAL_DOMINATION_MASTERED = builder
                .comment("If true, Spatial Domination must be mastered (not just unlocked) to evolve into Lord of Shadows.")
                .define("shadowUltimateRequireSpatialDominationMastered", true);

        SHADOW_ULTIMATE_STEP_MP_COST = builder
                .comment("Magicule cost per second of Shadow Walk / per Shadow Step blink for Lord of Shadows.")
                .defineInRange("shadowUltimateStepMpCost", 40.0D, 0.0D, 100000.0D);

        SHADOW_ULTIMATE_STEP_RANGE = builder
                .comment("Maximum targeting range in blocks for Lord of Shadows' Shadow Step behind target.")
                .defineInRange("shadowUltimateStepRange", 32.0D, 4.0D, 96.0D);

        SHADOW_ULTIMATE_STORAGE_RANGE = builder
                .comment("Maximum targeting range in blocks for Lord of Shadows' single-target Shadow Storage.")
                .defineInRange("shadowUltimateStorageRange", 25.0D, 4.0D, 96.0D);

        SHADOW_ULTIMATE_ARMY_AREA_RANGE = builder
                .comment("Radius in blocks for Lord of Shadows' Area Army Recall mode.")
                .defineInRange("shadowUltimateArmyAreaRange", 40.0D, 8.0D, 128.0D);

        SHADOW_ULTIMATE_SHADOW_HEAL_PERCENT = builder
                .comment("Fraction of Max HP/SHP healed every 2 seconds for subordinates resting inside Shadow Storage with Lord of Shadows (0.025 = 2.5%).")
                .defineInRange("shadowUltimateShadowHealPercent", 0.025D, 0.0D, 0.50D);

        SHADOW_ULTIMATE_BLINK_RANGE = builder
                .comment("Spatial Blink range in blocks for Lord of Shadows (mastered multiplies by 1.5x).")
                .defineInRange("shadowUltimateBlinkRange", 48.0D, 8.0D, 192.0D);

        SHADOW_ULTIMATE_AMBUSH_BONUS = builder
                .comment("Bonus damage fraction on first attack within 3s after leaving Shadow Step with Lord of Shadows (0.60 = +60%).")
                .defineInRange("shadowUltimateAmbushBonus", 0.60D, 0.0D, 5.0D);

        SHADOW_ULTIMATE_WARP_CHARGE_TICKS = builder
                .comment("Warp charge time in ticks for Lord of Shadows (0 when mastered).")
                .defineInRange("shadowUltimateWarpChargeTicks", 5, 0, 200);

        SHADOW_ULTIMATE_WARP_COOLDOWN_SECONDS = builder
                .comment("Warp cooldown in seconds for Lord of Shadows.")
                .defineInRange("shadowUltimateWarpCooldownSeconds", 3, 0, 300);

        SHADOW_ULTIMATE_WARP_COST_MULTIPLIER = builder
                .comment("Warp/Portal MP cost multiplier relative to base Spatial Motion for Lord of Shadows (0.50 = 50%).")
                .defineInRange("shadowUltimateWarpCostMultiplier", 0.50D, 0.05D, 5.0D);

        builder.pop();

        builder.comment("Settings for the Starter Challenge Race: The Adapter (Adapter -> Evolved -> True -> Apex)")
                .push("adapter_race");

        ADAPTER_ADD_TO_STARTING_RACES = builder
                .comment("If true, automatically adds tensura_ali_addon:adapter to Tensura's Reincarnation starting races list.")
                .define("addAdapterToStartingRaces", true);

        ADAPTER_ENFORCE_PURE_RESTRICTION = builder
                .comment("If true, players of the Adapter race line cannot learn, toggle, or activate any Unique or Ultimate Skill other than Adaptive Resistance and Lord of Adaptation.")
                .define("enforcePureAdaptationRestriction", true);

        ADAPTER_RENDER_WHEEL = builder
                .comment("If true, renders the floating golden 8-handled Adaptation Wheel above players with the Adaptation skill line (Adaptive Resistance / Lord of Adaptation) or the Adapter race.")
                .define("renderAdapterWheel", true);

        ADAPTER_STAGE1_HIT_REDUCTION = builder
                .comment("Stage 1 (Adapter): racial reduction in hits needed to adapt Resistances (0.10 = -10%).")
                .defineInRange("stage1AdaptationHitReduction", 0.10D, 0.0D, 0.80D);

        ADAPTER_STAGE2_HIT_REDUCTION = builder
                .comment("Stage 2 (Evolved Adapter): racial reduction in hits needed to adapt (0.15 = -15%).")
                .defineInRange("stage2AdaptationHitReduction", 0.15D, 0.0D, 0.80D);

        ADAPTER_STAGE3_HIT_REDUCTION = builder
                .comment("Stage 3 (True Adapter): racial reduction in hits needed to adapt (0.22 = -22%).")
                .defineInRange("stage3AdaptationHitReduction", 0.22D, 0.0D, 0.80D);

        ADAPTER_STAGE4_HIT_REDUCTION = builder
                .comment("Stage 4 (Apex Adapter): racial reduction in hits needed to adapt Resistances & Nullifications (0.30 = -30%).")
                .defineInRange("stage4AdaptationHitReduction", 0.30D, 0.0D, 0.85D);

        ADAPTER_PULSE_COOLDOWN_SECONDS = builder
                .comment("Cooldown in seconds for the Adapter's racial active ability (Adaptive Pulse).")
                .defineInRange("adaptivePulseCooldownSeconds", 45, 3, 600);

        ADAPTER_PULSE_MP_COST_PER_STAGE = builder
                .comment("Magicule cost per Adapter evolution stage for Adaptive Pulse (250 * stage = 250 / 500 / 750 / 1000 MP).")
                .defineInRange("adaptivePulseMpCostPerStage", 250.0D, 0.0D, 1000000.0D);

        ADAPTER_EVO2_EP = builder
                .comment("EP required to evolve from Adapter to Evolved Adapter.")
                .defineInRange("evolvedAdapterEp", 50000.0D, 0.0D, 1000000000.0D);

        ADAPTER_EVO2_RESISTANCES = builder
                .comment("Real Tensura Resistances required to evolve from Adapter to Evolved Adapter.")
                .defineInRange("evolvedAdapterResistances", 5, 1, 22);

        ADAPTER_EVO3_EP = builder
                .comment("EP required to evolve from Evolved Adapter to True Adapter.")
                .defineInRange("trueAdapterEp", 300000.0D, 0.0D, 1000000000.0D);

        ADAPTER_EVO3_RESISTANCES = builder
                .comment("Real Tensura Resistances required to evolve from Evolved Adapter to True Adapter.")
                .defineInRange("trueAdapterResistances", 7, 1, 22);

        ADAPTER_EVO4_EP = builder
                .comment("EP required to evolve from True Adapter to Apex Adapter.")
                .defineInRange("apexAdapterEp", 1500000.0D, 0.0D, 1000000000.0D);

        ADAPTER_EVO4_NULLIFICATIONS = builder
                .comment("Real Tensura Nullifications required to evolve from True Adapter to Apex Adapter.")
                .defineInRange("apexAdapterNullifications", 6, 1, 22);

        builder.pop();

        builder.comment("Settings for the Starter Race: Construct of Magicule (Magisteel Automaton -> Arcane Golem -> Sovereign Construct -> Divine Automaton)")
                .push("construct_race");

        CONSTRUCT_ADD_TO_STARTING_RACES = builder
                .comment("If true, automatically adds tensura_ali_addon:magisteel_automaton to Tensura's Reincarnation starting races list.")
                .define("addConstructToStartingRaces", true);

        CONSTRUCT_RENDER_CORE = builder
                .comment("If true, renders the floating 3D Magisteel & Magicule Core behind Construct of Magicule players' backs.")
                .define("renderConstructCore", true);

        CONSTRUCT_CORE_MAINTENANCE_ENABLED = builder
                .comment("If true, disables free vanilla food-based natural health regeneration (keeps food at 17 so you never starve and can always sprint, relying on Core Overload, potions, or skills to repair HP).")
                .define("coreMaintenanceEnabled", true);

        CONSTRUCT_ALLOW_FOOD_BUFFS = builder
                .comment("Modpack compatibility: if true, stops clamping food/saturation to 17/0 while keeping Constructs immune to starvation (allows Farmer's Delight, Diet, and Spice of Life buff foods without AppleSkin HUD flicker).")
                .define("constructAllowFoodBuffs", false);

        CONSTRUCT_VULNERABILITY_BONUS = builder
                .comment("Extra Lightning & Corrosion damage taken at Stages 1-2 until resisted or evolved to Sovereign Construct (0.25 = +25%).")
                .defineInRange("constructVulnerabilityBonus", 0.25D, 0.0D, 2.0D);

        CONSTRUCT_PHYSICAL_MITIGATION_PER_STAGE = builder
                .comment("Base factor for extra Physical damage mitigation across Construct stages (0.05 = 8% / 12% / 16% / 20%).")
                .defineInRange("constructPhysicalMitigationPerStage", 0.05D, 0.0D, 0.15D);

        CONSTRUCT_STAGE1_FORGE_REDUCTION = builder
                .comment("Stage 1 (Magisteel Automaton): Forge-line (Lord of Artifice) MP & CD reduction (0.08 = -8%).")
                .defineInRange("stage1ForgeReduction", 0.08D, 0.0D, 0.50D);

        CONSTRUCT_STAGE2_FORGE_REDUCTION = builder
                .comment("Stage 2 (Arcane Golem): Forge-line MP & CD reduction (0.14 = -14%).")
                .defineInRange("stage2ForgeReduction", 0.14D, 0.0D, 0.50D);

        CONSTRUCT_STAGE3_FORGE_REDUCTION = builder
                .comment("Stage 3 (Sovereign Construct): Forge-line MP & CD reduction (0.20 = -20%).")
                .defineInRange("stage3ForgeReduction", 0.20D, 0.0D, 0.50D);

        CONSTRUCT_STAGE4_FORGE_REDUCTION = builder
                .comment("Stage 4 (Divine Automaton): Forge-line MP & CD reduction (0.28 = -28%).")
                .defineInRange("stage4ForgeReduction", 0.28D, 0.0D, 0.50D);

        CONSTRUCT_OVERLOAD_COOLDOWN_SECONDS = builder
                .comment("Cooldown in seconds for the Construct's racial active ability (Core Overload).")
                .defineInRange("coreOverloadCooldownSeconds", 45, 5, 600);

        CONSTRUCT_OVERLOAD_MP_COST_PER_STAGE = builder
                .comment("Magicule cost per Construct evolution stage for Core Overload (300 * stage = 300 / 600 / 900 / 1200 MP).")
                .defineInRange("coreOverloadMpCostPerStage", 300.0D, 0.0D, 1000000.0D);

        CONSTRUCT_EVO2_EP = builder
                .comment("EP required to evolve from Magisteel Automaton to Arcane Golem.")
                .defineInRange("arcaneGolemEp", 40000.0D, 0.0D, 1000000000.0D);

        CONSTRUCT_EVO2_RESISTANCES = builder
                .comment("Real Tensura Resistances required to evolve from Magisteel Automaton to Arcane Golem.")
                .defineInRange("arcaneGolemResistances", 4, 1, 22);

        CONSTRUCT_EVO3_EP = builder
                .comment("EP required to evolve from Arcane Golem to Sovereign Construct.")
                .defineInRange("sovereignConstructEp", 250000.0D, 0.0D, 1000000000.0D);

        CONSTRUCT_EVO3_RESISTANCES = builder
                .comment("Real Tensura Resistances required to evolve from Arcane Golem to Sovereign Construct.")
                .defineInRange("sovereignConstructResistances", 7, 1, 22);

        CONSTRUCT_EVO4_EP = builder
                .comment("EP required to evolve from Sovereign Construct to Divine Automaton.")
                .defineInRange("divineAutomatonEp", 1500000.0D, 0.0D, 1000000000.0D);

        CONSTRUCT_EVO4_RESISTANCES = builder
                .comment("Real Tensura Resistances required to evolve from Sovereign Construct to Divine Automaton.")
                .defineInRange("divineAutomatonResistances", 10, 1, 22);

        builder.pop();

        builder.comment("Settings for the Starter Race: Shadowborn (Shadowkin -> Phantom Stalker -> Umbral Lord -> Abyssal Sovereign)")
                .push("shadowborn_race");

        SHADOWBORN_ADD_TO_STARTING_RACES = builder
                .comment("If true, automatically adds tensura_ali_addon:shadowkin to Tensura's Reincarnation starting races list.")
                .define("addShadowbornToStartingRaces", true);

        SHADOWBORN_NIGHT_VISION_ENABLED = builder
                .comment("If true, grants Shadowborn players passive Night Vision. Set to false if using shaders or gamma/night-vision mods where forced Night Vision is undesirable.")
                .define("shadowbornNightVisionEnabled", true);

        SHADOWBORN_SUNLIGHT_DAMAGE_PENALTY = builder
                .comment("Extra damage taken under direct daytime sunlight at Stages 1-2 (halved at Stage 3, immune at Stage 4 and inside Umbral Domain; 0.20 = +20%).")
                .defineInRange("shadowbornSunlightDamagePenalty", 0.20D, 0.0D, 2.0D);

        SHADOWBORN_HOLY_FIRE_VULNERABILITY = builder
                .comment("Extra Holy/Light and Fire/Heat damage taken at Stages 1-2 until resisted or evolved to Umbral Lord (0.25 = +25%).")
                .defineInRange("shadowbornHolyFireVulnerability", 0.25D, 0.0D, 2.0D);

        SHADOWBORN_STAGE1_SHADOW_REDUCTION = builder
                .comment("Stage 1 (Shadowkin): Space & Shadow MP and Warp CD reduction (0.10 = -10%).")
                .defineInRange("stage1ShadowReduction", 0.10D, 0.0D, 0.50D);

        SHADOWBORN_STAGE2_SHADOW_REDUCTION = builder
                .comment("Stage 2 (Phantom Stalker): Space & Shadow MP and Warp CD reduction (0.16 = -16%).")
                .defineInRange("stage2ShadowReduction", 0.16D, 0.0D, 0.50D);

        SHADOWBORN_STAGE3_SHADOW_REDUCTION = builder
                .comment("Stage 3 (Umbral Lord): Space & Shadow MP and Warp CD reduction (0.22 = -22%).")
                .defineInRange("stage3ShadowReduction", 0.22D, 0.0D, 0.50D);

        SHADOWBORN_STAGE4_SHADOW_REDUCTION = builder
                .comment("Stage 4 (Abyssal Sovereign): Space & Shadow MP and Warp CD reduction (0.30 = -30%).")
                .defineInRange("stage4ShadowReduction", 0.30D, 0.0D, 0.50D);

        SHADOWBORN_DOMAIN_COOLDOWN_SECONDS = builder
                .comment("Base cooldown in seconds for the Intrinsic Skill Umbral Domain (-20% when mastered).")
                .defineInRange("umbralDomainCooldownSeconds", 40, 5, 600);

        SHADOWBORN_DOMAIN_MP_COST_PER_STAGE = builder
                .comment("Base Magicule cost per Shadowborn stage for Umbral Domain (250 * stage = 250 / 500 / 750 / 1000 MP).")
                .defineInRange("umbralDomainMpCostPerStage", 250.0D, 0.0D, 1000000.0D);

        SHADOWBORN_EVO2_EP = builder
                .comment("EP required to evolve from Shadowkin to Phantom Stalker.")
                .defineInRange("phantomStalkerEp", 40000.0D, 0.0D, 1000000000.0D);

        SHADOWBORN_EVO2_RESISTANCES = builder
                .comment("Real Tensura Resistances required to evolve from Shadowkin to Phantom Stalker.")
                .defineInRange("phantomStalkerResistances", 3, 1, 22);

        SHADOWBORN_EVO3_EP = builder
                .comment("EP required to evolve from Phantom Stalker to Umbral Lord.")
                .defineInRange("umbralLordEp", 250000.0D, 0.0D, 1000000000.0D);

        SHADOWBORN_EVO3_RESISTANCES = builder
                .comment("Real Tensura Resistances required to evolve from Phantom Stalker to Umbral Lord.")
                .defineInRange("umbralLordResistances", 6, 1, 22);

        SHADOWBORN_EVO4_EP = builder
                .comment("EP required to evolve from Umbral Lord to Abyssal Sovereign.")
                .defineInRange("abyssalSovereignEp", 1500000.0D, 0.0D, 1000000000.0D);

        SHADOWBORN_EVO4_RESISTANCES = builder
                .comment("Real Tensura Resistances required to evolve from Umbral Lord to Abyssal Sovereign.")
                .defineInRange("abyssalSovereignResistances", 9, 1, 22);

        builder.pop();

        builder.comment("Settings for the Starter Race: Astral Kin (Astral Kin -> Starborn -> Astral Sage -> Celestial Sovereign)")
                .push("astral_race");

        ASTRAL_ADD_TO_STARTING_RACES = builder
                .comment("If true, automatically adds tensura_ali_addon:astral_kin to Tensura's Reincarnation starting races list.")
                .define("addAstralToStartingRaces", true);

        ASTRAL_RENDER_HALO = builder
                .comment("If true, renders the floating 3D Astral Constellation Halo behind Astral Kin players' shoulders.")
                .define("renderAstralHalo", true);

        ASTRAL_SKY_DEPENDENCY_ENABLED = builder
                .comment("If true, Astral Kin Stages 1-3 suffer reduced Chant Speed & Magicule Regen when enclosed underground without sky access (shed at Stage 4 Celestial Sovereign).")
                .define("astralSkyDependencyEnabled", true);

        ASTRAL_MELEE_VULNERABILITY_BONUS = builder
                .comment("Extra direct melee physical damage taken at Stages 1-2 until Physical Attack Resistance is acquired or evolved to Astral Sage (0.20 = +20%).")
                .defineInRange("astralMeleeVulnerabilityBonus", 0.20D, 0.0D, 2.0D);

        ASTRAL_SEAL_COOLDOWN_SECONDS = builder
                .comment("Base cooldown in seconds for the Intrinsic Skill Celestial Seal (-20% when mastered).")
                .defineInRange("celestialSealCooldownSeconds", 18, 3, 600);

        ASTRAL_SEAL_MP_COST_PER_STAGE = builder
                .comment("Base Magicule cost per Astral stage for Celestial Seal (300 * stage = 300 / 600 / 900 / 1200 MP).")
                .defineInRange("celestialSealMpCostPerStage", 300.0D, 0.0D, 1000000.0D);

        ASTRAL_EVO2_EP = builder
                .comment("EP required to evolve from Astral Kin to Starborn.")
                .defineInRange("starbornEp", 45000.0D, 0.0D, 1000000000.0D);

        ASTRAL_EVO2_RESISTANCES = builder
                .comment("Real Tensura Resistances required to evolve from Astral Kin to Starborn.")
                .defineInRange("starbornResistances", 3, 1, 22);

        ASTRAL_EVO3_EP = builder
                .comment("EP required to evolve from Starborn to Astral Sage.")
                .defineInRange("astralSageEp", 280000.0D, 0.0D, 1000000000.0D);

        ASTRAL_EVO3_RESISTANCES = builder
                .comment("Real Tensura Resistances required to evolve from Starborn to Astral Sage.")
                .defineInRange("astralSageResistances", 6, 1, 22);

        ASTRAL_EVO4_EP = builder
                .comment("EP required to evolve from Astral Sage to Celestial Sovereign.")
                .defineInRange("celestialSovereignEp", 1500000.0D, 0.0D, 1000000000.0D);

        ASTRAL_EVO4_RESISTANCES = builder
                .comment("Real Tensura Resistances required to evolve from Astral Sage to Celestial Sovereign.")
                .defineInRange("celestialSovereignResistances", 9, 1, 22);

        builder.pop();

        builder.comment("Settings for the Forge & Creation Ultimate Skill: Lord of Artifice (evolved from Godly Craftsman + Awakening + EP)")
                .push("artifice_line");

        ARTIFICE_REQUIRE_GODLY_CRAFTSMAN_MASTERED = builder
                .comment("If true, Godly Craftsman must be mastered (100%) to evolve into Lord of Artifice. If false, mastered Researcher alone is sufficient.")
                .define("artificeRequireGodlyCraftsmanMastered", true);

        ARTIFICE_REQUIRE_AWAKENING = builder
                .comment("If true, requires True Demon Lord or True Hero Awakening to evolve into Lord of Artifice.")
                .define("artificeRequireAwakening", true);

        ARTIFICE_MIN_EP = builder
                .comment("Minimum EP required to evolve into Lord of Artifice (0 = disabled).")
                .defineInRange("artificeMinEp", 1500000.0D, 0.0D, 1000000000.0D);

        ARTIFICE_REPLACE_BASE_SKILLS = builder
                .comment("If true, evolving into Lord of Artifice migrates all stored enchantments and spatial items and replaces Researcher and Godly Craftsman.")
                .define("artificeReplaceBaseSkills", true);

        ARTIFICE_MAX_BONUS_LEVEL = builder
                .comment("Maximum bonus enchantment level above natural max inside Lord of Artifice's native Enchanting GUI (Godly Craftsman is 2).")
                .defineInRange("artificeMaxBonusLevel", 3, 1, 10);

        ARTIFICE_CURSE_CHANCE = builder
                .comment("Curse chance per Tensura Engraving applied in the Enchanting GUI (0.01 = 1%; Godly Craftsman is 0.03).")
                .defineInRange("artificeCurseChancePerEngraving", 0.01D, 0.0D, 1.0D);

        ARTIFICE_STORAGE_SLOTS = builder
                .comment("Total Spatial Storage slots for Lord of Artifice (27 slots per page; 108 = 4 pages).")
                .defineInRange("artificeStorageSlots", 108, 27, 270);

        ARTIFICE_STORAGE_MAX_STACK = builder
                .comment("Maximum stack size inside Lord of Artifice's Spatial Storage (Godly Craftsman is 256).")
                .defineInRange("artificeStorageMaxStack", 512, 64, 4096);

        ARTIFICE_DISCOVERY_MP_COST = builder
                .comment("Magicule cost to activate Enchantment Discovery (halved at 100% Mastery).")
                .defineInRange("artificeDiscoveryMpCost", 15000.0D, 0.0D, 10000000.0D);

        ARTIFICE_DISCOVERY_COOLDOWN_SECONDS = builder
                .comment("Cooldown in seconds for Enchantment Discovery (1200 = 20 minutes; halved at 100% Mastery).")
                .defineInRange("artificeDiscoveryCooldownSeconds", 1200, 10, 86400);

        ARTIFICE_REPAIR_MP_COST = builder
                .comment("Magicule cost for Arcane Repair on the main-hand item (halved at 100% Mastery).")
                .defineInRange("artificeRepairMpCost", 2500.0D, 0.0D, 1000000.0D);

        ARTIFICE_REPAIR_COOLDOWN_SECONDS = builder
                .comment("Cooldown in seconds for Arcane Repair.")
                .defineInRange("artificeRepairCooldownSeconds", 15, 0, 3600);

        ARTIFICE_OVERFORGE_MP_COST = builder
                .comment("Magicule cost for Supreme Overforge (Sneak + Arcane Repair, requires 100% Mastery).")
                .defineInRange("artificeOverforgeMpCost", 25000.0D, 0.0D, 10000000.0D);

        ARTIFICE_OVERFORGE_COOLDOWN_SECONDS = builder
                .comment("Cooldown in seconds for Supreme Overforge.")
                .defineInRange("artificeOverforgeCooldownSeconds", 120, 1, 3600);

        ARTIFICE_OVERFORGE_MAX_BONUS_LEVEL = builder
                .comment("Maximum bonus enchantment level above natural max reachable via Supreme Overforge (+4 by default).")
                .defineInRange("artificeOverforgeMaxBonusLevel", 4, 1, 10);

        ARTIFICE_EXTRACT_MP_COST = builder
                .comment("Magicule cost for Quick Extraction on the main-hand item (halved at 100% Mastery).")
                .defineInRange("artificeExtractMpCost", 1000.0D, 0.0D, 1000000.0D);

        ARTIFICE_EXTRACT_COOLDOWN_SECONDS = builder
                .comment("Cooldown in seconds for Quick Extraction.")
                .defineInRange("artificeExtractCooldownSeconds", 3, 0, 600);

        ARTIFICE_ENCHANTMENT_BLACKLIST = builder
                .comment("Enchantment IDs excluded from Lord of Artifice's Grimoire, Discovery pool, and Mastery calculation.")
                .defineListAllowEmpty(
                        "artificeEnchantmentBlacklist",
                        List.of(
                                "tensura:dead_end_rainbow",
                                "tensura:holy_coat",
                                "tensura:magic_interference",
                                "tensura:tsukumogami",
                                "tensura:enervation",
                                "tensura:lethargy",
                                "tensura:sealing",
                                "tensura:stagnation",
                                "tensura:ruination",
                                "tensura:vitality",
                                "tensura:vigor",
                                "tensura:transcendence",
                                "tensura:growth",
                                "tensura:restoration"
                        ),
                        () -> "tensura:tsukumogami",
                        obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null
                );

        builder.pop();

        builder.comment("Settings for the Tensura-style Progress GUI and dynamic real-time HUD overlay")
                .push("hud_and_gui");

        HUD_OVERLAY_ENABLED = builder
                .comment("If true, renders the compact dynamic HUD overlay for active Aliran Tensura Additions timers and states.")
                .define("hudOverlayEnabled", true);

        HUD_OVERLAY_POSITION = builder
                .comment("HUD overlay anchor position: ABOVE_HOTBAR (default), TOP_LEFT, or TOP_RIGHT.")
                .define("hudOverlayPosition", "ABOVE_HOTBAR",
                        obj -> obj instanceof String s && ("ABOVE_HOTBAR".equalsIgnoreCase(s)
                                || "TOP_LEFT".equalsIgnoreCase(s)
                                || "TOP_RIGHT".equalsIgnoreCase(s)));

        HUD_SHOW_UMBRAL_DOMAIN = builder
                .comment("If true, displays active Umbral Domain stage and countdown on the HUD.")
                .define("hudShowUmbralDomain", true);

        HUD_SHOW_SHADOW_AMBUSH = builder
                .comment("If true, displays the active Shadow Ambush strike window timer on the HUD.")
                .define("hudShowShadowAmbush", true);

        HUD_SHOW_ENV_STATE = builder
                .comment("If true, displays active racial environmental states (Shadowborn direct sunlight penalty, Astral night starlight bonus, or Astral underground penalty) on the HUD.")
                .define("hudShowEnvState", true);

        HUD_SHOW_ADAPTATION_PROGRESS = builder
                .comment("If true, displays the latest Resistance/Nullification currently adapting and hits remaining on the HUD.")
                .define("hudShowAdaptationProgress", true);

        HUD_SHOW_CHIMERA_SURGE = builder
                .comment("If true, displays the active Chimeric Surge overclock timer on the HUD.")
                .define("hudShowChimeraSurge", true);

        HUD_SHOW_CHIMERA_ACTIVE_CD = builder
                .comment("If true, displays the Spiritual Chimera R active ability cooldown on the HUD.")
                .define("hudShowChimeraActiveCd", true);

        GUI_SHOW_TENSURA_MENU_BUTTON = builder
                .comment("If true, adds a non-Mixin quick-access button to Tensura's Main Menu screen to open Aliran's Progress GUI.")
                .define("guiShowTensuraMenuButton", true);

        builder.pop();

        builder.comment("Settings for the Spiritual Chimera starter & branching race line (Lesser -> Greater -> Feral / Umbral / Arcane -> Apex -> Absolute Being)")
                .push("chimera_race");

        CHIMERA_ADD_TO_STARTING_RACES = builder
                .comment("If true, automatically adds Lesser Chimera to Tensura's Reincarnation starting races.")
                .define("addToStartingRaces", true);

        CHIMERA_NO_PASSIVE_REGEN_EARLY = builder
                .comment("If true, disables vanilla natural food HP regen and passive Magicule regen in Stages 1-3 (50% restored at Stage 4 Apex Chimera, 100% at Stage 5 Absolute Being).")
                .define("noPassiveRegenEarly", true);

        CHIMERA_SIPHON_HP_RATIO = builder
                .comment("Base fraction of damage dealt siphoned as HP on melee/skill hits (scales with stage and Feral heritage).")
                .defineInRange("siphonHpRatio", 0.10D, 0.0D, 1.0D);

        CHIMERA_SIPHON_MP_PER_DAMAGE = builder
                .comment("Base Magicules siphoned per point of damage dealt (scales with stage and Feral heritage).")
                .defineInRange("siphonMpPerDamage", 6.0D, 0.0D, 500.0D);

        CHIMERA_KILL_HARVEST_HP_FRACTION = builder
                .comment("Fraction of Max HP restored when killing a living entity (Lethal Harvest).")
                .defineInRange("killHarvestHpFraction", 0.18D, 0.0D, 1.0D);

        CHIMERA_KILL_HARVEST_MP_FACTOR = builder
                .comment("Multiplier used to compute Magicule restored on kills from victim HP/EP.")
                .defineInRange("killHarvestMpFactor", 12.0D, 0.0D, 1000.0D);

        CHIMERA_DEVOUR_EXECUTE_THRESHOLD = builder
                .comment("Maximum target HP fraction (0.25 = 25%) to execute and devour with Chimeric Synthesis.")
                .defineInRange("devourExecuteThreshold", 0.25D, 0.05D, 0.75D);

        CHIMERA_SURGE_COOLDOWN_SECONDS = builder
                .comment("Base cooldown in seconds for Chimeric Synthesis Mode 2 (Chimeric Surge).")
                .defineInRange("surgeCooldownSeconds", 25, 3, 600);

        CHIMERA_GENOME_COMBAT_LOCK_SECONDS = builder
                .comment("Seconds out of combat required before swapping Spiritual Chimera Genome Slots (0 disables combat lock).")
                .defineInRange("genomeSwapCombatLockSeconds", 10, 0, 60);

        CHIMERA_WEAPON_MAX_DAMAGE_BONUS = builder
                .comment("Maximum bonus attack damage the Symbiotic Living Blade can earn from weaponKills (logarithmic growth curve).")
                .defineInRange("weaponMaxDamageBonus", 32.0D, 5.0D, 200.0D);

        CHIMERA_WEAPON_SIPHON_BONUS_PER_TIER = builder
                .comment("Extra Predatory Siphon HP ratio granted per Living Blade effective tier (1-5) while striking with the Living Blade.")
                .defineInRange("weaponSiphonBonusPerTier", 0.03D, 0.0D, 0.25D);

        CHIMERA_WEAPON_MP_COST_RATIO = builder
                .comment("Fraction of Max Magicule spent to manifest Living Weapon or Excavator Claw (0.35 = 35% Max MP).")
                .defineInRange("weaponMpCostRatio", 0.35D, 0.0D, 1.0D);

        CHIMERA_WEAPON_MORPH_HP_COST_RATIO = builder
                .comment("Non-lethal fraction of current HP sacrificed when morphing between Living Weapons in-hand via the Radial Menu (0.05 = 5% current HP, always leaves >= 1 HP).")
                .defineInRange("weaponMorphHpCostRatio", 0.05D, 0.0D, 0.50D);

        CHIMERA_WEAPON_MORPH_COOLDOWN_TICKS = builder
                .comment("Cooldown in ticks between Living Weapon radial morphs (40 ticks = 2.0 seconds).")
                .defineInRange("weaponMorphCooldownTicks", 40, 0, 400);

        CHIMERA_SHIELD_MP_COST_RATIO = builder
                .comment("Fraction of Max Magicule spent to manifest Rib Aegis in Offhand via Shifting Flesh Mode 3 (0.25 = 25% Max MP).")
                .defineInRange("shieldMpCostRatio", 0.25D, 0.0D, 1.0D);

        CHIMERA_SHIELD_PARRY_WINDOW_TICKS = builder
                .comment("Perfect Parry timing window in ticks after raising Rib Aegis (8 ticks = 0.40 seconds).")
                .defineInRange("shieldParryWindowTicks", 8, 2, 25);

        CHIMERA_SHIELD_PARRY_COOLDOWN_TICKS = builder
                .comment("Cooldown in ticks after landing a Rib Aegis Perfect Parry before another Parry can trigger (40 ticks = 2.0 seconds).")
                .defineInRange("shieldParryCooldownTicks", 40, 10, 400);

        CHIMERA_SHIELD_PARRY_SPIKE_CAP = builder
                .comment("Maximum bone spike burst damage reflected on a Rib Aegis Perfect Parry (0 = uncapped).")
                .defineInRange("shieldParrySpikeCap", 65.0D, 0.0D, 1000.0D);

        CHIMERA_CARAPACE_PIECE_MP_COST_RATIO = builder
                .comment("Fraction of Max Magicule spent per piece of Living Carapace manifested (0.15 = 15% per piece, 60% full set).")
                .defineInRange("carapacePieceMpCostRatio", 0.15D, 0.0D, 1.0D);

        CHIMERA_RETRACT_MP_REFUND_RATIO = builder
                .comment("Fraction of paid Magicules refunded when manually retracting Shifting Flesh items (0.50 = 50%, 0% on death/drop).")
                .defineInRange("retractMpRefundRatio", 0.50D, 0.0D, 1.0D);

        CHIMERA_SHIFTING_MASTERY_DISCOUNT = builder
                .comment("MP cost discount applied when Shifting Flesh is 100% mastered (0.25 = -25% MP cost).")
                .defineInRange("shiftingMasteryDiscount", 0.25D, 0.0D, 0.90D);

        CHIMERA_EVO2_EP = builder
                .comment("Minimum EP required to evolve from Lesser Chimera (1) to Greater Chimera (2).")
                .defineInRange("evo2Ep", 25000.0D, 0.0D, 100000000.0D);

        CHIMERA_EVO2_TRAITS = builder
                .comment("Minimum absorbed traits required for Greater Chimera (Stage 2).")
                .defineInRange("evo2Traits", 3, 1, 16);

        CHIMERA_EVO2_KILLS = builder
                .comment("Minimum recorded Chimera kills required for Greater Chimera (Stage 2).")
                .defineInRange("evo2Kills", 75, 1, 100000);

        CHIMERA_EVO3_EP = builder
                .comment("Minimum EP required to evolve from Greater Chimera (2) to Stage 3 branches (Feral / Umbral / Arcane).")
                .defineInRange("evo3Ep", 150000.0D, 0.0D, 100000000.0D);

        CHIMERA_EVO3_TRAITS = builder
                .comment("Minimum absorbed traits required for Stage 3 branches.")
                .defineInRange("evo3Traits", 6, 1, 16);

        CHIMERA_EVO3_KILLS = builder
                .comment("Minimum recorded Chimera kills required for Stage 3 branches (Feral / Umbral / Arcane).")
                .defineInRange("evo3Kills", 250, 1, 100000);

        CHIMERA_EVO4_EP = builder
                .comment("Minimum EP required to converge into Apex Chimera (Stage 4).")
                .defineInRange("evo4Ep", 850000.0D, 0.0D, 1000000000.0D);

        CHIMERA_EVO4_TRAITS = builder
                .comment("Minimum absorbed traits required for Apex Chimera (Stage 4).")
                .defineInRange("evo4Traits", 10, 1, 16);

        CHIMERA_EVO4_KILLS = builder
                .comment("Minimum recorded Chimera kills required for Apex Chimera (Stage 4).")
                .defineInRange("evo4Kills", 650, 1, 100000);

        CHIMERA_EVO5_EP = builder
                .comment("Minimum EP required to ascend into Absolute Being (Stage 5 Endgame).")
                .defineInRange("evo5Ep", 2500000.0D, 0.0D, 1000000000.0D);

        CHIMERA_EVO5_TRAITS = builder
                .comment("Minimum absorbed traits required for Absolute Being (Stage 5; 16 = all Mobility & Genome traits unlocked).")
                .defineInRange("evo5Traits", 16, 1, 16);

        CHIMERA_EVO5_KILLS = builder
                .comment("Minimum recorded Chimera kills required for Absolute Being (Stage 5).")
                .defineInRange("evo5Kills", 1500, 1, 200000);

        CHIMERA_PREDATION_COOLDOWN_SECONDS = builder
                .comment("Base cooldown in seconds for Chimeric Synthesis Mode 3 (Chimeric Predation).")
                .defineInRange("chimericPredationCooldownSeconds", 14, 3, 300);

        CHIMERA_MIMIC_BASE_DURATION_SECONDS = builder
                .comment("Base duration in seconds of temporary skills borrowed via Mimic Cell.")
                .defineInRange("mimicBaseDurationSeconds", 60, 15, 600);

        CHIMERA_MIMIC_STAGE_BONUS_SECONDS = builder
                .comment("Extra duration in seconds added per Chimera evolution stage above Stage 1 for Mimic Cell.")
                .defineInRange("mimicStageBonusSeconds", 15, 0, 120);

        CHIMERA_MIMIC_MAX_SIMULTANEOUS = builder
                .comment("Maximum number of simultaneous temporary mimicked skills (+1 with Chimeric Predator passive).")
                .defineInRange("mimicMaxSimultaneous", 2, 1, 8);

        CHIMERA_MIMIC_LIBRARY_MAX_SIZE = builder
                .comment("Maximum number of recent mimicked skill samples kept in the Mimicry Manager library.")
                .defineInRange("mimicLibraryMaxSize", 12, 4, 24);

        CHIMERA_MIMIC_REMANIFEST_MP_RATIO = builder
                .comment("Fraction of Max Magicule spent to re-manifest a saved skill from the Mimicry Manager (0.15 = 15% Max MP, -20% with Chimeric Predator).")
                .defineInRange("mimicRemanifestMpRatio", 0.15D, 0.0D, 0.50D);

        CHIMERA_PREDATOR_UNLOCK_MIN_STAGE = builder
                .comment("Minimum Chimera evolution stage required to awaken native Unique Skill: Predator.")
                .defineInRange("predatorUnlockMinStage", 3, 1, 5);

        CHIMERA_PREDATOR_UNLOCK_MIN_EP = builder
                .comment("Minimum EP required to awaken native Unique Skill: Predator from Chimeric Synthesis + Mimic Cell.")
                .defineInRange("predatorUnlockMinEp", 150000.0D, 0.0D, 1000000000.0D);

        CHIMERA_PREDATOR_UNLOCK_MIN_MIMICS = builder
                .comment("Minimum temporary skills mimicked via Mimic Cell required to awaken native Predator.")
                .defineInRange("predatorUnlockMinMimics", 10, 1, 500);

        CHIMERA_CHIMERIC_PREDATOR_MIN_STAGE = builder
                .comment("Minimum Chimera evolution stage required to optionally evolve Predator into Chimeric Predator.")
                .defineInRange("chimericPredatorMinStage", 4, 1, 5);

        CHIMERA_CHIMERIC_PREDATOR_MIN_EP = builder
                .comment("Minimum EP required to optionally evolve Predator into Chimeric Predator.")
                .defineInRange("chimericPredatorMinEp", 850000.0D, 0.0D, 1000000000.0D);

        CHIMERA_CHIMERIC_PREDATOR_MIN_MIMICS = builder
                .comment("Minimum temporary skills mimicked required to optionally evolve Predator into Chimeric Predator.")
                .defineInRange("chimericPredatorMinMimics", 20, 1, 1000);

        CHIMERA_CHIMERIC_PREDATOR_STORAGE_SLOTS = builder
                .comment("Spatial Storage slots for Chimeric Predator's Chimeric Stomach (must be >= 63 to safely migrate Predator).")
                .defineInRange("chimericPredatorStorageSlots", 81, 63, 216);

        CHIMERA_CHIMERIC_PREDATOR_STORAGE_MAX_STACK = builder
                .comment("Maximum stack size per slot inside Chimeric Predator's Chimeric Stomach.")
                .defineInRange("chimericPredatorStorageMaxStack", 256, 128, 2048);

        CHIMERA_CHIMERIC_PREDATOR_SHIFTING_DISCOUNT = builder
                .comment("Passive MP cost discount on Shifting Flesh granted while possessing Chimeric Predator (0.20 = -20%).")
                .defineInRange("chimericPredatorShiftingDiscount", 0.20D, 0.0D, 0.75D);

        CHIMERA_MILESTONES_ENABLED = builder
                .comment("Enable Spiritual Chimera racial milestones (continuous 25-kill HP/SHP curve + Boss, Trait, and Mimicry milestones).")
                .define("chimeraMilestonesEnabled", true);

        CHIMERA_RENDER_ORNAMENT = builder
                .comment("Render the Spiritual Chimera 3D bone exoskeleton & dynamic wings ornament (GeckoLib).")
                .define("renderChimeraOrnament", true);

        builder.pop();

        SPEC = builder.build();
    }

    private AliAddonConfig() {
    }
}
