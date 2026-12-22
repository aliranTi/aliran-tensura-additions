package com.ali.tensuraaliaddon.race.adapter;

import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.race.ResistCountEvolutionRequirement;
import com.ali.tensuraaliaddon.registry.ModRaces;
import com.ali.tensuraaliaddon.registry.ModSkills;
import com.mojang.datafixers.util.Pair;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.tensura.race.template.EvolutionRequirement;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stage 4: Apex Adapter (Awakened Endgame Form).
 * Requires 500,000 EP + True Demon Lord / True Hero Awakening + Lord of Adaptation + 5 Nullifications.
 */
public class ApexAdapterRace extends AbstractAdapterRace {
    public ApexAdapterRace() {
        super(Difficulty.EXTREME);
        // Compact perfected form (1.00x normal human height) with low endgame HP (100 HP = 50 hearts)
        addAttributeModifier(Attributes.SCALE, DEFAULT_RACE_ID, 0.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MAX_HEALTH, DEFAULT_RACE_ID, 80.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(TensuraAttributes.MAX_SPIRITUAL_HEALTH, DEFAULT_RACE_ID, 450.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, DEFAULT_RACE_ID, 20.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR, DEFAULT_RACE_ID, 10.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.ARMOR_TOUGHNESS, DEFAULT_RACE_ID, 6.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, DEFAULT_RACE_ID, 0.55D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, DEFAULT_RACE_ID, 0.022D, AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public int getAdapterStage() {
        return 4;
    }

    @Override
    public String getIconPathName() {
        return "apex_adapter";
    }

    @Override
    public Pair<Double, Double> getBaseAuraRange() {
        return Pair.of(200000.0D, 300000.0D);
    }

    @Override
    public Pair<Double, Double> getBaseMagiculeRange() {
        return Pair.of(200000.0D, 300000.0D);
    }

    @Override
    public Map<EvolutionRequirement, Float> getEvolutionRequirements(ManasRaceInstance instance, LivingEntity entity) {
        double epReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ADAPTER_EVO4_EP.get() : 1500000.0D;
        int nullReq = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.ADAPTER_EVO4_NULLIFICATIONS.get() : 6;
        Map<EvolutionRequirement, Float> reqs = new LinkedHashMap<>();
        reqs.put(new EvolutionRequirement.EPRequirement(epReq), 25.0F);
        reqs.put(new EvolutionRequirement.AwakenRequirement(), 25.0F);
        reqs.put(new EvolutionRequirement.AbilityRequirement(ModSkills.LORD_OF_ADAPTATION.get(), false), 25.0F);
        reqs.put(new ResistCountEvolutionRequirement(nullReq, true), 25.0F);
        return reqs;
    }

    @Override
    public List<ManasRace> getPreviousEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of(ModRaces.TRUE_ADAPTER.get());
    }

    @Override
    public List<ManasRace> getNextEvolutions(ManasRaceInstance instance, LivingEntity entity) {
        return List.of();
    }
}
