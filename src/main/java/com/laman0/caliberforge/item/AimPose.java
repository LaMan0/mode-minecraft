package com.laman0.caliberforge.item;

/**
 * Rigid view-space transform that moves a first-person firearm from its hip position to the
 * shouldered aim pose: a translation in view blocks and a rotation quaternion (x, y, z, w).
 * The values are derived from the item's first-person display transform so the gun stays level
 * (barrel parallel to the view axis) and its sight line lies on the view axis: the sight sits
 * exactly at the centre of the screen, on the crosshair.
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
