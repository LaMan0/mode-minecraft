package com.laman0.caliberforge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

import com.laman0.caliberforge.item.GunItem;
import com.laman0.caliberforge.item.GunState;
import com.laman0.caliberforge.item.SniperRifleItem;

/**
 * Smooth aiming state shared by the zoom, the shouldered gun pose and the sniper scope view.
 *
 * <p>While the player aims (right click held), the field of view zooms by the gun's own factor
 * (light for all guns; the sniper rifle's strong magnification comes from the scope lens post
 * effect) and a 0..1 pose progress eases from the hip to the shouldered pose. The zoom is read by
 * the client mixin on {@code AbstractClientPlayer#getFieldOfViewModifier}; the pose progress is
 * read by the mixin on the first-person hands and items renderer.</p>
 *
 * <p>The sniper scope view has its own 0..1 progress, stepped linearly over twelve ticks (about
 * 0.6 s), so opening and closing the scope are symmetric. From 0 to {@link #SCOPE_ALIGNED_AT}
 * (nine ticks, about 0.45 s) the modeled scope rises towards the eye: it grows and moves from the
 * lower corner of the screen to its centre. At {@link #SCOPE_ALIGNED_AT} the scope fills the
 * view, the lens post effect takes over the screen centre and the first-person rifle is hidden;
 * a bright lens glint grows over the three ticks before and fades over the three ticks after that
 * moment, hiding the switch between the two views. Closing runs the same steps in reverse. This
 * progress is independent of the faster pose easing, so the scope lifts off and settles back on
 * its own timing.</p>
 */
public final class ZoomManager {
	private static final float SMOOTHING = 0.35F;
	private static final float POSE_SMOOTHING = 0.45F;
	/** Scope view progress gained or lost per tick: twelve ticks (0.6 s) for a full open or close. */
	private static final float SCOPE_STEP = 1.0F / 12.0F;
	/** Scope progress at which the scope is at the eye: the lens view takes over there. */
	public static final float SCOPE_ALIGNED_AT = 0.75F;

	private static float currentMultiplier = 1.0F;
	private static float targetMultiplier = 1.0F;
	private static float currentAimProgress = 0.0F;
	private static float previousAimProgress = 0.0F;
	private static float targetAimProgress = 0.0F;
	private static float currentScopeAmount = 0.0F;
	private static float previousScopeAmount = 0.0F;
	private static float targetScopeAmount = 0.0F;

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
		targetScopeAmount = aiming && gun instanceof SniperRifleItem ? 1.0F : 0.0F;
	}

	public static void setInactive() {
		targetMultiplier = 1.0F;
		targetAimProgress = 0.0F;
		targetScopeAmount = 0.0F;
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

		previousScopeAmount = currentScopeAmount;
		currentScopeAmount = advanceScope(currentScopeAmount, targetScopeAmount);
	}

	/**
	 * Steps the scope progress towards its target by one tick's worth, without overshooting.
	 */
	private static float advanceScope(float current, float target) {
		if (current < target) {
			return Math.min(target, current + SCOPE_STEP);
		}

		if (current > target) {
			return Math.max(target, current - SCOPE_STEP);
		}

		return current;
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

	/**
	 * Sniper scope view progress for the current frame: 0 is closed, 1 is fully open. Below
	 * {@link #SCOPE_ALIGNED_AT} the scope is still rising towards the eye; at
	 * {@link #SCOPE_ALIGNED_AT} it fills the view and the lens view takes over; above it the lens
	 * glint fades out.
	 */
	public static float scopeAmount(float partialTicks) {
		return Mth.clamp(Mth.lerp(partialTicks, previousScopeAmount, currentScopeAmount), 0.0F, 1.0F);
	}

	public static void clear() {
		currentMultiplier = 1.0F;
		targetMultiplier = 1.0F;
		currentAimProgress = 0.0F;
		previousAimProgress = 0.0F;
		targetAimProgress = 0.0F;
		currentScopeAmount = 0.0F;
		previousScopeAmount = 0.0F;
		targetScopeAmount = 0.0F;
	}
}
