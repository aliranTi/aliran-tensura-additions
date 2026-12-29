package com.ali.tensuraaliaddon.registry;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.race.adapter.AdapterRace;
import com.ali.tensuraaliaddon.race.adapter.ApexAdapterRace;
import com.ali.tensuraaliaddon.race.adapter.EvolvedAdapterRace;
import com.ali.tensuraaliaddon.race.adapter.TrueAdapterRace;
import com.ali.tensuraaliaddon.race.astral.AstralKinRace;
import com.ali.tensuraaliaddon.race.astral.AstralSageRace;
import com.ali.tensuraaliaddon.race.astral.CelestialSovereignRace;
import com.ali.tensuraaliaddon.race.astral.StarbornRace;
import com.ali.tensuraaliaddon.race.chimera.AbsoluteBeingRace;
import com.ali.tensuraaliaddon.race.chimera.ApexChimeraRace;
import com.ali.tensuraaliaddon.race.chimera.ArcaneChimeraRace;
import com.ali.tensuraaliaddon.race.chimera.FeralChimeraRace;
import com.ali.tensuraaliaddon.race.chimera.GreaterChimeraRace;
import com.ali.tensuraaliaddon.race.chimera.LesserChimeraRace;
import com.ali.tensuraaliaddon.race.chimera.UmbralChimeraRace;
import com.ali.tensuraaliaddon.race.construct.ArcaneGolemRace;
import com.ali.tensuraaliaddon.race.construct.DivineAutomatonRace;
import com.ali.tensuraaliaddon.race.construct.MagisteelAutomatonRace;
import com.ali.tensuraaliaddon.race.construct.SovereignConstructRace;
import com.ali.tensuraaliaddon.race.shadowborn.AbyssalSovereignRace;
import com.ali.tensuraaliaddon.race.shadowborn.PhantomStalkerRace;
import com.ali.tensuraaliaddon.race.shadowborn.ShadowkinRace;
import com.ali.tensuraaliaddon.race.shadowborn.UmbralLordRace;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.RaceAPI;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRaces {
    public static final DeferredRegister<ManasRace> RACES =
            DeferredRegister.create(RaceAPI.getRaceRegistryKey(), TensuraAliAddon.MOD_ID);

    public static final DeferredHolder<ManasRace, AdapterRace> ADAPTER =
            RACES.register("adapter", AdapterRace::new);

    public static final DeferredHolder<ManasRace, EvolvedAdapterRace> EVOLVED_ADAPTER =
            RACES.register("evolved_adapter", EvolvedAdapterRace::new);

    public static final DeferredHolder<ManasRace, TrueAdapterRace> TRUE_ADAPTER =
            RACES.register("true_adapter", TrueAdapterRace::new);

    public static final DeferredHolder<ManasRace, ApexAdapterRace> APEX_ADAPTER =
            RACES.register("apex_adapter", ApexAdapterRace::new);

    public static final DeferredHolder<ManasRace, MagisteelAutomatonRace> MAGISTEEL_AUTOMATON =
            RACES.register("magisteel_automaton", MagisteelAutomatonRace::new);

    public static final DeferredHolder<ManasRace, ArcaneGolemRace> ARCANE_GOLEM =
            RACES.register("arcane_golem", ArcaneGolemRace::new);

    public static final DeferredHolder<ManasRace, SovereignConstructRace> SOVEREIGN_CONSTRUCT =
            RACES.register("sovereign_construct", SovereignConstructRace::new);

    public static final DeferredHolder<ManasRace, DivineAutomatonRace> DIVINE_AUTOMATON =
            RACES.register("divine_automaton", DivineAutomatonRace::new);

    public static final DeferredHolder<ManasRace, ShadowkinRace> SHADOWKIN =
            RACES.register("shadowkin", ShadowkinRace::new);

    public static final DeferredHolder<ManasRace, PhantomStalkerRace> PHANTOM_STALKER =
            RACES.register("phantom_stalker", PhantomStalkerRace::new);

    public static final DeferredHolder<ManasRace, UmbralLordRace> UMBRAL_LORD =
            RACES.register("umbral_lord", UmbralLordRace::new);

    public static final DeferredHolder<ManasRace, AbyssalSovereignRace> ABYSSAL_SOVEREIGN =
            RACES.register("abyssal_sovereign", AbyssalSovereignRace::new);

    public static final DeferredHolder<ManasRace, AstralKinRace> ASTRAL_KIN =
            RACES.register("astral_kin", AstralKinRace::new);

    public static final DeferredHolder<ManasRace, StarbornRace> STARBORN =
            RACES.register("starborn", StarbornRace::new);

    public static final DeferredHolder<ManasRace, AstralSageRace> ASTRAL_SAGE =
            RACES.register("astral_sage", AstralSageRace::new);

    public static final DeferredHolder<ManasRace, CelestialSovereignRace> CELESTIAL_SOVEREIGN =
            RACES.register("celestial_sovereign", CelestialSovereignRace::new);

    public static final DeferredHolder<ManasRace, LesserChimeraRace> LESSER_CHIMERA =
            RACES.register("lesser_chimera", LesserChimeraRace::new);

    public static final DeferredHolder<ManasRace, GreaterChimeraRace> GREATER_CHIMERA =
            RACES.register("greater_chimera", GreaterChimeraRace::new);

    public static final DeferredHolder<ManasRace, FeralChimeraRace> FERAL_CHIMERA =
            RACES.register("feral_chimera", FeralChimeraRace::new);

    public static final DeferredHolder<ManasRace, UmbralChimeraRace> UMBRAL_CHIMERA =
            RACES.register("umbral_chimera", UmbralChimeraRace::new);

    public static final DeferredHolder<ManasRace, ArcaneChimeraRace> ARCANE_CHIMERA =
            RACES.register("arcane_chimera", ArcaneChimeraRace::new);

    public static final DeferredHolder<ManasRace, ApexChimeraRace> APEX_CHIMERA =
            RACES.register("apex_chimera", ApexChimeraRace::new);

    public static final DeferredHolder<ManasRace, AbsoluteBeingRace> ABSOLUTE_BEING =
            RACES.register("absolute_being", AbsoluteBeingRace::new);

    private ModRaces() {
    }

    public static void register(IEventBus modEventBus) {
        RACES.register(modEventBus);
    }
}
