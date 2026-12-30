package com.ali.tensuraaliaddon.skill.intrinsic;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.item.ChimericArmamentHelper;
import com.ali.tensuraaliaddon.race.chimera.ChimeraPredationHelper;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.registry.ModItems;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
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
        double currentCost = computeWeaponCost(player, mastered);
        double refundRatio = getRefundRatio();

        // 1) Already holding this exact symbiotic tool -> retract cleanly & refund 50% scaled by remaining durability
        if (!mainHand.isEmpty() && mainHand.is(targetItem)) {
            double paidMp = ChimericArmamentHelper.getStoredPaidMp(mainHand);
            double durFrac = ChimericArmamentHelper.computeRemainingDurabilityFraction(
                    mainHand.getDamageValue(), mainHand.getMaxDamage());
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            removeAllOf(player, targetItem);
            double refunded = refundManualRetract(player, paidMp, currentCost, refundRatio, durFrac);
            playManifestEffects(player, false);
            sendRetractMessage(player, retractedKey, refunded);
            instance.setCoolDown(1, mode);
            instance.markDirty();
            return;
        }

        // 2) Holding the other symbiotic tool (Blade <-> Claw) -> seamless morph in-hand (net cost = newCost - durability-scaled refund)!
        if (!mainHand.isEmpty() && mainHand.is(morphableSibling)) {
            double prevPaid = ChimericArmamentHelper.getStoredPaidMp(mainHand);
            double durFrac = ChimericArmamentHelper.computeRemainingDurabilityFraction(
                    mainHand.getDamageValue(), mainHand.getMaxDamage());
            double prevRefund = Math.floor(
                    ChimericArmamentHelper.computeRetractRefund(prevPaid, currentCost, refundRatio) * durFrac);
            double netCost = Math.max(0.0D, currentCost - prevRefund);
            if (!trySpendMagicules(player, netCost)) {
                return;
            }
            removeAllOf(player, targetItem);
            removeAllOf(player, morphableSibling);
            ItemStack morphed = ChimericArmamentHelper.createBoundStack(targetItem, player, currentCost);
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
            double refunded = removeAllOfAndComputeRefund(player, targetItem, currentCost, refundRatio);
            if (refunded >= 0.0D) {
                if (refunded > 0.0D && !player.isCreative()) {
                    ChimeraRaceHandler.restoreMagicules(player, refunded);
                }
                playManifestEffects(player, false);
                sendRetractMessage(player, retractedKey, player.isCreative() ? 0.0D : refunded);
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

        // 4) Main hand empty -> verify MP cost, purge any stray copies and summon fresh synced tool
        if (!trySpendMagicules(player, currentCost)) {
            return;
        }
        removeAllOf(player, targetItem);
        ItemStack summoned = ChimericArmamentHelper.createBoundStack(targetItem, player, currentCost);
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
        double pieceCost = computeCarapacePieceCost(player, mastered);
        double refundRatio = getRefundRatio();

        if (ChimericArmamentHelper.isWearingAnyCarapace(player) || hasAnyCarapaceInInventory(player)) {
            double totalRefund = removeAllCarapaceAndComputeRefund(player, pieceCost, refundRatio);
            if (totalRefund >= 0.0D) {
                if (totalRefund > 0.0D && !player.isCreative()) {
                    ChimeraRaceHandler.restoreMagicules(player, totalRefund);
                }
                playManifestEffects(player, false);
                sendRetractMessage(player, "message.tensura_ali_addon.chimeric_carapace_retracted",
                        player.isCreative() ? 0.0D : totalRefund);
                instance.setCoolDown(1, MODE_CARAPACE);
                instance.markDirty();
                return;
            }
        }

        int emptySlots = countEmptyArmorSlots(player);
        if (emptySlots == 0) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimeric_carapace_slots_full")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        double totalCost = pieceCost * emptySlots;
        if (!trySpendMagicules(player, totalCost)) {
            return;
        }

        int equipped = 0;
        equipped += equipCarapaceIfEmpty(player, EquipmentSlot.HEAD, ModItems.CHIMERIC_CARAPACE_HELMET.get(), pieceCost);
        equipped += equipCarapaceIfEmpty(player, EquipmentSlot.CHEST, ModItems.CHIMERIC_CARAPACE_CHESTPLATE.get(), pieceCost);
        equipped += equipCarapaceIfEmpty(player, EquipmentSlot.LEGS, ModItems.CHIMERIC_CARAPACE_LEGGINGS.get(), pieceCost);
        equipped += equipCarapaceIfEmpty(player, EquipmentSlot.FEET, ModItems.CHIMERIC_CARAPACE_BOOTS.get(), pieceCost);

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

    private static double computeWeaponCost(ServerPlayer player, boolean mastered) {
        double maxMp = Math.max(0.0D, player.getAttributeValue(TensuraAttributes.MAX_MAGICULE));
        double ratio = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_WEAPON_MP_COST_RATIO.get() : 0.35D;
        double disc = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_SHIFTING_MASTERY_DISCOUNT.get() : 0.25D;
        double cost = ChimericArmamentHelper.computeManifestMpCost(maxMp, ratio, 80.0D, mastered, disc);
        return applyPredatorSynergyDiscount(player, cost);
    }

    private static double computeCarapacePieceCost(ServerPlayer player, boolean mastered) {
        double maxMp = Math.max(0.0D, player.getAttributeValue(TensuraAttributes.MAX_MAGICULE));
        double ratio = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_CARAPACE_PIECE_MP_COST_RATIO.get() : 0.15D;
        double disc = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_SHIFTING_MASTERY_DISCOUNT.get() : 0.25D;
        double cost = ChimericArmamentHelper.computeManifestMpCost(maxMp, ratio, 40.0D, mastered, disc);
        return applyPredatorSynergyDiscount(player, cost);
    }

    private static double applyPredatorSynergyDiscount(ServerPlayer player, double cost) {
        if (ChimeraPredationHelper.hasChimericPredator(player)) {
            double predDisc = AliAddonConfig.SPEC.isLoaded()
                    ? AliAddonConfig.CHIMERA_CHIMERIC_PREDATOR_SHIFTING_DISCOUNT.get() : 0.20D;
            return Math.max(1.0D, Math.round(cost * Math.max(0.1D, 1.0D - predDisc)));
        }
        return cost;
    }

    private static double getRefundRatio() {
        return AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_RETRACT_MP_REFUND_RATIO.get() : 0.50D;
    }

    private static boolean trySpendMagicules(ServerPlayer player, double cost) {
        if (player.isCreative() || cost <= 0.0D) {
            return true;
        }
        IExistence existence = TensuraStorages.getExistenceFrom(player);
        if (existence.getMagicule() < cost) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.not_enough_mp", (long) Math.ceil(cost))
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return false;
        }
        existence.setMagicule(Math.max(0.0D, existence.getMagicule() - cost));
        existence.markDirty();
        return true;
    }

    private static double refundManualRetract(
            ServerPlayer player,
            double paidMp,
            double currentCost,
            double refundRatio,
            double durabilityFraction
    ) {
        if (player.isCreative()) {
            return 0.0D;
        }
        double refund = Math.floor(
                ChimericArmamentHelper.computeRetractRefund(paidMp, currentCost, refundRatio) * durabilityFraction);
        if (refund > 0.0D) {
            ChimeraRaceHandler.restoreMagicules(player, refund);
        }
        return refund;
    }

    private static void sendRetractMessage(ServerPlayer player, String baseKey, double refunded) {
        if (refunded >= 1.0D) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimeric_retracted_refund",
                            Component.translatable(baseKey), (long) refunded).withStyle(ChatFormatting.AQUA),
                    true
            );
        } else {
            player.displayClientMessage(Component.translatable(baseKey).withStyle(ChatFormatting.GRAY), true);
        }
    }

    private static int countEmptyArmorSlots(ServerPlayer player) {
        int empty = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (player.getItemBySlot(slot).isEmpty()) {
                empty++;
            }
        }
        return empty;
    }

    private static int equipCarapaceIfEmpty(ServerPlayer player, EquipmentSlot slot, Item item, double paidMp) {
        if (player.getItemBySlot(slot).isEmpty()) {
            player.setItemSlot(slot, ChimericArmamentHelper.createBoundStack(item, player, paidMp));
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

    private static double removeAllCarapaceAndComputeRefund(ServerPlayer player, double currentPieceCost, double refundRatio) {
        int removed = 0;
        double totalRefund = 0.0D;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (ChimericArmamentHelper.isCarapaceItem(stack)) {
                double durFrac = ChimericArmamentHelper.computeRemainingDurabilityFraction(
                        stack.getDamageValue(), stack.getMaxDamage());
                totalRefund += Math.floor(ChimericArmamentHelper.computeRetractRefund(
                        ChimericArmamentHelper.getStoredPaidMp(stack), currentPieceCost, refundRatio) * durFrac);
                inv.setItem(i, ItemStack.EMPTY);
                removed++;
            }
        }
        return removed > 0 ? totalRefund : -1.0D;
    }

    private static double removeAllOfAndComputeRefund(ServerPlayer player, Item target, double currentCost, double refundRatio) {
        int removed = 0;
        double bestRefund = 0.0D;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(target)) {
                double durFrac = ChimericArmamentHelper.computeRemainingDurabilityFraction(
                        stack.getDamageValue(), stack.getMaxDamage());
                double refund = Math.floor(ChimericArmamentHelper.computeRetractRefund(
                        ChimericArmamentHelper.getStoredPaidMp(stack), currentCost, refundRatio) * durFrac);
                bestRefund = Math.max(bestRefund, refund);
                inv.setItem(i, ItemStack.EMPTY);
                removed++;
            }
        }
        return removed > 0 ? bestRefund : -1.0D;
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
