package com.laman0.caliberforge.item;

/**
 * Side-safe link between the common guide book item and the client-only illustrated screen.
 *
 * <p>The common item code runs on both sides, so it cannot name a client screen class directly.
 * The client entrypoint installs the opener at startup; before that, and on a dedicated server
 * where it is never installed, {@link #open()} does nothing.</p>
 */
public final class GuideBookOpener {
	private static Runnable clientOpener = () -> {
	};

	private GuideBookOpener() {
	}

	/** Installs the client action that opens the illustrated guide screen. */
	public static void setClientOpener(Runnable opener) {
		clientOpener = opener;
	}

	/** Opens the guide screen on the client; does nothing when no opener is installed. */
	public static void open() {
		clientOpener.run();
	}
}
