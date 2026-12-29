package com.ali.tensuraaliaddon.mixin;

import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sustains native Elytra flight in LivingEntity.updateFallFlying() for Spiritual Chimera
 * Stages 2-3 (Winged Membrane) without requiring a vanilla Elytra chestplate.
 */
@Mixin(LivingEntity.class)
public abstract class ChimeraLivingElytraMixin extends Entity {
    @Shadow
    protected int fallFlyTicks;

    protected ChimeraLivingElytraMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "updateFallFlying", at = @At("HEAD"), cancellable = true)
    private void tensuraAliAddon$chimeraUpdateFallFlying(CallbackInfo ci) {
        if (!this.getSharedFlag(7)) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (!ChimeraRaceHandler.canUseChimeraElytraFlight(self)) {
            return;
        }
        boolean keepFlying = !this.onGround()
                && !this.isPassenger()
                && !this.isInWater()
                && !self.hasEffect(MobEffects.LEVITATION);
        if (keepFlying && !this.level().isClientSide() && (this.fallFlyTicks + 1) % 20 == 0) {
            this.gameEvent(GameEvent.ELYTRA_GLIDE);
        }
        if (!this.level().isClientSide()) {
            this.setSharedFlag(7, keepFlying);
        }
        ci.cancel();
    }
}
