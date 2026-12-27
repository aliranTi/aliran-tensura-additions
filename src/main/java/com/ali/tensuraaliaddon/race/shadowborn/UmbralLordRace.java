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
 * Stage 3: Umbral Lord (Pre-Awakening / Harvest Festival tier).
 * Requires 250,000 EP + mastered Shadow Motion (or Shadow Sovereign / Lord of Shadows) + 6 Resistances.
 * Overcomes Holy/Fire vulnerability, halves Sunlight penalties, and grants Spatial Motion intrinsically.
 */
public class UmbralLordRace extends AbstractShadowbornRace {
    public UmbralLordRace() {
        super(Difficulty.HARD);
        addAttributeModifier(Attributes.SCALE, DEFAULT_RACE_ID, -0.03D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, 24.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 190.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 11.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 5.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR_TOUGHNESS, DEFAULT_RACE_ID, 2.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, 0.26D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public int getShadowbornStage() {
        return 3;
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(45000.0D, 68000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(45000.0D, 68000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOWBORN_EVO3_EP.get() : 250000.0D;
        int resReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.SHADOWBORN_EVO3_RESISTANCES.get() : 6;

        boolean hasShadowLine = entity != null && (SkillUtils.hasSkillFully(entity, ModSkills.SHADOW_SOVEREIGN.get())
                || SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_SHADOWS.get()));

        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 35.0F);
        reqs.put(new EvolutionRequirement.AbilityRequirement(
                hasShadowLine
                        ? (SkillUtils.hasSkillFully(entity, ModSkills.LORD_OF_SHADOWS.get())
                            ? ModSkills.LORD_OF_SHADOWS.get()
                            : ModSkills.SHADOW_SOVEREIGN.get())
                        : ExtraSkills.SHADOW_MOTION.get(),
                !hasShadowLine
        ), 35.0F);
        reqs.put(new ResistCountEvolutionRequirement(resReq, false), 30.0F);
        return reqs;
    }

    @Override
    public ManasRace getDefaultEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.ABYSSAL_SOVEREIGN.get();
    }

    @Override
    public ManasRace getAwakeningEvolution(ManasRaceInstance instance, LivingEntity entity) {
        return ModRaces.ABYSSAL_SOVEREIGN.get();
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.PHANTOM_STALKER.get());
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.ABYSSAL_SOVEREIGN.get());
    }
}
