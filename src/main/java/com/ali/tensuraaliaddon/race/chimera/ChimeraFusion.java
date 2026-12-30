package com.ali.tensuraaliaddon.race.chimera;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * Automatic 2-trait fusion synergies activated when both component traits are equipped
 * simultaneously inside a Chimera's Genome Slots (capped by stage: 0 / 1 / 1 / 2 / 3).
 */
public enum ChimeraFusion {
    ECLIPSE_RESONANCE("eclipse_resonance", ChimeraTrait.UMBRAL_ECHO, ChimeraTrait.ASTRAL_ECHO, 0xFF9F88FF),
    PREDATORY_EVOLUTION("predatory_evolution", ChimeraTrait.ADAPTIVE_ECHO, ChimeraTrait.VAMPIRIC_HUNGER, 0xFFFF7A59),
    LIVING_FORTRESS("living_fortress", ChimeraTrait.TITAN_CARAPACE, ChimeraTrait.MAGISTEEL_ECHO, 0xFF7BE8F5),
    CALAMITY_SOVEREIGN("calamity_sovereign", ChimeraTrait.DRAGONIC_MIGHT, ChimeraTrait.ARCANE_CORE, 0xFFFFD05C),
    ABYSSAL_STALKER("abyssal_stalker", ChimeraTrait.UMBRAL_ECHO, ChimeraTrait.VENOMOUS_FANGS, 0xFF7CE87E),
    FLUID_NULLIFIER("fluid_nullifier", ChimeraTrait.SLIME_ELASTICITY, ChimeraTrait.ADAPTIVE_ECHO, 0xFF66F0C8);

    private final String id;
    private final ChimeraTrait first;
    private final ChimeraTrait second;
    private final int accentColor;

    ChimeraFusion(String id, ChimeraTrait first, ChimeraTrait second, int accentColor) {
        this.id = id;
        this.first = first;
        this.second = second;
        this.accentColor = accentColor;
    }

    public String getId() {
        return id;
    }

    public ChimeraTrait getFirst() {
        return first;
    }

    public ChimeraTrait getSecond() {
        return second;
    }

    public int getAccentColor() {
        return accentColor;
    }

    public String getNameKey() {
        return "chimera.tensura_ali_addon.fusion." + id + ".name";
    }

    public String getDescKey() {
        return "chimera.tensura_ali_addon.fusion." + id + ".desc";
    }

    public boolean matches(Collection<String> traitIds) {
        return traitIds != null && traitIds.contains(first.getId()) && traitIds.contains(second.getId());
    }

    /**
     * Discovery rule: a Fusion remains hidden as "???" until the player has unlocked
     * BOTH of its two component Genome traits.
     */
    public boolean isDiscovered(Collection<String> unlockedTraitIds) {
        return unlockedTraitIds != null
                && unlockedTraitIds.contains(first.getId())
                && unlockedTraitIds.contains(second.getId());
    }

    public static List<ChimeraFusion> resolveActive(Collection<String> equippedTraitIds, int maxFusions) {
        if (equippedTraitIds == null || equippedTraitIds.isEmpty() || maxFusions <= 0) {
            return List.of();
        }
        List<ChimeraFusion> active = new ArrayList<>();
        for (ChimeraFusion fusion : values()) {
            if (fusion.matches(equippedTraitIds)) {
                active.add(fusion);
                if (active.size() >= maxFusions) {
                    break;
                }
            }
        }
        return List.copyOf(active);
    }

    public static int countAvailableFusions(Collection<String> unlockedTraitIds) {
        if (unlockedTraitIds == null || unlockedTraitIds.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (ChimeraFusion fusion : values()) {
            if (fusion.matches(unlockedTraitIds)) {
                count++;
            }
        }
        return count;
    }

    public static ChimeraFusion fromId(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String norm = raw.trim().toLowerCase(Locale.ROOT);
        for (ChimeraFusion fusion : values()) {
            if (fusion.id.equals(norm)) {
                return fusion;
            }
        }
        return null;
    }
}
