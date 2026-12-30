package com.ali.tensuraaliaddon.race.chimera;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import com.ali.tensuraaliaddon.util.AttributeModifierHelper;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Modular runtime engine for all 10 equippable Spiritual Chimera Genome traits
 * (6 biological + 4 dual-effect addon Race Echoes) and all 6 automatic Fusion Synergies.
 * Pure math helpers are exposed statically for deterministic JUnit 5 verification.
 */
public final class ChimeraGenomeEffects {
    private static final ResourceLocation MOD_TITAN_ARMOR = rl("chimera_genome_titan_armor");
    private static final ResourceLocation MOD_TITAN_TOUGHNESS = rl("chimera_genome_titan_toughness");
    private static final ResourceLocation MOD_TITAN_KB = rl("chimera_genome_titan_kb");
    private static final ResourceLocation MOD_ARCANE_MP = rl("chimera_genome_arcane_mp");
    private static final ResourceLocation MOD_ARCANE_CHANT = rl("chimera_genome_arcane_chant");
    private static final ResourceLocation MOD_DRAGON_DMG = rl("chimera_genome_dragon_dmg");
    private static final ResourceLocation MOD_DRAGON_AURA = rl("chimera_genome_dragon_aura");
    private static final ResourceLocation MOD_SLIME_PROJ_DODGE = rl("chimera_genome_slime_proj_dodge");
    private static final ResourceLocation MOD_MAGISTEEL_ARMOR = rl("chimera_genome_magisteel_armor");
    private static final ResourceLocation MOD_MAGISTEEL_SHP = rl("chimera_genome_magisteel_shp");
    private static final ResourceLocation MOD_UMBRAL_MELEE_DODGE = rl("chimera_genome_umbral_melee_dodge");
    private static final ResourceLocation MOD_UMBRAL_PROJ_DODGE = rl("chimera_genome_umbral_proj_dodge");
    private static final ResourceLocation MOD_ASTRAL_MP = rl("chimera_genome_astral_mp");
    private static final ResourceLocation MOD_ASTRAL_CHANT = rl("chimera_genome_astral_chant");

    private static final Map<UUID, Long> LAST_HIT_RECEIVED_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, String> LAST_DAMAGE_MSG_ID = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_THORNS_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> PREDATORY_BURST_UNTIL_TICK = new ConcurrentHashMap<>();

    private ChimeraGenomeEffects() {
    }

    public static void clearPlayerState(UUID uuid) {
        if (uuid == null) {
            return;
        }
        LAST_HIT_RECEIVED_TICK.remove(uuid);
        LAST_DAMAGE_MSG_ID.remove(uuid);
        LAST_THORNS_TICK.remove(uuid);
        PREDATORY_BURST_UNTIL_TICK.remove(uuid);
    }

    // ==================== Pure Testable Scaling Helpers ====================

    public static double overclockMultiplier(boolean overclocked) {
        return overclocked ? 1.25D : 1.0D;
    }

    public static double overclockMultiplier(ChimeraData data, long gameTime) {
        return data != null ? data.getOverclockMultiplier(gameTime) : 1.0D;
    }

    public static double computeTitanArmor(int stage, boolean overclocked) {
        int s = Math.max(1, Math.min(5, stage));
        return (4.0D + (s - 1) * 2.0D) * overclockMultiplier(overclocked);
    }

    public static double computeDragonAttackBonus(int stage, boolean overclocked) {
        int s = Math.max(1, Math.min(5, stage));
        return (0.18D + (s - 1) * 0.03D) * overclockMultiplier(overclocked);
    }

    public static double computeArcaneMagiculeBonus(int stage, boolean overclocked) {
        int s = Math.max(1, Math.min(5, stage));
        return (0.25D + (s - 1) * 0.05D) * overclockMultiplier(overclocked);
    }

    public static double computeLivingFortressFlatReduction(int stage, boolean overclocked) {
        int s = Math.max(1, Math.min(5, stage));
        return (2.0D + s * 0.5D) * overclockMultiplier(overclocked);
    }

    public static double computeCalamitySovereignBonusRatio(double playerEp, boolean overclocked) {
        if (playerEp <= 0.0D) {
            return 0.12D * overclockMultiplier(overclocked);
        }
        double logScale = Math.min(1.0D, Math.log10(Math.max(1000.0D, playerEp) / 1000.0D) / 3.5D);
        double base = 0.12D + logScale * 0.13D; // 12% -> 25%
        return base * overclockMultiplier(overclocked);
    }

    public static int computeFluidNullifierDuration(int originalTicks) {
        if (originalTicks <= 20) {
            return originalTicks;
        }
        return Math.max(20, originalTicks / 2);
    }

    // ==================== Attribute Synchronization ====================

    public static void syncGenomeAttributes(ServerPlayer player, int stage, ChimeraData data) {
        boolean active = stage > 0 && data != null;
        long now = player.level().getGameTime();
        double mult = active ? data.getOverclockMultiplier(now) : 1.0D;
        List<ChimeraFusion> fusions = active ? data.getActiveFusions(stage) : List.of();

        // 1) Titan Carapace
        boolean titan = active && data.isGenomeTraitEquipped(ChimeraTrait.TITAN_CARAPACE);
        AttributeModifierHelper.syncTransientModifier(player, Attributes.ARMOR, MOD_TITAN_ARMOR,
                titan, computeTitanArmor(stage, false) * mult, AttributeModifier.Operation.ADD_VALUE);
        AttributeModifierHelper.syncTransientModifier(player, Attributes.ARMOR_TOUGHNESS, MOD_TITAN_TOUGHNESS,
                titan, (2.0D + (stage - 1) * 0.75D) * mult, AttributeModifier.Operation.ADD_VALUE);
        AttributeModifierHelper.syncTransientModifier(player, Attributes.KNOCKBACK_RESISTANCE, MOD_TITAN_KB,
                titan, Math.min(0.75D, (0.25D + (stage - 1) * 0.06D) * mult), AttributeModifier.Operation.ADD_VALUE);

        // 2) Arcane Core
        boolean arcane = active && data.isGenomeTraitEquipped(ChimeraTrait.ARCANE_CORE);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.MAX_MAGICULE, MOD_ARCANE_MP,
                arcane, computeArcaneMagiculeBonus(stage, false) * mult, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.CHANT_SPEED, MOD_ARCANE_CHANT,
                arcane, (0.35D + (stage - 1) * 0.11D) * mult, AttributeModifier.Operation.ADD_VALUE);

        // 3) Dragonic Might
        boolean dragon = active && data.isGenomeTraitEquipped(ChimeraTrait.DRAGONIC_MIGHT);
        AttributeModifierHelper.syncTransientModifier(player, Attributes.ATTACK_DAMAGE, MOD_DRAGON_DMG,
                dragon, computeDragonAttackBonus(stage, false) * mult, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.MAX_AURA, MOD_DRAGON_AURA,
                dragon, 0.20D * mult, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

        // 4) Slime Elasticity
        boolean slime = active && data.isGenomeTraitEquipped(ChimeraTrait.SLIME_ELASTICITY);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.AUTO_PROJECTILE_DODGE_CHANCE, MOD_SLIME_PROJ_DODGE,
                slime, 22.0D * mult, AttributeModifier.Operation.ADD_VALUE);

        // 5) Magisteel Echo (Dual-effect: standalone Armor/SHP + Forge synergy)
        boolean magisteel = active && data.isGenomeTraitEquipped(ChimeraTrait.MAGISTEEL_ECHO);
        AttributeModifierHelper.syncTransientModifier(player, Attributes.ARMOR, MOD_MAGISTEEL_ARMOR,
                magisteel, (4.0D + (stage - 1) * 1.0D) * mult, AttributeModifier.Operation.ADD_VALUE);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.MAX_SPIRITUAL_HEALTH, MOD_MAGISTEEL_SHP,
                magisteel, (80.0D + (stage - 1) * 30.0D) * mult, AttributeModifier.Operation.ADD_VALUE);

        // 6) Umbral Echo (Dual-effect: standalone Dodge + Shadow/Possession synergy)
        boolean umbral = active && data.isGenomeTraitEquipped(ChimeraTrait.UMBRAL_ECHO);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.AUTO_MELEE_DODGE_CHANCE, MOD_UMBRAL_MELEE_DODGE,
                umbral, 10.0D * mult, AttributeModifier.Operation.ADD_VALUE);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.AUTO_PROJECTILE_DODGE_CHANCE, MOD_UMBRAL_PROJ_DODGE,
                umbral, 10.0D * mult, AttributeModifier.Operation.ADD_VALUE);

        // 7) Astral Echo (Dual-effect: standalone Max MP + Chant Speed, doubled under open sky or Eclipse Resonance)
        boolean astral = active && data.isGenomeTraitEquipped(ChimeraTrait.ASTRAL_ECHO);
        boolean openSkyOrEclipse = astral && (fusions.contains(ChimeraFusion.ECLIPSE_RESONANCE)
                || player.level().canSeeSky(player.blockPosition()));
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.MAX_MAGICULE, MOD_ASTRAL_MP,
                astral, 0.20D * mult, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        AttributeModifierHelper.syncTransientModifier(player, TensuraAttributes.CHANT_SPEED, MOD_ASTRAL_CHANT,
                astral, (openSkyOrEclipse ? 0.60D : 0.30D) * mult, AttributeModifier.Operation.ADD_VALUE);
    }

    // ==================== Defensive & Offensive Combat Hooks ====================

    public static float modifyIncomingDamage(Player victim, int stage, DamageSource source, float amount) {
        if (victim == null || stage <= 0 || amount <= 0.0F) {
            return amount;
        }
        ChimeraData data = victim.getData(ModAttachments.CHIMERA_DATA);
        long now = victim.level().getGameTime();
        boolean overclock = data.isOverclockActive(now);
        List<ChimeraFusion> fusions = data.getActiveFusions(stage);

        float result = amount;
        boolean isPhysical = !source.is(DamageTypeTags.BYPASSES_ARMOR) && !source.is(DamageTypeTags.WITCH_RESISTANT_TO);

        // Titan Carapace: -10% physical damage taken
        if (isPhysical && data.isGenomeTraitEquipped(ChimeraTrait.TITAN_CARAPACE)) {
            result *= overclock ? 0.875F : 0.90F;
        }

        // Slime Elasticity: -14% physical / blunt damage taken
        if (isPhysical && data.isGenomeTraitEquipped(ChimeraTrait.SLIME_ELASTICITY)) {
            result *= overclock ? 0.825F : 0.86F;
        }

        // Adaptive Echo standalone: -8% consecutive damage from same damage type
        String msgId = source.getMsgId();
        UUID uuid = victim.getUUID();
        String prevMsg = LAST_DAMAGE_MSG_ID.put(uuid, msgId);
        if (data.isGenomeTraitEquipped(ChimeraTrait.ADAPTIVE_ECHO) && msgId != null && msgId.equals(prevMsg)) {
            result *= overclock ? 0.90F : 0.92F;
        }

        // Fluid Nullifier fusion: -12% on rapid consecutive hits (within 30 ticks / 1.5s)
        Long prevHit = LAST_HIT_RECEIVED_TICK.put(uuid, now);
        if (fusions.contains(ChimeraFusion.FLUID_NULLIFIER) && prevHit != null && (now - prevHit) <= 30L) {
            result *= 0.88F;
        }

        // Living Fortress fusion: flat damage reduction
        if (fusions.contains(ChimeraFusion.LIVING_FORTRESS)) {
            double flat = computeLivingFortressFlatReduction(stage, overclock);
            result = Math.max(0.5F, (float) (result - flat));
        }

        return result;
    }

    public static float modifyOutgoingDamage(Player attacker, LivingEntity victim, int stage, DamageSource source, float amount) {
        if (attacker == null || victim == null || stage <= 0 || amount <= 0.0F) {
            return amount;
        }
        ChimeraData data = attacker.getData(ModAttachments.CHIMERA_DATA);
        long now = attacker.level().getGameTime();
        double mult = data.getOverclockMultiplier(now);
        List<ChimeraFusion> fusions = data.getActiveFusions(stage);

        float bonusFactor = 1.0F;

        // Venomous Fangs: +15% damage against targets suffering any harmful status effect
        if (data.isGenomeTraitEquipped(ChimeraTrait.VENOMOUS_FANGS) && hasAnyHarmfulEffect(victim)) {
            bonusFactor += (float) (0.15D * mult);
        }

        // Dragonic Might: +15% bonus damage against bosses
        if (data.isGenomeTraitEquipped(ChimeraTrait.DRAGONIC_MIGHT)
                && (victim.getMaxHealth() >= 150.0F || EnergyHelper.getMaxEP(victim) >= 50000.0D)) {
            bonusFactor += (float) (0.15D * mult);
        }

        // Eclipse Resonance fusion: +15% magic or ambush/darkness damage
        if (fusions.contains(ChimeraFusion.ECLIPSE_RESONANCE)
                && (source.is(DamageTypeTags.WITCH_RESISTANT_TO)
                || attacker.level().getMaxLocalRawBrightness(attacker.blockPosition()) <= 7
                || attacker.isShiftKeyDown())) {
            bonusFactor += 0.15F;
        }

        // Calamity Sovereign fusion: hybrid EP-scaling damage surge (+12%..+25%)
        if (fusions.contains(ChimeraFusion.CALAMITY_SOVEREIGN)) {
            double ep = EnergyHelper.getMaxEP(attacker);
            bonusFactor += (float) (computeCalamitySovereignBonusRatio(ep, false) * mult);
        }

        // Abyssal Stalker fusion: +12% spiritual corrosion against debuffed targets
        if (fusions.contains(ChimeraFusion.ABYSSAL_STALKER) && hasAnyHarmfulEffect(victim)) {
            bonusFactor += 0.12F;
        }

        // Predatory Evolution burst window (4s after an adaptation step)
        Long burstUntil = PREDATORY_BURST_UNTIL_TICK.get(attacker.getUUID());
        if (burstUntil != null && now < burstUntil) {
            bonusFactor += 0.15F;
        }

        return amount * bonusFactor;
    }

    public static void onPostAttackHit(ServerPlayer attacker, LivingEntity victim, int stage, float damageDealt) {
        if (attacker == null || victim == null || !victim.isAlive() || stage <= 0 || damageDealt <= 0.0F) {
            return;
        }
        ChimeraData data = attacker.getData(ModAttachments.CHIMERA_DATA);
        List<ChimeraFusion> fusions = data.getActiveFusions(stage);

        // Venomous Fangs: apply Poison II (4s) and Wither I (3s, Stage 3+)
        if (data.isGenomeTraitEquipped(ChimeraTrait.VENOMOUS_FANGS)) {
            victim.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1, false, true, true));
            if (stage >= 3) {
                victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0, false, true, true));
            }
        }

        // Abyssal Stalker fusion: grant 3s Speed II burst on debuffed prey
        if (fusions.contains(ChimeraFusion.ABYSSAL_STALKER) && hasAnyHarmfulEffect(victim)) {
            attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, false, false, true));
        }

        // Vampiric Hunger: also recover Spiritual Health (SHP) on hits
        if (data.isGenomeTraitEquipped(ChimeraTrait.VAMPIRIC_HUNGER)) {
            IExistence existence = TensuraStorages.getExistenceFrom(attacker);
            double maxShp = attacker.getAttributeValue(TensuraAttributes.MAX_SPIRITUAL_HEALTH);
            if (maxShp > 0.0D && existence.getSpiritualHealth() < maxShp) {
                double shpGain = Math.min(maxShp * 0.04D, damageDealt * (0.4D + stage * 0.15D));
                existence.setSpiritualHealth(Math.min(maxShp, existence.getSpiritualHealth() + shpGain));
                existence.markDirty();
            }
        }
    }

    public static void onPostDamageTaken(ServerPlayer victim, int stage, DamageSource source, float damageTaken) {
        if (victim == null || stage <= 0 || damageTaken <= 0.0F) {
            return;
        }
        ChimeraData data = victim.getData(ModAttachments.CHIMERA_DATA);
        List<ChimeraFusion> fusions = data.getActiveFusions(stage);
        if (!fusions.contains(ChimeraFusion.LIVING_FORTRESS)) {
            return;
        }
        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker == victim || !attacker.isAlive()) {
            return;
        }
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            return;
        }
        long now = victim.level().getGameTime();
        Long last = LAST_THORNS_TICK.get(victim.getUUID());
        if (last != null && (now - last) < 40L) { // 2s ICD
            return;
        }
        LAST_THORNS_TICK.put(victim.getUUID(), now);
        float thornsDmg = (float) (3.0D + stage * 1.5D);
        attacker.hurt(victim.damageSources().thorns(victim), thornsDmg);
        if (victim.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIT, attacker.getX(), attacker.getY() + 1.0D, attacker.getZ(),
                    8, 0.3D, 0.3D, 0.3D, 0.05D);
        }
    }

    public static void onMobEffectAdded(Player player, MobEffectInstance addedEffect) {
        if (player == null || player.level().isClientSide() || addedEffect == null) {
            return;
        }
        if (addedEffect.getEffect().value().getCategory() != MobEffectCategory.HARMFUL) {
            return;
        }
        int stage = ChimeraRaceHandler.getChimeraStage(player);
        if (stage < 2) {
            return;
        }
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        if (!data.getActiveFusions(stage).contains(ChimeraFusion.FLUID_NULLIFIER)) {
            return;
        }
        int orig = addedEffect.getDuration();
        int halved = computeFluidNullifierDuration(orig);
        if (halved < orig) {
            addedEffect.update(new MobEffectInstance(
                    addedEffect.getEffect(),
                    halved,
                    addedEffect.getAmplifier(),
                    addedEffect.isAmbient(),
                    addedEffect.isVisible(),
                    addedEffect.showIcon()
            ));
        }
    }

    // ==================== Vampiric & Arcane Modifiers ====================

    public static double getVampiricSiphonMultiplier(Player player, int stage) {
        if (player == null || stage <= 0) {
            return 1.0D;
        }
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        return data.isGenomeTraitEquipped(ChimeraTrait.VAMPIRIC_HUNGER) ? 1.45D : 1.0D;
    }

    public static double getVampiricHarvestMultiplier(Player player, int stage) {
        if (player == null || stage <= 0) {
            return 1.0D;
        }
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        return data.isGenomeTraitEquipped(ChimeraTrait.VAMPIRIC_HUNGER) ? 1.35D : 1.0D;
    }

    public static double getChimeraActiveMpMultiplier(Player player, int stage) {
        if (player == null || stage <= 0) {
            return 1.0D;
        }
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        return data.isGenomeTraitEquipped(ChimeraTrait.ARCANE_CORE) ? 0.88D : 1.0D;
    }

    // ==================== Cross-Line Addon Echo Synergy Seams ====================

    public static double getAdaptiveEchoHitReduction(LivingEntity entity) {
        if (!(entity instanceof Player player) || ChimeraRaceHandler.getChimeraStage(player) <= 0) {
            return 0.0D;
        }
        return player.getData(ModAttachments.CHIMERA_DATA).isGenomeTraitEquipped(ChimeraTrait.ADAPTIVE_ECHO) ? 0.12D : 0.0D;
    }

    public static double getForgeEchoReduction(LivingEntity entity) {
        if (!(entity instanceof Player player) || ChimeraRaceHandler.getChimeraStage(player) <= 0) {
            return 0.0D;
        }
        return player.getData(ModAttachments.CHIMERA_DATA).isGenomeTraitEquipped(ChimeraTrait.MAGISTEEL_ECHO) ? 0.12D : 0.0D;
    }

    public static double getShadowEchoReduction(LivingEntity entity) {
        if (!(entity instanceof Player player) || ChimeraRaceHandler.getChimeraStage(player) <= 0) {
            return 0.0D;
        }
        return player.getData(ModAttachments.CHIMERA_DATA).isGenomeTraitEquipped(ChimeraTrait.UMBRAL_ECHO) ? 0.12D : 0.0D;
    }

    public static double getEclipseAmbushBonus(LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return 0.0D;
        }
        int stage = ChimeraRaceHandler.getChimeraStage(player);
        if (stage < 2) {
            return 0.0D;
        }
        return player.getData(ModAttachments.CHIMERA_DATA).getActiveFusions(stage).contains(ChimeraFusion.ECLIPSE_RESONANCE)
                ? 0.15D : 0.0D;
    }

    /**
     * Triggered by ResistanceAdaptationHelper when an entity gains adaptation progress or completes an adaptation.
     * Fires the Predatory Evolution fusion (Adaptive Echo + Vampiric Hunger).
     */
    public static void onAdaptationProgress(LivingEntity entity, boolean majorStep) {
        if (!(entity instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }
        int stage = ChimeraRaceHandler.getChimeraStage(player);
        if (stage < 2) {
            return;
        }
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        if (!data.getActiveFusions(stage).contains(ChimeraFusion.PREDATORY_EVOLUTION)) {
            return;
        }
        float healPct = majorStep ? 0.14F : 0.08F;
        player.heal(player.getMaxHealth() * healPct);
        ChimeraRaceHandler.restoreMagicules(player, majorStep ? (450.0D * stage) : (180.0D * stage));
        PREDATORY_BURST_UNTIL_TICK.put(player.getUUID(), player.level().getGameTime() + 80L); // 4s burst
    }

    private static boolean hasAnyHarmfulEffect(LivingEntity entity) {
        for (MobEffectInstance inst : entity.getActiveEffects()) {
            if (inst.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                return true;
            }
        }
        return false;
    }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, path);
    }
}
