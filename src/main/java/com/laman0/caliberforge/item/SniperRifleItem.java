package com.laman0.caliberforge.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import com.laman0.caliberforge.entity.AbstractBulletEntity;
import com.laman0.caliberforge.entity.SniperBulletEntity;

/**
 * Sniper Rifle: extreme damage at long range, armour and enchantment piercing, and a scope
 * that zooms the field of view strongly while aiming (right click held).
 */
public final class SniperRifleItem extends GunItem {
	public static final GunSpec SPEC = new GunSpec(
			AmmoType.HEAVY,
			4,
			24.0F,
			1,
			35,
			64,
			8.0F,
			0.05F,
			4.0F,
			1.35F
	);

	private static final AimPose AIM_RIGHT = new AimPose(
			-0.49846F, 0.29414F, -0.24701F, -0.05301F, -0.12893F, -0.03295F, 0.98969F);
	private static final AimPose AIM_LEFT = new AimPose(
			0.4781F, 0.29591F, -0.24523F, -0.05073F, 0.13167F, -0.01929F, 0.98981F);

	public SniperRifleItem(Item.Properties properties) {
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
	public float aimFovMultiplier() {
		return 0.55F;
	}

	@Override
	public SoundEvent fireSound() {
		return SoundEvents.GENERIC_EXPLODE.value();
	}

	@Override
	public float fireVolume() {
		return 1.25F;
	}

	@Override
	public AbstractBulletEntity createBullet(ServerLevel level, LivingEntity owner, Vec3 spawnPosition, ItemStack ammoStack) {
		return new SniperBulletEntity(level, spawnPosition.x, spawnPosition.y, spawnPosition.z, ammoStack, owner, SPEC.damage());
	}
}
