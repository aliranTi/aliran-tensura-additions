package com.ali.tensuraaliaddon.compat;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.item.RelicItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Typed compileOnly bridge to Curios API 9.6+ (NeoForge 1.21.1).
 * Isolated into its own class so CuriosCompat remains safely loadable in unit tests
 * and environments where Curios is not on the test runtime classpath.
 */
final class CuriosTypedBridge {
    private CuriosTypedBridge() {
    }

    static void registerEquipBlocker(IEventBus forgeBus, Consumer<ServerPlayer> conflictNotifier) {
        forgeBus.addListener(EventPriority.NORMAL, false, CurioCanEquipEvent.class, event -> {
            ItemStack stack = event.getStack();
            LivingEntity entity = event.getEntity();
            if (stack.isEmpty() || entity == null || !(stack.getItem() instanceof RelicItem candidate)) {
                return;
            }
            if (CuriosCompat.hasTierConflictWith(entity, candidate.getTier())) {
                event.setEquipResult(TriState.FALSE);
                if (entity instanceof ServerPlayer sp && !sp.level().isClientSide()) {
                    conflictNotifier.accept(sp);
                }
            }
        });
        TensuraAliAddon.LOGGER.info("Registered typed Curios CurioCanEquipEvent tier exclusivity hook.");
    }

    static CuriosCompat.RelicScanResult scanRelics(LivingEntity entity) {
        Optional<ICuriosItemHandler> invOpt = CuriosApi.getCuriosInventory(entity);
        if (invOpt.isEmpty()) {
            return CuriosCompat.RelicScanResult.EMPTY;
        }
        ICuriosItemHandler handler = invOpt.get();
        Map<String, ICurioStacksHandler> curiosMap = handler.getCurios();
        int equippedMask = 0;
        int visibleMask = 0;

        for (ICurioStacksHandler stacksHandler : curiosMap.values()) {
            if (stacksHandler == null) {
                continue;
            }
            IItemHandlerModifiable stacks = stacksHandler.getStacks();
            boolean handlerVisible = stacksHandler.isVisible();
            List<Boolean> renders = handlerVisible ? stacksHandler.getRenders() : null;
            int slots = stacks.getSlots();
            for (int i = 0; i < slots; i++) {
                ItemStack stack = stacks.getStackInSlot(i);
                if (stack.isEmpty()) {
                    continue;
                }
                int bit = CuriosCompat.relicBitFor(stack.getItem());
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
        return new CuriosCompat.RelicScanResult(equippedMask, visibleMask);
    }

    static boolean isEquipped(LivingEntity entity, Item relic) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inv -> inv.findFirstCurio(relic))
                .isPresent();
    }

    static boolean isVisible(LivingEntity entity, Item relic) {
        Optional<ICuriosItemHandler> invOpt = CuriosApi.getCuriosInventory(entity);
        if (invOpt.isEmpty()) {
            return false;
        }
        List<SlotResult> results = invOpt.get().findCurios(relic);
        for (SlotResult result : results) {
            if (result != null && (result.slotContext() == null || result.slotContext().visible())) {
                return true;
            }
        }
        return false;
    }

    static boolean unequipConflictingIntermediates(ServerPlayer player, Consumer<ServerPlayer> conflictNotifier) {
        Optional<ICuriosItemHandler> invOpt = CuriosApi.getCuriosInventory(player);
        if (invOpt.isEmpty()) {
            return false;
        }
        ICuriosItemHandler handler = invOpt.get();
        boolean removedAny = false;
        String[] intermediateSlots = {"belt", "bracelet"};
        for (String slotId : intermediateSlots) {
            Optional<ICurioStacksHandler> stacksOpt = handler.getStacksHandler(slotId);
            if (stacksOpt.isEmpty()) {
                continue;
            }
            IItemHandlerModifiable itemHandler = stacksOpt.get().getStacks();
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
            conflictNotifier.accept(player);
        }
        return removedAny;
    }
}
