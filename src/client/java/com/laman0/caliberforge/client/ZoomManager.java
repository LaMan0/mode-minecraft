package com.laman0.caliberforge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import com.laman0.caliberforge.item.GunItem;
import com.laman0.caliberforge.item.GunState;

/**
 * Smooth field-of-view zoom while aiming (right click held). Every gun has its own zoom factor:
 * light for pistols, SMG and shotgun, strong for the scoped sniper rifle. The value is read by
 * the client mixin on {@code AbstractClientPlayer#getFieldOfViewModifier}.
 */
public final class ZoomManager {
	private static final float SMOOTHING = 0.35F;

	private static float currentMultiplier = 1.0F;
	private static float targetMultiplier = 1.0F;

	private ZoomManager() {
	}

	/**
	 * True while the player aims the gun: right click held, no screen open and not reloading.
	 */
	public static boolean isAiming(Minecraft client, LocalPlayer player, GunState state) {
		return client.gui.screen() == null && !state.isReloading() && client.options.keyUse.isDown() && !player.isUsingItem();
	}

	public static void update(Minecraft client, LocalPlayer player, GunItem gun, GunState state) {
		targetMultiplier = isAiming(client, player, state) ? gun.aimFovMultiplier() : 1.0F;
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
