package com.laman0.caliberforge.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.item.SniperRifleItem;

/**
 * Sniper scope view: while the player aims the sniper rifle (right click held), the screen darkens
 * to black, the first-person rifle is hidden, then a circular scope lens opens over a black mask.
 * The circular mask, the crosshair reticle and its red centre dot are baked into a single texture
 * that is mapped onto a square centred on the screen, so the lens and the red dot sit exactly on
 * the screen centre, where the bullets go. The reverse happens when the aim is released: the lens
 * closes to black before the rifle reappears.
 *
 * <p>This class also owns the two HUD hooks tied to the scope: the overlay element itself and
 * hiding the vanilla crosshair while the scope reticle replaces it.</p>
 */
public final class SniperScopeOverlay implements HudElement {
	private static final Identifier TEXTURE = CaliberForge.id("textures/gui/sniper_scope.png");
	private static final int BLACK = 0xFF000000;
	/** Aim progress at which the screen starts to darken towards the scope view. */
	public static final float FADE_START = 0.45F;
	/** Aim progress at which the screen is fully dark and the rifle is hidden behind the scope. */
	public static final float DARK_FULL = 0.72F;

	/**
	 * Registers the scope overlay after the held item tooltip and hides the vanilla crosshair
	 * while the scope is on screen.
	 */
	public static void register() {
		HudElementRegistry.attachElementAfter(VanillaHudElements.HELD_ITEM_TOOLTIP, CaliberForge.id("sniper_scope"), new SniperScopeOverlay());
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (graphics, deltaTracker) -> {
			if (!isActive(deltaTracker)) {
				original.extractRenderState(graphics, deltaTracker);
			}
		});
	}

	/**
	 * Single eligibility check of the scope view: a player is in game, the HUD is not hidden (F1),
	 * the camera is in first person and the main hand holds the sniper rifle. Used by the overlay,
	 * the crosshair hiding and the first-person rifle hiding so they cannot diverge.
	 */
	private static boolean scopeEquipped(Minecraft client) {
		LocalPlayer player = client.player;
		return player != null
				&& !client.gui.hud.isHidden()
				&& client.options.getCameraType().isFirstPerson()
				&& player.getMainHandItem().getItem() instanceof SniperRifleItem;
	}

	/**
	 * Current aim progress of the scope view, or a negative value when the scope must not be
	 * drawn.
	 */
	private static float activeProgress(Minecraft client, DeltaTracker deltaTracker) {
		return scopeEquipped(client) ? ZoomManager.aimProgress(deltaTracker.getGameTimeDeltaPartialTick(false)) : -1.0F;
	}

	/**
	 * True while the scope overlay is on screen (aim progress past the start of the fade). While
	 * it is active the vanilla crosshair is hidden so only the scope reticle marks the aim point.
	 */
	private static boolean isActive(DeltaTracker deltaTracker) {
		return activeProgress(Minecraft.getInstance(), deltaTracker) > FADE_START;
	}

	/**
	 * True when the first-person sniper rifle model should be skipped during the frame with the
	 * given partial tick: the screen is dark enough for the scope view and the scope is actually
	 * shown (not when the HUD is hidden with F1).
	 */
	public static boolean hidesRifle(float partialTicks) {
		Minecraft client = Minecraft.getInstance();
		return scopeEquipped(client) && ZoomManager.aimProgress(partialTicks) >= DARK_FULL;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		float progress = activeProgress(Minecraft.getInstance(), deltaTracker);

		if (progress <= FADE_START) {
			return;
		}

		// Black veil: rises from FADE_START to DARK_FULL, where the screen is completely black and
		// the rifle gets hidden, then recedes as the scope lens opens up to full aim progress.
		float veil;

		if (progress < DARK_FULL) {
			veil = (progress - FADE_START) / (DARK_FULL - FADE_START);
		} else {
			veil = 1.0F - (progress - DARK_FULL) / (1.0F - DARK_FULL);
		}

		graphics.nextStratum();

		if (progress >= DARK_FULL) {
			drawScope(graphics);
		}

		veil = Mth.clamp(veil, 0.0F, 1.0F);

		if (veil > 0.002F) {
			graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), ((int) (veil * 255.0F)) << 24);
		}
	}

	private static void drawScope(GuiGraphicsExtractor graphics) {
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		int size = Math.min(width, height);
		int left = (width - size) / 2;
		int top = (height - size) / 2;

		if (left > 0) {
			graphics.fill(0, 0, left, height, BLACK);
			graphics.fill(left + size, 0, width, height, BLACK);
		}

		if (top > 0) {
			graphics.fill(left, 0, left + size, top, BLACK);
			graphics.fill(left, top + size, left + size, height, BLACK);
		}

		// The lens mask, reticle and red dot are baked into the texture. Passing the blitted size
		// as texture size (the same way the vanilla spyglass overlay blits its mask) makes the UVs
		// span the whole texture, so the lens is drawn centred and exactly at its intended size.
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left, top, 0.0F, 0.0F, size, size, size, size);
	}
}
