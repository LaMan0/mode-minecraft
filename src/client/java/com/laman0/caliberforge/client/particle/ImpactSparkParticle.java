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
 * Tiny bright spark thrown out where a bullet hits. It lives for a handful of ticks and falls
 * slightly, replacing the big vanilla crit particles.
 */
public final class ImpactSparkParticle extends SingleQuadParticle {
	private final float startSize;
	private final float baseAlpha;

	private ImpactSparkParticle(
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
		this.friction = 0.82F;
		this.gravity = 0.4F;
		this.xd = xa * 0.75 + (this.random.nextDouble() - 0.5) * 0.03;
		this.yd = ya * 0.75 + this.random.nextDouble() * 0.03;
		this.zd = za * 0.75 + (this.random.nextDouble() - 0.5) * 0.03;
		this.lifetime = 4 + this.random.nextInt(3);
		this.startSize = 0.024F + this.random.nextFloat() * 0.012F;
		this.baseAlpha = 0.9F;
		this.alpha = this.baseAlpha;
		this.rCol = 1.0F;
		this.gCol = 0.88F;
		this.bCol = 0.5F;
	}

	@Override
	public float getQuadSize(float partialTicks) {
		float progress = Mth.clamp((this.age + partialTicks) / this.lifetime, 0.0F, 1.0F);
		return this.startSize * (1.0F - 0.6F * progress);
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
			return new ImpactSparkParticle(level, x, y, z, xAux, yAux, zAux, this.sprites);
		}
	}
}
