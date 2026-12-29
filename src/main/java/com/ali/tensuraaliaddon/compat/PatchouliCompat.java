package com.ali.tensuraaliaddon.compat;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;

/**
 * 100% optional zero-hard-dependency reflection bridge for Patchouli 1.21.1.
 * Safe when Patchouli is absent (never loads Patchouli classes unless modid "patchouli" is loaded).
 */
public final class PatchouliCompat {
    public static final String PATCHOULI_MOD_ID = "patchouli";
    public static final ResourceLocation GUIDE_BOOK_ID =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "aliran_guide");

    private PatchouliCompat() {
    }

    public static boolean isPatchouliLoaded() {
        return ModList.get().isLoaded(PATCHOULI_MOD_ID);
    }

    /**
     * Returns an ItemStack for Aliran's Compendium (patchouli:guide_book bound to tensura_ali_addon:aliran_guide),
     * or ItemStack.EMPTY if Patchouli is not installed.
     */
    public static ItemStack createGuideBookStack() {
        if (!isPatchouliLoaded()) {
            return ItemStack.EMPTY;
        }
        try {
            Class<?> apiClass = Class.forName("vazkii.patchouli.api.PatchouliAPI");
            Object api = apiClass.getMethod("get").invoke(null);
            if (api == null) {
                return ItemStack.EMPTY;
            }
            Method getBookStack = api.getClass().getMethod("getBookStack", ResourceLocation.class);
            Object result = getBookStack.invoke(api, GUIDE_BOOK_ID);
            return result instanceof ItemStack stack ? stack : ItemStack.EMPTY;
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Failed to create Patchouli guide book stack via reflection: {}", t.getMessage());
            return ItemStack.EMPTY;
        }
    }

    /**
     * Opens Aliran's Compendium directly on the target ServerPlayer's client via PatchouliAPI.
     * Returns true if Patchouli handled the request cleanly.
     */
    public static boolean openGuideBookFor(ServerPlayer player) {
        if (player == null || !isPatchouliLoaded()) {
            return false;
        }
        try {
            Class<?> apiClass = Class.forName("vazkii.patchouli.api.PatchouliAPI");
            Object api = apiClass.getMethod("get").invoke(null);
            if (api == null) {
                return false;
            }
            Method openBookGui = api.getClass().getMethod("openBookGUI", ServerPlayer.class, ResourceLocation.class);
            openBookGui.invoke(api, player, GUIDE_BOOK_ID);
            return true;
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Failed to open Patchouli guide book GUI via reflection: {}", t.getMessage());
            return false;
        }
    }
}
