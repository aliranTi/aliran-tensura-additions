package com.ali.tensuraaliaddon.registry;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.item.ChimeraCoreItem;
import com.ali.tensuraaliaddon.item.ChimericBladeItem;
import com.ali.tensuraaliaddon.item.ChimericCarapaceItem;
import com.ali.tensuraaliaddon.item.ChimericClawItem;
import com.ali.tensuraaliaddon.item.ChimericGreatswordItem;
import com.ali.tensuraaliaddon.item.ChimericShieldItem;
import com.ali.tensuraaliaddon.item.RelicItem;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TensuraAliAddon.MOD_ID);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, TensuraAliAddon.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TensuraAliAddon.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CHIMERIC_CARAPACE_MATERIAL =
            ARMOR_MATERIALS.register("chimeric_carapace", () -> new ArmorMaterial(
                    Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                        map.put(ArmorItem.Type.BOOTS, 2);
                        map.put(ArmorItem.Type.LEGGINGS, 4);
                        map.put(ArmorItem.Type.CHESTPLATE, 5);
                        map.put(ArmorItem.Type.HELMET, 2);
                        map.put(ArmorItem.Type.BODY, 4);
                    }),
                    0,
                    SoundEvents.ARMOR_EQUIP_TURTLE,
                    () -> Ingredient.EMPTY,
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "chimeric_carapace")
                    )),
                    0.0F,
                    0.0F
            ));

    public static final DeferredItem<RelicItem> ADAPTATION_CHARM = ITEMS.register(
            "adaptation_charm",
            () -> new RelicItem(RelicItem.RelicType.ADAPTATION_CHARM, Rarity.RARE)
    );

    public static final DeferredItem<RelicItem> USURPER_SEAL = ITEMS.register(
            "usurper_seal",
            () -> new RelicItem(RelicItem.RelicType.USURPER_SEAL, Rarity.RARE)
    );

    public static final DeferredItem<RelicItem> SOVEREIGN_INSIGNIA = ITEMS.register(
            "sovereign_insignia",
            () -> new RelicItem(RelicItem.RelicType.SOVEREIGN_INSIGNIA, Rarity.RARE)
    );

    public static final DeferredItem<RelicItem> CONDENSED_MAGICULE_CORE = ITEMS.register(
            "condensed_magicule_core",
            () -> new RelicItem(RelicItem.RelicType.CONDENSED_MAGICULE_CORE, Rarity.RARE)
    );

    public static final DeferredItem<RelicItem> GATEWAY_SOVEREIGN_CROWN = ITEMS.register(
            "gateway_sovereign_crown",
            () -> new RelicItem(RelicItem.RelicType.GATEWAY_SOVEREIGN_CROWN, Rarity.EPIC)
    );

    public static final DeferredItem<RelicItem> UMBRAL_CLOAK = ITEMS.register(
            "umbral_cloak",
            () -> new RelicItem(RelicItem.RelicType.UMBRAL_CLOAK, Rarity.RARE)
    );

    public static final DeferredItem<RelicItem> ARTIFICE_GAUNTLETS = ITEMS.register(
            "artifice_gauntlets",
            () -> new RelicItem(RelicItem.RelicType.ARTIFICE_GAUNTLETS, Rarity.RARE)
    );

    public static final DeferredItem<RelicItem> ECLIPSE_RELIQUARY = ITEMS.register(
            "eclipse_reliquary",
            () -> new RelicItem(RelicItem.RelicType.ECLIPSE_RELIQUARY, Rarity.EPIC)
    );

    public static final DeferredItem<RelicItem> SOVEREIGN_FORGE_RELIQUARY = ITEMS.register(
            "sovereign_forge_reliquary",
            () -> new RelicItem(RelicItem.RelicType.SOVEREIGN_FORGE_RELIQUARY, Rarity.EPIC)
    );

    // Gateway crafting resources used to forge the 4 Relics and the final Crown of Gateways
    public static final DeferredItem<Item> ADAPTIVE_ESSENCE = ITEMS.registerSimpleItem(
            "adaptive_essence",
            new Item.Properties().rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<Item> USURPER_FRAGMENT = ITEMS.registerSimpleItem(
            "usurper_fragment",
            new Item.Properties().rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<Item> SOVEREIGN_CREST = ITEMS.registerSimpleItem(
            "sovereign_crest",
            new Item.Properties().rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<Item> RAW_MAGICULE_CRYSTAL = ITEMS.registerSimpleItem(
            "raw_magicule_crystal",
            new Item.Properties().rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<Item> GATEWAY_HEART = ITEMS.registerSimpleItem(
            "gateway_heart",
            new Item.Properties().rarity(Rarity.RARE).fireResistant()
    );

    public static final DeferredItem<Item> UMBRAL_SHARD = ITEMS.registerSimpleItem(
            "umbral_shard",
            new Item.Properties().rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<Item> ARTIFICE_CORE = ITEMS.registerSimpleItem(
            "artifice_core",
            new Item.Properties().rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<Item> CHIMERIC_MARROW = ITEMS.registerSimpleItem(
            "chimeric_marrow",
            new Item.Properties().rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<ChimeraCoreItem> CHIMERA_CORE = ITEMS.register(
            "chimera_core",
            ChimeraCoreItem::new
    );

    // Spiritual Chimera Symbiotic Armament items (manifested solely via Chimeric Armament intrinsic skill)
    public static final DeferredItem<ChimericBladeItem> CHIMERIC_BLADE = ITEMS.register(
            "chimeric_blade",
            ChimericBladeItem::new
    );

    public static final DeferredItem<ChimericGreatswordItem> CHIMERIC_GREATSWORD = ITEMS.register(
            "chimeric_greatsword",
            ChimericGreatswordItem::new
    );

    public static final DeferredItem<ChimericShieldItem> CHIMERIC_SHIELD = ITEMS.register(
            "chimeric_shield",
            ChimericShieldItem::new
    );

    public static final DeferredItem<ChimericClawItem> CHIMERIC_CLAW = ITEMS.register(
            "chimeric_claw",
            ChimericClawItem::new
    );

    public static final DeferredItem<ChimericCarapaceItem> CHIMERIC_CARAPACE_HELMET = ITEMS.register(
            "chimeric_carapace_helmet",
            () -> new ChimericCarapaceItem(CHIMERIC_CARAPACE_MATERIAL, ArmorItem.Type.HELMET)
    );

    public static final DeferredItem<ChimericCarapaceItem> CHIMERIC_CARAPACE_CHESTPLATE = ITEMS.register(
            "chimeric_carapace_chestplate",
            () -> new ChimericCarapaceItem(CHIMERIC_CARAPACE_MATERIAL, ArmorItem.Type.CHESTPLATE)
    );

    public static final DeferredItem<ChimericCarapaceItem> CHIMERIC_CARAPACE_LEGGINGS = ITEMS.register(
            "chimeric_carapace_leggings",
            () -> new ChimericCarapaceItem(CHIMERIC_CARAPACE_MATERIAL, ArmorItem.Type.LEGGINGS)
    );

    public static final DeferredItem<ChimericCarapaceItem> CHIMERIC_CARAPACE_BOOTS = ITEMS.register(
            "chimeric_carapace_boots",
            () -> new ChimericCarapaceItem(CHIMERIC_CARAPACE_MATERIAL, ArmorItem.Type.BOOTS)
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = CREATIVE_TABS.register(
            "main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.tensura_ali_addon.main"))
                    .icon(() -> new ItemStack(GATEWAY_SOVEREIGN_CROWN.get()))
                    .displayItems((params, output) -> {
                        output.accept(ADAPTATION_CHARM.get());
                        output.accept(USURPER_SEAL.get());
                        output.accept(SOVEREIGN_INSIGNIA.get());
                        output.accept(CONDENSED_MAGICULE_CORE.get());
                        output.accept(UMBRAL_CLOAK.get());
                        output.accept(ARTIFICE_GAUNTLETS.get());
                        output.accept(ECLIPSE_RELIQUARY.get());
                        output.accept(SOVEREIGN_FORGE_RELIQUARY.get());
                        output.accept(GATEWAY_SOVEREIGN_CROWN.get());
                        output.accept(ADAPTIVE_ESSENCE.get());
                        output.accept(USURPER_FRAGMENT.get());
                        output.accept(SOVEREIGN_CREST.get());
                        output.accept(RAW_MAGICULE_CRYSTAL.get());
                        output.accept(UMBRAL_SHARD.get());
                        output.accept(ARTIFICE_CORE.get());
                        output.accept(CHIMERIC_MARROW.get());
                        output.accept(GATEWAY_HEART.get());
                        output.accept(CHIMERA_CORE.get());
                    })
                    .build()
    );

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ARMOR_MATERIALS.register(modEventBus);
        ITEMS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
    }

    public static boolean isAnyRelic(Item item) {
        return item instanceof RelicItem;
    }
}
