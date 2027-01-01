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
 * Small wisp of grey smoke that leaves the barrel, drifts up slowly, grows a little and fades in
 * under half a second. Much smaller than the vanilla smoke and large smoke particles.
 */
public final class MuzzleSmokeParticle extends SingleQuadParticle {
	private final float startSize;
	private final float baseAlpha;
	private final float spin;

	private MuzzleSmokeParticle(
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
		this.friction = 0.86F;
		this.gravity = -0.015F;
		this.xd = xa * 0.3 + (this.random.nextDouble() - 0.5) * 0.012;
		this.yd = ya * 0.3 + 0.012 + this.random.nextDouble() * 0.01;
		this.zd = za * 0.3 + (this.random.nextDouble() - 0.5) * 0.012;
		this.lifetime = 7 + this.random.nextInt(5);
		this.startSize = 0.03F + this.random.nextFloat() * 0.02F;
		this.baseAlpha = 0.45F + this.random.nextFloat() * 0.2F;
		float shade = 0.55F + this.random.nextFloat() * 0.2F;
		this.rCol = shade;
		this.gCol = shade;
		this.bCol = shade;
		this.alpha = this.baseAlpha;
		this.roll = this.random.nextFloat() * Mth.TWO_PI;
		this.oRoll = this.roll;
		this.spin = (this.random.nextFloat() - 0.5F) * 0.06F;
	}

	@Override
	public float getQuadSize(float partialTicks) {
		float progress = Mth.clamp((this.age + partialTicks) / this.lifetime, 0.0F, 1.0F);
		return this.startSize * (0.7F + 1.3F * progress);
	}

	@Override
	public SingleQuadParticle.Layer getLayer() {
		return SingleQuadParticle.Layer.TRANSLUCENT;
	}

	@Override
	public void tick() {
		this.oRoll = this.roll;
		this.roll += this.spin;
		super.tick();
		float progress = Mth.clamp((float) this.age / this.lifetime, 0.0F, 1.0F);
		this.alpha = this.baseAlpha * (1.0F - progress) * (1.0F - 0.3F * progress);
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
			return new MuzzleSmokeParticle(level, x, y, z, xAux, yAux, zAux, this.sprites);
		}
	}
}
