package com.laman0.caliberforge.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.item.SniperRifleItem;

/**
 * Sniper scope view: while the player aims the sniper rifle (right click held), the screen darkens
 * to black, the first-person rifle is hidden, then a circular scope lens opens over a black mask
 * with a crosshair reticle. The reticle is centred exactly on the screen centre, where the bullets
 * go. The reverse happens when the aim is released: the lens closes to black before the rifle
 * reappears.
 */
public final class SniperScopeOverlay implements HudElement {
	private static final Identifier TEXTURE = CaliberForge.id("textures/gui/sniper_scope.png");
	private static final int TEXTURE_SIZE = 512;
	/** Aim progress at which the screen starts to darken towards the scope view. */
	public static final float FADE_START = 0.45F;
	/** Aim progress at which the screen is fully dark and the rifle is hidden behind the scope. */
	public static final float DARK_FULL = 0.72F;

	/**
	 * True when the screen is dark enough (or the scope mask opaque enough) that the first-person
	 * rifle model should be skipped. Mirrors {@link #extractRenderState}: when the HUD is hidden
	 * (F1) there is no scope drawn, so the rifle stays visible.
	 */
	public static boolean hidesRifle(float aimProgress) {
		return aimProgress >= DARK_FULL && !Minecraft.getInstance().gui.hud.isHidden();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (player == null || client.gui.hud.isHidden() || !client.options.getCameraType().isFirstPerson()) {
			return;
		}

		if (!(player.getMainHandItem().getItem() instanceof SniperRifleItem)) {
			return;
		}

		float progress = ZoomManager.aimProgress(deltaTracker.getGameTimeDeltaPartialTick(false));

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
		int black = 0xFF000000;

		if (left > 0) {
			graphics.fill(0, 0, left, height, black);
			graphics.fill(left + size, 0, width, height, black);
		}

		if (top > 0) {
			graphics.fill(left, 0, left + size, top, black);
			graphics.fill(left, top + size, left + size, height, black);
		}

		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left, top, 0.0F, 0.0F, size, size, TEXTURE_SIZE, TEXTURE_SIZE, ARGB.color(255, 255, 255, 255));
		drawReticle(graphics, width / 2, height / 2, Math.round(size * 0.445F), black, 0xFFEB2D28);
	}

	private static void drawReticle(GuiGraphicsExtractor graphics, int cx, int cy, int radius, int color, int dotColor) {
		int gap = Math.max(3, radius / 22);
		int thinReach = Math.round(radius * 0.88F);
		int postStart = Math.round(radius * 0.55F);

		// Thin cross around the centre with a small opening for the dot.
		graphics.fill(cx - thinReach, cy - 1, cx - gap, cy, color);
		graphics.fill(cx + gap + 1, cy - 1, cx + thinReach + 1, cy, color);
		graphics.fill(cx - 1, cy - thinReach, cx, cy - gap, color);
		graphics.fill(cx - 1, cy + gap + 1, cx, cy + thinReach + 1, color);
		// Thick duplex posts on the three outer branches.
		graphics.fill(cx - radius + 4, cy - 2, cx - postStart, cy + 1, color);
		graphics.fill(cx + postStart, cy - 2, cx + radius - 4, cy + 1, color);
		graphics.fill(cx - 2, cy + postStart, cx + 1, cy + radius - 6, color);
		// Holdover ticks below the centre.
		for (int i = 1; i <= 3; i++) {
			int y = cy + Math.round(radius * 0.12F * i);
			graphics.fill(cx - 3, y, cx + 4, y + 1, color);
		}
		// Red centre dot on the exact screen centre.
		graphics.fill(cx - 1, cy - 1, cx + 1, cy + 1, dotColor);
	}
}
