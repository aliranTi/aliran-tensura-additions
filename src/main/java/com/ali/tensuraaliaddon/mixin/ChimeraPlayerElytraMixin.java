package com.ali.tensuraaliaddon.mixin;

import com.ali.tensuraaliaddon.race.chimera.ChimeraRaceHandler;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Allows Spiritual Chimera players (Stages 2-3 with Winged Membrane active) to initiate
 * native Elytra flight regardless of chestplate armor.
 */
@Mixin(Player.class)
public abstract class ChimeraPlayerElytraMixin {
    @Inject(method = "tryToStartFallFlying", at = @At("HEAD"), cancellable = true)
    private void tensuraAliAddon$chimeraTryStartFallFlying(CallbackInfoReturnable<Boolean> cir) {
        Player self = (Player) (Object) this;
        if (!self.onGround()
                && !self.isFallFlying()
                && !self.isInWater()
                && !self.hasEffect(MobEffects.LEVITATION)
                && ChimeraRaceHandler.canUseChimeraElytraFlight(self)) {
            self.startFallFlying();
            cir.setReturnValue(true);
        }
    }
}
