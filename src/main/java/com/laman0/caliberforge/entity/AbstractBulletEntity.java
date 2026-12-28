package com.laman0.caliberforge.entity;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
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
			serverLevel.sendParticles(ParticleTypes.CRIT, hitPosition.x, hitPosition.y, hitPosition.z, 6, 0.12, 0.12, 0.12, 0.05);
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult hitResult) {
		super.onHitBlock(hitResult);

		if (this.level() instanceof ServerLevel serverLevel) {
			Vec3 hitPosition = hitResult.getLocation();
			serverLevel.sendParticles(ParticleTypes.CRIT, hitPosition.x, hitPosition.y, hitPosition.z, 4, 0.05, 0.05, 0.05, 0.03);
			serverLevel.playSound(null, hitPosition.x, hitPosition.y, hitPosition.z, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.22F, 1.9F);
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
