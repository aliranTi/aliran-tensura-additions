package com.ali.tensuraaliaddon.skill.chimera;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import com.ali.tensuraaliaddon.race.chimera.ChimeraPredationHelper;
import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.TensuraSkill;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.ability.subclass.ISpatialStorage;
import io.github.manasmods.tensura.entity.magic.beam.PredatorMistProjectile;
import io.github.manasmods.tensura.menu.container.SpatialStorageContainer;
import io.github.manasmods.tensura.registry.sound.TensuraSoundEvents;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.ObjectSelectionHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Exclusive Spiritual Chimera Unique Skill: Chimeric Predator (Predador Quimérico).
 * Optionally evolved from mastered native Predator + mastered Chimeric Synthesis at Stage 4+.
 *
 * 4 Active Modes + Passive Synergy (-20% Shifting Flesh MP cost, +1 max simultaneous mimicked skills):
 * - Mode 0 (Supreme Predation): Gluttony-style channeled black cone (up to 8s / 160 ticks, stops early on release,
 *   4s cooldown), wide cone (7-10 blocks), executes <= 30% HP (35% mastered), permanently absorbs eligible
 *   non-Unique/non-Ultimate skills, 3x Chimera trait progress, progressive MP/AP & HP recovery.
 * - Mode 1 (Essence Usurpation): living target mimicry (up to 2 skills including Unique, never Ultimate)
 *   for 90-150s + Magicule siphon without needing to kill the target.
 * - Mode 2 (Chimeric Stomach): native ISpatialStorage (81 slots / 256 max stack configurable).
 * - Mode 3 (Genomic Feast): area drain + 12s +35% Genome/Fusion Overclock + extends active mimicked skills by +30s.
 */
public class ChimericPredatorSkill extends Skill implements ISpatialStorage {
    public static final int MODE_SUPREME_PREDATION = 0;
    public static final int MODE_ESSENCE_USURPATION = 1;
    public static final int MODE_CHIMERIC_STOMACH = 2;
    public static final int MODE_GENOMIC_FEAST = 3;

    public static final int SUPREME_MAX_HELD_TICKS = 160; // 8 seconds max channel
    public static final int SUPREME_COOLDOWN_SECONDS = 4; // 4 seconds cooldown on release
    private static final int SUPREME_PULSE_INTERVAL_TICKS = 10; // Predator-like 0.5s pulse rhythm
    private static final int SUPREME_MIST_ALIVE_LIFE = 60; // >= 29 so GeckoLib plays gluttony_mist.loop continuously
    private static final String TAG_SUPREME_MIST_ID = "SupremeMistId";
    private static final String TAG_SUPREME_CHANNELING = "SupremeChanneling";

    public ChimericPredatorSkill() {
        super(SkillType.UNIQUE);
    }

    @Override
    public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath(
                TensuraAliAddon.MOD_ID,
                "textures/skill/unique/chimeric_predator.png"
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
        int total = getModes(instance);
        int next = reverse ? mode - 1 : mode + 1;
        if (next < 0) {
            return total - 1;
        }
        return next >= total ? 0 : next;
    }

    @Override
    public String getModeId(ManasSkillInstance instance, int mode) {
        return switch (mode) {
            case MODE_ESSENCE_USURPATION -> "chimeric_predator.usurpation";
            case MODE_CHIMERIC_STOMACH -> "chimeric_predator.stomach";
            case MODE_GENOMIC_FEAST -> "chimeric_predator.feast";
            default -> "chimeric_predator.supreme_predation";
        };
    }

    @Override
    public int getMaxHeldTime(ManasSkillInstance instance, LivingEntity entity) {
        return SUPREME_MAX_HELD_TICKS;
    }

    @Override
    public boolean shouldTriggerReleaseOnHeldInterrupt(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        return mode == MODE_SUPREME_PREDATION;
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int keyNumber, int mode) {
        if (!(entity instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }
        ChimeraPredationHelper.ensureCooldownListSize(instance, getModes(instance));
        int stage = Math.max(1, ChimeraRaceHandler.getChimeraStage(player));
        boolean mastered = instance.isMastered(player);

        switch (mode) {
            case MODE_ESSENCE_USURPATION -> executeEssenceUsurpation(instance, player, stage, mastered);
            case MODE_CHIMERIC_STOMACH -> {
                this.openSpatialStorage(player, instance);
                player.playNotifySound(
                        TensuraSoundEvents.SPATIAL_STORAGE.get(),
                        TensuraSkill.ABILITY_SOUND,
                        0.75F,
                        1.0F
                );
            }
            case MODE_GENOMIC_FEAST -> executeGenomicFeast(instance, player, stage, mastered);
            default -> startSupremePredation(instance, player, stage, mastered);
        }
    }

    @Override
    public boolean onHeld(ManasSkillInstance instance, LivingEntity entity, int heldTicks, int mode) {
        if (mode != MODE_SUPREME_PREDATION) {
            return false;
        }
        if (!(entity instanceof ServerPlayer player) || !player.isAlive()) {
            if (entity instanceof ServerPlayer sp) {
                releaseSupremePredation(instance, sp);
            }
            return false;
        }
        ChimeraPredationHelper.ensureCooldownListSize(instance, getModes(instance));
        if (heldTicks >= SUPREME_MAX_HELD_TICKS) {
            releaseSupremePredation(instance, player);
            return false;
        }

        int stage = Math.max(1, ChimeraRaceHandler.getChimeraStage(player));
        boolean mastered = instance.isMastered(player);
        double range = 7.0D + Math.min(3.0D, Math.max(0, stage - 2)); // 7..10 blocks

        ensureChanneledMistAlive(instance, player, range);

        if (heldTicks > 0 && heldTicks % SUPREME_PULSE_INTERVAL_TICKS == 0) {
            applySupremePredationPulse(instance, player, stage, mastered, range);
        }
        if (heldTicks > 0 && heldTicks % 15 == 0) {
            player.serverLevel().playSound(null, player.blockPosition(), TensuraSoundEvents.PREDATION.get(),
                    TensuraSkill.ABILITY_SOUND, 0.70F, 0.92F);
        }
        return true;
    }

    @Override
    public void onRelease(ManasSkillInstance instance, LivingEntity entity, int heldTicks, int keyNumber, int mode) {
        if (mode == MODE_SUPREME_PREDATION && entity instanceof ServerPlayer player) {
            releaseSupremePredation(instance, player);
        }
    }

    private void startSupremePredation(ManasSkillInstance instance, ServerPlayer player, int stage, boolean mastered) {
        double range = 7.0D + Math.min(3.0D, Math.max(0, stage - 2)); // 7..10 blocks
        CompoundTag tag = instance.getOrCreateTag();
        tag.putBoolean(TAG_SUPREME_CHANNELING, true);

        // Retract any stale mist before spawning a fresh one
        retractExistingMist(player.serverLevel(), tag);

        PredatorMistProjectile mist = ChimeraPredationHelper.spawnPredationMistVisual(player, range, SUPREME_MIST_ALIVE_LIFE);
        if (mist != null) {
            tag.putInt(TAG_SUPREME_MIST_ID, mist.getId());
        }

        player.serverLevel().playSound(null, player.blockPosition(), TensuraSoundEvents.PREDATION.get(),
                TensuraSkill.ABILITY_SOUND, 0.95F, 0.95F);

        // Immediate opening pulse so quick taps feel responsive
        applySupremePredationPulse(instance, player, stage, mastered, range);
        instance.markDirty();
    }

    private void ensureChanneledMistAlive(ManasSkillInstance instance, ServerPlayer player, double range) {
        ServerLevel level = player.serverLevel();
        CompoundTag tag = instance.getOrCreateTag();
        tag.putBoolean(TAG_SUPREME_CHANNELING, true);

        Entity existing = tag.contains(TAG_SUPREME_MIST_ID) ? level.getEntity(tag.getInt(TAG_SUPREME_MIST_ID)) : null;
        if (existing instanceof PredatorMistProjectile mist && mist.isAlive()) {
            // Keep life - age >= 29 (60 - 0 = 60) so GeckoLib plays gluttony_mist.loop continuously without shrinking
            mist.setLife(SUPREME_MIST_ALIVE_LIFE);
            mist.setAge(0);
            mist.setDamage(0.0F);
            mist.setSecondaryDamage(0.0F);
            mist.setBlockMode(0);
            float clampedRange = (float) Math.max(2.0D, Math.min(12.0D, range));
            mist.setAttackingRange(clampedRange);
            mist.setRange(clampedRange);
            mist.setSize(Math.max(1.2F, 5.0F * clampedRange / 10.0F));
        } else {
            PredatorMistProjectile mist = ChimeraPredationHelper.spawnPredationMistVisual(player, range, SUPREME_MIST_ALIVE_LIFE);
            if (mist != null) {
                tag.putInt(TAG_SUPREME_MIST_ID, mist.getId());
            }
        }
    }

    private void releaseSupremePredation(ManasSkillInstance instance, ServerPlayer player) {
        CompoundTag tag = instance.getOrCreateTag();
        if (!tag.getBoolean(TAG_SUPREME_CHANNELING)) {
            return;
        }
        tag.remove(TAG_SUPREME_CHANNELING);
        retractExistingMist(player.serverLevel(), tag);

        ChimeraPredationHelper.ensureCooldownListSize(instance, getModes(instance));
        instance.setCoolDown(SUPREME_COOLDOWN_SECONDS, MODE_SUPREME_PREDATION);
        instance.markDirty();
    }

    private static void retractExistingMist(ServerLevel level, CompoundTag tag) {
        if (level == null || tag == null || !tag.contains(TAG_SUPREME_MIST_ID)) {
            return;
        }
        int mistId = tag.getInt(TAG_SUPREME_MIST_ID);
        tag.remove(TAG_SUPREME_MIST_ID);
        Entity existing = level.getEntity(mistId);
        if (existing instanceof PredatorMistProjectile mist && mist.isAlive()) {
            // Smooth 24-tick retraction without ever reaching life - age >= 29
            mist.setLife(mist.getAge() + 24);
        }
    }

    private void applySupremePredationPulse(
            ManasSkillInstance instance,
            ServerPlayer player,
            int stage,
            boolean mastered,
            double range
    ) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();

        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(range)).inflate(2.2D);
        List<LivingEntity> candidates = level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                e -> e != player && e.isAlive() && !(e instanceof Player)
        );

        List<LivingEntity> inCone = new ArrayList<>();
        for (LivingEntity target : candidates) {
            Vec3 toTarget = target.getBoundingBox().getCenter().subtract(eye);
            double dist = toTarget.length();
            if (dist <= range && (dist < 1.5D || toTarget.normalize().dot(look) >= 0.45D)) {
                inCone.add(target);
            }
        }

        double execThreshold = mastered ? 0.35D : 0.30D;
        float coneDamage = (float) (8.0D + stage * 4.0D + (mastered ? 5.0D : 0.0D));
        int executed = 0;
        int damaged = 0;
        float totalHeal = 0.0F;

        for (LivingEntity target : inCone) {
            // Route any drops from this victim directly into Chimeric Stomach if killed during this pulse
            ChimeraPredationHelper.markVictimForStomachLoot(target, player);
            boolean canExecute = target.getHealth() <= target.getMaxHealth() * execThreshold;
            boolean killedByCone = false;
            if (!canExecute) {
                if (target.hurt(player.damageSources().magic(), coneDamage)) {
                    damaged++;
                    if (!target.isAlive()) {
                        killedByCone = true;
                    } else if (target.getHealth() <= target.getMaxHealth() * execThreshold) {
                        canExecute = true;
                    }
                }
            }
            if (canExecute || killedByCone) {
                // Permanently absorb eligible skills (works both for weakened execute AND one-shot cone kills!)
                ChimeraPredationHelper.tryPermanentlyAbsorbSkills(player, target, mastered ? 2 : 1);
                ChimeraRaceHandler.restorePredatoryMpAndAp(player, target,
                        ChimeraData.computePredatoryPlayerPoolRatio(stage) + 0.0025D,
                        ChimeraData.computePredatoryVictimEpRatioPerPool(stage) + 0.015D,
                        0.15D);
                if (target.isAlive()) {
                    ChimeraRaceHandler.recordKillAndAbsorbTraits(player, target, 3, target.getMaxHealth() >= 150.0F);
                    target.hurt(player.damageSources().mobAttack(player), target.getMaxHealth() * 5.0F);
                    if (target.isAlive()) {
                        target.kill();
                    }
                } else {
                    // Already killed by cone damage: LivingDeathEvent already counted the kill & +1 trait progress,
                    // add +2 bonus trait progress without double-counting kills.
                    ChimeraRaceHandler.addBonusTraitProgress(player, target, 2);
                }
                executed++;
                totalHeal += (float) Math.max(6.0D, player.getMaxHealth() * (0.16D + stage * 0.025D));
            } else if (target.isAlive()) {
                ChimeraPredationHelper.unmarkVictimForStomachLoot(target);
            }
        }

        // Also vacuum any loose ItemEntities inside the predation cone straight into Chimeric Stomach
        ChimeraPredationHelper.vacuumConeItemsToStomach(player, range);

        if (totalHeal > 0.0F) {
            player.heal(Math.min(player.getMaxHealth() * 0.45F, totalHeal));
        }

        if (!mastered && (executed > 0 || damaged > 0)) {
            addMasteryPoint(instance, player, executed > 0 ? 3 : 1);
        }
    }

    private void executeEssenceUsurpation(ManasSkillInstance instance, ServerPlayer player, int stage, boolean mastered) {
        ServerLevel level = player.serverLevel();
        double range = 8.0D + stage * 1.0D;
        LivingEntity target = ObjectSelectionHelper.getTargetingEntity(player, range, false);
        if (target == null || !target.isAlive()) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimeric_predator_no_target")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        // Drain Magicules from living target
        double drainedMp = 0.0D;
        IExistence targetExistence = TensuraStorages.getExistenceFrom(target);
        if (targetExistence != null && targetExistence.getMagicule() > 0.0D) {
            drainedMp = Math.min(targetExistence.getMagicule(), Math.max(250.0D, targetExistence.getMagicule() * (mastered ? 0.16D : 0.12D)));
            targetExistence.setMagicule(Math.max(0.0D, targetExistence.getMagicule() - drainedMp));
            targetExistence.markDirty();
            ChimeraRaceHandler.restoreMagicules(player, drainedMp);
        }

        // Temporarily mimic up to 2 skills (including Unique, never Ultimate) for 90-150s
        int durationSec = 90 + Math.max(0, stage - 3) * 20 + (mastered ? 20 : 0); // 90..150s
        List<ManasSkill> copied = ChimeraPredationHelper.tryMimicSkillsFromTarget(player, target, 2, durationSec, true);

        level.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + 1.0D, target.getZ(), 20, 0.45D, 0.55D, 0.45D, 0.05D);
        level.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.9F, 0.85F);

        int cd = mastered ? 20 : 30;
        instance.setCoolDown(cd, MODE_ESSENCE_USURPATION);
        if (!mastered && (!copied.isEmpty() || drainedMp > 0.0D)) {
            addMasteryPoint(instance, player, !copied.isEmpty() ? 5 : 2);
        }
        instance.markDirty();

        if (copied.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message.tensura_ali_addon.chimeric_predator_usurp_mp_only", (long) drainedMp)
                            .withStyle(ChatFormatting.AQUA),
                    true
            );
        }
    }

    private void executeGenomicFeast(ManasSkillInstance instance, ServerPlayer player, int stage, boolean mastered) {
        ServerLevel level = player.serverLevel();
        double radius = 8.0D + stage * 1.2D;
        AABB area = player.getBoundingBox().inflate(radius);
        List<LivingEntity> foes = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive());

        float totalHeal = 0.0F;
        double totalMp = 0.0D;
        float dmg = (float) (7.0D + stage * 4.0D + (mastered ? 4.0D : 0.0D));
        for (LivingEntity foe : foes) {
            if (foe.hurt(player.damageSources().magic(), dmg)) {
                totalHeal += (float) (2.5D + stage * 1.1D);
                totalMp += 100.0D + stage * 65.0D;
            }
        }
        if (totalHeal > 0.0F) {
            player.heal(Math.min(player.getMaxHealth() * 0.55F, totalHeal));
        }
        if (totalMp > 0.0D) {
            ChimeraRaceHandler.restoreMagicules(player, totalMp);
        }

        // 12s +35% Genome/Fusion Overclock + extend active mimicked temporary skills by +30s
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        data.setFeastOverclockUntilTick(level.getGameTime() + 240L);
        int extended = ChimeraPredationHelper.extendActiveMimickedSkills(player, 30);

        int cd = mastered ? 22 : 30;
        instance.setCoolDown(cd, MODE_GENOMIC_FEAST);
        if (!mastered) {
            addMasteryPoint(instance, player, 4);
        }
        instance.markDirty();
        ChimeraRaceHandler.refreshPlayerState(player, false);

        level.sendParticles(ParticleTypes.DRAGON_BREATH, player.getX(), player.getY() + 0.9D, player.getZ(), 32, 1.8D, 0.6D, 1.8D, 0.06D);
        level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.85F, 1.1F);
        player.displayClientMessage(
                Component.translatable("message.tensura_ali_addon.chimeric_predator_feast", foes.size(), extended)
                        .withStyle(ChatFormatting.GOLD),
                true
        );
    }

    @Override
    public SpatialStorageContainer getSpatialStorage(ManasSkillInstance instance, HolderLookup.Provider provider) {
        int slots = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_CHIMERIC_PREDATOR_STORAGE_SLOTS.get() : 81;
        int maxStack = AliAddonConfig.SPEC.isLoaded() ? AliAddonConfig.CHIMERA_CHIMERIC_PREDATOR_STORAGE_MAX_STACK.get() : 256;
        SpatialStorageContainer container = new SpatialStorageContainer(slots, maxStack);
        container.fromTag(instance.getOrCreateTag().getList("SpatialStorage", 10), provider);
        return container;
    }
}
