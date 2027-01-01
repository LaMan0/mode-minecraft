package com.laman0.caliberforge.client.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.Identifier;

import com.laman0.caliberforge.client.SniperScopeOverlay;

/**
 * Requests the sniper scope post effect while the scope view is open.
 *
 * <p>{@code GameRenderer.update} rebuilds the list of post effects applied to the level frame
 * (after the world and the first-person hand are drawn, before the HUD). Adding the scope effect
 * there makes the game apply it every frame while the scope is open, and stop asking for it as
 * soon as the scope closes; the game then releases the effect's temporary render targets.</p>
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Shadow
	@Final
	private List<Identifier> requestedPostEffects;

	@Inject(method = "update", at = @At("TAIL"))
	private void caliberforge$requestScopePostEffect(DeltaTracker deltaTracker, CallbackInfo ci) {
		if (SniperScopeOverlay.shouldApplyPostEffect(deltaTracker)) {
			this.requestedPostEffects.add(SniperScopeOverlay.POST_EFFECT_ID);
		}
	}
}
