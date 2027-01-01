package com.laman0.caliberforge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

import com.laman0.caliberforge.item.GunItem;
import com.laman0.caliberforge.item.GunState;

/**
 * Smooth aiming state shared by the zoom and the shouldered gun pose.
 *
 * <p>While the player aims (right click held), the field of view zooms by the gun's own factor
 * (light for all guns; the sniper rifle's strong magnification comes from the scope lens post
 * effect) and a 0..1 progress value eases from the hip to the shouldered pose. The zoom is read by the client mixin on
 * {@code AbstractClientPlayer#getFieldOfViewModifier}; the pose progress is read by the mixin on
 * the first-person hands and items renderer.</p>
 */
public final class ZoomManager {
	private static final float SMOOTHING = 0.35F;
	private static final float POSE_SMOOTHING = 0.45F;

	private static float currentMultiplier = 1.0F;
	private static float targetMultiplier = 1.0F;
	private static float currentAimProgress = 0.0F;
	private static float previousAimProgress = 0.0F;
	private static float targetAimProgress = 0.0F;

	private ZoomManager() {
	}

	/**
	 * True while the player aims the gun: right click held, no screen open and not reloading.
	 */
	public static boolean isAiming(Minecraft client, LocalPlayer player, GunState state) {
		return client.gui.screen() == null && !state.isReloading() && client.options.keyUse.isDown() && !player.isUsingItem();
	}

	public static void update(Minecraft client, LocalPlayer player, GunItem gun, GunState state) {
		boolean aiming = isAiming(client, player, state);
		targetMultiplier = aiming ? gun.aimFovMultiplier() : 1.0F;
		targetAimProgress = aiming ? 1.0F : 0.0F;
	}

	public static void setInactive() {
		targetMultiplier = 1.0F;
		targetAimProgress = 0.0F;
	}

	public static void tick() {
		previousAimProgress = currentAimProgress;
		currentAimProgress += (targetAimProgress - currentAimProgress) * POSE_SMOOTHING;

		if (Math.abs(targetAimProgress - currentAimProgress) < 0.002F) {
			currentAimProgress = targetAimProgress;
		}

		currentMultiplier += (targetMultiplier - currentMultiplier) * SMOOTHING;

		if (Math.abs(targetMultiplier - currentMultiplier) < 0.002F) {
			currentMultiplier = targetMultiplier;
		}
	}

	public static float fovMultiplier() {
		return currentMultiplier;
	}

	/**
	 * Eased 0..1 shouldered pose progress for the current frame: 0 is the hip pose, 1 the aim pose.
	 */
	public static float aimProgress(float partialTicks) {
		return Mth.clamp(Mth.lerp(partialTicks, previousAimProgress, currentAimProgress), 0.0F, 1.0F);
	}

	public static void clear() {
		currentMultiplier = 1.0F;
		targetMultiplier = 1.0F;
		currentAimProgress = 0.0F;
		previousAimProgress = 0.0F;
		targetAimProgress = 0.0F;
	}
}
