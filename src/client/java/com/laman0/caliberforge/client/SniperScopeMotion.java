package com.laman0.caliberforge.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/**
 * View-space motion that brings the sniper rifle's own modeled scope up to the eye.
 *
 * <p>The scope is part of the rifle's first-person 3D model: a boxy gunmetal eyepiece with a
 * square cyan lens plate, sitting on top of the rifle. In the full shouldered aim pose the centre
 * of that lens plate lies exactly on the view axis, {@value #AIM_LENS_DISTANCE} blocks in front of
 * the camera (measured from the calibrated aim pose of {@code SniperRifleItem}; both arms are
 * symmetric), with the plate parallel to the screen. The scope view then moves the rifle towards
 * the camera along the view axis and grows it around that lens centre, which looks exactly like
 * an eye moving right up to the eyepiece, but keeps the lens plane clear of the 0.05 block near
 * plane:
 *
 * <pre>p' = pLens + (0, 0, advanceZ) + scale * (p - pLens)</pre>
 *
 * <p>where {@code pLens} is the lens centre of the current shouldered (or rising) pose,
 * {@code advanceZ} goes from 0 to {@code AIM_LENS_DISTANCE - FINAL_LENS_DISTANCE} and
 * {@code scale} goes from 1 to the value that makes the square lens cover two thirds of the
 * screen height (half side {@link #LENS_FRACTION} of the smallest screen side) when the motion
 * completes. That final scale depends on the field of view the game uses for the first-person
 * hand (a fixed 70 degrees, adjusted only in water or lava) and on the window aspect, so it is
 * computed every frame; the scope then lands exactly on the HUD eyepiece drawn by
 * {@link SniperScopeOverlay}.
 */
public final class SniperScopeMotion {
	/**
	 * Half side of the square cyan lens plate in the scope view, as a fraction of the smallest
	 * screen side: the outer edge of the glass lip in {@code sniper_scope.png} and
	 * {@code LensHalfSize} in {@code sniper_scope.json}.
	 */
	public static final float LENS_FRACTION = 0.335F;
	/**
	 * Half side of the square cyan lens plate of the rifle model, in view blocks: 1.1 model units
	 * at 0.7 display scale (0.55 * 0.7 / 16).
	 */
	private static final float LENS_HALF_BLOCKS = 0.55F * 0.7F / 16.0F;
	/**
	 * View-space distance of the centre of the model's rear lens plate in the full shouldered aim
	 * pose. Derived from the aim pose of {@code SniperRifleItem}: model point (3.64, 11.9, 8.0)
	 * maps to (0, 0, -0.80425) in view space.
	 */
	private static final float AIM_LENS_DISTANCE = 0.80425F;
	/**
	 * View-space distance the lens centre stops at when the scope reaches the eye: 0.12 blocks,
	 * comfortably beyond the 0.05 block near plane so the huge lens is never clipped.
	 */
	private static final float FINAL_LENS_DISTANCE = 0.12F;
	/** Vertical field of view (degrees) the game uses for the first-person hand normally. */
	private static final float DEFAULT_HUD_FOV = 70.0F;
	/**
	 * The lens centre in first-person display space (after the item's first-person display
	 * transform, before the aim pose), for a right-handed player: model point (3.64, 11.9, 8.0)
	 * under the rifle's {@code firstperson_righthand} display transform. The left hand mirrors x.
	 */
	private static final float PIVOT_X = 0.01562339F;
	private static final float PIVOT_Y = 0.17474191F;
	private static final float PIVOT_Z = 0.20528317F;

	/**
	 * Motion for one frame: the rifle is scaled by {@code scale} around its lens centre and the
	 * lens centre moves {@code advanceZ} blocks towards the camera along the view axis.
	 */
	public record Pose(float scale, float advanceZ) {
	}

	private SniperScopeMotion() {
	}

	/**
	 * Eased 0..1 progress of the scope approach for the given scope amount: 0 when the scope
	 * starts leaving the shouldered pose, 1 when the lens reaches the eye at
	 * {@link ZoomManager#SCOPE_ALIGNED_AT}.
	 */
	public static float rise(float scopeAmount) {
		float t = Mth.clamp(scopeAmount / ZoomManager.SCOPE_ALIGNED_AT, 0.0F, 1.0F);
		return t * t * (3.0F - 2.0F * t);
	}

	/**
	 * Motion of the scope approach for the current scope amount.
	 */
	public static Pose pose(float scopeAmount) {
		float rise = rise(scopeAmount);
		float scale = 1.0F + (framing().finalScale() - 1.0F) * rise;
		float advanceZ = (AIM_LENS_DISTANCE - FINAL_LENS_DISTANCE) * rise;
		return new Pose(scale, advanceZ);
	}

	/**
	 * Applies the scale part of the motion around the model's lens centre. Call after the aim
	 * rotation has been applied to the pose stack.
	 */
	public static void scaleAroundLens(PoseStack poseStack, float scale, boolean leftArm) {
		if (scale == 1.0F) {
			return;
		}

		float pivotX = leftArm ? -PIVOT_X : PIVOT_X;
		poseStack.translate(pivotX, PIVOT_Y, PIVOT_Z);
		poseStack.scale(scale, scale, scale);
		poseStack.translate(-pivotX, -PIVOT_Y, -PIVOT_Z);
	}

	/**
	 * Half side of the model's square lens plate on screen while the scope is still coming up, as
	 * a fraction of the screen height. At the alignment point this equals
	 * {@link #LENS_FRACTION} times the smallest screen side divided by the height, which is the
	 * half side of the HUD eyepiece's square aperture.
	 */
	public static float lensHalfSizeOfHeight(float scopeAmount) {
		Framing framing = framing();
		float rise = rise(scopeAmount);
		float scale = 1.0F + (framing.finalScale() - 1.0F) * rise;
		float lensDistance = AIM_LENS_DISTANCE + (FINAL_LENS_DISTANCE - AIM_LENS_DISTANCE) * rise;
		return LENS_FRACTION * framing.minSideOfHeight() * (scale * FINAL_LENS_DISTANCE) / (framing.finalScale() * lensDistance);
	}

	/**
	 * Screen framing of the current frame: the final approach scale and the smallest window side
	 * divided by the window height (1 in landscape, the aspect ratio in portrait).
	 */
	private record Framing(float finalScale, float minSideOfHeight) {
	}

	/**
	 * Computes the framing for this frame. The final scale makes the square lens plate (half side
	 * {@link #LENS_HALF_BLOCKS}, placed {@link #FINAL_LENS_DISTANCE} blocks in front of the camera)
	 * subtend a half size of {@link #LENS_FRACTION} of the smallest screen side, under the vertical
	 * field of view the game uses for the first-person hand: a fixed 70 degrees, lowered by the
	 * game in water or lava.
	 */
	private static Framing framing() {
		Minecraft client = Minecraft.getInstance();
		float width = Math.max(1, client.getWindow().getWidth());
		float height = Math.max(1, client.getWindow().getHeight());
		float minSideOfHeight = Math.min(width, height) / height;
		float hudFov = client.gameRenderer.gameRenderState().levelRenderState.cameraRenderState.hudFov;

		if (!(hudFov > 1.0F)) {
			hudFov = DEFAULT_HUD_FOV;
		}

		float tanHalfHudFov = (float) Math.tan(Math.toRadians(hudFov) * 0.5);
		float finalScale = LENS_FRACTION * minSideOfHeight * 2.0F * tanHalfHudFov * FINAL_LENS_DISTANCE / LENS_HALF_BLOCKS;
		return new Framing(finalScale, minSideOfHeight);
	}
}
