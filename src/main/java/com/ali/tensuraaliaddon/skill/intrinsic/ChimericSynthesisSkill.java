package com.ali.tensuraaliaddon.skill.intrinsic;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraTrait;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import com.ali.tensuraaliaddon.registry.ModTags;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.ObjectSelectionHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Intrinsic Skill of the Spiritual Chimera lineage: Chimeric Synthesis (Síntese Quimérica).
 * Mode 0 (Devour Essence): executes weakened targets (<= 25% HP) for massive HP/MP recovery + 2x trait progress,
 * or consumes raw meat / monster drops / magic crystals / Gateway essences out of combat to sustain HP & Magicules.
 * Mode 1 (Chimeric Surge): area predatory siphon draining HP/MP from nearby foes + 10s Genome overclock.
 */
public class ChimericSynthesisSkill extends Skill {
    public static final int MODE_DEVOUR = 0;
    public static final int MODE_SURGE = 1;

    public ChimericSynthesisSkill() {
        super(SkillType.INTRINSIC);
    }

    @Override
    public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath(
                TensuraAliAddon.MOD_ID,
                "textures/skill/intrinsic/chimeric_synthesis.png"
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
        return 2;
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
        return mode == MODE_SURGE ? "chimeric_synthesis.surge" : "chimeric_synthesis.devour";
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (!(entity instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }
        int stage = Math.max(1, ChimeraRaceHandler.getChimeraStage(player));
        boolean mastered = instance.isMastered(player);

        if (mode == MODE_SURGE) {
            executeSurge(instance, player, stage, mastered);
        } else {
            executeDevour(instance, player, stage, mastered);
        }
    }

    private void executeDevour(ManasSkillInstance instance, ServerPlayer player, int stage, boolean mastered) {
        ServerLevel level = player.serverLevel();
        double range = 5.5D + stage * 0.75D;
        LivingEntity target = ObjectSelectionHelper.getTargetingEntity(player, range, false);
        double execThreshold = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_DEVOUR_EXECUTE_THRESHOLD.get() : 0.25D;

        // 1) Execute & Devour weakened living target (<= 25% HP); reject healthy targets cleanly
        if (target != null && target.isAlive() && !(target instanceof Player)) {
            if (target.getHealth() > target.getMaxHealth() * execThreshold) {
                int thresholdPct = (int) Math.round(execThreshold * 100.0D);
                player.displayClientMessage(
                        Component.translatable("message.tensura_ali_addon.chimera_devour_target_too_healthy", thresholdPct)
                                .withStyle(ChatFormatting.RED),
                        true
                );
                return;
            }

            float hpRestore = (float) Math.max(4.0D, player.getMaxHealth() * (0.28D + stage * 0.04D));
            double mpRestore = Math.max(120.0D, target.getMaxHealth() * (18.0D + stage * 5.0D));

            ChimeraRaceHandler.recordKillAndAbsorbTraits(player, target, 2, target.getMaxHealth() >= 150.0F);
            target.hurt(player.damageSources().mobAttack(player), target.getMaxHealth() * 4.0F);
            if (target.isAlive()) {
                target.kill();
            }

            player.heal(hpRestore);
            ChimeraRaceHandler.restoreMagicules(player, mpRestore);

            int cd = mastered ? 5 : 8;
            instance.setCoolDown(cd, MODE_DEVOUR);
            if (!mastered) {
                addMasteryPoint(instance, player, 5);
            }
            instance.markDirty();

            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, target.getX(), target.getY() + 0.6D, target.getZ(), 18, 0.4D, 0.4D, 0.4D, 0.06D);
            level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 1.0F, 0.8F);
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_devoured_target", target.getDisplayName())
                            .withStyle(ChatFormatting.LIGHT_PURPLE),
                    true
            );
            return;
        }

        // 2) Out-of-combat sustenance: must hold valid raw meat / monster drop / crystal / Magisteel / Gateway essence
        ItemStack fuel = findHeldDevourFuel(player);
        if (fuel.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_devour_no_fuel")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        FuelReward reward = evaluateFuel(fuel, stage);
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        IExistence existence = TensuraStorages.getExistenceFrom(player);
        double maxMp = player.getAttributeValue(TensuraAttributes.MAX_MAGICULE);

        boolean needsHp = player.getHealth() < player.getMaxHealth();
        boolean needsMp = maxMp > 0.0D && existence.getMagicule() < maxMp;
        boolean needsFood = player.getFoodData().getFoodLevel() < 17;
        boolean advancesEcho = reward.echoTrait != null && !data.isTraitUnlocked(reward.echoTrait);

        if (!needsHp && !needsMp && !needsFood && !advancesEcho) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimera_devour_already_full")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        boolean unlockedEcho = false;
        if (reward.echoTrait != null && data.addAbsorptionProgress(reward.echoTrait, 1)) {
            unlockedEcho = true;
            player.sendSystemMessage(Component.translatable(
                    "message.tensura_ali_addon.chimera_trait_unlocked",
                    Component.translatable(reward.echoTrait.getNameKey()).withStyle(ChatFormatting.GOLD)
            ).withStyle(ChatFormatting.AQUA));
        }

        if (!player.isCreative()) {
            fuel.shrink(1);
        }

        if (player.getHealth() < player.getMaxHealth()) {
            player.heal(reward.hp);
        }
        ChimeraRaceHandler.restoreMagicules(player, reward.mp);
        if (player.getFoodData().getFoodLevel() < 17) {
            player.getFoodData().setFoodLevel(Math.min(17, player.getFoodData().getFoodLevel() + 4));
        }

        int cd = mastered ? 3 : 5;
        instance.setCoolDown(cd, MODE_DEVOUR);
        if (!mastered) {
            addMasteryPoint(instance, player, 3);
        }
        instance.markDirty();

        if (unlockedEcho) {
            ChimeraRaceHandler.refreshPlayerState(player, true);
        } else if (reward.echoTrait != null) {
            ModNetwork.syncChimeraData(player, false);
        }

        level.sendParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1.0D, player.getZ(), 12, 0.35D, 0.45D, 0.35D, 0.04D);
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.9F, 0.95F);
        player.displayClientMessage(
                Component.translatable("message.tensura_ali_addon.chimera_devoured_item", (int) reward.hp, (int) reward.mp)
                        .withStyle(ChatFormatting.AQUA),
                true
        );
    }

    private void executeSurge(ManasSkillInstance instance, ServerPlayer player, int stage, boolean mastered) {
        ServerLevel level = player.serverLevel();
        double radius = 6.0D + stage;
        AABB area = player.getBoundingBox().inflate(radius);
        List<LivingEntity> foes = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive());

        float totalHeal = 0.0F;
        double totalMp = 0.0D;
        float dmg = (float) (4.0D + stage * 3.0D);
        for (LivingEntity foe : foes) {
            if (foe.hurt(player.damageSources().magic(), dmg)) {
                totalHeal += (float) (1.5D + stage * 0.8D);
                totalMp += 60.0D + stage * 45.0D;
            }
        }
        if (totalHeal > 0.0F) {
            player.heal(Math.min(player.getMaxHealth() * 0.40F, totalHeal));
        }
        if (totalMp > 0.0D) {
            ChimeraRaceHandler.restoreMagicules(player, totalMp);
        }

        // 10s Genome overclock
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        data.setOverclockUntilTick(level.getGameTime() + 200L);

        int baseCd = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_SURGE_COOLDOWN_SECONDS.get() : 25;
        int finalCd = mastered ? Math.max(5, (int) Math.round(baseCd * 0.80D)) : baseCd;
        instance.setCoolDown(finalCd, MODE_SURGE);
        if (!mastered) {
            addMasteryPoint(instance, player, 4);
        }
        instance.markDirty();
        ModNetwork.syncChimeraData(player, false);

        level.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 0.9D, player.getZ(), 24, 1.4D, 0.5D, 1.4D, 0.06D);
        level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.75F, 1.35F);
        player.displayClientMessage(
                Component.translatable("message.tensura_ali_addon.chimera_surge_activated", foes.size())
                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                true
        );
    }

    private static ItemStack findHeldDevourFuel(Player player) {
        ItemStack mainHand = player.getMainHandItem();
        if (isDevourableFuel(mainHand)) {
            return mainHand;
        }
        ItemStack offHand = player.getOffhandItem();
        if (isDevourableFuel(offHand)) {
            return offHand;
        }
        return ItemStack.EMPTY;
    }

    private static boolean isDevourableFuel(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(ModTags.CHIMERA_DEVOURABLE);
    }

    private static FuelReward evaluateFuel(ItemStack stack, int stage) {
        double scale = 1.0D + (stage - 1) * 0.35D;

        ChimeraTrait echoTrait = null;
        if (stack.is(ModTags.CHIMERA_ECHO_ADAPTIVE)) {
            echoTrait = ChimeraTrait.ADAPTIVE_ECHO;
        } else if (stack.is(ModTags.CHIMERA_ECHO_MAGISTEEL)) {
            echoTrait = ChimeraTrait.MAGISTEEL_ECHO;
        } else if (stack.is(ModTags.CHIMERA_ECHO_UMBRAL)) {
            echoTrait = ChimeraTrait.UMBRAL_ECHO;
        } else if (stack.is(ModTags.CHIMERA_ECHO_ASTRAL)) {
            echoTrait = ChimeraTrait.ASTRAL_ECHO;
        }

        if (echoTrait != null || stack.is(ModTags.CHIMERA_DEVOUR_GATEWAY_ESSENCES)) {
            double baseMp = echoTrait == ChimeraTrait.ASTRAL_ECHO ? 900.0D : 650.0D;
            return new FuelReward((float) (10.0D * scale), baseMp * scale, echoTrait);
        }
        if (stack.is(ModTags.CHIMERA_DEVOUR_MAGIC_FUEL)) {
            return new FuelReward((float) (8.0D * scale), 500.0D * scale, null);
        }
        if (stack.is(ModTags.CHIMERA_DEVOUR_MONSTER_DROPS)) {
            return new FuelReward((float) (5.0D * scale), 180.0D * scale, null);
        }
        if (stack.is(ModTags.CHIMERA_DEVOUR_RAW_MEAT)) {
            return new FuelReward((float) (3.5D * scale), 95.0D * scale, null);
        }
        // Fallback for custom items added directly to #tensura_ali_addon:chimera_devourable by datapacks
        return new FuelReward((float) (4.5D * scale), 140.0D * scale, null);
    }

    private record FuelReward(float hp, double mp, ChimeraTrait echoTrait) {
    }
}
