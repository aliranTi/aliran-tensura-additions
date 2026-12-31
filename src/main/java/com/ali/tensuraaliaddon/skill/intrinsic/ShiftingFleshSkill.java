package com.ali.tensuraaliaddon.skill.intrinsic;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.item.ChimericArmamentHelper;
import com.ali.tensuraaliaddon.item.ChimericWeaponForm;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.network.OpenArsenalRadialPayload;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraPredationHelper;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import com.ali.tensuraaliaddon.registry.ModItems;
import com.ali.tensuraaliaddon.registry.ModSkills;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.SkillUtils;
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

import java.util.List;
import java.util.Optional;

/**
 * Intrinsic Skill of the Spiritual Chimera lineage: Shifting Flesh (Carne Mutável).
 * 4-Mode bio-organic manifestation skill modeled after Tensura's Body Armor:
 * - Mode 0 (Living Arsenal): always opens the Hybrid Radial Menu to manifest, morph (0 MP + 5% HP), or retract offensive weapons.
 * - Mode 1 (Living Carapace): shapes 4-piece ChimericCarapaceItem into empty armor slots, or retracts all worn carapace pieces.
 * - Mode 2 (Excavator Claw): shapes/retracts ChimericClawItem in main hand (morphs seamlessly from Living Weapons).
 * - Mode 3 (Rib Aegis): shapes/retracts the 3D Living Flesh Shield directly in Offhand (Stage 2 + Titan Carapace or Slime Elasticity).
 */
public class ShiftingFleshSkill extends Skill {
    public static final int MODE_WEAPON = 0;
    public static final int MODE_CARAPACE = 1;
    public static final int MODE_CLAW = 2;
    public static final int MODE_SHIELD = 3;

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
        return 4;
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
            case MODE_SHIELD -> "shifting_flesh.shield";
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
            case MODE_CLAW -> toggleClawInMainHand(instance, player, mastered);
            case MODE_SHIELD -> toggleRibAegisOffhand(instance, player, mastered);
            default -> openArsenalRadial(player, mastered);
        }
    }

    private void openArsenalRadial(ServerPlayer player, boolean mastered) {
        int stage = Math.max(1, ChimeraRaceHandler.getChimeraStage(player));
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        ItemStack mainHand = player.getMainHandItem();
        boolean holdingWeapon = ChimericArmamentHelper.isLivingOffensiveWeapon(mainHand);
        ChimericWeaponForm heldForm = holdingWeapon ? ChimericArmamentHelper.getWeaponForm(mainHand.getItem()) : null;
        String currentFormId = heldForm != null ? heldForm.getId() : data.getSelectedWeaponFormId();

        double summonCost = computeWeaponCost(player, mastered);
        double refundRatio = getRefundRatio();
        long retractRefund = 0L;
        if (holdingWeapon && !player.isCreative()) {
            double durFrac = ChimericArmamentHelper.computeRemainingDurabilityFraction(
                    mainHand.getDamageValue(), mainHand.getMaxDamage());
            retractRefund = (long) Math.floor(
                    ChimericArmamentHelper.computeRetractRefund(
                            ChimericArmamentHelper.getStoredPaidMp(mainHand), summonCost, refundRatio) * durFrac);
        }
        int morphCdRem = data.getRemainingWeaponMorphCooldownTicks(player.level().getGameTime());
        double morphHpRatio = AliAddonConfig.SPEC.isLoaded()
                ? AliAddonConfig.CHIMERA_WEAPON_MORPH_HP_COST_RATIO.get() : 0.05D;

        ModNetwork.sendOpenArsenalRadial(player, new OpenArsenalRadialPayload(
                stage,
                List.copyOf(data.getUnlockedTraitsView()),
                currentFormId,
                holdingWeapon,
                (long) Math.ceil(summonCost),
                retractRefund,
                morphCdRem,
                morphHpRatio
        ));
    }

    /**
     * Authoritative server handler for selecting or morphing a Living Arsenal weapon via LivingArsenalRadialScreen.
     */
    public static void handleArsenalRadialSelect(ServerPlayer player, String formId) {
        if (player == null || !player.isAlive() || !SkillUtils.hasSkillFully(player, ModSkills.SHIFTING_FLESH.get())) {
            return;
        }
        ChimericWeaponForm targetForm = ChimericWeaponForm.fromId(formId);
        Item targetItem = ChimericArmamentHelper.getWeaponItem(targetForm);
        if (targetForm == null || !targetForm.isImplemented() || targetItem == null) {
            return;
        }
        int stage = Math.max(1, ChimeraRaceHandler.getChimeraStage(player));
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        if (!targetForm.isUnlocked(stage, data)) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.arsenal_form_locked",
                            Component.translatable(targetForm.getUnlockReqKey())).withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        Optional<ManasSkillInstance> instOpt = SkillAPI.getSkillsFrom(player).getSkill(ModSkills.SHIFTING_FLESH.get());
        boolean mastered = instOpt.map(i -> i.isMastered(player)).orElse(false);
        ItemStack mainHand = player.getMainHandItem();

        // 1) Already holding this exact weapon form -> keep equipped, update selection
        if (!mainHand.isEmpty() && mainHand.is(targetItem)) {
            data.setSelectedWeaponFormId(targetForm.getId());
            return;
        }

        // 2) Holding another Living Offensive Weapon -> Instant Flesh-Sacrifice Morph (0 MP, 5% current HP non-lethal, 2s CD)
        if (ChimericArmamentHelper.isLivingOffensiveWeapon(mainHand)) {
            long now = player.level().getGameTime();
            int cdRem = data.getRemainingWeaponMorphCooldownTicks(now);
            if (cdRem > 0 && !player.isCreative()) {
                double sec = Math.ceil(cdRem / 2.0D) / 10.0D;
                player.displayClientMessage(
                        Component.translatable("message.tensura_ali_addon.arsenal_morph_cooldown",
                                String.format("%.1f", sec)).withStyle(ChatFormatting.YELLOW),
                        true
                );
                return;
            }
            double hpRatio = AliAddonConfig.SPEC.isLoaded()
                    ? AliAddonConfig.CHIMERA_WEAPON_MORPH_HP_COST_RATIO.get() : 0.05D;
            int cdTicks = AliAddonConfig.SPEC.isLoaded()
                    ? AliAddonConfig.CHIMERA_WEAPON_MORPH_COOLDOWN_TICKS.get() : 40;
            float hpCost = player.isCreative()
                    ? 0.0F : ChimericArmamentHelper.computeMorphHpSacrifice(player.getHealth(), hpRatio);
            if (hpCost > 0.0F) {
                player.setHealth(Math.max(1.0F, player.getHealth() - hpCost));
            }
            ItemStack morphed = ChimericArmamentHelper.morphLivingWeaponStack(mainHand, targetForm, player);
            removeAllOffensiveWeapons(player);
            player.setItemInHand(InteractionHand.MAIN_HAND, morphed);
            data.setSelectedWeaponFormId(targetForm.getId());
            data.setWeaponMorphCooldownUntilTick(now + cdTicks);

            // If switching to two-handed weapon while actively raising Rib Aegis, lower guard cleanly without unequipping shield
            if (targetForm.isTwoHanded() && player.isUsingItem()
                    && ChimericArmamentHelper.isRibAegis(player.getUseItem())) {
                player.stopUsingItem();
            }

            playMorphSacrificeEffects(player);
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.arsenal_morphed",
                            morphed.getHoverName(), String.format("%.1f", hpCost)).withStyle(ChatFormatting.RED),
                    true
            );
            instOpt.ifPresent(inst -> {
                if (!mastered) {
                    ModSkills.SHIFTING_FLESH.get().addMasteryPoint(inst, player, 1);
                }
                inst.markDirty();
            });
            return;
        }

        // 3) Holding Excavator Claw -> seamless net-cost morph into chosen Living Weapon
        double currentCost = computeWeaponCost(player, mastered);
        double refundRatio = getRefundRatio();
        if (!mainHand.isEmpty() && mainHand.is(ModItems.CHIMERIC_CLAW.get())) {
            double prevPaid = ChimericArmamentHelper.getStoredPaidMp(mainHand);
            double durFrac = ChimericArmamentHelper.computeRemainingDurabilityFraction(
                    mainHand.getDamageValue(), mainHand.getMaxDamage());
            double prevRefund = Math.floor(
                    ChimericArmamentHelper.computeRetractRefund(prevPaid, currentCost, refundRatio) * durFrac);
            double netCost = Math.max(0.0D, currentCost - prevRefund);
            if (!trySpendMagicules(player, netCost)) {
                return;
            }
            removeAllOffensiveWeapons(player);
            removeAllOf(player, ModItems.CHIMERIC_CLAW.get());
            ItemStack summoned = ChimericArmamentHelper.createBoundStack(targetItem, player, currentCost);
            player.setItemInHand(InteractionHand.MAIN_HAND, summoned);
            data.setSelectedWeaponFormId(targetForm.getId());
            playManifestEffects(player, true);
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimeric_blade_summoned", summoned.getHoverName())
                            .withStyle(ChatFormatting.LIGHT_PURPLE),
                    true
            );
            instOpt.ifPresent(inst -> {
                if (!mastered) {
                    ModSkills.SHIFTING_FLESH.get().addMasteryPoint(inst, player, 1);
                }
                inst.setCoolDown(1, MODE_WEAPON);
                inst.markDirty();
            });
            return;
        }

        // 4) Non-symbiotic item in main hand -> do not overwrite
        if (!mainHand.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimeric_hand_occupied")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        // 5) Main hand empty -> standard 35% Max MP manifestation
        if (!trySpendMagicules(player, currentCost)) {
            return;
        }
        removeAllOffensiveWeapons(player);
        ItemStack summoned = ChimericArmamentHelper.createBoundStack(targetItem, player, currentCost);
        player.setItemInHand(InteractionHand.MAIN_HAND, summoned);
        data.setSelectedWeaponFormId(targetForm.getId());
        playManifestEffects(player, true);
        player.displayClientMessage(
                Component.translatable("message.tensura_ali_addon.chimeric_blade_summoned", summoned.getHoverName())
                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                true
        );
        instOpt.ifPresent(inst -> {
            if (!mastered) {
                ModSkills.SHIFTING_FLESH.get().addMasteryPoint(inst, player, 2);
            }
            inst.setCoolDown(1, MODE_WEAPON);
            inst.markDirty();
        });
    }

    /**
     * Authoritative server handler for the Radial Menu center Retract button.
     */
    public static void handleArsenalRadialRetract(ServerPlayer player) {
        if (player == null || !player.isAlive() || !SkillUtils.hasSkillFully(player, ModSkills.SHIFTING_FLESH.get())) {
            return;
        }
        Optional<ManasSkillInstance> instOpt = SkillAPI.getSkillsFrom(player).getSkill(ModSkills.SHIFTING_FLESH.get());
        boolean mastered = instOpt.map(i -> i.isMastered(player)).orElse(false);
        double currentCost = computeWeaponCost(player, mastered);
        double refundRatio = getRefundRatio();

        double refunded = removeAllOffensiveWeaponsAndComputeRefund(player, currentCost, refundRatio);
        if (refunded < 0.0D) {
            return;
        }
        if (refunded > 0.0D && !player.isCreative()) {
            ChimeraRaceHandler.restoreMagicules(player, refunded);
        }
        playManifestEffects(player, false);
        sendRetractMessage(player, "message.tensura_ali_addon.chimeric_blade_retracted",
                player.isCreative() ? 0.0D : refunded);
        instOpt.ifPresent(inst -> {
            inst.setCoolDown(1, MODE_WEAPON);
            inst.markDirty();
        });
    }

    private void toggleClawInMainHand(ManasSkillInstance instance, ServerPlayer player, boolean mastered) {
        Item targetItem = ModItems.CHIMERIC_CLAW.get();
        ItemStack mainHand = player.getMainHandItem();
        double currentCost = computeWeaponCost(player, mastered);
        double refundRatio = getRefundRatio();

        // 1) Already holding Claw -> retract cleanly & refund
        if (!mainHand.isEmpty() && mainHand.is(targetItem)) {
            double paidMp = ChimericArmamentHelper.getStoredPaidMp(mainHand);
            double durFrac = ChimericArmamentHelper.computeRemainingDurabilityFraction(
                    mainHand.getDamageValue(), mainHand.getMaxDamage());
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            removeAllOf(player, targetItem);
            double refunded = refundManualRetract(player, paidMp, currentCost, refundRatio, durFrac);
            playManifestEffects(player, false);
            sendRetractMessage(player, "message.tensura_ali_addon.chimeric_claw_retracted", refunded);
            instance.setCoolDown(1, MODE_CLAW);
            instance.markDirty();
            return;
        }

        // 2) Holding any Living Offensive Weapon -> seamless net-cost morph into Claw
        if (ChimericArmamentHelper.isLivingOffensiveWeapon(mainHand)) {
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
            removeAllOffensiveWeapons(player);
            ItemStack morphed = ChimericArmamentHelper.createBoundStack(targetItem, player, currentCost);
            player.setItemInHand(InteractionHand.MAIN_HAND, morphed);
            playManifestEffects(player, true);
            player.displayClientMessage(Component.translatable("message.tensura_ali_addon.chimeric_claw_summoned", morphed.getHoverName())
                    .withStyle(ChatFormatting.LIGHT_PURPLE), true);
            if (!mastered) {
                addMasteryPoint(instance, player, 1);
            }
            instance.setCoolDown(1, MODE_CLAW);
            instance.markDirty();
            return;
        }

        // 3) Non-symbiotic item in main hand -> retract stray Claw if present, else warn
        if (!mainHand.isEmpty()) {
            double refunded = removeAllOfAndComputeRefund(player, targetItem, currentCost, refundRatio);
            if (refunded >= 0.0D) {
                if (refunded > 0.0D && !player.isCreative()) {
                    ChimeraRaceHandler.restoreMagicules(player, refunded);
                }
                playManifestEffects(player, false);
                sendRetractMessage(player, "message.tensura_ali_addon.chimeric_claw_retracted",
                        player.isCreative() ? 0.0D : refunded);
                instance.setCoolDown(1, MODE_CLAW);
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

        // 4) Main hand empty -> summon Claw
        if (!trySpendMagicules(player, currentCost)) {
            return;
        }
        removeAllOf(player, targetItem);
        ItemStack summoned = ChimericArmamentHelper.createBoundStack(targetItem, player, currentCost);
        player.setItemInHand(InteractionHand.MAIN_HAND, summoned);
        playManifestEffects(player, true);
        player.displayClientMessage(Component.translatable("message.tensura_ali_addon.chimeric_claw_summoned", summoned.getHoverName())
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
        if (!mastered) {
            addMasteryPoint(instance, player, 2);
        }
        instance.setCoolDown(1, MODE_CLAW);
        instance.markDirty();
    }

    private void toggleRibAegisOffhand(ManasSkillInstance instance, ServerPlayer player, boolean mastered) {
        Item shieldItem = ModItems.CHIMERIC_SHIELD.get();
        double shieldCost = computeShieldCost(player, mastered);
        double refundRatio = getRefundRatio();
        ItemStack offHand = player.getOffhandItem();

        // 1) Already holding Rib Aegis in Offhand -> retract cleanly & refund durability-scaled 50%
        if (!offHand.isEmpty() && offHand.is(shieldItem)) {
            double paidMp = ChimericArmamentHelper.getStoredPaidMp(offHand);
            double durFrac = ChimericArmamentHelper.computeRemainingDurabilityFraction(
                    offHand.getDamageValue(), offHand.getMaxDamage());
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            removeAllOf(player, shieldItem);
            double refunded = refundManualRetract(player, paidMp, shieldCost, refundRatio, durFrac);
            playManifestEffects(player, false);
            sendRetractMessage(player, "message.tensura_ali_addon.chimeric_shield_retracted", refunded);
            instance.setCoolDown(1, MODE_SHIELD);
            instance.markDirty();
            return;
        }

        // 2) Stray Rib Aegis in inventory -> retract & refund
        double strayRefund = removeAllOfAndComputeRefund(player, shieldItem, shieldCost, refundRatio);
        if (strayRefund >= 0.0D) {
            if (strayRefund > 0.0D && !player.isCreative()) {
                ChimeraRaceHandler.restoreMagicules(player, strayRefund);
            }
            playManifestEffects(player, false);
            sendRetractMessage(player, "message.tensura_ali_addon.chimeric_shield_retracted",
                    player.isCreative() ? 0.0D : strayRefund);
            instance.setCoolDown(1, MODE_SHIELD);
            instance.markDirty();
            return;
        }

        // 3) Check unlock rule: Stage 2+ AND (Titan Carapace OR Slime Elasticity)
        int stage = Math.max(1, ChimeraRaceHandler.getChimeraStage(player));
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        if (!ChimericWeaponForm.isRibAegisUnlocked(stage, data)) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.rib_aegis_locked")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        // 4) Do not overwrite a non-symbiotic Offhand item
        if (!offHand.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimeric_offhand_occupied")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        // 5) Spend 25% Max MP & manifest Rib Aegis directly in Offhand
        if (!trySpendMagicules(player, shieldCost)) {
            return;
        }
        ItemStack shield = ChimericArmamentHelper.createBoundStack(shieldItem, player, shieldCost);
        player.setItemInHand(InteractionHand.OFF_HAND, shield);
        playManifestEffects(player, true);
        player.displayClientMessage(
                Component.translatable("message.tensura_ali_addon.chimeric_shield_summoned", shield.getHoverName())
                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                true
        );
        if (!mastered) {
            addMasteryPoint(instance, player, 2);
        }
        instance.setCoolDown(1, MODE_SHIELD);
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

    private static double computeShieldCost(ServerPlayer player, boolean mastered) {
        double maxMp = Math.max(0.0D, player.getAttributeValue(TensuraAttributes.MAX_MAGICULE));
        double ratio = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_SHIELD_MP_COST_RATIO.get() : 0.25D;
        double disc = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_SHIFTING_MASTERY_DISCOUNT.get() : 0.25D;
        double cost = ChimericArmamentHelper.computeManifestMpCost(maxMp, ratio, 60.0D, mastered, disc);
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

    private static int removeAllOffensiveWeapons(ServerPlayer player) {
        int removed = 0;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (ChimericArmamentHelper.isLivingOffensiveWeapon(inv.getItem(i))) {
                inv.setItem(i, ItemStack.EMPTY);
                removed++;
            }
        }
        return removed;
    }

    private static double removeAllOffensiveWeaponsAndComputeRefund(ServerPlayer player, double currentCost, double refundRatio) {
        int removed = 0;
        double bestRefund = 0.0D;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (ChimericArmamentHelper.isLivingOffensiveWeapon(stack)) {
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

    private static void playMorphSacrificeEffects(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        level.sendParticles(
                ParticleTypes.DAMAGE_INDICATOR,
                player.getX(),
                player.getY() + 1.05D,
                player.getZ(),
                8,
                0.30D,
                0.35D,
                0.30D,
                0.05D
        );
        level.sendParticles(
                ParticleTypes.CRIMSON_SPORE,
                player.getX(),
                player.getY() + 1.0D,
                player.getZ(),
                18,
                0.40D,
                0.45D,
                0.40D,
                0.04D
        );
        level.playSound(
                null,
                player.blockPosition(),
                SoundEvents.BONE_BLOCK_BREAK,
                SoundSource.PLAYERS,
                0.85F,
                0.82F
        );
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
