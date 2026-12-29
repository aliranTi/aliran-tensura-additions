package com.ali.tensuraaliaddon.skill.intrinsic;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.item.ChimericArmamentHelper;
import com.ali.tensuraaliaddon.registry.ModItems;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Intrinsic Skill of the Spiritual Chimera lineage: Shifting Flesh (Carne Mutável).
 * 3-Mode bio-organic manifestation skill modeled after Tensura's Body Armor:
 * - Mode 0 (Living Blade): shapes/retracts ChimericBladeItem in main hand (morphs seamlessly from Claw).
 * - Mode 1 (Living Carapace): shapes 4-piece ChimericCarapaceItem into empty armor slots, or retracts all worn carapace pieces.
 * - Mode 2 (Excavator Claw): shapes/retracts ChimericClawItem in main hand (morphs seamlessly from Blade).
 */
public class ShiftingFleshSkill extends Skill {
    public static final int MODE_WEAPON = 0;
    public static final int MODE_CARAPACE = 1;
    public static final int MODE_CLAW = 2;

    public ShiftingFleshSkill() {
        super(SkillType.INTRINSIC);
    }

    @Override
    public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath(
                TensuraAliAddon.MOD_ID,
                "textures/skill/intrinsic/shifting_flesh.png"
        );
    }

    @Override
    public double getDefaultAcquiringMagiculeCost() {
        return 0.0D;
    }

    @Override
    public int getMaxMastery() {
        return 100;
    }

    @Override
    public boolean canBeToggled(ManasSkillInstance instance, LivingEntity entity) {
        return false;
    }

    @Override
    public int getModes(ManasSkillInstance instance) {
        return 3;
    }

    @Override
    public int nextMode(LivingEntity entity, ManasSkillInstance instance, int mode, boolean reverse) {
        int next = reverse ? mode - 1 : mode + 1;
        if (next < 0) {
            return getModes(instance) - 1;
        }
        return next >= getModes(instance) ? 0 : next;
    }

    @Override
    public String getModeId(ManasSkillInstance instance, int mode) {
        return switch (mode) {
            case MODE_CARAPACE -> "shifting_flesh.carapace";
            case MODE_CLAW -> "shifting_flesh.claw";
            default -> "shifting_flesh.weapon";
        };
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (!(entity instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }
        boolean mastered = instance.isMastered(player);

        switch (mode) {
            case MODE_CARAPACE -> toggleCarapace(instance, player, mastered);
            case MODE_CLAW -> toggleMainHandTool(instance, player, mastered,
                    ModItems.CHIMERIC_CLAW.get(), ModItems.CHIMERIC_BLADE.get(),
                    "message.tensura_ali_addon.chimeric_claw_summoned",
                    "message.tensura_ali_addon.chimeric_claw_retracted",
                    MODE_CLAW);
            default -> toggleMainHandTool(instance, player, mastered,
                    ModItems.CHIMERIC_BLADE.get(), ModItems.CHIMERIC_CLAW.get(),
                    "message.tensura_ali_addon.chimeric_blade_summoned",
                    "message.tensura_ali_addon.chimeric_blade_retracted",
                    MODE_WEAPON);
        }
    }

    private void toggleMainHandTool(
            ManasSkillInstance instance,
            ServerPlayer player,
            boolean mastered,
            Item targetItem,
            Item morphableSibling,
            String summonedKey,
            String retractedKey,
            int mode
    ) {
        ItemStack mainHand = player.getMainHandItem();

        // 1) Already holding this exact symbiotic tool -> retract cleanly
        if (!mainHand.isEmpty() && mainHand.is(targetItem)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            removeAllOf(player, targetItem);
            playManifestEffects(player, false);
            player.displayClientMessage(Component.translatable(retractedKey).withStyle(ChatFormatting.GRAY), true);
            instance.setCoolDown(1, mode);
            instance.markDirty();
            return;
        }

        // 2) Holding the other symbiotic tool (Blade <-> Claw) -> seamless morph in-hand!
        if (!mainHand.isEmpty() && mainHand.is(morphableSibling)) {
            removeAllOf(player, targetItem);
            removeAllOf(player, morphableSibling);
            ItemStack morphed = ChimericArmamentHelper.createBoundStack(targetItem, player);
            player.setItemInHand(InteractionHand.MAIN_HAND, morphed);
            playManifestEffects(player, true);
            player.displayClientMessage(Component.translatable(summonedKey, morphed.getHoverName())
                    .withStyle(ChatFormatting.LIGHT_PURPLE), true);
            if (!mastered) {
                addMasteryPoint(instance, player, 1);
            }
            instance.setCoolDown(1, mode);
            instance.markDirty();
            return;
        }

        // 3) If main hand is occupied by a non-symbiotic item: retract if copy exists elsewhere, otherwise notify
        if (!mainHand.isEmpty()) {
            if (removeAllOf(player, targetItem) > 0) {
                playManifestEffects(player, false);
                player.displayClientMessage(Component.translatable(retractedKey).withStyle(ChatFormatting.GRAY), true);
                instance.setCoolDown(1, mode);
                instance.markDirty();
            } else {
                player.displayClientMessage(
                        Component.translatable("message.tensura_ali_addon.chimeric_hand_occupied")
                                .withStyle(ChatFormatting.YELLOW),
                        true
                );
            }
            return;
        }

        // 4) Main hand empty -> purge any stray copies and summon fresh synced tool
        removeAllOf(player, targetItem);
        ItemStack summoned = ChimericArmamentHelper.createBoundStack(targetItem, player);
        player.setItemInHand(InteractionHand.MAIN_HAND, summoned);
        playManifestEffects(player, true);
        player.displayClientMessage(Component.translatable(summonedKey, summoned.getHoverName())
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
        if (!mastered) {
            addMasteryPoint(instance, player, 2);
        }
        instance.setCoolDown(1, mode);
        instance.markDirty();
    }

    private void toggleCarapace(ManasSkillInstance instance, ServerPlayer player, boolean mastered) {
        if (ChimericArmamentHelper.isWearingAnyCarapace(player) || hasAnyCarapaceInInventory(player)) {
            int removed = removeAllCarapace(player);
            if (removed > 0) {
                playManifestEffects(player, false);
                player.displayClientMessage(
                        Component.translatable("message.tensura_ali_addon.chimeric_carapace_retracted")
                                .withStyle(ChatFormatting.GRAY),
                        true
                );
                instance.setCoolDown(1, MODE_CARAPACE);
                instance.markDirty();
                return;
            }
        }

        int equipped = 0;
        equipped += equipCarapaceIfEmpty(player, EquipmentSlot.HEAD, ModItems.CHIMERIC_CARAPACE_HELMET.get());
        equipped += equipCarapaceIfEmpty(player, EquipmentSlot.CHEST, ModItems.CHIMERIC_CARAPACE_CHESTPLATE.get());
        equipped += equipCarapaceIfEmpty(player, EquipmentSlot.LEGS, ModItems.CHIMERIC_CARAPACE_LEGGINGS.get());
        equipped += equipCarapaceIfEmpty(player, EquipmentSlot.FEET, ModItems.CHIMERIC_CARAPACE_BOOTS.get());

        if (equipped == 0) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimeric_carapace_slots_full")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        playManifestEffects(player, true);
        player.displayClientMessage(
                Component.translatable("message.tensura_ali_addon.chimeric_carapace_summoned", equipped)
                        .withStyle(ChatFormatting.AQUA),
                true
        );
        if (!mastered) {
            addMasteryPoint(instance, player, 2);
        }
        instance.setCoolDown(1, MODE_CARAPACE);
        instance.markDirty();
    }

    private static int equipCarapaceIfEmpty(ServerPlayer player, EquipmentSlot slot, Item item) {
        if (player.getItemBySlot(slot).isEmpty()) {
            player.setItemSlot(slot, ChimericArmamentHelper.createBoundStack(item, player));
            return 1;
        }
        return 0;
    }

    private static boolean hasAnyCarapaceInInventory(ServerPlayer player) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (ChimericArmamentHelper.isCarapaceItem(inv.getItem(i))) {
                return true;
            }
        }
        return false;
    }

    private static int removeAllCarapace(ServerPlayer player) {
        int removed = 0;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (ChimericArmamentHelper.isCarapaceItem(inv.getItem(i))) {
                inv.setItem(i, ItemStack.EMPTY);
                removed++;
            }
        }
        return removed;
    }

    private static int removeAllOf(ServerPlayer player, Item target) {
        int removed = 0;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).is(target)) {
                inv.setItem(i, ItemStack.EMPTY);
                removed++;
            }
        }
        return removed;
    }

    private static void playManifestEffects(ServerPlayer player, boolean manifest) {
        ServerLevel level = player.serverLevel();
        level.sendParticles(
                manifest ? ParticleTypes.WITCH : ParticleTypes.SMOKE,
                player.getX(),
                player.getY() + 1.0D,
                player.getZ(),
                manifest ? 16 : 10,
                0.35D,
                0.45D,
                0.35D,
                0.04D
        );
        level.playSound(
                null,
                player.blockPosition(),
                manifest ? SoundEvents.ARMOR_EQUIP_NETHERITE.value() : SoundEvents.SOUL_ESCAPE.value(),
                SoundSource.PLAYERS,
                0.85F,
                manifest ? 1.15F : 0.9F
        );
    }
}
