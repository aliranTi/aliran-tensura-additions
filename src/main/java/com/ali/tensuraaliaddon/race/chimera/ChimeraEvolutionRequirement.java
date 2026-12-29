package com.ali.tensuraaliaddon.race.chimera;

import com.ali.tensuraaliaddon.client.ChimeraGenomeClientState;
import com.ali.tensuraaliaddon.registry.ModAttachments;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.tensura.race.template.EvolutionRequirement;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Custom Tensura EvolutionRequirement rendered live on Tensura's EvolutionScreen
 * for Spiritual Chimera progression (absorbed traits, kills, specific traits, and available fusions).
 */
public class ChimeraEvolutionRequirement extends EvolutionRequirement {
    public enum Kind {
        TRAIT_COUNT,
        WEAPON_KILLS,
        SPECIFIC_TRAIT,
        AVAILABLE_FUSIONS
    }

    private final Kind kind;
    private final int requiredCount;
    private final ChimeraTrait requiredTrait;

    public static ChimeraEvolutionRequirement traitCount(int count) {
        return new ChimeraEvolutionRequirement(Kind.TRAIT_COUNT, Math.max(1, count), null);
    }

    public static ChimeraEvolutionRequirement weaponKills(int kills) {
        return new ChimeraEvolutionRequirement(Kind.WEAPON_KILLS, Math.max(1, kills), null);
    }

    public static ChimeraEvolutionRequirement specificTrait(ChimeraTrait trait) {
        return new ChimeraEvolutionRequirement(Kind.SPECIFIC_TRAIT, 1, trait);
    }

    public static ChimeraEvolutionRequirement availableFusions(int fusions) {
        return new ChimeraEvolutionRequirement(Kind.AVAILABLE_FUSIONS, Math.max(1, fusions), null);
    }

    private ChimeraEvolutionRequirement(Kind kind, int requiredCount, ChimeraTrait requiredTrait) {
        this.kind = kind;
        this.requiredCount = requiredCount;
        this.requiredTrait = requiredTrait;
    }

    @Override
    public float getProgress(ManasRaceInstance instance, LivingEntity entity) {
        int current = readCurrentValue(entity);
        return Math.min(1.0F, (float) current / (float) requiredCount);
    }

    @Override
    public Component getRequirementComponent(ManasRaceInstance instance, LivingEntity entity) {
        int current = readCurrentValue(entity);
        return switch (kind) {
            case TRAIT_COUNT -> Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_traits",
                    current, requiredCount
            );
            case WEAPON_KILLS -> Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_kills",
                    current, requiredCount
            );
            case SPECIFIC_TRAIT -> Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_specific_trait",
                    requiredTrait != null ? Component.translatable(requiredTrait.getNameKey()) : Component.literal("?"),
                    current >= 1 ? "✔" : "✘"
            );
            case AVAILABLE_FUSIONS -> Component.translatable(
                    "evolution.tensura_ali_addon.requirement.chimera_fusions",
                    current, requiredCount
            );
        };
    }

    private int readCurrentValue(LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return 0;
        }
        if (player.level().isClientSide()) {
            return switch (kind) {
                case TRAIT_COUNT -> ChimeraGenomeClientState.getUnlockedTraitCount();
                case WEAPON_KILLS -> ChimeraGenomeClientState.getWeaponKills();
                case SPECIFIC_TRAIT -> ChimeraGenomeClientState.isTraitUnlocked(requiredTrait) ? 1 : 0;
                case AVAILABLE_FUSIONS -> {
                    int count = 0;
                    for (ChimeraFusion fusion : ChimeraFusion.values()) {
                        if (ChimeraGenomeClientState.isTraitUnlocked(fusion.getFirst())
                                && ChimeraGenomeClientState.isTraitUnlocked(fusion.getSecond())) {
                            count++;
                        }
                    }
                    yield count;
                }
            };
        }
        ChimeraData data = player.getData(ModAttachments.CHIMERA_DATA);
        return switch (kind) {
            case TRAIT_COUNT -> data.getUnlockedTraitCount();
            case WEAPON_KILLS -> data.getWeaponKills();
            case SPECIFIC_TRAIT -> data.isTraitUnlocked(requiredTrait) ? 1 : 0;
            case AVAILABLE_FUSIONS -> ChimeraFusion.countAvailableFusions(data.getUnlockedTraitsView());
        };
    }
}
