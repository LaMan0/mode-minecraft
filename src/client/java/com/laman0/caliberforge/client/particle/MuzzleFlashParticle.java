package com.laman0.caliberforge.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * Tiny star-shaped muzzle flash: a single small quad that pops at the barrel and fades within two
 * ticks. Replaces the large vanilla flame particles.
 */
public final class MuzzleFlashParticle extends SingleQuadParticle {
	private final float startSize;

	private MuzzleFlashParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
		super(level, x, y, z, sprites.get(level.getRandom()));
		this.hasPhysics = false;
		this.friction = 0.9F;
		this.gravity = 0.0F;
		this.lifetime = 2;
		this.startSize = 0.08F + this.random.nextFloat() * 0.035F;
		this.quadSize = this.startSize;
		this.roll = this.random.nextFloat() * Mth.TWO_PI;
		this.oRoll = this.roll;
		this.rCol = 1.0F;
		this.gCol = 0.96F;
		this.bCol = 0.86F;
	}

	@Override
	public float getQuadSize(float partialTicks) {
		float progress = Mth.clamp((this.age + partialTicks) / this.lifetime, 0.0F, 1.0F);
		return this.startSize * (1.2F - 0.6F * progress);
	}

	@Override
	public SingleQuadParticle.Layer getLayer() {
		return SingleQuadParticle.Layer.TRANSLUCENT;
	}

	@Override
	public void tick() {
		this.oRoll = this.roll;
		super.tick();
	}

	public static final class Provider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;

		public Provider(SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(
				SimpleParticleType type,
				ClientLevel level,
				double x,
				double y,
				double z,
				double xAux,
				double yAux,
				double zAux,
				RandomSource random
		) {
			return new MuzzleFlashParticle(level, x, y, z, this.sprites);
		}
	}
}
