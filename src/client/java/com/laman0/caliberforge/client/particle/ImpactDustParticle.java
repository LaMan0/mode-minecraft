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
 * Small puff of dust kicked up where a bullet strikes a block. It stays close to the impact point
 * and fades within half a second.
 */
public final class ImpactDustParticle extends SingleQuadParticle {
	private final float startSize;
	private final float baseAlpha;

	private ImpactDustParticle(
			ClientLevel level,
			double x,
			double y,
			double z,
			double xa,
			double ya,
			double za,
			SpriteSet sprites
	) {
		super(level, x, y, z, sprites.get(level.getRandom()));
		this.hasPhysics = false;
		this.friction = 0.85F;
		this.gravity = -0.01F;
		this.xd = xa * 0.5 + (this.random.nextDouble() - 0.5) * 0.02;
		this.yd = ya * 0.5 + this.random.nextDouble() * 0.015;
		this.zd = za * 0.5 + (this.random.nextDouble() - 0.5) * 0.02;
		this.lifetime = 5 + this.random.nextInt(3);
		this.startSize = 0.022F + this.random.nextFloat() * 0.016F;
		this.baseAlpha = 0.35F + this.random.nextFloat() * 0.15F;
		float shade = 0.62F + this.random.nextFloat() * 0.18F;
		this.rCol = shade;
		this.gCol = shade;
		this.bCol = shade * 0.98F;
		this.alpha = this.baseAlpha;
		this.roll = this.random.nextFloat() * Mth.TWO_PI;
		this.oRoll = this.roll;
	}

	@Override
	public float getQuadSize(float partialTicks) {
		float progress = Mth.clamp((this.age + partialTicks) / this.lifetime, 0.0F, 1.0F);
		return this.startSize * (0.7F + 1.0F * progress);
	}

	@Override
	public SingleQuadParticle.Layer getLayer() {
		return SingleQuadParticle.Layer.TRANSLUCENT;
	}

	@Override
	public void tick() {
		super.tick();
		float progress = Mth.clamp((float) this.age / this.lifetime, 0.0F, 1.0F);
		this.alpha = this.baseAlpha * (1.0F - progress);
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
			return new ImpactDustParticle(level, x, y, z, xAux, yAux, zAux, this.sprites);
		}
	}
}
