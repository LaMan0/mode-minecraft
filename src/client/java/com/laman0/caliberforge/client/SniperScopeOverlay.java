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
 * Sniper scope view.
 *
 * <p>While the player aims the sniper rifle (right click held), the rifle itself comes up to the
 * eye: its own modeled scope, the boxy gunmetal eyepiece with the square cyan lens that sits on
 * top of the rifle in first person, is brought towards the camera by {@link SniperScopeMotion}
 * while the rifle shoulders. The eyepiece grows from the small lens seen in the shouldered pose
 * until the square lens covers two thirds of the screen height and the dark bell around it almost
 * fills the view. At that point ({@link ZoomManager#SCOPE_ALIGNED_AT}) the first-person rifle is
 * hidden, the lens post effect ({@code assets/caliberforge/post_effect/sniper_scope.json} and
 * {@code shaders/post/sniper_scope.fsh}) takes over the screen centre, and this HUD element draws
 * the same eyepiece at the eye, derived from the rifle model:
 *
 * <ul>
 * <li>the bell's rear face as the square gunmetal frame, coloured from the model texture
 * (rows 4-5 of {@code sniper_rifle_model.png}) so it matches the 3D scope;</li>
 * <li>the rim of the square cyan lens plate of the model (rows 14-15) as a blue glass lip with a
 * lit edge, around the sight picture;</li>
 * <li>a square clear aperture, whose transparent centre lets the magnified, barrel-distorted and
 * colour-fringed square lens view show through;</li>
 * <li>a reticle that matches the scope: etched duplex crosshair, holdover and windage ticks and
 * an illuminated cyan centre dot in the lens's own cyan, exactly on the screen centre where the
 * rifle fires.</li>
 * </ul>
 *
 * <p>The world around the eyepiece stays visible, blurred and darkened by the post effect. A
 * bright lens glint grows over the last three ticks of the rise, peaks at alignment and fades
 * over the next three ticks, with a short pale screen glare, covering the switch between the
 * approaching 3D scope and the lens view on opening and closing. On release the same steps run in
 * reverse: the eyepiece pulls back from the eye, becomes the 3D scope of the rifle again, and the
 * rifle then lowers.
 *
 * <p>This class also owns the HUD hook that hides the vanilla crosshair while the scope replaces
 * it, and tells the renderer when the scope post effect must be applied to the world.</p>
 */
public final class SniperScopeOverlay implements HudElement {
	/**
	 * Eyepiece at the eye: square gunmetal bell frame, cyan glass lip and reticle, around a
	 * transparent square aperture (half side 0.324 of the texture width) whose border is covered
	 * by the glass lip. The scope post effect draws the magnified view in a square of half side
	 * {@link SniperScopeMotion#LENS_FRACTION} (0.335, the outer edge of the model's cyan lens
	 * plate), so the magnified square ends under the opaque lip and leaves no gap. Colours and
	 * proportions are taken from the scope of the rifle's 3D model ({@code sniper_rifle_in_hand.json}
	 * and {@code sniper_rifle_model.png}).
	 */
	private static final Identifier TEXTURE = CaliberForge.id("textures/gui/sniper_scope.png");
	private static final Identifier GLINT_TEXTURE = CaliberForge.id("textures/gui/sniper_scope_glint.png");
	/** Post effect that magnifies, distorts and tints the lens and blurs the view around it. */
	public static final Identifier POST_EFFECT_ID = CaliberForge.id("sniper_scope");

	/**
	 * Half width of the lens glint around the alignment point, in scope progress: it grows over
	 * the last three ticks of the rise, peaks exactly at alignment and fades over the next three
	 * ticks (and runs the same way backwards when the scope closes).
	 */
	private static final float GLINT_SPAN = 0.25F;
	/** Peak opacity of the short screen-wide glare that covers the switch to the lens view. */
	private static final float GLARE_ALPHA = 0.26F;

	/**
	 * Registers the scope overlay after the held item tooltip and hides the vanilla crosshair
	 * while the scope view is coming in, open or closing.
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
	 * Current scope view progress (0..1) for the HUD, or a negative value when the scope must not
	 * be drawn.
	 */
	private static float activeProgress(Minecraft client, DeltaTracker deltaTracker) {
		return scopeEquipped(client) ? ZoomManager.scopeAmount(deltaTracker.getGameTimeDeltaPartialTick(false)) : -1.0F;
	}

	/**
	 * True while the scope view is on screen (progress above zero): the rise, the open scope and
	 * the closing all hide the vanilla crosshair so only the scope reticle marks the aim point.
	 */
	private static boolean isActive(DeltaTracker deltaTracker) {
		return activeProgress(Minecraft.getInstance(), deltaTracker) > 0.0F;
	}

	/**
	 * True when the scope is at the eye: the screen is at or past the alignment point, the scope
	 * is equipped and shown (not when the HUD is hidden with F1).
	 */
	private static boolean isScopeView(float partialTicks) {
		return scopeEquipped(Minecraft.getInstance()) && ZoomManager.scopeAmount(partialTicks) >= ZoomManager.SCOPE_ALIGNED_AT;
	}

	/**
	 * True when the first-person sniper rifle model must be skipped during the frame with the
	 * given partial tick: the scope has reached the eye and the HUD eyepiece with the lens view
	 * takes over at exactly the same size and place.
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

		if (progress <= 0.0F) {
			return;
		}

		graphics.nextStratum();
		drawScopeView(graphics, progress);
	}

	/**
	 * Draws the HUD part of the scope view for the current progress. While the model's scope is
	 * still coming up to the eye the 3D rifle itself is the eyepiece, so only the lens glint and
	 * the screen glare are drawn. From alignment on, the eyepiece texture (derived from the rifle
	 * model) is drawn centred over the lens post effect, with the glint fading out.
	 */
	private static void drawScopeView(GuiGraphicsExtractor graphics, float progress) {
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		int size = Math.min(width, height);
		float aligned = ZoomManager.SCOPE_ALIGNED_AT;
		boolean atEye = progress >= aligned;

		// Lens glint: a symmetric flash centred on the alignment point, so the switch between the
		// approaching 3D scope and the lens view (and the reverse) happens under full glare.
		float glint = 0.0F;
		float glintDistance = Math.abs(progress - aligned) / GLINT_SPAN;

		if (glintDistance < 1.0F) {
			float remaining = 1.0F - glintDistance;
			glint = remaining * remaining;
		}

		if (atEye) {
			// The rifle's own eyepiece at the eye: its bell frame, cyan glass lip and reticle, with
			// a transparent square centre where the magnified lens post effect shows through. It
			// is the same size and place as the square lens of the 3D model on the last frame.
			// Blit coordinates are top-left based, so centre the square on the screen.
			graphics.blit(
					RenderPipelines.GUI_TEXTURED,
					TEXTURE,
					(width - size) / 2,
					(height - size) / 2,
					0.0F,
					0.0F,
					size,
					size,
					size,
					size
			);
		}

		if (glint > 0.002F) {
			// While the 3D scope is still coming up, size the glint to the lens of the model as it
			// appears on screen; at the eye it matches the square aperture of the eyepiece.
			float lensHalf = atEye
					? SniperScopeMotion.LENS_FRACTION * size
					: SniperScopeMotion.lensHalfSizeOfHeight(progress) * height;
			drawCentered(graphics, GLINT_TEXTURE, lensHalf, glint);

			// Short pale glare over the whole screen: it masks the instant where the 3D scope of
			// the rifle is replaced by the eyepiece and lens view, like light catching the glass.
			int alpha = alphaByte(glint * GLARE_ALPHA);
			graphics.fill(0, 0, width, height, (alpha << 24) | 0xEAF4FF);
		}
	}

	/**
	 * Draws a square texture centred on the screen, with the given half-side (in GUI pixels) and
	 * opacity. The texture's RGB is multiplied by white, only its alpha is scaled.
	 */
	private static void drawCentered(GuiGraphicsExtractor graphics, Identifier texture, float halfSide, float opacity) {
		int side = Math.max(1, Math.round(halfSide * 2.0F));
		int color = (alphaByte(opacity) << 24) | 0xFFFFFF;
		graphics.blit(
				RenderPipelines.GUI_TEXTURED,
				texture,
				(graphics.guiWidth() - side) / 2,
				(graphics.guiHeight() - side) / 2,
				0.0F,
				0.0F,
				side,
				side,
				side,
				side,
				side,
				side,
				color
		);
	}

	private static int alphaByte(float alpha) {
		return Mth.clamp((int) (alpha * 255.0F + 0.5F), 0, 255);
	}
}
