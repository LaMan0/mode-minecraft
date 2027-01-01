package com.laman0.caliberforge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/**
 * Camera recoil of firearms. Every shot pushes the view up quickly (the kick) until the full
 * configured recoil of the gun is reached, then the view eases back down to where the player was
 * aiming before the shots (the recovery), the same way recoil behaves in modern shooters.
 *
 * <p>The rise is spread over a few client ticks so the camera climbs smoothly instead of jumping,
 * and the recovery only starts once the pending rise has been fully applied, so a single shot
 * still reaches the gun's full recoil. After that, a fixed fraction of the outstanding recoil is
 * given back to the pitch each tick: a single shot settles within about 1.5 s. Sustained fire
 * (SMG) keeps climbing up to {@link #MAX_CLIMB} degrees and settles about 1.5 s after the trigger
 * is released. The recovery never fights the player's own mouse movement: it only ever gives
 * back the exact number of degrees the recoil took away.</p>
 */
public final class RecoilManager {
	/** Fraction of the pending recoil applied to the camera each tick (fast rise). */
	private static final float KICK_RATE = 0.45F;
	/** Minimum kick per tick while recoil is pending, so the last fraction still lands. */
	private static final float MIN_KICK = 0.25F;
	/** Fraction of the outstanding recoil given back to the camera each tick (smooth descent). */
	private static final float RECOVERY_RATE = 0.18F;
	/** Highest camera climb (in degrees) that sustained fire can build up. */
	private static final float MAX_CLIMB = 8.0F;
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

		boolean hadPending = pendingRecoil > 0.0F;

		if (hadPending) {
			float kick = Math.min(pendingRecoil, Math.max(MIN_KICK, pendingRecoil * KICK_RATE));
			pendingRecoil -= kick;

			if (pendingRecoil < EPSILON) {
				pendingRecoil = 0.0F;
			}

			// Sustained fire stops climbing at MAX_CLIMB; the excess rise is absorbed.
			float allowed = Math.min(kick, Math.max(0.0F, MAX_CLIMB - recoilToRecover));
			float pitch = player.getXRot();
			float kicked = Mth.clamp(pitch - allowed, -90.0F, 90.0F);
			// Only the part the pitch clamp accepted becomes recoil owed back to the player.
			recoilToRecover += pitch - kicked;
			player.setXRot(kicked);
		}

		// Recovery starts on the tick after the rise is complete, so every shot reaches its full kick.
		if (!hadPending && recoilToRecover > 0.0F) {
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
