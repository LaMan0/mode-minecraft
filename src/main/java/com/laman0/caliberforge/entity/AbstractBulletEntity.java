package com.laman0.caliberforge.entity;

import org.jspecify.annotations.Nullable;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.laman0.caliberforge.registry.ModDamageTypes;
import com.laman0.caliberforge.registry.ModParticles;
import com.laman0.caliberforge.registry.ModSounds;

/**
 * Shared behaviour of every bullet fired by a Caliber &amp; Forge firearm:
 * straight high-speed flight without gravity, impact particles and armour-aware damage.
 */
public abstract class AbstractBulletEntity extends ThrowableItemProjectile {
	private final float damage;
	private final ResourceKey<DamageType> damageType;

	protected AbstractBulletEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
		super(type, level);
		this.damage = 0.0F;
		this.damageType = ModDamageTypes.PISTOL_BULLET;
	}

	protected AbstractBulletEntity(
			EntityType<? extends ThrowableItemProjectile> type,
			Level level,
			double x,
			double y,
			double z,
			ItemStack ammoStack,
			@Nullable LivingEntity owner,
			float damage,
			ResourceKey<DamageType> damageType
	) {
		super(type, x, y, z, level, ammoStack);
		this.setOwner(owner);
		this.damage = damage;
		this.damageType = damageType;
	}

	/**
	 * Maximum flight time in ticks. Combined with the projectile speed it defines the effective range.
	 */
	protected abstract int maxLifetimeTicks();

	/**
	 * Visual description of the glowing tracer drawn behind a bullet on the client.
	 *
	 * @param length tracer streak length in blocks
	 * @param halfWidth half width in blocks of the bright core of the streak
	 * @param coreColor RGB colour of the bright core and hot centre of the bloom
	 * @param glowColor RGB colour of the bloom halo and outer glow
	 */
	public record TracerStyle(float length, float halfWidth, int coreColor, int glowColor) {
	}

	/**
	 * Tracer look of this bullet: warm amber by default, overridden by each gun's bullet class.
	 */
	public TracerStyle tracerStyle() {
		return new TracerStyle(2.0F, 0.028F, 0xFFF1C4, 0xFFAE4E);
	}

	@Override
	protected double getDefaultGravity() {
		return 0.0;
	}

	@Override
	protected float getAirDrag() {
		return 1.0F;
	}

	@Override
	public void tick() {
		super.tick();

		if (!this.level().isClientSide() && this.tickCount > this.maxLifetimeTicks()) {
			this.discard();
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult hitResult) {
		super.onHitEntity(hitResult);

		if (this.level() instanceof ServerLevel serverLevel) {
			Entity target = hitResult.getEntity();
			Entity owner = this.getOwner();
			DamageSource source = serverLevel.damageSources().source(this.damageType, this, owner != null ? owner : this);

			if (target instanceof LivingEntity livingTarget) {
				livingTarget.hurtServer(serverLevel, source, this.damage);
			}

			Vec3 hitPosition = hitResult.getLocation();
			serverLevel.sendParticles(ModParticles.IMPACT_SPARK, hitPosition.x, hitPosition.y, hitPosition.z, 2, 0.06, 0.06, 0.06, 0.08);
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult hitResult) {
		super.onHitBlock(hitResult);

		if (this.level() instanceof ServerLevel serverLevel) {
			Vec3 hitPosition = hitResult.getLocation();
			serverLevel.sendParticles(ModParticles.IMPACT_SPARK, hitPosition.x, hitPosition.y, hitPosition.z, 2, 0.04, 0.04, 0.04, 0.07);
			serverLevel.sendParticles(ModParticles.IMPACT_DUST, hitPosition.x, hitPosition.y, hitPosition.z, 2, 0.05, 0.05, 0.05, 0.012);
			serverLevel.playSound(null, hitPosition.x, hitPosition.y, hitPosition.z, ModSounds.BULLET_IMPACT, SoundSource.PLAYERS, 0.3F,
					0.92F + serverLevel.getRandom().nextFloat() * 0.16F);
		}
	}

	@Override
	protected void onHit(HitResult hitResult) {
		super.onHit(hitResult);

		if (!this.level().isClientSide()) {
			this.discard();
		}
	}
}
