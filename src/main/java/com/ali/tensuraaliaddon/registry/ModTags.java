package com.ali.tensuraaliaddon.registry;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Data-driven Item Tags for Aliran Tensura Additions (fully customizable via datapacks/modpacks).
 */
public final class ModTags {
    public static final TagKey<Item> CHIMERA_DEVOURABLE = itemTag("chimera_devourable");
    public static final TagKey<Item> CHIMERA_DEVOUR_RAW_MEAT = itemTag("chimera_devour_raw_meat");
    public static final TagKey<Item> CHIMERA_DEVOUR_MONSTER_DROPS = itemTag("chimera_devour_monster_drops");
    public static final TagKey<Item> CHIMERA_DEVOUR_MAGIC_FUEL = itemTag("chimera_devour_magic_fuel");
    public static final TagKey<Item> CHIMERA_DEVOUR_GATEWAY_ESSENCES = itemTag("chimera_devour_gateway_essences");

    public static final TagKey<Item> CHIMERA_ECHO_ADAPTIVE = itemTag("chimera_echo_adaptive");
    public static final TagKey<Item> CHIMERA_ECHO_MAGISTEEL = itemTag("chimera_echo_magisteel");
    public static final TagKey<Item> CHIMERA_ECHO_UMBRAL = itemTag("chimera_echo_umbral");
    public static final TagKey<Item> CHIMERA_ECHO_ASTRAL = itemTag("chimera_echo_astral");
    public static final TagKey<Item> CHIMERA_ECHO_MIMIC = itemTag("chimera_echo_mimic");

    private ModTags() {
    }

    private static TagKey<Item> itemTag(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, path));
    }
}
