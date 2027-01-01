package com.laman0.caliberforge.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.player.AbstractClientPlayer;

import com.laman0.caliberforge.client.ZoomManager;

/**
 * Applies the aim zoom (right click held) to the first-person field of view. Every firearm has
 * its own zoom factor; for the sniper rifle this is only a light zoom because the scope lens
 * post effect magnifies the sight picture itself.
 */
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
	@Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
	private void caliberforge$applyAimZoom(boolean firstPerson, float effectScale, CallbackInfoReturnable<Float> cir) {
		if (firstPerson) {
			cir.setReturnValue(cir.getReturnValueF() * ZoomManager.fovMultiplier());
		}
	}
}
