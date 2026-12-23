package com.ali.tensuraaliaddon.compat;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Optional runtime integration with Curios API (NeoForge 1.21.1) without requiring a hard dependency.
 * - When Curios is installed: checks Curios equipped slots via CuriosApi.getCuriosInventory(entity).
 * - When Curios is not installed (and offhand fallback is enabled): checks the entity's offhand slot.
 */
public final class CuriosCompat {
    public static final String CURIOS_MOD_ID = "curios";

    private static volatile boolean reflectionInitialized = false;
    private static volatile boolean reflectionFailed = false;
    private static Method getCuriosInventoryMethod;
    private static Method findFirstCurioByItemMethod;
    private static Method findFirstCurioByPredicateMethod;
    private static Method findCuriosByItemMethod;
    private static Method findCuriosByPredicateMethod;
    private static Method slotResultContextMethod;
    private static Method slotContextVisibleMethod;

    private CuriosCompat() {
    }

    public static boolean isCuriosLoaded() {
        return ModList.get().isLoaded(CURIOS_MOD_ID);
    }

    public static boolean isRelicEquipped(LivingEntity entity, Item relic) {
        if (entity == null || relic == null) {
            return false;
        }
        if (AliAddonConfig.SPEC.isLoaded() && !AliAddonConfig.RELICS_ENABLED.get()) {
            return false;
        }

        if (isCuriosLoaded()) {
            if (hasInCurios(entity, relic)) {
                return true;
            }
            // If Curios is loaded, relics are worn in Curios slots (don't double-trigger from offhand)
            return false;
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
                // Graceful fallback if Curios version lacks findCurios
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
    }
}
