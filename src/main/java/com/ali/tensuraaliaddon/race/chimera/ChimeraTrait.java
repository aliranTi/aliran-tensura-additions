package com.ali.tensuraaliaddon.race.chimera;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.animal.IronGolem;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

/**
 * Modular catalog of absorbable Spiritual Chimera traits:
 * - MOBILITY (5): Permanent once unlocked, individually toggleable.
 * - GENOME (11): Equippable into 1..5 Genome Slots (7 biological/Tensura + 4 addon race echoes).
 */
public enum ChimeraTrait {
    // ==================== Permanent Mobility & Utility Traits ====================
    AQUATIC("aquatic", Category.MOBILITY, 6, 0xFF38C9E8),
    WINGED("winged", Category.MOBILITY, 8, 0xFFE6F4FF),
    LEAPING("leaping", Category.MOBILITY, 8, 0xFF7BE86B),
    NOCTURNAL("nocturnal", Category.MOBILITY, 8, 0xFF9C7DFF),
    THERMAL("thermal", Category.MOBILITY, 8, 0xFFFF8844),

    // ==================== Equippable Combat / Biological Genome Traits ====================
    TITAN_CARAPACE("titan_carapace", Category.GENOME, 6, 0xFFB0BEC5),
    VENOMOUS_FANGS("venomous_fangs", Category.GENOME, 8, 0xFF66D95E),
    VAMPIRIC_HUNGER("vampiric_hunger", Category.GENOME, 10, 0xFFE5485B),
    ARCANE_CORE("arcane_core", Category.GENOME, 8, 0xFF56B8FF),
    DRAGONIC_MIGHT("dragonic_might", Category.GENOME, 5, 0xFFFFC94D),
    SLIME_ELASTICITY("slime_elasticity", Category.GENOME, 8, 0xFF5CE6B8),
    MIMIC_CELL("mimic_cell", Category.GENOME, 6, 0xFFD966FF),

    // ==================== Addon Race Echo Modules ====================
    ADAPTIVE_ECHO("adaptive_echo", Category.GENOME, 4, 0xFFFFD86B),
    MAGISTEEL_ECHO("magisteel_echo", Category.GENOME, 4, 0xFF7AE8F5),
    UMBRAL_ECHO("umbral_echo", Category.GENOME, 4, 0xFF9F6BFF),
    ASTRAL_ECHO("astral_echo", Category.GENOME, 4, 0xFFA6D4FF);

    public enum Category {
        MOBILITY,
        GENOME
    }

    private final String id;
    private final Category category;
    private final int requiredAbsorptions;
    private final int accentColor;

    ChimeraTrait(String id, Category category, int requiredAbsorptions, int accentColor) {
        this.id = id;
        this.category = category;
        this.requiredAbsorptions = requiredAbsorptions;
        this.accentColor = accentColor;
    }

    public String getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isMobility() {
        return category == Category.MOBILITY;
    }

    public boolean isGenome() {
        return category == Category.GENOME;
    }

    public int getRequiredAbsorptions() {
        return requiredAbsorptions;
    }

    public int getAccentColor() {
        return accentColor;
    }

    public String getNameKey() {
        return "chimera.tensura_ali_addon.trait." + id + ".name";
    }

    public String getDescKey() {
        return "chimera.tensura_ali_addon.trait." + id + ".desc";
    }

    public static ChimeraTrait fromId(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String norm = raw.trim().toLowerCase(Locale.ROOT);
        for (ChimeraTrait trait : values()) {
            if (trait.id.equals(norm)) {
                return trait;
            }
        }
        return null;
    }

    /**
     * Classifies a defeated/devoured entity into matching Chimera traits using vanilla types,
     * entity tags, and Tensura/modded entity registry path heuristics.
     */
    public static Set<ChimeraTrait> classifyEntity(LivingEntity entity) {
        EnumSet<ChimeraTrait> matched = EnumSet.noneOf(ChimeraTrait.class);
        if (entity == null) {
            return matched;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        String path = id != null ? id.getPath().toLowerCase(Locale.ROOT) : "";

        // Aquatic
        if (entity instanceof WaterAnimal || entity instanceof Dolphin || entity instanceof Guardian
                || entity instanceof Drowned || entity.getType().is(EntityTypeTags.AQUATIC)
                || path.contains("megalodon") || path.contains("aqua_") || path.contains("sisu")
                || path.contains("undine") || path.contains("shark") || path.contains("fish")
                || path.contains("squid") || path.contains("serpent") && path.contains("sea")) {
            matched.add(AQUATIC);
        }

        // Winged
        if (entity instanceof FlyingMob || entity instanceof Bat || entity instanceof Bee
                || entity instanceof Phantom || entity instanceof Blaze || entity instanceof Ghast
                || entity instanceof Vex || entity instanceof EnderDragon || entity instanceof WitherBoss
                || path.contains("winged") || path.contains("sylph") || path.contains("feathered")
                || path.contains("charybdis") || path.contains("dragon") || path.contains("harpy")
                || path.contains("bat") || path.contains("moth") || path.contains("eagle") || path.contains("bird")) {
            matched.add(WINGED);
        }

        // Leaping / Agile
        if (entity instanceof Rabbit || entity instanceof Frog || entity instanceof Cat
                || entity instanceof Ocelot || entity instanceof Wolf || entity instanceof AbstractHorse
                || entity instanceof Spider || entity instanceof Slime
                || path.contains("direwolf") || path.contains("wolf") || path.contains("spider")
                || path.contains("centipede") || path.contains("hound") || path.contains("raptor")) {
            matched.add(LEAPING);
        }

        // Nocturnal / Cave / Shadow
        if (entity instanceof EnderMan || entity instanceof Spider || entity instanceof Bat
                || entity instanceof Phantom || entity instanceof WitherSkeleton
                || entity.getType().is(EntityTypeTags.UNDEAD)
                || path.contains("shadow") || path.contains("wight") || path.contains("vampire")
                || path.contains("daemon") || path.contains("ghoul") || path.contains("specter")) {
            matched.add(NOCTURNAL);
        }

        // Thermal (Fire / Frost)
        if (entity instanceof Blaze || entity instanceof MagmaCube || entity instanceof Strider
                || entity instanceof PolarBear || entity.fireImmune()
                || path.contains("ifrit") || path.contains("salamander") || path.contains("flame")
                || path.contains("fire") || path.contains("frost") || path.contains("ice")
                || path.contains("blizzard") || path.contains("magma") || path.contains("stray")) {
            matched.add(THERMAL);
        }

        // Titan Carapace (Armored / Golem / Heavy)
        if (entity instanceof IronGolem || entity instanceof Ravager
                || path.contains("golem") || path.contains("colossus") || path.contains("armorsaurus")
                || path.contains("dwarf") || path.contains("knight") || path.contains("warden")
                || path.contains("orc_lord") || path.contains("orc_disaster") || path.contains("ogre")) {
            matched.add(TITAN_CARAPACE);
        }

        // Venomous Fangs
        if (entity instanceof CaveSpider || entity instanceof Spider || entity instanceof WitherSkeleton
                || entity instanceof WitherBoss
                || path.contains("serpent") || path.contains("venom") || path.contains("poison")
                || path.contains("spider") || path.contains("centipede") || path.contains("scorpion")
                || path.contains("viper") || path.contains("ant")) {
            matched.add(VENOMOUS_FANGS);
        }

        // Vampiric Hunger (Undead / Vampire / Demon)
        if (entity.getType().is(EntityTypeTags.UNDEAD) || entity instanceof WitherBoss
                || path.contains("vampire") || path.contains("daemon") || path.contains("wight")
                || path.contains("ghoul") || path.contains("lich") || path.contains("orc_disaster")) {
            matched.add(VAMPIRIC_HUNGER);
        }

        // Arcane Core (Magic / Spirit / Elemental)
        if (entity instanceof Witch || entity instanceof Evoker || entity instanceof Vex
                || path.contains("elemental") || path.contains("spirit") || path.contains("ifrit")
                || path.contains("sylph") || path.contains("undine") || path.contains("gnome")
                || path.contains("akash") || path.contains("daemon") || path.contains("mage")
                || path.contains("shizu") || path.contains("hinata")) {
            matched.add(ARCANE_CORE);
        }

        // Dragonic Might (Dragons / Bosses)
        if (entity instanceof EnderDragon || entity instanceof WitherBoss
                || path.contains("dragon") || path.contains("charybdis") || path.contains("boss")
                || path.contains("colossus") || path.contains("orc_disaster") || path.contains("hinata")
                || path.contains("gazel")) {
            matched.add(DRAGONIC_MIGHT);
        }

        // Slime Elasticity
        if (entity instanceof Slime || path.contains("slime")) {
            matched.add(SLIME_ELASTICITY);
        }

        // Mimic Cell (any skill-bearing Tensura entity, or Slimes / Vampires / Daemons / Otherworlders / Bosses)
        boolean hasSkills = false;
        try {
            hasSkills = !io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(entity).getLearnedSkills().isEmpty();
        } catch (Throwable ignored) {
            // Safe fallback in headless unit tests or non-skill entities
        }
        if (hasSkills
                || entity instanceof Slime
                || entity instanceof EnderDragon
                || entity instanceof WitherBoss
                || entity.getMaxHealth() >= 150.0F
                || path.contains("slime")
                || path.contains("vampire")
                || path.contains("daemon")
                || path.contains("otherworlder")
                || path.contains("hinata")
                || path.contains("shizu")
                || path.contains("gazel")
                || path.contains("charybdis")
                || path.contains("orc_disaster")
                || path.contains("mimic")) {
            matched.add(MIMIC_CELL);
        }

        return matched;
    }

    /**
     * Pure string-path classifier usable from unit tests without requiring Minecraft entity instances.
     */
    public static Set<ChimeraTrait> classifyByPath(String entityPath) {
        EnumSet<ChimeraTrait> matched = EnumSet.noneOf(ChimeraTrait.class);
        if (entityPath == null || entityPath.isBlank()) {
            return matched;
        }
        String path = entityPath.trim().toLowerCase(Locale.ROOT);
        if (path.contains("squid") || path.contains("dolphin") || path.contains("guardian")
                || path.contains("drowned") || path.contains("megalodon") || path.contains("aqua_")
                || path.contains("undine") || path.contains("sisu")) {
            matched.add(AQUATIC);
        }
        if (path.contains("phantom") || path.contains("bat") || path.contains("bee")
                || path.contains("blaze") || path.contains("winged") || path.contains("sylph")
                || path.contains("feathered") || path.contains("charybdis") || path.contains("dragon")) {
            matched.add(WINGED);
        }
        if (path.contains("rabbit") || path.contains("frog") || path.contains("direwolf")
                || path.contains("wolf") || path.contains("spider") || path.contains("slime")) {
            matched.add(LEAPING);
        }
        if (path.contains("enderman") || path.contains("phantom") || path.contains("zombie")
                || path.contains("skeleton") || path.contains("shadow") || path.contains("wight")
                || path.contains("vampire") || path.contains("daemon")) {
            matched.add(NOCTURNAL);
        }
        if (path.contains("blaze") || path.contains("magma") || path.contains("strider")
                || path.contains("ifrit") || path.contains("salamander") || path.contains("stray")
                || path.contains("polar_bear")) {
            matched.add(THERMAL);
        }
        if (path.contains("golem") || path.contains("colossus") || path.contains("armorsaurus")
                || path.contains("ravager") || path.contains("warden")) {
            matched.add(TITAN_CARAPACE);
        }
        if (path.contains("spider") || path.contains("serpent") || path.contains("wither")
                || path.contains("centipede") || path.contains("venom") || path.contains("poison")) {
            matched.add(VENOMOUS_FANGS);
        }
        if (path.contains("vampire") || path.contains("daemon") || path.contains("wight")
                || path.contains("zombie") || path.contains("wither") || path.contains("orc_disaster")) {
            matched.add(VAMPIRIC_HUNGER);
        }
        if (path.contains("witch") || path.contains("evoker") || path.contains("elemental")
                || path.contains("spirit") || path.contains("ifrit") || path.contains("sylph")
                || path.contains("undine") || path.contains("gnome") || path.contains("daemon")) {
            matched.add(ARCANE_CORE);
        }
        if (path.contains("dragon") || path.contains("charybdis") || path.contains("colossus")
                || path.contains("orc_disaster") || path.contains("wither")) {
            matched.add(DRAGONIC_MIGHT);
        }
        if (path.contains("slime")) {
            matched.add(SLIME_ELASTICITY);
        }
        if (path.contains("slime") || path.contains("vampire") || path.contains("daemon")
                || path.contains("otherworlder") || path.contains("hinata") || path.contains("shizu")
                || path.contains("gazel") || path.contains("charybdis") || path.contains("orc_disaster")
                || path.contains("mimic") || path.contains("dragon") || path.contains("wither")) {
            matched.add(MIMIC_CELL);
        }
        return matched;
    }
}
