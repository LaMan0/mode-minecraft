package com.laman0.caliberforge.client;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.entity.AbstractBulletEntity;

/**
 * Client renderer of every Caliber &amp; Forge bullet: a bright glowing tracer with bloom instead
 * of the thrown item sprite.
 *
 * <p>The bullet is drawn as camera-facing additive geometry: a soft round bloom halo around the
 * head (three stacked radial layers: wide faint scatter, main glow and hot core) and a glowing
 * streak trailing behind the bullet along its screen-projected direction of travel. The streak
 * uses a texture that is bright at the head and fades out towards the tail with soft edges, and
 * its length shortens when the bullet flies straight away from or towards the camera. Each gun
 * has its own tracer length, width, core colour and glow colour (warm amber for the pistol, SMG
 * and shotgun, cold blue-white for the sniper rifle). Colours come from the entity so they stay
 * in sync with the gun that fired the bullet.</p>
 *
 * <p>Both textures are premultiplied: their RGB channels already hold the shape and brightness of
 * the glow, and their alpha is 1. The additive pipeline ({@code ONE, ONE}) ignores source alpha
 * for the colour, so each layer's strength is applied by scaling its vertex colour and the
 * vertex alpha stays at 1. That way the falloff is identical in the normal translucent pass and
 * in the optional improved-transparency (OIT) pass.</p>
 */
public final class BulletEntityRenderer<T extends AbstractBulletEntity> extends EntityRenderer<T, BulletEntityRenderer.BulletRenderState> {
	private static final Identifier GLOW_TEXTURE = CaliberForge.id("textures/entity/bullet_glow.png");
	private static final Identifier TRACER_TEXTURE = CaliberForge.id("textures/entity/bullet_tracer.png");

	/** Scratch objects reused every frame to avoid allocating while bullets are in flight. */
	private static final Vector3f VIEW_DIRECTION = new Vector3f();
	private static final Quaternionf INVERSE_CAMERA = new Quaternionf();

	/**
	 * Render types are built on first use, once the renderer is running and the textures can be
	 * bound. Both use the additive, emissive entity pipeline so the tracer lights up the scene
	 * regardless of the light level where it flies.
	 */
	private static final class RenderTypesHolder {
		static final RenderType GLOW = RenderTypes.energySwirl(GLOW_TEXTURE, 0.0F, 0.0F);
		static final RenderType TRACER = RenderTypes.energySwirl(TRACER_TEXTURE, 0.0F, 0.0F);
	}

	public BulletEntityRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public BulletRenderState createRenderState() {
		return new BulletRenderState();
	}

	@Override
	public void extractRenderState(T entity, BulletRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		AbstractBulletEntity.TracerStyle tracer = entity.tracerStyle();
		state.length = tracer.length();
		state.halfWidth = tracer.halfWidth();
		state.coreColor = tracer.coreColor();
		state.glowColor = tracer.glowColor();

		Vec3 velocity = entity.getDeltaMovement();

		if (velocity.lengthSqr() < 1.0E-4) {
			velocity = entity.getLookAngle();
		}

		state.dirX = (float) velocity.x;
		state.dirY = (float) velocity.y;
		state.dirZ = (float) velocity.z;
	}

	@Override
	protected boolean affectedByCulling(T entity) {
		return false;
	}

	@Override
	public void submit(BulletRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.rotate(camera.orientation);

		// Express the velocity in the camera-facing billboard plane of the pose stack.
		camera.orientation.conjugate(INVERSE_CAMERA);
		INVERSE_CAMERA.transform(state.dirX, state.dirY, state.dirZ, VIEW_DIRECTION);

		float planarSpeed = (float) Math.sqrt(VIEW_DIRECTION.x * VIEW_DIRECTION.x + VIEW_DIRECTION.y * VIEW_DIRECTION.y);
		float projected = Math.min(1.0F, planarSpeed);

		if (planarSpeed > 1.0E-3F) {
			// Local +Y points along the screen-projected travel direction, so the streak trails
			// behind the bullet (towards -Y).
			poseStack.rotate(Axis.ZP, (float) Math.atan2(VIEW_DIRECTION.y, VIEW_DIRECTION.x) - (float) (Math.PI / 2.0));
		}

		float length = state.length * Math.max(0.25F, projected);
		float halfWidth = state.halfWidth;
		float halo = 0.20F + halfWidth * 7.0F;

		submitNodeCollector.submitCustomGeometry(poseStack, RenderTypesHolder.TRACER, (pose, buffer) -> {
			drawStreak(pose, buffer, length, halfWidth * 2.4F, state.glowColor, 0.67F);
			drawStreak(pose, buffer, length, halfWidth, state.coreColor, 1.0F);
		});

		submitNodeCollector.submitCustomGeometry(poseStack, RenderTypesHolder.GLOW, (pose, buffer) -> {
			drawHalo(pose, buffer, halo * 1.7F, state.glowColor, 0.27F);
			drawHalo(pose, buffer, halo, state.glowColor, 0.67F);
			drawHalo(pose, buffer, halo * 0.55F, state.coreColor, 1.0F);
		});

		poseStack.popPose();
	}

	/**
	 * Soft additive halo centred on the bullet head: one camera-facing quad mapped over the whole
	 * radial glow texture.
	 */
	private static void drawHalo(PoseStack.Pose pose, VertexConsumer buffer, float halfSize, int rgb, float strength) {
		vertex(buffer, pose, -halfSize, -halfSize, 0.0F, 0.0F, rgb, strength);
		vertex(buffer, pose, halfSize, -halfSize, 1.0F, 0.0F, rgb, strength);
		vertex(buffer, pose, halfSize, halfSize, 1.0F, 1.0F, rgb, strength);
		vertex(buffer, pose, -halfSize, halfSize, 0.0F, 1.0F, rgb, strength);
	}

	/**
	 * Glowing streak from the tail (at {@code -length} on local Y, fade-out end of the tracer
	 * texture) to the bullet head at the origin (bright end of the texture).
	 */
	private static void drawStreak(PoseStack.Pose pose, VertexConsumer buffer, float length, float halfWidth, int rgb, float strength) {
		float head = 0.03F;

		vertex(buffer, pose, -halfWidth, -length, 0.0F, 0.0F, rgb, strength);
		vertex(buffer, pose, halfWidth, -length, 0.0F, 1.0F, rgb, strength);
		vertex(buffer, pose, halfWidth, head, 1.0F, 1.0F, rgb, strength);
		vertex(buffer, pose, -halfWidth, head, 1.0F, 0.0F, rgb, strength);
	}

	private static void vertex(
			VertexConsumer buffer,
			PoseStack.Pose pose,
			float x,
			float y,
			float u,
			float v,
			int rgb,
			float strength
	) {
		int r = Math.round(((rgb >> 16) & 0xFF) * strength);
		int g = Math.round(((rgb >> 8) & 0xFF) * strength);
		int b = Math.round((rgb & 0xFF) * strength);

		buffer.addVertex(pose, x, y, 0.0F)
				.setColor(r, g, b, 255)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(LightCoordsUtil.FULL_BRIGHT)
				.setNormal(0.0F, 0.0F, 1.0F);
	}

	/**
	 * Render state of a bullet: tracer shape, the two colours and the travel direction in world
	 * space.
	 */
	public static final class BulletRenderState extends EntityRenderState {
		float length;
		float halfWidth;
		int coreColor;
		int glowColor;
		float dirX;
		float dirY;
		float dirZ;
	}
}
