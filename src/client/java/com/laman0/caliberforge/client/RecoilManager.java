package com.laman0.caliberforge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/**
 * Camera recoil of firearms. Every shot pushes the view up quickly (the kick), then the view
 * eases back down to where the player was aiming before the shot (the recovery), the same way
 * recoil behaves in modern shooters.
 *
 * <p>The rise is spread over a few client ticks so the camera climbs smoothly instead of
 * jumping, and it keeps climbing while the trigger is held (SMG bursts). Each tick, a fixed
 * fraction of the recoil still owed to the player is given back to the pitch, so a single shot
 * settles within about a second and a sustained burst settles about one and a half seconds after
 * the trigger is released. The recovery never fights the player's own mouse movement: it only
 * ever gives back the exact number of degrees the recoil took away.</p>
 */
public final class RecoilManager {
	/** Fraction of the pending recoil applied to the camera each tick (fast rise). */
	private static final float KICK_RATE = 0.45F;
	/** Minimum kick per tick while recoil is pending, so the last fraction still lands. */
	private static final float MIN_KICK = 0.25F;
	/** Fraction of the outstanding recoil given back to the camera each tick (smooth descent). */
	private static final float RECOVERY_RATE = 0.16F;
	/** Recoil below this value (in degrees) is considered settled. */
	private static final float EPSILON = 0.01F;

	/** Degrees that still have to push the view up. */
	private static float pendingRecoil = 0.0F;
	/** Degrees pushed up by the mod that still have to come back down. */
	private static float recoilToRecover = 0.0F;
	/** Player the state belongs to, so leaving or changing a world clears it. */
	private static LocalPlayer trackedPlayer;

	private RecoilManager() {
	}

	public static void addRecoil(float degrees) {
		if (degrees > 0.0F) {
			pendingRecoil += degrees;
		}
	}

	public static void tick(Minecraft client) {
		LocalPlayer player = client.player;

		if (player == null) {
			reset();
			return;
		}

		if (player != trackedPlayer) {
			trackedPlayer = player;
			pendingRecoil = 0.0F;
			recoilToRecover = 0.0F;
		}

		if (pendingRecoil > 0.0F) {
			float kick = Math.min(pendingRecoil, Math.max(MIN_KICK, pendingRecoil * KICK_RATE));
			pendingRecoil -= kick;

			if (pendingRecoil < EPSILON) {
				pendingRecoil = 0.0F;
			}

			float pitch = player.getXRot();
			float kicked = Mth.clamp(pitch - kick, -90.0F, 90.0F);
			// Only the part the pitch clamp accepted becomes recoil owed back to the player.
			recoilToRecover += pitch - kicked;
			player.setXRot(kicked);
		}

		if (recoilToRecover > 0.0F) {
			float recovery = recoilToRecover * RECOVERY_RATE;

			if (recovery < EPSILON) {
				recovery = recoilToRecover;
			}

			recoilToRecover -= recovery;
			player.setXRot(Mth.clamp(player.getXRot() + recovery, -90.0F, 90.0F));

			if (recoilToRecover < EPSILON) {
				recoilToRecover = 0.0F;
			}
		}
	}

	/** Clears the recoil state, for example when the player leaves the world. */
	public static void reset() {
		pendingRecoil = 0.0F;
		recoilToRecover = 0.0F;
		trackedPlayer = null;
	}
}
