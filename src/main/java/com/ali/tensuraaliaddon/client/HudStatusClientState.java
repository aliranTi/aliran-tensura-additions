package com.ali.tensuraaliaddon.client;

/**
 * Pure-data client state for the dynamic HUD overlay and Tensura-style Progress GUI.
 * Free of client-only Minecraft classes so it is safely callable from common network handlers and unit tests.
 */
public final class HudStatusClientState {
    public static final int ENV_NONE = 0;
    public static final int ENV_SHADOWBORN_SUNLIGHT = 1;
    public static final int ENV_ASTRAL_STARLIGHT = 2;
    public static final int ENV_ASTRAL_UNDERGROUND = 3;

    private static volatile int umbralDomainTicks = 0;
    private static volatile int umbralDomainStage = 0;
    private static volatile int shadowAmbushTicks = 0;
    private static volatile boolean shadowAmbushUltimate = false;
    private static volatile int envState = ENV_NONE;
    private static volatile String adaptSkillKey = "";
    private static volatile int adaptCurrent = 0;
    private static volatile int adaptRequired = 0;
    private static volatile boolean adaptIsNullification = false;
    private static volatile int adaptDisplayTicks = 0;
    private static volatile int absorbedSkillsCount = 0;
    private static volatile int version = 0;

    private HudStatusClientState() {
    }

    public static void update(
            int umbralTicks,
            int umbralStage,
            int ambushTicks,
            boolean ambushUlt,
            int env,
            String adaptKey,
            int adaptCur,
            int adaptReq,
            boolean adaptNull,
            int adaptDispTicks,
            int absorbed
    ) {
        umbralDomainTicks = Math.max(0, umbralTicks);
        umbralDomainStage = Math.max(0, umbralStage);
        shadowAmbushTicks = Math.max(0, ambushTicks);
        shadowAmbushUltimate = ambushUlt;
        envState = env;
        adaptSkillKey = adaptKey != null ? adaptKey : "";
        adaptCurrent = Math.max(0, adaptCur);
        adaptRequired = Math.max(0, adaptReq);
        adaptIsNullification = adaptNull;
        adaptDisplayTicks = Math.max(0, adaptDispTicks);
        absorbedSkillsCount = Math.max(0, absorbed);
        version++;
    }

    /**
     * Smoothly decrements client-side countdown timers each client tick between server syncs.
     */
    public static void tickDown() {
        boolean changed = false;
        if (umbralDomainTicks > 0) {
            umbralDomainTicks--;
            changed = true;
        }
        if (shadowAmbushTicks > 0) {
            shadowAmbushTicks--;
            changed = true;
        }
        if (adaptDisplayTicks > 0) {
            adaptDisplayTicks--;
            changed = true;
            if (adaptDisplayTicks == 0) {
                adaptSkillKey = "";
                adaptCurrent = 0;
                adaptRequired = 0;
            }
        }
        if (changed) {
            version++;
        }
    }

    public static void clear() {
        umbralDomainTicks = 0;
        umbralDomainStage = 0;
        shadowAmbushTicks = 0;
        shadowAmbushUltimate = false;
        envState = ENV_NONE;
        adaptSkillKey = "";
        adaptCurrent = 0;
        adaptRequired = 0;
        adaptIsNullification = false;
        adaptDisplayTicks = 0;
        absorbedSkillsCount = 0;
        version++;
    }

    public static int getVersion() {
        return version;
    }

    public static boolean hasAnyActiveStatus() {
        return umbralDomainTicks > 0
                || shadowAmbushTicks > 0
                || envState != ENV_NONE
                || hasActiveAdaptationIndicator();
    }

    public static int getUmbralDomainTicks() {
        return umbralDomainTicks;
    }

    public static int getUmbralDomainStage() {
        return umbralDomainStage;
    }

    public static int getShadowAmbushTicks() {
        return shadowAmbushTicks;
    }

    public static boolean isShadowAmbushUltimate() {
        return shadowAmbushUltimate;
    }

    public static int getEnvState() {
        return envState;
    }

    public static String getAdaptSkillKey() {
        return adaptSkillKey;
    }

    public static int getAdaptCurrent() {
        return adaptCurrent;
    }

    public static int getAdaptRequired() {
        return adaptRequired;
    }

    public static boolean isAdaptIsNullification() {
        return adaptIsNullification;
    }

    public static int getAdaptDisplayTicks() {
        return adaptDisplayTicks;
    }

    public static int getAbsorbedSkillsCount() {
        return absorbedSkillsCount;
    }

    public static boolean hasActiveAdaptationIndicator() {
        return adaptDisplayTicks > 0 && adaptSkillKey != null && !adaptSkillKey.isBlank() && adaptRequired > 0;
    }
}
