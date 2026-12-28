package com.laman0.caliberforge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import com.laman0.caliberforge.item.GunItem;
import com.laman0.caliberforge.item.GunState;

/**
 * Smooth field-of-view zoom for scoped weapons. The value is read by the client mixin on
 * {@code AbstractClientPlayer#getFieldOfViewModifier}.
 */
public final class ZoomManager {
	private static final float SCOPE_FOV_MULTIPLIER = 0.55F;
	private static final float SMOOTHING = 0.35F;

	private static float currentMultiplier = 1.0F;
	private static float targetMultiplier = 1.0F;

	private ZoomManager() {
	}

	public static void update(Minecraft client, LocalPlayer player, GunItem gun, GunState state) {
		boolean aiming = client.options.keyUse.isDown() || player.isShiftKeyDown();
		boolean active = gun.hasScope() && !state.isReloading() && client.gui.screen() == null && aiming;
		targetMultiplier = active ? SCOPE_FOV_MULTIPLIER : 1.0F;
	}

	public static void setInactive() {
		targetMultiplier = 1.0F;
	}

	public static void tick() {
		currentMultiplier += (targetMultiplier - currentMultiplier) * SMOOTHING;

		if (Math.abs(targetMultiplier - currentMultiplier) < 0.002F) {
			currentMultiplier = targetMultiplier;
		}
	}

	public static float fovMultiplier() {
		return currentMultiplier;
	}

	public static void clear() {
		currentMultiplier = 1.0F;
		targetMultiplier = 1.0F;
	}
}
