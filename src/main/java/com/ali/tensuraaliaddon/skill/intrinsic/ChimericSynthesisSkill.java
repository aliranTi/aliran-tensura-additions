package com.ali.tensuraaliaddon.skill.intrinsic;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.race.chimera.ChimeraTrait;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import com.ali.tensuraaliaddon.registry.ModItems;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.util.ObjectSelectionHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

        // 1) Execute & Devour weakened living target (non-player or weakened mob)
        if (target != null && target.isAlive() && !(target instanceof Player)
                && target.getHealth() <= target.getMaxHealth() * execThreshold) {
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

        // 2) Out-of-combat sustenance: consume compatible organic / magical fuel from offhand or inventory
        ItemStack fuel = findDevourFuel(player);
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

    private static ItemStack findDevourFuel(Player player) {
        ItemStack offhand = player.getOffhandItem();
        if (isDevourableFuel(offhand)) {
            return offhand;
        }
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (isDevourableFuel(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean isDevourableFuel(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (item == ModItems.ADAPTIVE_ESSENCE.get()
                || item == ModItems.ARTIFICE_CORE.get()
                || item == ModItems.UMBRAL_SHARD.get()
                || item == ModItems.RAW_MAGICULE_CRYSTAL.get()
                || item == ModItems.USURPER_FRAGMENT.get()
                || item == ModItems.SOVEREIGN_CREST.get()) {
            return true;
        }
        if (item == Items.ROTTEN_FLESH || item == Items.SPIDER_EYE || item == Items.PHANTOM_MEMBRANE
                || item == Items.BLAZE_POWDER || item == Items.MAGMA_CREAM || item == Items.ENDER_PEARL
                || item == Items.GHAST_TEAR || item == Items.SLIME_BALL || item == Items.BONE) {
            return true;
        }
        return stack.has(DataComponents.FOOD);
    }

    private static FuelReward evaluateFuel(ItemStack stack, int stage) {
        Item item = stack.getItem();
        double scale = 1.0D + (stage - 1) * 0.35D;
        if (item == ModItems.ADAPTIVE_ESSENCE.get()) {
            return new FuelReward((float) (10.0D * scale), 600.0D * scale, ChimeraTrait.ADAPTIVE_ECHO);
        }
        if (item == ModItems.ARTIFICE_CORE.get()) {
            return new FuelReward((float) (10.0D * scale), 600.0D * scale, ChimeraTrait.MAGISTEEL_ECHO);
        }
        if (item == ModItems.UMBRAL_SHARD.get()) {
            return new FuelReward((float) (10.0D * scale), 600.0D * scale, ChimeraTrait.UMBRAL_ECHO);
        }
        if (item == ModItems.RAW_MAGICULE_CRYSTAL.get()) {
            return new FuelReward((float) (10.0D * scale), 900.0D * scale, ChimeraTrait.ASTRAL_ECHO);
        }
        if (item == ModItems.USURPER_FRAGMENT.get() || item == ModItems.SOVEREIGN_CREST.get()) {
            return new FuelReward((float) (10.0D * scale), 700.0D * scale, null);
        }
        if (item == Items.GHAST_TEAR || item == Items.ENDER_PEARL || item == Items.BLAZE_POWDER
                || item == Items.MAGMA_CREAM || item == Items.PHANTOM_MEMBRANE) {
            return new FuelReward((float) (6.0D * scale), 280.0D * scale, null);
        }
        if (item == Items.ROTTEN_FLESH || item == Items.SPIDER_EYE || item == Items.SLIME_BALL || item == Items.BONE) {
            return new FuelReward((float) (4.0D * scale), 120.0D * scale, null);
        }
        return new FuelReward((float) (3.0D * scale), 80.0D * scale, null);
    }

    private record FuelReward(float hp, double mp, ChimeraTrait echoTrait) {
    }
}
