package com.laman0.caliberforge.item;

import net.minecraft.world.InteractionHand;

/**
 * Small bridge between the common {@link GunItem#use} method and the client-side input handler.
 * The server never calls the handler: all shots and reloads are validated server-side from
 * explicit payloads.
 */
public final class GunClientHooks {
	public interface UseHandler {
		void onUse(InteractionHand hand);
	}

	private static UseHandler useHandler = hand -> {
	};

	private GunClientHooks() {
	}

	public static void setUseHandler(UseHandler handler) {
		useHandler = handler;
	}

	public static void onClientUse(InteractionHand hand) {
		useHandler.onUse(hand);
	}
}
