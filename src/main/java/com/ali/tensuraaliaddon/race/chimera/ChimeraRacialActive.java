package com.ali.tensuraaliaddon.race.chimera;

import java.util.Locale;

/**
 * Selectable racial active abilities bound to Tensura's native Racial Ability keybind (R).
 * Players unlock additional actives as they absorb traits and choose their active R slot
 * inside the Chimera Genome GUI (Shift + R).
 */
public enum ChimeraRacialActive {
    PREDATORY_LUNGE("predatory_lunge", null, 8, 120.0D, 0xFFE86A54),
    ABYSSAL_SURGE("abyssal_surge", ChimeraTrait.AQUATIC, 7, 140.0D, 0xFF38C9E8),
    GALE_UPDRAFT("gale_updraft", ChimeraTrait.WINGED, 8, 160.0D, 0xFFD9F3FF),
    CORROSIVE_MIST("corrosive_mist", ChimeraTrait.VENOMOUS_FANGS, 12, 220.0D, 0xFF66D95E),
    SYMBIOTIC_HARDEN("symbiotic_harden", ChimeraTrait.TITAN_CARAPACE, 15, 250.0D, 0xFFB0BEC5),
    UMBRAL_BLINK("umbral_blink", ChimeraTrait.UMBRAL_ECHO, 9, 200.0D, 0xFF9F6BFF),
    CHIMERIC_BREATH("chimeric_breath", ChimeraTrait.ARCANE_CORE, 14, 320.0D, 0xFFFFC94D);

    private final String id;
    private final ChimeraTrait requiredTrait;
    private final int cooldownSeconds;
    private final double baseMpCost;
    private final int accentColor;

    ChimeraRacialActive(String id, ChimeraTrait requiredTrait, int cooldownSeconds, double baseMpCost, int accentColor) {
        this.id = id;
        this.requiredTrait = requiredTrait;
        this.cooldownSeconds = cooldownSeconds;
        this.baseMpCost = baseMpCost;
        this.accentColor = accentColor;
    }

    public String getId() {
        return id;
    }

    public ChimeraTrait getRequiredTrait() {
        return requiredTrait;
    }

    public boolean isUnlocked(ChimeraData data) {
        return requiredTrait == null || (data != null && data.isTraitUnlocked(requiredTrait));
    }

    public int getCooldownSeconds() {
        return cooldownSeconds;
    }

    public double getBaseMpCost() {
        return baseMpCost;
    }

    public int getAccentColor() {
        return accentColor;
    }

    public String getNameKey() {
        return "chimera.tensura_ali_addon.active." + id + ".name";
    }

    public String getDescKey() {
        return "chimera.tensura_ali_addon.active." + id + ".desc";
    }

    public static ChimeraRacialActive fromId(String raw) {
        if (raw == null || raw.isBlank()) {
            return PREDATORY_LUNGE;
        }
        String norm = raw.trim().toLowerCase(Locale.ROOT);
        for (ChimeraRacialActive active : values()) {
            if (active.id.equals(norm)) {
                return active;
            }
        }
        return PREDATORY_LUNGE;
    }
}
