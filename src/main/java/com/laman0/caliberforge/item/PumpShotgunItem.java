package com.laman0.caliberforge.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import com.laman0.caliberforge.entity.AbstractBulletEntity;
import com.laman0.caliberforge.entity.ShotgunPelletEntity;

/**
 * Pump Shotgun: fires six pellets in a cone at short range with heavy recoil.
 */
public final class PumpShotgunItem extends GunItem {
	public static final GunSpec SPEC = new GunSpec(
			AmmoType.SHELL,
			6,
			5.0F,
			6,
			22,
			52,
			2.8F,
			8.0F,
			5.5F,
			0.65F
	);

	private static final AimPose AIM_RIGHT = new AimPose(
			-0.4892F, 0.33197F, -0.21961F, -0.05301F, -0.13707F, -0.04211F, 0.98824F);
	private static final AimPose AIM_LEFT = new AimPose(
			0.46766F, 0.33432F, -0.21735F, -0.05058F, 0.14072F, -0.02755F, 0.98837F);

	public PumpShotgunItem(Item.Properties properties) {
		super(SPEC, properties);
	}

	@Override
	public AimPose aimPoseRight() {
		return AIM_RIGHT;
	}

	@Override
	public AimPose aimPoseLeft() {
		return AIM_LEFT;
	}

	@Override
	public SoundEvent fireSound() {
		return SoundEvents.FIREWORK_ROCKET_BLAST;
	}

	@Override
	public float fireVolume() {
		return 1.5F;
	}

	@Override
	public AbstractBulletEntity createBullet(ServerLevel level, LivingEntity owner, Vec3 spawnPosition, ItemStack ammoStack) {
		return new ShotgunPelletEntity(level, spawnPosition.x, spawnPosition.y, spawnPosition.z, ammoStack, owner, SPEC.damage());
	}
}
