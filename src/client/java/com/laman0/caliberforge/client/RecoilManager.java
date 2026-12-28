package com.laman0.caliberforge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/**
 * Applies the camera kick requested by the server after every shot. The recoil is spread over
 * several client ticks so the camera rises smoothly instead of jumping.
 */
public final class RecoilManager {
	private static float pendingRecoil = 0.0F;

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
			pendingRecoil = 0.0F;
			return;
		}

		if (pendingRecoil <= 0.01F) {
			pendingRecoil = 0.0F;
			return;
		}

		float kick = Math.min(pendingRecoil, Math.max(0.25F, pendingRecoil * 0.45F));
		pendingRecoil -= kick;
		player.setXRot(Mth.clamp(player.getXRot() - kick, -90.0F, 90.0F));
	}
}
