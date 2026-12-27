package com.ali.tensuraaliaddon.race.shadowborn;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.ResistCountEvolutionRequirement;
import com.ali.tensuraaliaddon.registry.ModRaces;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.mojang.datafixers.util.Pair;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.race.template.EvolutionRequirement;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.skill.ExtraSkills;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stage 4: Abyssal Sovereign (Awakened Endgame Spiritual/Divine Form).
 * Requires 1,500,000 EP + Awakening (TDL/Hero) + mastered Spatial Motion (or Shadow Sovereign / Lord of Shadows) + 9 Resistances.
 * Standard 1.00x height, completely immune to Sunlight Photosensitivity, Spiritual/Divine flight,
 * Darkness Attack Nullification, Magic Sense, and maximum Space & Shadow synergy.
 */
public class AbyssalSovereignRace extends AbstractShadowbornRace {
    public AbyssalSovereignRace() {
        super(Difficulty.EXTREME);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, 75.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 500.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 20.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 9.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR_TOUGHNESS, DEFAULT_RACE_ID, 4.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, 0.32D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public int getShadowbornStage() {
        return 4;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(230000.0D, 340000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(230000.0D, 340000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOWBORN_EVO4_EP.get() : 1500000.0D;
        int resReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOWBORN_EVO4_RESISTANCES.get() : 9;

        boolean hasShadowLine = entity != null && (SkillUtils.hasSkillFully(entity, ModSkills.SHADOW_SOVEREIGN.get())
                || SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_SHADOWS.get()));

        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 25.0F);
        reqs.put(new EvolutionRequirement.AwakenRequirement(), 25.0F);
        reqs.put(new EvolutionRequirement.AbilityRequirement(
                hasShadowLine
                        ? (SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_SHADOWS.get())
                            ? ModSkills.LORD_OF_SHADOWS.get()
                            : ModSkills.SHADOW_SOVEREIGN.get())
                        : ExtraSkills.SPATIAL_MOTION.get(),
                !hasShadowLine
        ), 25.0F);
        reqs.put(new ResistCountEvolutionRequirement(resReq, false), 25.0F);
        return reqs;
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.UMBRAL_LORD.get());
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of();
    }
}
