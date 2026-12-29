package com.ali.tensuraaliaddon.race.chimera;

import java.util.Locale;

/**
 * Stage 3 evolutionary branches of the Spiritual Chimera lineage, retained as permanent heritage
 * after converging into Apex Chimera (Stage 4) and Absolute Being (Stage 5).
 */
public enum ChimeraBranch {
    NONE("none", 0xFFD8B878),
    FERAL("feral", 0xFFE85A4F),
    UMBRAL("umbral", 0xFF9E6BFF),
    ARCANE("arcane", 0xFF5CE1FF);

    private final String id;
    private final int accentColor;

    ChimeraBranch(String id, int accentColor) {
        this.id = id;
        this.accentColor = accentColor;
    }

    public String getId() {
        return id;
    }

    public int getAccentColor() {
        return accentColor;
    }

    public String getTranslationKey() {
        return "chimera.tensura_ali_addon.branch." + id;
    }

    public static ChimeraBranch fromId(String raw) {
        if (raw == null || raw.isBlank()) {
            return NONE;
        }
        String norm = raw.trim().toLowerCase(Locale.ROOT);
        for (ChimeraBranch b : values()) {
            if (b.id.equals(norm)) {
                return b;
            }
        }
        return NONE;
    }
}
