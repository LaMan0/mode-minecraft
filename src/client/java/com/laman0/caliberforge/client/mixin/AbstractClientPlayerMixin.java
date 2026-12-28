package com.laman0.caliberforge.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.player.AbstractClientPlayer;

import com.laman0.caliberforge.client.ZoomManager;

/**
 * Applies the sniper scope zoom to the first-person field of view.
 */
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
	@Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
	private void caliberforge$applyScopeZoom(boolean firstPerson, float effectScale, CallbackInfoReturnable<Float> cir) {
		if (firstPerson) {
			cir.setReturnValue(cir.getReturnValueF() * ZoomManager.fovMultiplier());
		}
	}
}
