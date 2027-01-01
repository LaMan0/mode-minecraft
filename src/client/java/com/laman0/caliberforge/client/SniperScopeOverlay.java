package com.laman0.caliberforge.client;

import org.joml.Matrix3x2fStack;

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
 * Sniper scope view. While the player aims the sniper rifle (right click held), the modeled scope
 * lifts off from the lower corner of the screen and comes up to the eye: it grows and moves to
 * the centre over about 0.45 s while its lens is filled with dark reflective glass. When it
 * reaches the eye, the scope fills the view, the first-person rifle is hidden and the lens post
 * effect ({@code assets/caliberforge/post_effect/sniper_scope.json} and
 * {@code shaders/post/sniper_scope.fsh}) takes over the screen centre: the world inside the lens
 * is magnified with barrel distortion, chromatic aberration, a cool glass tint and an inner rim
 * shadow, while the world around the scope stays visible, blurred and darkened. A bright lens
 * glint and a short pale glare grow over the last three ticks of the rise, peak at that exact
 * moment and fade over the next three ticks, covering the switch between the plain view and the
 * lens effect on opening and on closing. On release the same steps run in reverse, so the scope
 * pulls away from the eye and settles back towards the rifle instead of fading through black.
 *
 * <p>The lens itself is a real see-through window: the HUD overlay texture has a transparent hole
 * where the eyepiece is. The transparent hole radius is 0.335 of the texture size, the same value
 * as {@code LensRadius} in the post effect config and the shader's lens circle, so both circles
 * coincide when the scope is at the eye. The reticle and its red centre dot stay sharp in the
 * overlay, exactly on the screen centre where the bullets go.</p>
 *
 * <p>This class also owns the HUD hook that hides the vanilla crosshair while the scope replaces
 * it, and tells the renderer when the scope post effect must be applied to the world.</p>
 */
public final class SniperScopeOverlay implements HudElement {
	private static final Identifier TEXTURE = CaliberForge.id("textures/gui/sniper_scope.png");
	private static final Identifier GLASS_TEXTURE = CaliberForge.id("textures/gui/sniper_scope_glass.png");
	private static final Identifier GLINT_TEXTURE = CaliberForge.id("textures/gui/sniper_scope_glint.png");
	/** Post effect that magnifies, distorts and tints the lens and blurs the view around it. */
	public static final Identifier POST_EFFECT_ID = CaliberForge.id("sniper_scope");

	/**
	 * Radius of the transparent lens hole as a fraction of the texture side. Must stay equal to
	 * {@code LensRadius} in the post effect config and the lens circle in the shader.
	 */
	private static final float LENS_FRACTION = 0.335F;
	/** Scope size at the start of the rise, as a fraction of its final (aligned) size. */
	private static final float APPROACH_SCALE = 0.40F;
	/** Start offset of the scope centre from the screen centre, as a fraction of the scope square. */
	private static final float APPROACH_OFFSET_X = 0.19F;
	private static final float APPROACH_OFFSET_Y = 0.25F;
	/** Tilt of the scope at the start of the rise, in radians. */
	private static final float APPROACH_TILT = -0.22F;
	/**
	 * Scope progress over which the whole eyepiece fades in from nothing at the start of the rise
	 * (and fades out over the same span at the end of the close), so it never pops in or out.
	 */
	private static final float APPEAR_RAMP = 0.20F;
	/** Opacity of the dark glass inside the lens while the scope rises (start, then aligned). */
	private static final float GLASS_ALPHA_LOW = 0.55F;
	private static final float GLASS_ALPHA_HIGH = 0.92F;
	/**
	 * Half width of the lens glint around the alignment point, in scope progress: it grows over the
	 * last three ticks of the rise, peaks exactly at alignment and fades over the next three ticks
	 * (and runs the same way backwards when the scope closes).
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
	 * given partial tick: the scope has reached the eye and taken over the screen.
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
	 * Draws the whole scope view for the current progress: the rising or settled eyepiece, the dark
	 * glass inside its lens while it comes to the eye, the lens glint and the short screen glare at
	 * the alignment moment.
	 */
	private static void drawScopeView(GuiGraphicsExtractor graphics, float progress) {
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		int size = Math.min(width, height);
		float aligned = ZoomManager.SCOPE_ALIGNED_AT;

		// Rise curve: 0 when the scope starts lifting from the corner, 1 when it is at the eye.
		float rise = Mth.clamp(progress / aligned, 0.0F, 1.0F);
		float ease = rise * rise * (3.0F - 2.0F * rise);
		float scale = Mth.lerp(ease, APPROACH_SCALE, 1.0F);
		float offsetX = (1.0F - ease) * APPROACH_OFFSET_X * size;
		float offsetY = (1.0F - ease) * APPROACH_OFFSET_Y * size;
		float tilt = (1.0F - ease) * APPROACH_TILT;

		// Fade the eyepiece in from nothing over the first part of the rise so it does not pop
		// into view in the corner (and the same fade plays backwards at the very end).
		float appear = Mth.clamp(progress / APPEAR_RAMP, 0.0F, 1.0F);
		appear = appear * appear * (3.0F - 2.0F * appear);

		// Lens glint: a symmetric flash centred on the alignment point, so the switch between the
		// rising glass view and the magnified lens view (and the reverse) happens under full glare.
		float glint = 0.0F;
		float glintDistance = Math.abs(progress - aligned) / GLINT_SPAN;

		if (glintDistance < 1.0F) {
			float remaining = 1.0F - glintDistance;
			glint = remaining * remaining;
		}

		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(width * 0.5F + offsetX, height * 0.5F + offsetY);
		pose.rotate(tilt);
		pose.scale(scale, scale);

		int half = size / 2;
		float lensRadius = size * LENS_FRACTION;

		if (progress < aligned) {
			// Dark reflective glass inside the lens while the scope comes up to the eye.
			float glass = Mth.lerp(rise, GLASS_ALPHA_LOW, GLASS_ALPHA_HIGH) * appear;
			drawCentered(graphics, GLASS_TEXTURE, lensRadius, glass);
		}

		// The modeled eyepiece: gasket, metal bezel, knurled rubber eyecup, glass sheen and
		// reticle. Its centre is a transparent hole, and the area outside the housing is
		// transparent too, so the glass (or the post effect lens) shows through and the world
		// stays visible around the scope. Passing the blitted size as texture size makes the UVs
		// span the whole texture, so the lens stays centred and exactly at its intended size.
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, -half, -half, 0.0F, 0.0F, size, size, size, size, size, size,
				(alphaByte(appear) << 24) | 0xFFFFFF);

		if (glint > 0.002F) {
			drawCentered(graphics, GLINT_TEXTURE, lensRadius, glint * appear);
		}

		pose.popMatrix();

		if (glint > 0.002F) {
			// Short pale glare over the whole screen: it masks the instant where the world view
			// switches to the magnified, blurred lens view, like light catching the glass.
			int alpha = alphaByte(glint * GLARE_ALPHA * appear);
			graphics.fill(0, 0, width, height, (alpha << 24) | 0xEAF4FF);
		}
	}

	/**
	 * Draws a square texture centred on the current drawing origin, with the given half-side (in
	 * unscaled texture units) and opacity. The texture's RGB is multiplied by white, only its
	 * alpha is scaled.
	 */
	private static void drawCentered(GuiGraphicsExtractor graphics, Identifier texture, float halfSide, float opacity) {
		int side = Math.max(1, Math.round(halfSide * 2.0F));
		int offset = side / 2;
		int color = (alphaByte(opacity) << 24) | 0xFFFFFF;
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, -offset, -offset, 0.0F, 0.0F, side, side, side, side, side, side, color);
	}

	private static int alphaByte(float alpha) {
		return Mth.clamp((int) (alpha * 255.0F + 0.5F), 0, 255);
	}
}
