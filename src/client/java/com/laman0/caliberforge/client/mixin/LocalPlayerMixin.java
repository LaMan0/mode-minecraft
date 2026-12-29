package com.laman0.caliberforge.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;

import com.laman0.caliberforge.item.GunItem;

/**
 * Right click is the aim input for firearms. {@code GunItem#use} returns SUCCESS to swallow the
 * click, which makes vanilla call {@code itemUsed} and dip the first-person hand out of view every
 * few ticks while the button is held. Skip that dip while a gun is held so the weapon stays steady
 * while aiming.
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	@Inject(method = "itemUsed", at = @At("HEAD"), cancellable = true)
	private void caliberforge$skipGunItemUsed(InteractionHand hand, CallbackInfo ci) {
		LocalPlayer self = (LocalPlayer) (Object) this;

		if (self.getItemInHand(hand).getItem() instanceof GunItem) {
			ci.cancel();
		}
	}
}
