package com.ali.tensuraaliaddon.item;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.advancement.AliAdvancementHelper;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraTrait;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import com.ali.tensuraaliaddon.registry.ModRaces;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.tensura.ability.TensuraSkill;
import io.github.manasmods.tensura.particle.TensuraParticleHelper;
import io.github.manasmods.tensura.race.RaceUtils;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.particle.TensuraParticleTypes;
import io.github.manasmods.tensura.registry.sound.TensuraSoundEvents;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Ritual Chimera Core (Núcleo Quimérico):
 * 1) Crafted from 1x Gateway Heart + 4x Chimeric Marrow + 4x Bone (starts at 0/5 domains).
 * 2) Carried in inventory while slaying 1 creature from each of 5 non-overlapping domains:
 *    Sky, Depths (Aquatic), Nether (Underworld), Shadows, and Spiritual.
 * 3) Consumed at 5/5 (Totem-style screen activation + Marionette Heart burst, 100% Hardcore-safe):
 *    - Non-Chimera: mutates into Lesser Chimera keeping previous race's Max HP (capped at 40 HP),
 *      permanently ineligible for the Reincarnation 2x HP empowerment.
 *    - Reincarnation-origin Chimera (1x): activates permanent 2x HP multiplier across the continuous curve.
 *    - Already Empowered or Ritual-Mutated Chimera: grants +1 progress to every locked trait + 10 kills.
 */
public class ChimeraCoreItem extends Item {
    public static final int REQUIRED_DOMAINS = 5;
    public static final String TAG_DOMAINS_LIST = "ChimeraCoreDomains";
    private static final int RITUAL_USE_TICKS = 32;

    /**
     * Five strictly non-overlapping ecological & spiritual creature domains required to charge the Chimera Core.
     * Data-driven via #tensura_ali_addon:chimera_core_<id> entity tags with disjoint path fallback.
     */
    public enum CoreDomain {
        SKY("sky"),
        AQUATIC("aquatic"),
        NETHER("nether"),
        SHADOW("shadow"),
        SPIRITUAL("spiritual");

        private final String id;
        private final TagKey<EntityType<?>> entityTag;

        CoreDomain(String id) {
            this.id = id;
            this.entityTag = TagKey.create(
                    Registries.ENTITY_TYPE,
                    ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "chimera_core_" + id)
            );
        }

        public String getId() {
            return id;
        }

        public TagKey<EntityType<?>> getEntityTag() {
            return entityTag;
        }

        public String getNameKey() {
            return "tooltip.tensura_ali_addon.chimera_core.domain." + id;
        }

        public static CoreDomain fromId(String id) {
            if (id == null) {
                return null;
            }
            for (CoreDomain d : values()) {
                if (d.id.equalsIgnoreCase(id)) {
                    return d;
                }
            }
            return null;
        }
    }

    public ChimeraCoreItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    // ==================== Pure, Unit-Testable Disjoint Domain Classification ====================

    /**
     * Classifies an entity ID path into AT MOST ONE non-overlapping {@link CoreDomain}.
     * Guaranteed strictly disjoint so no creature belongs to two domains simultaneously.
     */
    public static CoreDomain classifyByEntityPath(String entityIdOrPath) {
        if (entityIdOrPath == null || entityIdOrPath.isBlank()) {
            return null;
        }
        String lower = entityIdOrPath.toLowerCase(Locale.ROOT);
        int colon = lower.indexOf(':');
        String path = colon >= 0 ? lower.substring(colon + 1) : lower;

        // 1) SPIRITUAL (checked before generic tokens so Undine/Ifrit/Salamander/Slimes stay purely Spiritual)
        if (path.contains("slime") || path.equals("allay") || path.equals("vex")
                || path.equals("evoker") || path.equals("witch")
                || path.contains("elemental") || path.contains("spirit")
                || path.contains("ifrit") || path.contains("sylphide")
                || path.contains("undine") || path.contains("salamander")
                || path.contains("war_gnome") || path.contains("dryad")) {
            return CoreDomain.SPIRITUAL;
        }

        // 2) NETHER (Underworld / Hellfire / Daemons — keeps Blaze, Ghast, Wither Skeleton, Daemons strictly here)
        if (path.equals("blaze") || path.equals("ghast")
                || path.contains("piglin") || path.contains("hoglin") || path.contains("zoglin")
                || path.equals("wither_skeleton") || path.equals("magma_cube") || path.equals("strider")
                || path.contains("daemon") || path.contains("demon")
                || path.contains("hellhound") || path.equals("hound_dog")) {
            return CoreDomain.NETHER;
        }

        // 3) AQUATIC (Depths & Oceans — keeps Drowned, Guardians, Megalodon, Sissie, Lizardman, Tempest Serpent strictly here)
        if (path.contains("guardian") || path.equals("drowned")
                || path.contains("squid") || path.equals("axolotl") || path.equals("dolphin")
                || path.equals("pufferfish") || path.equals("cod") || path.equals("salmon") || path.equals("tropical_fish")
                || path.contains("megalodon") || path.contains("sissie")
                || path.contains("spear_toro") || path.contains("lizardman")
                || path.contains("tempest_serpent") || path.contains("shark") || path.contains("whale")) {
            return CoreDomain.AQUATIC;
        }

        // 4) SKY (Heavens & Winged — Phantom, Bats, Breeze, Ender Dragon, Hell Moth, Sky Dragon, Charybdis, Wyvern, Bee, Parrot)
        if (path.equals("phantom") || path.contains("bat") || path.equals("breeze")
                || path.equals("ender_dragon") || path.equals("bee") || path.equals("parrot")
                || path.contains("moth") || path.contains("sky_dragon")
                || path.contains("charybdis") || path.contains("wyvern") || path.contains("griffin")
                || path.contains("harpy") || path.contains("bird") || path.contains("hawk")) {
            return CoreDomain.SKY;
        }

        // 5) SHADOW (Shadows, Void & Dark Stalkers — Enderman, Shulker, Warden, Wither, Black/Knight/Cave Spider, Barghest, Wight, Vampire)
        if (path.equals("enderman") || path.equals("endermite") || path.equals("shulker")
                || path.equals("warden") || path.equals("wither")
                || path.equals("cave_spider") || path.contains("black_spider") || path.contains("knight_spider")
                || path.contains("barghest") || path.contains("wight")
                || path.contains("vampire") || path.contains("shadow") || path.contains("nightmare")) {
            return CoreDomain.SHADOW;
        }

        return null;
    }

    /**
     * Classifies a live entity into its single non-overlapping CoreDomain:
     * 1) Data-driven #tensura_ali_addon:chimera_core_<domain> tags (checked in disjoint priority order),
     * 2) Pure entity ID path classification,
     * 3) Tensura RaceUtils.isSpiritual() fallback -> SPIRITUAL.
     */
    public static CoreDomain classifyLivingEntity(LivingEntity entity) {
        if (entity == null || entity instanceof Player) {
            return null;
        }
        EntityType<?> type = entity.getType();
        for (CoreDomain domain : CoreDomain.values()) {
            if (type.is(domain.getEntityTag())) {
                return domain;
            }
        }
        ResourceLocation typeId = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        if (typeId != null) {
            CoreDomain byPath = classifyByEntityPath(typeId.toString());
            if (byPath != null) {
                return byPath;
            }
        }
        try {
            if (RaceUtils.isSpiritual(entity)) {
                return CoreDomain.SPIRITUAL;
            }
        } catch (Throwable ignored) {
            // Safe guard if entity has no Tensura race data
        }
        return null;
    }

    /**
     * Adds a CoreDomain ID to a mutable list up to {@link #REQUIRED_DOMAINS} without duplicates.
     * Returns true if newly absorbed.
     */
    public static boolean addDomain(List<String> list, CoreDomain domain) {
        if (list == null || domain == null) {
            return false;
        }
        String id = domain.getId();
        if (list.size() >= REQUIRED_DOMAINS || list.contains(id)) {
            return false;
        }
        list.add(id);
        return true;
    }

    public static List<String> getChargedDomains(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return List.of();
        }
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return List.of();
        }
        CompoundTag tag = customData.copyTag();
        if (!tag.contains(TAG_DOMAINS_LIST, Tag.TAG_LIST)) {
            return List.of();
        }
        ListTag listTag = tag.getList(TAG_DOMAINS_LIST, Tag.TAG_STRING);
        List<String> result = new ArrayList<>(listTag.size());
        for (int i = 0; i < listTag.size(); i++) {
            String s = listTag.getString(i);
            if (CoreDomain.fromId(s) != null && !result.contains(s)) {
                result.add(s);
            }
        }
        return result;
    }

    public static int getChargedCount(ItemStack stack) {
        return getChargedDomains(stack).size();
    }

    public static boolean isFullyCharged(ItemStack stack) {
        return getChargedCount(stack) >= REQUIRED_DOMAINS;
    }

    /**
     * Marks a client display ItemStack with all 5 domains so its enchanted foil shimmers
     * during Minecraft's Totem-style GameRenderer.displayItemActivation() screen animation.
     */
    public static ItemStack createChargedDisplayStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        List<String> all = new ArrayList<>(REQUIRED_DOMAINS);
        for (CoreDomain d : CoreDomain.values()) {
            all.add(d.getId());
        }
        saveChargedDomains(stack, all);
        return stack;
    }

    private static void saveChargedDomains(ItemStack stack, List<String> domains) {
        ListTag listTag = new ListTag();
        for (String id : domains) {
            listTag.add(StringTag.valueOf(id));
        }
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put(TAG_DOMAINS_LIST, listTag));
    }

    /**
     * Scans a killer's inventory (including offhand) and charges the first incomplete ChimeraCoreItem
     * with the slain victim's non-overlapping CoreDomain. Works for BOTH Chimera and non-Chimera players.
     */
    public static void chargeInventoryCores(ServerPlayer killer, LivingEntity victim) {
        if (killer == null || victim == null || victim instanceof Player) {
            return;
        }
        CoreDomain domain = classifyLivingEntity(victim);
        if (domain == null) {
            return;
        }

        if (tryChargeSingleStack(killer.getOffhandItem(), killer, domain)) {
            return;
        }
        for (int i = 0; i < killer.getInventory().getContainerSize(); i++) {
            ItemStack stack = killer.getInventory().getItem(i);
            if (tryChargeSingleStack(stack, killer, domain)) {
                return;
            }
        }
    }

    private static boolean tryChargeSingleStack(
            ItemStack stack,
            ServerPlayer killer,
            CoreDomain domain
    ) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ChimeraCoreItem)) {
            return false;
        }
        List<String> current = new ArrayList<>(getChargedDomains(stack));
        if (!addDomain(current, domain)) {
            return false;
        }
        saveChargedDomains(stack, current);
        int count = current.size();
        if (count >= REQUIRED_DOMAINS) {
            killer.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_core_ready")
                            .withStyle(ChatFormatting.GOLD),
                    false
            );
            killer.serverLevel().playSound(null, killer.blockPosition(), SoundEvents.BEACON_ACTIVATE,
                    SoundSource.PLAYERS, 0.9F, 1.15F);
        } else {
            killer.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_core_charged",
                            Component.translatable(domain.getNameKey()), count, REQUIRED_DOMAINS)
                            .withStyle(ChatFormatting.LIGHT_PURPLE),
                    true
            );
            killer.serverLevel().playSound(null, killer.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS, 0.65F, 1.35F);
        }
        return true;
    }

    // ==================== Item Visuals, Tooltip & Ritual Use ====================

    @Override
    public boolean isFoil(ItemStack stack) {
        return isFullyCharged(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return RITUAL_USE_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int count = getChargedCount(stack);
        if (count < REQUIRED_DOMAINS) {
            if (!level.isClientSide()) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        TensuraSoundEvents.GENERIC_CAST_FAIL.get(), TensuraSkill.ABILITY_SOUND, 1.0F, 1.0F);
                TensuraParticleHelper.addServerParticlesAroundSelf(player, ParticleTypes.ANGRY_VILLAGER, 0.0D);
                player.displayClientMessage(
                        Component.translatable("message.tensura_ali_addon.chimera_core_incomplete", count, REQUIRED_DOMAINS)
                                .withStyle(ChatFormatting.RED),
                        true
                );
            }
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (!level.isClientSide() && (remainingUseDuration % 4) == 0) {
            TensuraParticleHelper.addServerParticlesAroundSelf(entity, ParticleTypes.ENCHANTED_HIT);
            TensuraParticleHelper.addServerParticlesAroundSelf(entity, ParticleTypes.CRIMSON_SPORE);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide() || !(entity instanceof ServerPlayer player)) {
            return stack;
        }
        if (!isFullyCharged(stack)) {
            return stack;
        }

        int currentStage = ChimeraRaceHandler.getChimeraStage(player);
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        ServerLevel serverLevel = player.serverLevel();

        if (currentStage <= 0) {
            // Non-Chimera -> Mutate into Lesser Chimera preserving up to 40 HP from previous race
            double previousMaxHp = player.getMaxHealth();
            boolean changed = RaceAPI.getRaceFrom(player).setRace(ModRaces.LESSER_CHIMERA.get(), false);
            if (!changed) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        TensuraSoundEvents.GENERIC_CAST_FAIL.get(), TensuraSkill.ABILITY_SOUND, 1.0F, 1.0F);
                TensuraParticleHelper.addServerParticlesAroundSelf(player, ParticleTypes.ANGRY_VILLAGER, 0.0D);
                player.displayClientMessage(
                        Component.translatable("message.tensura_ali_addon.chimera_core_mutation_failed")
                                .withStyle(ChatFormatting.RED),
                        true
                );
                return stack;
            }
            data.applyRitualMutation(previousMaxHp);
            ChimeraRaceHandler.refreshPlayerState(player, true);
            float startHp = (float) Math.max(1.0D, Math.min(player.getMaxHealth(), Math.max(ChimeraData.CHIMERA_BASE_HP, previousMaxHp)));
            player.setHealth(startHp);
            IExistence existence = TensuraStorages.getExistenceFrom(player);
            double maxShp = Math.max(10.0D, player.getAttributeValue(TensuraAttributes.MAX_SPIRITUAL_HEALTH));
            existence.setSpiritualHealth(maxShp);
            existence.markDirty();
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_ROOT);
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_CHIMERA_ORIGIN);

            playMarionetteStyleRitualBurst(player, serverLevel);
            player.sendSystemMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_core_mutated",
                            (int) Math.round(ChimeraData.CHIMERA_BASE_HP + data.getRitualStartingHpBonus()))
                            .withStyle(ChatFormatting.GOLD)
            );
        } else if (data.tryApplyRitualEmpowerment()) {
            // Reincarnation-origin Chimera (1x) -> Permanent 2x HP empowerment!
            double beforeMax = player.getMaxHealth();
            ChimeraRaceHandler.refreshPlayerState(player, true);
            double gained = Math.max(0.0D, player.getMaxHealth() - beforeMax);
            if (gained > 0.0D) {
                player.heal((float) (gained * 0.5D));
            }
            playMarionetteStyleRitualBurst(player, serverLevel);
            player.sendSystemMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_core_empowered_2x")
                            .withStyle(ChatFormatting.GOLD)
            );
        } else {
            // Already empowered or ritual-mutated Chimera -> +1 progress to every locked trait + 10 bonus kills
            int boosted = 0;
            for (ChimeraTrait trait : ChimeraTrait.values()) {
                if (!data.isTraitUnlocked(trait)) {
                    boosted++;
                    if (data.addAbsorptionProgress(trait, 1)) {
                        player.sendSystemMessage(Component.translatable(
                                "message.tensura_ali_addon.chimera_trait_unlocked",
                                Component.translatable(trait.getNameKey()).withStyle(ChatFormatting.GOLD)
                        ).withStyle(ChatFormatting.AQUA));
                    }
                }
            }
            data.setWeaponKills(data.getWeaponKills() + 10);
            ChimeraRaceHandler.checkAndAnnounceMilestones(player, currentStage, data);
            ChimeraRaceHandler.refreshPlayerState(player, true);
            playMarionetteStyleRitualBurst(player, serverLevel);
            player.sendSystemMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_core_absorbed_bonus", boosted, 10)
                            .withStyle(ChatFormatting.LIGHT_PURPLE)
            );
        }

        CriteriaTriggers.CONSUME_ITEM.trigger(player, stack);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return stack;
    }

    /**
     * Plays Tensura's MarionetteHeartItem-style ritual activation burst + Totem screen spin-up
     * (100% Hardcore-safe: zero HP/SHP damage so the ritual can never kill the player).
     */
    private static void playMarionetteStyleRitualBurst(ServerPlayer player, ServerLevel level) {
        ModNetwork.sendChimeraCoreEffect(player);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TOTEM_USE, TensuraSkill.ABILITY_SOUND, 1.0F, 1.0F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.0F, 0.85F);
        TensuraParticleHelper.addServerParticlesAroundSelf(player, ParticleTypes.EXPLOSION_EMITTER, 0.0D);
        TensuraParticleHelper.addServerParticlesAroundSelf(player, TensuraParticleTypes.SOLAR_FLASH.get(), 1.0D);
        TensuraParticleHelper.addServerParticlesAroundSelf(player, ParticleTypes.TOTEM_OF_UNDYING, 0.0D);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, player.getX(), player.getY() + 1.0D, player.getZ(),
                40, 0.7D, 0.9D, 0.7D, 0.08D);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        List<String> absorbed = getChargedDomains(stack);
        int count = absorbed.size();
        boolean ready = count >= REQUIRED_DOMAINS;

        tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimera_core.charge", count, REQUIRED_DOMAINS)
                .withStyle(ready ? ChatFormatting.GOLD : ChatFormatting.LIGHT_PURPLE));

        for (CoreDomain domain : CoreDomain.values()) {
            boolean done = absorbed.contains(domain.getId());
            tooltip.add(Component.literal(done ? "  [+] " : "  [ ] ")
                    .withStyle(done ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY)
                    .append(Component.translatable(domain.getNameKey())
                            .withStyle(done ? ChatFormatting.GREEN : ChatFormatting.GRAY)));
        }

        if (ready) {
            tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimera_core.ready_use")
                    .withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimera_core.effect_non_chimera")
                    .withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimera_core.effect_reincarnation")
                    .withStyle(ChatFormatting.GOLD));
        } else {
            tooltip.add(Component.translatable("tooltip.tensura_ali_addon.chimera_core.hint")
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
