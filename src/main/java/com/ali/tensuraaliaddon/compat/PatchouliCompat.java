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
    public static final ResourceLocation OVERVIEW_WELCOME_ENTRY =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "overview/welcome");
    public static final ResourceLocation CHIMERA_CATEGORY_ID =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "spiritual_chimera");
    public static final ResourceLocation CHIMERA_FIRST_ENTRY =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "spiritual_chimera/01_lineage_evolutions");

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

    /**
     * Opens Aliran's Compendium directly on the local client via PatchouliAPI (zero server round-trip).
     * Dedicated-server safe: never imports client classes.
     */
    public static boolean openGuideBookClient() {
        if (!isPatchouliLoaded()) {
            return false;
        }
        try {
            Class<?> apiClass = Class.forName("vazkii.patchouli.api.PatchouliAPI");
            Object api = apiClass.getMethod("get").invoke(null);
            if (api == null) {
                return false;
            }
            Method openBookGui = api.getClass().getMethod("openBookGUI", ResourceLocation.class);
            openBookGui.invoke(api, GUIDE_BOOK_ID);
            return true;
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Failed to open Patchouli guide book on client via reflection: {}", t.getMessage());
            return false;
        }
    }

    /**
     * Opens a specific entry page of Aliran's Compendium on the local client via PatchouliAPI.
     * Falls back cleanly to opening the book root if the entry API is unavailable.
     */
    public static boolean openGuideBookEntryClient(ResourceLocation entryId, int page) {
        if (!isPatchouliLoaded() || entryId == null) {
            return false;
        }
        try {
            Class<?> apiClass = Class.forName("vazkii.patchouli.api.PatchouliAPI");
            Object api = apiClass.getMethod("get").invoke(null);
            if (api == null) {
                return false;
            }
            Method openEntry = api.getClass().getMethod("openBookEntry", ResourceLocation.class, ResourceLocation.class, int.class);
            openEntry.invoke(api, GUIDE_BOOK_ID, entryId, Math.max(0, page));
            return true;
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Failed to open Patchouli entry {} via reflection ({}), falling back to root.", entryId, t.getMessage());
            return openGuideBookClient();
        }
    }

    /**
     * Opens a specific category (chapter) of Aliran's Compendium on the local client,
     * falling back to its first entry or the book root if Patchouli does not expose openBookCategory.
     */
    public static boolean openGuideBookCategoryClient(ResourceLocation categoryId, ResourceLocation fallbackEntryId) {
        if (!isPatchouliLoaded()) {
            return false;
        }
        try {
            Class<?> apiClass = Class.forName("vazkii.patchouli.api.PatchouliAPI");
            Object api = apiClass.getMethod("get").invoke(null);
            if (api == null) {
                return false;
            }
            try {
                Method openCat = api.getClass().getMethod("openBookCategory", ResourceLocation.class, ResourceLocation.class);
                openCat.invoke(api, GUIDE_BOOK_ID, categoryId);
                return true;
            } catch (NoSuchMethodException ignored) {
                return openGuideBookEntryClient(fallbackEntryId, 0);
            }
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Failed to open Patchouli category {} via reflection: {}", categoryId, t.getMessage());
            return openGuideBookEntryClient(fallbackEntryId, 0);
        }
    }
}
