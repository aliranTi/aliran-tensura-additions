package com.ali.tensuraaliaddon.registry;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.skill.adaptation.AdaptiveResistanceSkill;
import com.ali.tensuraaliaddon.skill.adaptation.LordOfAdaptationSkill;
import com.ali.tensuraaliaddon.skill.artifice.LordOfArtificeSkill;
import com.ali.tensuraaliaddon.skill.chimera.ChimericPredatorSkill;
import com.ali.tensuraaliaddon.skill.command.LordOfCommandSkill;
import com.ali.tensuraaliaddon.skill.intrinsic.AdaptivePulseSkill;
import com.ali.tensuraaliaddon.skill.intrinsic.CelestialSealSkill;
import com.ali.tensuraaliaddon.skill.intrinsic.ChimericSynthesisSkill;
import com.ali.tensuraaliaddon.skill.intrinsic.CoreOverloadSkill;
import com.ali.tensuraaliaddon.skill.intrinsic.ShiftingFleshSkill;
import com.ali.tensuraaliaddon.skill.intrinsic.UmbralDomainSkill;
import com.ali.tensuraaliaddon.skill.possession.LordOfPossessionSkill;
import com.ali.tensuraaliaddon.skill.possession.UsurpingPossessionSkill;
import com.ali.tensuraaliaddon.skill.shadow.LordOfShadowsSkill;
import com.ali.tensuraaliaddon.skill.shadow.ShadowSovereignSkill;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSkills {
    public static final DeferredRegister<ManasSkill> SKILLS =
            DeferredRegister.create(SkillAPI.getSkillRegistryKey(), TensuraAliAddon.MOD_ID);

    public static final DeferredHolder<ManasSkill, AdaptiveResistanceSkill> ADAPTIVE_RESISTANCE =
            SKILLS.register("adaptive_resistance", AdaptiveResistanceSkill::new);

    public static final DeferredHolder<ManasSkill, LordOfAdaptationSkill> LORD_OF_ADAPTATION =
            SKILLS.register("lord_of_adaptation", LordOfAdaptationSkill::new);

    public static final DeferredHolder<ManasSkill, UsurpingPossessionSkill> USURPING_POSSESSION =
            SKILLS.register("usurping_possession", UsurpingPossessionSkill::new);

    public static final DeferredHolder<ManasSkill, LordOfPossessionSkill> LORD_OF_POSSESSION =
            SKILLS.register("lord_of_possession", LordOfPossessionSkill::new);

    public static final DeferredHolder<ManasSkill, LordOfCommandSkill> LORD_OF_COMMAND =
            SKILLS.register("lord_of_command", LordOfCommandSkill::new);

    public static final DeferredHolder<ManasSkill, ShadowSovereignSkill> SHADOW_SOVEREIGN =
            SKILLS.register("shadow_sovereign", ShadowSovereignSkill::new);

    public static final DeferredHolder<ManasSkill, LordOfShadowsSkill> LORD_OF_SHADOWS =
            SKILLS.register("lord_of_shadows", LordOfShadowsSkill::new);

    public static final DeferredHolder<ManasSkill, LordOfArtificeSkill> LORD_OF_ARTIFICE =
            SKILLS.register("lord_of_artifice", LordOfArtificeSkill::new);

    public static final DeferredHolder<ManasSkill, CoreOverloadSkill> CORE_OVERLOAD =
            SKILLS.register("core_overload", CoreOverloadSkill::new);

    public static final DeferredHolder<ManasSkill, AdaptivePulseSkill> ADAPTIVE_PULSE =
            SKILLS.register("adaptive_pulse", AdaptivePulseSkill::new);

    public static final DeferredHolder<ManasSkill, UmbralDomainSkill> UMBRAL_DOMAIN =
            SKILLS.register("umbral_domain", UmbralDomainSkill::new);

    public static final DeferredHolder<ManasSkill, CelestialSealSkill> CELESTIAL_SEAL =
            SKILLS.register("celestial_seal", CelestialSealSkill::new);

    public static final DeferredHolder<ManasSkill, ChimericSynthesisSkill> CHIMERIC_SYNTHESIS =
            SKILLS.register("chimeric_synthesis", ChimericSynthesisSkill::new);

    public static final DeferredHolder<ManasSkill, ShiftingFleshSkill> SHIFTING_FLESH =
            SKILLS.register("shifting_flesh", ShiftingFleshSkill::new);

    public static final DeferredHolder<ManasSkill, ChimericPredatorSkill> CHIMERIC_PREDATOR =
            SKILLS.register("chimeric_predator", ChimericPredatorSkill::new);

    private ModSkills() {
    }

    public static void register(IEventBus modEventBus) {
        SKILLS.register(modEventBus);
    }
}
