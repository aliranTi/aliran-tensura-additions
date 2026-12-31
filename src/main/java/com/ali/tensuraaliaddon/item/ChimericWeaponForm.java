package com.ali.tensuraaliaddon.item;

import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraTrait;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * Extensible catalog of Living Arsenal offensive weapon forms manifested via Shifting Flesh (Mode 0)
 * and selected/morphed through LivingArsenalRadialScreen.
 * Delivery 1 (v2.0.1): Flesh Razor (Katana) + Bonebreaker (Greatsword), plus offhand Rib Aegis unlock rules.
 * Delivery 2 (v2.0.2): Spine Lance, Rib Reaper, and Tendon Bow plug directly into this enum.
 */
public enum ChimericWeaponForm {
    FLESH_RAZOR("flesh_razor", 1, true, false, 0xFFC73848),
    BONEBREAKER("bonebreaker", 2, true, true, 0xFFD96B38),
    SPINE_LANCE("spine_lance", 2, false, false, 0xFFE2D2AE),
    RIB_REAPER("rib_reaper", 3, false, true, 0xFFB8356E),
    TENDON_BOW("tendon_bow", 3, false, true, 0xFF9C7DFF);

    private static final List<ChimericWeaponForm> IMPLEMENTED_FORMS = Arrays.stream(values())
            .filter(ChimericWeaponForm::isImplemented)
            .toList();

    private final String id;
    private final int minStage;
    private final boolean implemented;
    private final boolean twoHanded;
    private final int accentColor;

    ChimericWeaponForm(String id, int minStage, boolean implemented, boolean twoHanded, int accentColor) {
        this.id = id;
        this.minStage = minStage;
        this.implemented = implemented;
        this.twoHanded = twoHanded;
        this.accentColor = accentColor;
    }

    public String getId() {
        return id;
    }

    public int getMinStage() {
        return minStage;
    }

    public boolean isImplemented() {
        return implemented;
    }

    public boolean isTwoHanded() {
        return twoHanded;
    }

    public int getAccentColor() {
        return accentColor;
    }

    public String getNameKey() {
        return "arsenal.tensura_ali_addon.form." + id + ".name";
    }

    public String getStyleKey() {
        return "arsenal.tensura_ali_addon.form." + id + ".style";
    }

    public String getUnlockReqKey() {
        return "arsenal.tensura_ali_addon.form." + id + ".unlock";
    }

    /**
     * Checks whether the Chimera has unlocked this offensive weapon form based on evolution stage
     * and absorbed biological traits. Works on any Stage 3 branch.
     */
    public boolean isUnlocked(int stage, Collection<String> unlockedTraitIds) {
        if (stage < this.minStage) {
            return false;
        }
        return switch (this) {
            case FLESH_RAZOR -> true;
            case BONEBREAKER -> hasTrait(unlockedTraitIds, ChimeraTrait.TITAN_CARAPACE);
            case SPINE_LANCE -> hasTrait(unlockedTraitIds, ChimeraTrait.LEAPING);
            case RIB_REAPER -> hasTrait(unlockedTraitIds, ChimeraTrait.VAMPIRIC_HUNGER);
            case TENDON_BOW -> hasTrait(unlockedTraitIds, ChimeraTrait.ARCANE_CORE)
                    || hasTrait(unlockedTraitIds, ChimeraTrait.NOCTURNAL);
        };
    }

    public boolean isUnlocked(int stage, ChimeraData data) {
        return data != null && isUnlocked(stage, data.getUnlockedTraitsView());
    }

    /**
     * Unlock rule for Rib Aegis (Offhand Flesh Shield — Shifting Flesh Mode 3):
     * Stage 2+ AND (Titan Carapace OR Slime Elasticity).
     */
    public static boolean isRibAegisUnlocked(int stage, Collection<String> unlockedTraitIds) {
        if (stage < 2) {
            return false;
        }
        return hasTrait(unlockedTraitIds, ChimeraTrait.TITAN_CARAPACE)
                || hasTrait(unlockedTraitIds, ChimeraTrait.SLIME_ELASTICITY);
    }

    public static boolean isRibAegisUnlocked(int stage, ChimeraData data) {
        return data != null && isRibAegisUnlocked(stage, data.getUnlockedTraitsView());
    }

    public static List<ChimericWeaponForm> getImplementedForms() {
        return IMPLEMENTED_FORMS;
    }

    public static ChimericWeaponForm fromId(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String norm = raw.trim().toLowerCase(Locale.ROOT);
        for (ChimericWeaponForm form : values()) {
            if (form.id.equals(norm)) {
                return form;
            }
        }
        return null;
    }

    private static boolean hasTrait(Collection<String> unlockedTraitIds, ChimeraTrait trait) {
        return unlockedTraitIds != null && trait != null && unlockedTraitIds.contains(trait.getId());
    }
}
