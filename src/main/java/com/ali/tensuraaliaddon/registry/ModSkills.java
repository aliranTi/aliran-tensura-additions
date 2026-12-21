package com.ali.tensuraaliaddon.registry;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.skill.adaptation.AdaptiveResistanceSkill;
import com.ali.tensuraaliaddon.skill.adaptation.LordOfAdaptationSkill;
import com.ali.tensuraaliaddon.skill.command.LordOfCommandSkill;
import com.ali.tensuraaliaddon.skill.possession.LordOfPossessionSkill;
import com.ali.tensuraaliaddon.skill.possession.UsurpingPossessionSkill;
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

    private ModSkills() {
    }

    public static void register(IEventBus modEventBus) {
        SKILLS.register(modEventBus);
    }
}
