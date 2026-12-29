package com.laman0.caliberforge.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import com.laman0.caliberforge.entity.AbstractBulletEntity;
import com.laman0.caliberforge.entity.SmgBulletEntity;

/**
 * Submachine Gun: very high rate of fire, light recoil and a 30-round magazine.
 */
public final class SmgItem extends GunItem {
	public static final GunSpec SPEC = new GunSpec(
			AmmoType.LIGHT,
			30,
			4.0F,
			1,
			2,
			42,
			4.4F,
			2.5F,
			0.7F,
			1.45F
	);

	private static final AimPose AIM_RIGHT = new AimPose(
			-0.49687F, 0.30559F, -0.07707F, -0.05301F, -0.13707F, -0.04211F, 0.98824F);
	private static final AimPose AIM_LEFT = new AimPose(
			0.47167F, 0.30804F, -0.07443F, -0.05058F, 0.14072F, -0.02755F, 0.98837F);

	public SmgItem(Item.Properties properties) {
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
		return SoundEvents.CROSSBOW_SHOOT;
	}

	@Override
	public float fireVolume() {
		return 0.75F;
	}

	@Override
	public AbstractBulletEntity createBullet(ServerLevel level, LivingEntity owner, Vec3 spawnPosition, ItemStack ammoStack) {
		return new SmgBulletEntity(level, spawnPosition.x, spawnPosition.y, spawnPosition.z, ammoStack, owner, SPEC.damage());
	}
}
