package com.ali.tensuraaliaddon.client.geo;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.item.ChimericCarapaceItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib 4.7.5 GeoModel for the 3D Living Carapace armor set.
 * Animates anatomical child sub-bones (muscle -> bone plates -> horns/crests/claws)
 * for cascading equip manifestation, subtle living breathing idle, and smooth unequip retraction
 * without interfering with GeoArmorRenderer's parent limb rotations.
 */
public final class ChimericCarapaceArmorModel extends GeoModel<ChimericCarapaceItem> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "geo/armor/chimeric_carapace.geo.json"
    );
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "textures/armor/chimeric_carapace_geo.png"
    );
    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath(
            TensuraAliAddon.MOD_ID, "animations/armor/chimeric_carapace.animation.json"
    );

    private boolean retractPass = false;

    public void setRetractPass(boolean retractPass) {
        this.retractPass = retractPass;
    }

    @Override
    public ResourceLocation getModelResource(ChimericCarapaceItem animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ChimericCarapaceItem animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(ChimericCarapaceItem animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(
            ChimericCarapaceItem animatable,
            long instanceId,
            AnimationState<ChimericCarapaceItem> animationState
    ) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        Entity entity = animationState.getData(DataTickets.ENTITY);
        EquipmentSlot slot = animationState.getData(DataTickets.EQUIPMENT_SLOT);
        if (entity == null || slot == null) {
            resetAllSubBones();
            return;
        }

        double now = entity.level().getGameTime() + animationState.getPartialTick();
        CarapaceAnimClientState.LayerScales scales =
                CarapaceAnimClientState.computeCurrentScales(entity.getId(), slot, now, this.retractPass);

        switch (slot) {
            case HEAD -> {
                applyUniformScale("armorHead_crown", scales.plateScale());
                applyBoneScaleAndRot("armorHead_horns", scales.hornScale(), scales.hornFlareRad(), 0.0F, 0.0F);
            }
            case CHEST -> {
                applyUniformScale("armorBody_muscle", scales.muscleScale());
                applyUniformScale("armorBody_plates", scales.plateScale());
                applyUniformScale("armorBody_spine", scales.hornScale());

                applyUniformScale("armorRightArm_muscle", scales.muscleScale());
                applyUniformScale("armorRightArm_plates", scales.plateScale());
                applyBoneScaleAndRot("armorRightArm_crest", scales.hornScale(), 0.0F, 0.0F, scales.hornFlareRad());

                applyUniformScale("armorLeftArm_muscle", scales.muscleScale());
                applyUniformScale("armorLeftArm_plates", scales.plateScale());
                applyBoneScaleAndRot("armorLeftArm_crest", scales.hornScale(), 0.0F, 0.0F, -scales.hornFlareRad());
            }
            case LEGS -> {
                applyUniformScale("armorRightLeg_muscle", scales.muscleScale());
                applyBoneScaleAndRot("armorRightLeg_tassets", scales.plateScale(), 0.0F, 0.0F, -scales.hornFlareRad() * 0.65F);

                applyUniformScale("armorLeftLeg_muscle", scales.muscleScale());
                applyBoneScaleAndRot("armorLeftLeg_tassets", scales.plateScale(), 0.0F, 0.0F, scales.hornFlareRad() * 0.65F);
            }
            case FEET -> {
                applyUniformScale("armorRightBoot_muscle", scales.muscleScale());
                applyUniformScale("armorRightBoot_plates", scales.plateScale());
                applyUniformScale("armorRightBoot_claws", scales.hornScale());

                applyUniformScale("armorLeftBoot_muscle", scales.muscleScale());
                applyUniformScale("armorLeftBoot_plates", scales.plateScale());
                applyUniformScale("armorLeftBoot_claws", scales.hornScale());
            }
            default -> resetAllSubBones();
        }
    }

    private void applyUniformScale(String boneName, float s) {
        getBone(boneName).ifPresent(bone -> {
            bone.setHidden(s <= 0.01F);
            bone.updateScale(s, s, s);
            bone.updateRotation(0.0F, 0.0F, 0.0F);
        });
    }

    private void applyBoneScaleAndRot(String boneName, float s, float rx, float ry, float rz) {
        getBone(boneName).ifPresent(bone -> {
            bone.setHidden(s <= 0.01F);
            bone.updateScale(s, s, s);
            bone.updateRotation(rx, ry, rz);
        });
    }

    private void resetAllSubBones() {
        for (String name : new String[]{
                "armorHead_crown", "armorHead_horns",
                "armorBody_muscle", "armorBody_plates", "armorBody_spine",
                "armorRightArm_muscle", "armorRightArm_plates", "armorRightArm_crest",
                "armorLeftArm_muscle", "armorLeftArm_plates", "armorLeftArm_crest",
                "armorRightLeg_muscle", "armorRightLeg_tassets",
                "armorLeftLeg_muscle", "armorLeftLeg_tassets",
                "armorRightBoot_muscle", "armorRightBoot_plates", "armorRightBoot_claws",
                "armorLeftBoot_muscle", "armorLeftBoot_plates", "armorLeftBoot_claws"
        }) {
            getBone(name).ifPresent(bone -> {
                bone.setHidden(false);
                bone.updateScale(1.0F, 1.0F, 1.0F);
                bone.updateRotation(0.0F, 0.0F, 0.0F);
            });
        }
    }
}
