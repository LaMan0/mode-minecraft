package com.laman0.caliberforge.item;

/**
 * Rigid view-space transform that moves a first-person firearm from its hip position to the
 * shouldered aim pose: a translation in view blocks and a rotation quaternion (x, y, z, w).
 * The values are derived from the item's first-person display transform so the gun ends up near
 * the centre of the screen, its sights just below the crosshair, the barrel pointing forward
 * (with a slight yaw/pitch offset so the weapon stays readable).
 */
public record AimPose(
		float offsetX,
		float offsetY,
		float offsetZ,
		float rotationX,
		float rotationY,
		float rotationZ,
		float rotationW
) {
}
