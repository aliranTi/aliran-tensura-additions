package com.ali.tensuraaliaddon.race.astral;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.advancement.AliAdvancementHelper;
import com.ali.tensuraaliaddon.config.AliAddonConfig;
import com.ali.tensuraaliaddon.network.ModNetwork;
import com.ali.tensuraaliaddon.registry.ModRaces;
import io.github.manasmods.manascore.config.ConfigRegistry;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.SkillUtils;
import io.github.manasmods.tensura.ability.skill.resist.ResistSkill;
import io.github.manasmods.tensura.config.ReincarnationConfig;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.registry.skill.ResistanceSkills;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handles runtime gameplay mechanics for the Astral Kin race line:
 * 1) Injects astral_kin into Tensura's Reincarnation starting races.
 * 2) Applies Starlight Sky dependency (night open-sky bonus; underground penalty at Stages 1-3, shed at Stage 4).
 * 3) Applies Melee Physical vulnerability at Stages 1-2 until Physical Attack Resistance/Nullification or Stage 3+.
 * 4) Applies Celestial Seal's Magic Vulnerability mark amplification on marked targets.
 * 5) Syncs the 3D back-mounted Astral Halo/Constellation across multiplayer.
 */
public final class AstralRaceHandler {
    private static final String ASTRAL_RACE_ID = TensuraAliAddon.MOD_ID + ":astral_kin";
    private static final String TAG_LAST_SYNCED_STAGE = "AliLastSyncedAstralStage";

    private static final String TAG_MARK_UNTIL = "AliAstralMarkUntilTick";
    private static final String TAG_MARK_BONUS = "AliAstralMarkBonus";

    private static final ResourceLocation MOD_SKY_CHANT =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "astral_sky_chant");
    private static final ResourceLocation MOD_SKY_REGEN =
            ResourceLocation.fromNamespaceAndPath(TensuraAliAddon.MOD_ID, "astral_sky_regen");

    private static volatile ManasSkillInstance cachedMagicInst;

    private AstralRaceHandler() {
    }

    public static void register(IEventBus modBus, IEventBus forgeBus) {
        modBus.addListener(AstralRaceHandler::onCommonSetup);
        forgeBus.addListener(AstralRaceHandler::onServerAboutToStart);
        forgeBus.addListener(AstralRaceHandler::onPlayerLoggedIn);
        forgeBus.addListener(AstralRaceHandler::onStartTracking);
        forgeBus.addListener(AstralRaceHandler::onPlayerTick);
        forgeBus.addListener(EventPriority.NORMAL, AstralRaceHandler::onLivingIncomingDamage);
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(AstralRaceHandler::injectIntoStartingRaces);
    }

    private static void onServerAboutToStart(ServerAboutToStartEvent event) {
        injectIntoStartingRaces();
    }

    public static void injectIntoStartingRaces() {
        boolean addRace = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.ASTRAL_ADD_TO_STARTING_RACES.get();
        if (!addRace) {
            return;
        }
        try {
            ReincarnationConfig config = ConfigRegistry.getConfig(ReincarnationConfig.class);
            if (config != null && config.Races != null) {
                config.Races.startingRaces = appendUnique(config.Races.startingRaces, ASTRAL_RACE_ID);
                config.Races.reincarnationRaces = appendUnique(config.Races.reincarnationRaces, ASTRAL_RACE_ID);
                config.Races.reincarnationRacesMastered = appendUnique(config.Races.reincarnationRacesMastered, ASTRAL_RACE_ID);
            }
        } catch (Throwable t) {
            TensuraAliAddon.LOGGER.warn("Could not inject Astral Kin into Tensura reincarnation config.", t);
        }
    }

    private static List<String> appendUnique(List<String> list, String value) {
        if (list == null) {
            List<String> created = new ArrayList<>();
            created.add(value);
            return created;
        }
        if (list.contains(value)) {
            return list;
        }
        List<String> copy = new ArrayList<>(list);
        copy.add(value);
        return copy;
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        int stage = getAstralStage(player);
        if (stage > 0) {
            AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_ASTRAL_ORIGIN);
            if (stage >= 4) {
                AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_CELESTIAL_SOVEREIGN);
            }
        }
        ModNetwork.syncAstralHalo(player, false);
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof LivingEntity target) {
            ModNetwork.syncAstralHaloTo(target, viewer);
        }
    }

    public static void applyMagicVulnerabilityMark(LivingEntity target, int durationSeconds, double bonusFraction) {
        if (target == null || target.level().isClientSide()) {
            return;
        }
        CompoundTag data = target.getPersistentData();
        long until = target.level().getGameTime() + (durationSeconds * 20L);
        data.putLong(TAG_MARK_UNTIL, until);
        data.putDouble(TAG_MARK_BONUS, Math.max(0.05D, bonusFraction));
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }
        if ((player.tickCount % 20) != 0) {
            return;
        }

        int stage = getAstralStage(player);

        // 1) Sky / Starlight dependency: open night sky bonus; enclosed underground penalty at Stages 1-3
        double chantDelta = 0.0D;
        double regenDelta = 0.0D;
        if (stage > 0) {
            boolean seesSky = player.level().canSeeSky(player.blockPosition().above());
            boolean isNight = !player.level().isDay();
            if (seesSky && isNight) {
                chantDelta = 0.15D;
                regenDelta = 0.30D;
            } else if (!seesSky && stage <= 3) {
                boolean skyDepEnabled = !AliAddonConfig.SPEC.isLoaded() || AliAddonConfig.ASTRAL_SKY_DEPENDENCY_ENABLED.get();
                if (skyDepEnabled) {
                    double mult = (stage == 3) ? 0.5D : 1.0D;
                    chantDelta = -0.25D * mult;
                    regenDelta = -0.35D * mult;
                }
            }
        }
        syncModifier(player, TensuraAttributes.CHANT_SPEED, MOD_SKY_CHANT,
                Math.abs(chantDelta) > 0.001D, chantDelta, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        syncModifier(player, TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, MOD_SKY_REGEN,
                Math.abs(regenDelta) > 0.001D, regenDelta, AttributeModifier.Operation.ADD_VALUE);

        // 2) Sync 3D Astral Halo & Advancements when stage changes
        int prev = player.getPersistentData().getInt(TAG_LAST_SYNCED_STAGE);
        if (stage != prev) {
            player.getPersistentData().putInt(TAG_LAST_SYNCED_STAGE, stage);
            ModNetwork.syncAstralHalo(player, false);
            if (stage > 0) {
                AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_ASTRAL_ORIGIN);
            }
            if (stage >= 4) {
                AliAdvancementHelper.award(player, AliAdvancementHelper.ADV_CELESTIAL_SOVEREIGN);
            }
        }
    }

    private static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim == null || victim.level().isClientSide() || event.getAmount() <= 0.0F) {
            return;
        }
        DamageSource source = event.getSource();
        if (source == null) {
            return;
        }

        float amount = event.getAmount();
        boolean modified = false;

        // 1) Celestial Seal's Magic Vulnerability mark amplification on ANY marked entity
        CompoundTag data = victim.getPersistentData();
        long markUntil = data.getLong(TAG_MARK_UNTIL);
        if (markUntil > victim.level().getGameTime() && isMagicDamage(victim, source)) {
            double bonus = data.getDouble(TAG_MARK_BONUS);
            if (bonus > 0.0D) {
                amount = (float) (amount * (1.0D + bonus));
                modified = true;
            }
        }

        // 2) Astral Kin Stages 1-2 Melee Physical Vulnerability (+20% until Physical Resistance/Nullification or Stage 3+)
        int stage = getAstralStage(victim);
        if (stage >= 1 && stage <= 2) {
            double meleeVuln = AliAddonConfig.SPEC.isLoaded()
                    ? AliAddonConfig.ASTRAL_MELEE_VULNERABILITY_BONUS.get() : 0.20D;
            if (meleeVuln > 0.0D && isMeleePhysicalDamage(source) && !hasPhysicalProtection(victim)) {
                amount = (float) (amount * (1.0D + meleeVuln));
                modified = true;
            }
        }

        if (modified) {
            event.setAmount(amount);
        }
    }

    // ==================== Query Helpers ====================

    public static int getAstralStage(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        Optional<ManasRaceInstance> opt = RaceAPI.getRaceFrom(entity).getRace();
        if (opt.isEmpty()) {
            return 0;
        }
        ManasRace race = opt.get().getRace();
        if (race instanceof AbstractAstralRace astralRace) {
            return astralRace.getAstralStage();
        }
        return 0;
    }

    public static boolean isAstralRace(LivingEntity entity) {
        return getAstralStage(entity) > 0;
    }

    public static ManasRace getNextAstralStage(int currentStage) {
        return switch (currentStage) {
            case 1 -> ModRaces.STARBORN.get();
            case 2 -> ModRaces.ASTRAL_SAGE.get();
            case 3 -> ModRaces.CELESTIAL_SOVEREIGN.get();
            default -> null;
        };
    }

    public static boolean hasPhysicalProtection(LivingEntity entity) {
        return SkillUtils.hasSkillFully(entity, ResistanceSkills.PHYSICAL_ATTACK_RESISTANCE.get())
                || SkillUtils.hasSkillFully(entity, ResistanceSkills.PHYSICAL_ATTACK_NULLIFICATION.get());
    }

    private static boolean isMeleePhysicalDamage(DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_ARMOR) || source.is(DamageTypeTags.IS_PROJECTILE)
                || source.is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            return false;
        }
        return source.getDirectEntity() != null && source.getDirectEntity() == source.getEntity();
    }

    private static boolean isMagicDamage(LivingEntity victim, DamageSource source) {
        if (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC)
                || source.is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            return true;
        }
        ResistSkill magic = ResistanceSkills.MAGIC_RESISTANCE.get();
        if (cachedMagicInst == null) {
            cachedMagicInst = magic.createDefaultInstance();
        }
        return magic.isDamageResisted(victim, source, cachedMagicInst);
    }

    private static void syncModifier(
            LivingEntity entity,
            Holder<Attribute> attribute,
            ResourceLocation id,
            boolean active,
            double amount,
            AttributeModifier.Operation op
    ) {
        AttributeInstance inst = entity.getAttribute(attribute);
        if (inst == null) {
            return;
        }
        AttributeModifier existing = inst.getModifier(id);
        if (active) {
            if (existing == null || Double.compare(existing.amount(), amount) != 0 || existing.operation() != op) {
                if (existing != null) {
                    inst.removeModifier(id);
                }
                inst.addTransientModifier(new AttributeModifier(id, amount, op));
            }
        } else if (existing != null) {
            inst.removeModifier(id);
        }
    }
}
