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
 * Sniper scope view: while the player aims the sniper rifle (right click held), a circular scope
 * lens fades in over a black mask with a crosshair reticle, and the first-person rifle model is
 * hidden behind it. The reticle is centred exactly on the screen centre, where the bullets go.
 */
public final class SniperScopeOverlay implements HudElement {
	private static final Identifier TEXTURE = CaliberForge.id("textures/gui/sniper_scope.png");
	private static final int TEXTURE_SIZE = 512;
	/** Aim progress at which the scope lens starts to fade in. */
	public static final float FADE_START = 0.45F;
	/** Aim progress at which the first-person rifle is hidden behind the scope mask. */
	public static final float GUN_HIDE_PROGRESS = 0.75F;

	/**
	 * True when the sniper scope mask is opaque enough that the rifle model should be skipped.
	 */
	public static boolean hidesRifle(float aimProgress) {
		return aimProgress >= GUN_HIDE_PROGRESS;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (player == null || !client.options.getCameraType().isFirstPerson()) {
			return;
		}

		if (!(player.getMainHandItem().getItem() instanceof SniperRifleItem)) {
			return;
		}

		float progress = ZoomManager.aimProgress(deltaTracker.getGameTimeDeltaPartialTick(false));

		if (progress <= FADE_START) {
			return;
		}

		float fade = Mth.clamp((progress - FADE_START) / (1.0F - FADE_START), 0.0F, 1.0F);
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		int size = Math.min(width, height);
		int left = (width - size) / 2;
		int top = (height - size) / 2;
		int maskColor = ((int) (fade * 255.0F)) << 24;

		graphics.nextStratum();

		if (left > 0) {
			graphics.fill(0, 0, left, height, maskColor);
			graphics.fill(left + size, 0, width, height, maskColor);
		}

		if (top > 0) {
			graphics.fill(left, 0, left + size, top, maskColor);
			graphics.fill(left, top + size, left + size, height, maskColor);
		}

		int tint = ARGB.colorFromFloat(fade, 1.0F, 1.0F, 1.0F);
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left, top, 0.0F, 0.0F, size, size, TEXTURE_SIZE, TEXTURE_SIZE, tint);
		drawReticle(graphics, width / 2, height / 2, Math.round(size * 0.445F), maskColor, (maskColor & 0xFF000000) | 0x00EB2D28);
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
