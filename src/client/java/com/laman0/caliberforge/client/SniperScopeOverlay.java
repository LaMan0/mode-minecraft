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
 * Sniper scope view. While the player aims the sniper rifle (right click held), the screen first
 * darkens to black, the first-person rifle is hidden, and then the scope opens: a modeled eyepiece
 * (bezel rings, rubber eyecup, glass sheen and reticle) is drawn around a circular lens, while the
 * world stays visible around it, slightly zoomed, blurred and darkened.
 *
 * <p>The lens itself is a real see-through window: the HUD overlay texture has a transparent hole
 * where the eyepiece is, and a post effect ({@code assets/caliberforge/post_effect/sniper_scope.json}
 * and {@code shaders/post/sniper_scope.fsh}) magnifies the world inside that hole with barrel
 * distortion, chromatic aberration, a cool glass tint and an inner rim shadow. The reticle and its
 * red centre dot stay sharp in the overlay, exactly on the screen centre where the bullets go. The
 * reverse happens when the aim is released: the view closes to black before the rifle reappears.</p>
 *
 * <p>This class also owns the HUD hook that hides the vanilla crosshair while the scope replaces
 * it, and tells the renderer when the scope post effect must be applied to the world.</p>
 */
public final class SniperScopeOverlay implements HudElement {
	private static final Identifier TEXTURE = CaliberForge.id("textures/gui/sniper_scope.png");
	/** Post effect that magnifies, distorts and tints the lens and blurs the view around it. */
	public static final Identifier POST_EFFECT_ID = CaliberForge.id("sniper_scope");
	/** Aim progress at which the screen starts to darken towards the scope view. */
	public static final float FADE_START = 0.45F;
	/** Aim progress at which the screen is fully dark, the rifle is hidden and the scope opens. */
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
	 * the crosshair hiding, the first-person rifle hiding and the post effect so they cannot
	 * diverge.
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
	 * True while the scope overlay darkens the screen (aim progress past the start of the fade).
	 * While it is active the vanilla crosshair is hidden so only the scope reticle marks the aim
	 * point.
	 */
	private static boolean isActive(DeltaTracker deltaTracker) {
		return activeProgress(Minecraft.getInstance(), deltaTracker) > FADE_START;
	}

	/**
	 * True when the scope is fully open: the screen is dark enough for the scope view, the scope
	 * is equipped and shown (not when the HUD is hidden with F1).
	 */
	private static boolean isScopeView(float partialTicks) {
		return scopeEquipped(Minecraft.getInstance()) && ZoomManager.aimProgress(partialTicks) >= DARK_FULL;
	}

	/**
	 * True when the first-person sniper rifle model must be skipped during the frame with the
	 * given partial tick: the scope view has taken over the screen.
	 */
	public static boolean hidesRifle(float partialTicks) {
		return isScopeView(partialTicks);
	}

	/**
	 * True when the world must be drawn through the scope post effect this frame. Asked every
	 * frame by the game renderer while it collects the post effects to apply to the level.
	 */
	public static boolean shouldApplyPostEffect(DeltaTracker deltaTracker) {
		return isScopeView(deltaTracker.getGameTimeDeltaPartialTick(false));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		float progress = activeProgress(Minecraft.getInstance(), deltaTracker);

		if (progress <= FADE_START) {
			return;
		}

		// Black veil: rises from FADE_START to DARK_FULL, where the screen is completely black and
		// the rifle gets hidden, then recedes as the scope opens up to full aim progress. The veil
		// hides the switch to and from the scope post effect, which only runs from DARK_FULL.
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

		// The texture holds the modeled eyepiece (gasket, metal bezel, knurled rubber eyecup), the
		// glass sheen and the reticle. Its centre is transparent and the area outside the housing
		// is transparent too, so the post effect shows through the lens and the world stays
		// visible around the scope. Passing the blitted size as texture size (the same way the
		// vanilla spyglass overlay blits its mask) makes the UVs span the whole texture, so the
		// lens is drawn centred and exactly at its intended size.
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left, top, 0.0F, 0.0F, size, size, size, size);
	}
}
