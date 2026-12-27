package com.ali.tensuraaliaddon.compat;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.client.RelicVisualClientState;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.item.RelicItem;
import com.ali.tensuraaliaddon.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Runtime integration with Curios API (NeoForge 1.21.1) via reflection.
 * Handles equipped checks, per-slot visibility button checks, and tier exclusivity
 * (Intermediate Relics cannot be worn alongside Basic Relics or the Crown of Gateways).
 */
public final class CuriosCompat {
    public static final String CURIOS_MOD_ID = "curios";
    private static final String TAG_LAST_CONFLICT_MSG_TICK = "AliRelicConflictMsgTick";

    private static volatile boolean reflectionInitialized = false;
    private static volatile boolean reflectionFailed = false;
    private static Method getCuriosInventoryMethod;
    private static Method getCuriosMapMethod;
    private static Method findFirstCurioByItemMethod;
    private static Method findFirstCurioByPredicateMethod;
    private static Method findCuriosByItemMethod;
    private static Method findCuriosByPredicateMethod;
    private static Method getStacksHandlerMethod;
    private static Method stacksHandlerGetStacksMethod;
    private static Method stacksHandlerGetRendersMethod;
    private static Method stacksHandlerIsVisibleMethod;
    private static Method slotResultContextMethod;
    private static Method slotContextVisibleMethod;

    public record RelicScanResult(int equippedMask, int visibleMask) {
        public static final RelicScanResult EMPTY = new RelicScanResult(0, 0);
    }

    // CurioCanEquipEvent reflection handles
    private static Method canEquipGetStackMethod;
    private static Method canEquipGetEntityMethod;
    private static Method canEquipSetResultMethod;

    private CuriosCompat() {
    }

    public static boolean isCuriosLoaded() {
        return ModList.get().isLoaded(CURIOS_MOD_ID);
    }

    /**
     * Dynamically hooks Curios's CurioCanEquipEvent on NeoForge's event bus so players cannot
     * place an Intermediate Relic into a Curios slot while wearing any Basic/Advanced Relic
     * (and vice-versa).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerEquipBlocker(IEventBus forgeBus) {
        if (!isCuriosLoaded()) {
            return;
        }
        try {
            Class<? extends Event> eventClass = (Class<? extends Event>)
                    Class.forName("top.theillusivec4.curios.api.event.CurioCanEquipEvent");
            canEquipGetStackMethod = eventClass.getMethod("getStack");
            canEquipGetEntityMethod = eventClass.getMethod("getEntity");
            canEquipSetResultMethod = eventClass.getMethod("setEquipResult", TriState.class);

            Consumer listener = CuriosCompat::handleCanEquipEvent;
            forgeBus.addListener(EventPriority.NORMAL, false, (Class) eventClass, listener);
            TensuraAliAddon.LOGGER.info("Registered Curios tier exclusivity hook for Intermediate Relics.");
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Could not bind CurioCanEquipEvent (server safety net remains active): {}", t.getMessage());
        }
    }

    private static void handleCanEquipEvent(Object event) {
        try {
            Object stackObj = canEquipGetStackMethod.invoke(event);
            Object entityObj = canEquipGetEntityMethod.invoke(event);
            if (!(stackObj instanceof ItemStack stack) || !(entityObj instanceof LivingEntity entity)) {
                return;
            }
            if (!(stack.getItem() instanceof RelicItem candidate)) {
                return;
            }
            if (hasTierConflictWith(entity, candidate.getTier())) {
                canEquipSetResultMethod.invoke(event, TriState.FALSE);
                if (entity instanceof ServerPlayer sp && !sp.level().isClientSide()) {
                    sendThrottledConflictMessage(sp);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean hasTierConflictWith(LivingEntity entity, RelicItem.RelicTier candidateTier) {
        if (entity == null || candidateTier == null) {
            return false;
        }
        if (candidateTier == RelicItem.RelicTier.INTERMEDIATE) {
            return hasAnyRelicOfTier(entity, RelicItem.RelicTier.BASIC)
                    || hasAnyRelicOfTier(entity, RelicItem.RelicTier.ADVANCED);
        }
        return hasAnyRelicOfTier(entity, RelicItem.RelicTier.INTERMEDIATE);
    }

    public static boolean hasAnyRelicOfTier(LivingEntity entity, RelicItem.RelicTier tier) {
        if (entity == null || tier == null) {
            return false;
        }
        int mask = scanRelics(entity).equippedMask();
        return switch (tier) {
            case BASIC -> (mask & RelicVisualClientState.MASK_BASIC) != 0;
            case INTERMEDIATE -> (mask & RelicVisualClientState.MASK_INTERMEDIATE) != 0;
            case ADVANCED -> (mask & RelicVisualClientState.MASK_ADVANCED) != 0;
        };
    }

    /**
     * Maps any of this mod's 9 Relics to its corresponding RelicVisualClientState bitmask flag (0 if not a relic).
     */
    public static int relicBitFor(Item item) {
        if (item == null) {
            return 0;
        }
        if (item == ModItems.GATEWAY_SOVEREIGN_CROWN.get()) return RelicVisualClientState.BIT_CROWN;
        if (item == ModItems.UMBRAL_CLOAK.get()) return RelicVisualClientState.BIT_UMBRAL_CLOAK;
        if (item == ModItems.SOVEREIGN_INSIGNIA.get()) return RelicVisualClientState.BIT_SOVEREIGN_INSIGNIA;
        if (item == ModItems.USURPER_SEAL.get()) return RelicVisualClientState.BIT_USURPER_SEAL;
        if (item == ModItems.ADAPTATION_CHARM.get()) return RelicVisualClientState.BIT_ADAPTATION_CHARM;
        if (item == ModItems.CONDENSED_MAGICULE_CORE.get()) return RelicVisualClientState.BIT_MAGICULE_CORE;
        if (item == ModItems.ARTIFICE_GAUNTLETS.get()) return RelicVisualClientState.BIT_ARTIFICE_GAUNTLETS;
        if (item == ModItems.ECLIPSE_RELIQUARY.get()) return RelicVisualClientState.BIT_ECLIPSE_RELIQUARY;
        if (item == ModItems.SOVEREIGN_FORGE_RELIQUARY.get()) return RelicVisualClientState.BIT_SOVEREIGN_FORGE_RELIQUARY;
        return 0;
    }

    /**
     * Performs a single-pass scan of the entity's Curios inventory (or offhand fallback),
     * returning both the equipped bitmask and the slot-visibility bitmask in one lookup.
     * Significantly reduces overhead on large modpacks running Curios or Accessories/CCLayer bridges.
     */
    public static RelicScanResult scanRelics(LivingEntity entity) {
        if (entity == null) {
            return RelicScanResult.EMPTY;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.RELICS_ENABLED.get()) {
            return RelicScanResult.EMPTY;
        }

        if (!isCuriosLoaded()) {
            boolean allowOffhand = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.RELICS_OFFHAND_FALLBACK.get();
            if (!allowOffhand) {
                return RelicScanResult.EMPTY;
            }
            ItemStack offhand = entity.getOffhandItem();
            int bit = offhand.isEmpty() ? 0 : relicBitFor(offhand.getItem());
            return bit != 0 ? new RelicScanResult(bit, bit) : RelicScanResult.EMPTY;
        }

        initReflection();
        if (reflectionFailed || getCuriosInventoryMethod == null) {
            return RelicScanResult.EMPTY;
        }

        try {
            Object invResult = getCuriosInventoryMethod.invoke(null, entity);
            if (!(invResult instanceof Optional<?> optInv) || optInv.isEmpty()) {
                return RelicScanResult.EMPTY;
            }
            Object handler = optInv.get();
            if (getCuriosMapMethod == null && findFirstCurioByItemMethod == null && findFirstCurioByPredicateMethod == null) {
                resolveHandlerMethods(handler.getClass());
            }
            if (getCuriosMapMethod != null) {
                Object mapObj = getCuriosMapMethod.invoke(handler);
                if (mapObj instanceof Map<?, ?> curiosMap) {
                    int equippedMask = 0;
                    int visibleMask = 0;
                    for (Object stacksHandler : curiosMap.values()) {
                        if (stacksHandler == null) {
                            continue;
                        }
                        if (stacksHandlerGetStacksMethod == null) {
                            resolveStacksHandlerMethods(stacksHandler.getClass());
                        }
                        if (stacksHandlerGetStacksMethod == null) {
                            continue;
                        }
                        Object stacksObj = stacksHandlerGetStacksMethod.invoke(stacksHandler);
                        if (!(stacksObj instanceof IItemHandler itemHandler)) {
                            continue;
                        }

                        boolean handlerVisible = true;
                        if (stacksHandlerIsVisibleMethod != null) {
                            Object visObj = stacksHandlerIsVisibleMethod.invoke(stacksHandler);
                            if (visObj instanceof Boolean b && !b) {
                                handlerVisible = false;
                            }
                        }

                        List<?> renders = null;
                        if (handlerVisible && stacksHandlerGetRendersMethod != null) {
                            Object rendersObj = stacksHandlerGetRendersMethod.invoke(stacksHandler);
                            if (rendersObj instanceof List<?> list) {
                                renders = list;
                            }
                        }

                        int slotCount = itemHandler.getSlots();
                        for (int i = 0; i < slotCount; i++) {
                            ItemStack stack = itemHandler.getStackInSlot(i);
                            if (stack.isEmpty()) {
                                continue;
                            }
                            int bit = relicBitFor(stack.getItem());
                            if (bit == 0) {
                                continue;
                            }
                            equippedMask |= bit;
                            boolean slotVisible = handlerVisible
                                    && (renders == null || i >= renders.size() || !Boolean.FALSE.equals(renders.get(i)));
                            if (slotVisible) {
                                visibleMask |= bit;
                            }
                        }
                    }
                    return new RelicScanResult(equippedMask, visibleMask);
                }
            }
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.debug("Single-pass Curios scan fell back to per-item queries: {}", t.getMessage());
        }

        // Safe fallback if a non-standard Curios implementation does not expose getCurios()
        return scanRelicsFallback(entity);
    }

    private static RelicScanResult scanRelicsFallback(LivingEntity entity) {
        Item[] relics = {
                ModItems.GATEWAY_SOVEREIGN_CROWN.get(),
                ModItems.UMBRAL_CLOAK.get(),
                ModItems.SOVEREIGN_INSIGNIA.get(),
                ModItems.USURPER_SEAL.get(),
                ModItems.ADAPTATION_CHARM.get(),
                ModItems.CONDENSED_MAGICULE_CORE.get(),
                ModItems.ARTIFICE_GAUNTLETS.get(),
                ModItems.ECLIPSE_RELIQUARY.get(),
                ModItems.SOVEREIGN_FORGE_RELIQUARY.get()
        };
        int equipped = 0;
        int visible = 0;
        for (Item item : relics) {
            if (isRelicEquipped(entity, item)) {
                int bit = relicBitFor(item);
                equipped |= bit;
                if (isRelicVisible(entity, item)) {
                    visible |= bit;
                }
            }
        }
        return new RelicScanResult(equipped, visible);
    }

    /**
     * Server-side safety net: if a player somehow wears both an Intermediate Relic and any Basic/Advanced
     * Relic simultaneously, safely unequips the Intermediate Relic(s) back to their inventory.
     */
    public static boolean unequipConflictingIntermediates(ServerPlayer player) {
        if (player == null || !isCuriosLoaded()) {
            return false;
        }
        initReflection();
        if (reflectionFailed || getCuriosInventoryMethod == null) {
            return false;
        }
        try {
            Object invResult = getCuriosInventoryMethod.invoke(null, player);
            if (!(invResult instanceof Optional<?> optInv) || optInv.isEmpty()) {
                return false;
            }
            Object handler = optInv.get();
            if (getStacksHandlerMethod == null) {
                resolveHandlerMethods(handler.getClass());
            }
            if (getStacksHandlerMethod == null) {
                return false;
            }

            boolean removedAny = false;
            String[] intermediateSlots = {"belt", "bracelet"};
            for (String slotId : intermediateSlots) {
                Object stacksHandlerOptObj = getStacksHandlerMethod.invoke(handler, slotId);
                if (!(stacksHandlerOptObj instanceof Optional<?> optStacks) || optStacks.isEmpty()) {
                    continue;
                }
                Object stacksHandler = optStacks.get();
                Method getStacksMethod = stacksHandler.getClass().getMethod("getStacks");
                Object stacksObj = getStacksMethod.invoke(stacksHandler);
                if (!(stacksObj instanceof IItemHandlerModifiable itemHandler)) {
                    continue;
                }
                for (int i = 0; i < itemHandler.getSlots(); i++) {
                    ItemStack existing = itemHandler.getStackInSlot(i);
                    if (!existing.isEmpty()
                            && existing.getItem() instanceof RelicItem relic
                            && relic.getTier() == RelicItem.RelicTier.INTERMEDIATE) {
                        ItemStack extracted = existing.copy();
                        itemHandler.setStackInSlot(i, ItemStack.EMPTY);
                        if (!player.addItem(extracted)) {
                            player.drop(extracted, false);
                        }
                        removedAny = true;
                    }
                }
            }
            if (removedAny) {
                sendThrottledConflictMessage(player);
            }
            return removedAny;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void sendThrottledConflictMessage(ServerPlayer player) {
        long now = player.level().getGameTime();
        long last = player.getPersistentData().getLong(TAG_LAST_CONFLICT_MSG_TICK);
        if ((now - last) >= 20L) {
            player.getPersistentData().putLong(TAG_LAST_CONFLICT_MSG_TICK, now);
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.relic_tier_conflict")
                            .withStyle(ChatFormatting.RED),
                    true
            );
        }
    }

    public static boolean isRelicEquipped(LivingEntity entity, Item relic) {
        if (entity == null || relic == null) {
            return false;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.RELICS_ENABLED.get()) {
            return false;
        }

        if (isCuriosLoaded()) {
            return hasInCurios(entity, relic);
        }

        boolean allowOffhand = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.RELICS_OFFHAND_FALLBACK.get();
        return allowOffhand && entity.getOffhandItem().is(relic);
    }

    /**
     * Checks whether the relic is equipped AND visible (respects Curios's slot visibility toggle button).
     * Gameplay bonuses/drawbacks still use {@link #isRelicEquipped(LivingEntity, Item)} so hiding visuals
     * never disables a relic's stats.
     */
    public static boolean isRelicVisible(LivingEntity entity, Item relic) {
        if (entity == null || relic == null) {
            return false;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.RELICS_ENABLED.get()) {
            return false;
        }
        if (isCuriosLoaded()) {
            return hasVisibleInCurios(entity, relic);
        }
        boolean allowOffhand = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.RELICS_OFFHAND_FALLBACK.get();
        return allowOffhand && entity.getOffhandItem().is(relic);
    }

    private static boolean hasVisibleInCurios(LivingEntity entity, Item relic) {
        initReflection();
        if (reflectionFailed || getCuriosInventoryMethod == null) {
            return false;
        }
        try {
            Object invResult = getCuriosInventoryMethod.invoke(null, entity);
            if (!(invResult instanceof Optional<?> optInv) || optInv.isEmpty()) {
                return false;
            }
            Object handler = optInv.get();
            if (findCuriosByItemMethod == null && findCuriosByPredicateMethod == null) {
                resolveHandlerMethods(handler.getClass());
            }
            Object listObj;
            if (findCuriosByItemMethod != null) {
                listObj = findCuriosByItemMethod.invoke(handler, relic);
            } else if (findCuriosByPredicateMethod != null) {
                Predicate<ItemStack> predicate = stack -> stack.is(relic);
                listObj = findCuriosByPredicateMethod.invoke(handler, predicate);
            } else {
                return hasInCurios(entity, relic);
            }
            if (!(listObj instanceof List<?> results) || results.isEmpty()) {
                return false;
            }
            for (Object slotResult : results) {
                if (slotResult == null) {
                    continue;
                }
                if (slotResultContextMethod == null) {
                    slotResultContextMethod = slotResult.getClass().getMethod("slotContext");
                }
                Object slotContext = slotResultContextMethod.invoke(slotResult);
                if (slotContext == null) {
                    return true;
                }
                if (slotContextVisibleMethod == null) {
                    slotContextVisibleMethod = slotContext.getClass().getMethod("visible");
                }
                Object vis = slotContextVisibleMethod.invoke(slotContext);
                if (!(vis instanceof Boolean b) || b) {
                    return true;
                }
            }
            return false;
        } catch (Throwable t) {
            return hasInCurios(entity, relic);
        }
    }

    private static boolean hasInCurios(LivingEntity entity, Item relic) {
        initReflection();
        if (reflectionFailed || getCuriosInventoryMethod == null) {
            return false;
        }
        try {
            Object invResult = getCuriosInventoryMethod.invoke(null, entity);
            if (!(invResult instanceof Optional<?> optInv) || optInv.isEmpty()) {
                return false;
            }
            Object handler = optInv.get();
            if (findFirstCurioByItemMethod == null && findFirstCurioByPredicateMethod == null) {
                resolveHandlerMethods(handler.getClass());
            }
            Object found;
            if (findFirstCurioByItemMethod != null) {
                found = findFirstCurioByItemMethod.invoke(handler, relic);
            } else if (findFirstCurioByPredicateMethod != null) {
                Predicate<ItemStack> predicate = stack -> stack.is(relic);
                found = findFirstCurioByPredicateMethod.invoke(handler, predicate);
            } else {
                return false;
            }
            return found instanceof Optional<?> optSlot && optSlot.isPresent();
        } catch (Throwable t) {
            reflectionFailed = true;
            TensuraAliAddon.LOGGER.warn("Curios API reflection lookup failed; disabling Curios slot detection.", t);
            return false;
        }
    }

    private static synchronized void initReflection() {
        if (reflectionInitialized) {
            return;
        }
        reflectionInitialized = true;
        try {
            Class<?> curiosApiClass = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            getCuriosInventoryMethod = curiosApiClass.getMethod("getCuriosInventory", LivingEntity.class);
        } catch (Throwable t) {
            reflectionFailed = true;
            TensuraAliAddon.LOGGER.warn("Could not bind CuriosApi.getCuriosInventory; falling back cleanly.", t);
        }
    }

    private static synchronized void resolveHandlerMethods(Class<?> handlerClass) {
        try {
            getCuriosMapMethod = handlerClass.getMethod("getCurios");
        } catch (NoSuchMethodException ignored) {
            getCuriosMapMethod = null;
        }
        try {
            findFirstCurioByItemMethod = handlerClass.getMethod("findFirstCurio", Item.class);
        } catch (NoSuchMethodException ignored) {
            findFirstCurioByItemMethod = null;
        }
        try {
            findFirstCurioByPredicateMethod = handlerClass.getMethod("findFirstCurio", Predicate.class);
        } catch (NoSuchMethodException ignored) {
            findFirstCurioByPredicateMethod = null;
        }
        try {
            findCuriosByItemMethod = handlerClass.getMethod("findCurios", Item.class);
        } catch (NoSuchMethodException ignored) {
            findCuriosByItemMethod = null;
        }
        try {
            findCuriosByPredicateMethod = handlerClass.getMethod("findCurios", Predicate.class);
        } catch (NoSuchMethodException ignored) {
            findCuriosByPredicateMethod = null;
        }
        try {
            getStacksHandlerMethod = handlerClass.getMethod("getStacksHandler", String.class);
        } catch (NoSuchMethodException ignored) {
            getStacksHandlerMethod = null;
        }
    }

    private static synchronized void resolveStacksHandlerMethods(Class<?> stacksHandlerClass) {
        try {
            stacksHandlerGetStacksMethod = stacksHandlerClass.getMethod("getStacks");
        } catch (NoSuchMethodException ignored) {
            stacksHandlerGetStacksMethod = null;
        }
        try {
            stacksHandlerGetRendersMethod = stacksHandlerClass.getMethod("getRenders");
        } catch (NoSuchMethodException ignored) {
            stacksHandlerGetRendersMethod = null;
        }
        try {
            stacksHandlerIsVisibleMethod = stacksHandlerClass.getMethod("isVisible");
        } catch (NoSuchMethodException ignored) {
            stacksHandlerIsVisibleMethod = null;
        }
    }
}
