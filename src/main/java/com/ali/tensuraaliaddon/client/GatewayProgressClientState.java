package com.ali.tensuraaliaddon.client;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure-data client cache storing the local player's synced completed Gateways
 * and earned Gateway-lock Advancements for live Gateway Pearl tooltips.
 */
public final class GatewayProgressClientState {
    private static final Set<String> COMPLETED_GATEWAYS = ConcurrentHashMap.newKeySet();
    private static final Set<String> COMPLETED_ADVANCEMENTS = ConcurrentHashMap.newKeySet();
    private static volatile boolean synced = false;

    private GatewayProgressClientState() {
    }

    public static void update(Collection<String> gateways, Collection<String> advancements) {
        COMPLETED_GATEWAYS.clear();
        if (gateways != null) {
            COMPLETED_GATEWAYS.addAll(gateways);
        }
        COMPLETED_ADVANCEMENTS.clear();
        if (advancements != null) {
            COMPLETED_ADVANCEMENTS.addAll(advancements);
        }
        synced = true;
    }

    public static void clear() {
        COMPLETED_GATEWAYS.clear();
        COMPLETED_ADVANCEMENTS.clear();
        synced = false;
    }

    public static boolean isSynced() {
        return synced;
    }

    public static boolean hasCompletedGateway(String gatewayId) {
        return gatewayId != null && COMPLETED_GATEWAYS.contains(gatewayId);
    }

    public static boolean hasCompletedAdvancement(String advancementId) {
        return advancementId != null && COMPLETED_ADVANCEMENTS.contains(advancementId);
    }

    public static Set<String> getCompletedGateways() {
        return Collections.unmodifiableSet(COMPLETED_GATEWAYS);
    }

    public static Set<String> getCompletedAdvancements() {
        return Collections.unmodifiableSet(COMPLETED_ADVANCEMENTS);
    }
}
