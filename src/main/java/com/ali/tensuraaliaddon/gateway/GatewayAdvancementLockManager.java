package com.ali.tensuraaliaddon.gateway;

import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Pure Java decision engine and Tier 1 default advancement lock registry for Gateways.
 * Keeps no runtime MinecraftServer/Level/Player state so it can be unit tested directly.
 */
public final class GatewayAdvancementLockManager {
    private static final Map<String, String> DEFAULT_TIER1_LOCKS;

    static {
        Map<String, String> locks = new LinkedHashMap<>();
        locks.put("tensura_ali_addon:colossus_forge_trial", "tensura:spirit_protector");
        locks.put("tensura_ali_addon:dwargon_trial", "tensura:master_smith");
        locks.put("tensura_ali_addon:elemental_sanctum", "tensura:labyrinth");
        DEFAULT_TIER1_LOCKS = Collections.unmodifiableMap(locks);
    }

    public record LockDecision(boolean allowed, String requiredAdvancementId) {
    }

    private GatewayAdvancementLockManager() {
    }

    public static Map<String, String> getDefaultLocks() {
        return DEFAULT_TIER1_LOCKS;
    }

    public static Optional<String> getRequiredAdvancement(String gatewayId) {
        if (gatewayId == null || gatewayId.isBlank()) {
            return Optional.empty();
        }
        String normalized = gatewayId.trim().toLowerCase(Locale.ROOT);
        return Optional.ofNullable(DEFAULT_TIER1_LOCKS.get(normalized));
    }

    public static Optional<ResourceLocation> getRequiredAdvancement(ResourceLocation gatewayId) {
        if (gatewayId == null) {
            return Optional.empty();
        }
        return getRequiredAdvancement(gatewayId.toString()).map(ResourceLocation::tryParse);
    }

    public static LockDecision evaluateAccess(
            boolean lockToggleEnabled,
            String gatewayId,
            Predicate<String> hasAdvancement
    ) {
        if (!lockToggleEnabled) {
            return new LockDecision(true, null);
        }
        if (gatewayId == null || gatewayId.isBlank()) {
            return new LockDecision(true, null);
        }
        String required = getRequiredAdvancement(gatewayId).orElse(null);
        if (required == null) {
            return new LockDecision(true, null);
        }
        boolean unlocked = hasAdvancement != null && hasAdvancement.test(required);
        return new LockDecision(unlocked, required);
    }

    public static LockDecision evaluateAccess(
            boolean lockToggleEnabled,
            ResourceLocation gatewayId,
            Predicate<ResourceLocation> hasAdvancement
    ) {
        String rawGatewayId = gatewayId != null ? gatewayId.toString() : null;
        return evaluateAccess(lockToggleEnabled, rawGatewayId, advId -> {
            if (hasAdvancement == null) {
                return false;
            }
            ResourceLocation parsed = ResourceLocation.tryParse(advId);
            return parsed != null && hasAdvancement.test(parsed);
        });
    }
}
