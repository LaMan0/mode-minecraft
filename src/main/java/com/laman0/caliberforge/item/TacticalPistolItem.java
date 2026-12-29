package com.laman0.caliberforge.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import com.laman0.caliberforge.entity.AbstractBulletEntity;
import com.laman0.caliberforge.entity.PistolBulletEntity;

/**
 * Semi-automatic Tactical Pistol: accurate, quick to reload and available at mid game.
 */
public final class TacticalPistolItem extends GunItem {
	public static final GunSpec SPEC = new GunSpec(
			AmmoType.LIGHT,
			12,
			6.0F,
			1,
			6,
			28,
			4.0F,
			0.8F,
			1.8F,
			1.2F
	);

	private static final AimPose AIM_RIGHT = new AimPose(
			-0.49797F, 0.3373F, 0.04349F, -0.05301F, -0.13707F, -0.04211F, 0.98824F);
	private static final AimPose AIM_LEFT = new AimPose(
			0.47692F, 0.34003F, 0.04571F, -0.05058F, 0.14072F, -0.02755F, 0.98837F);

	public TacticalPistolItem(Item.Properties properties) {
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
		return 1.0F;
	}

	@Override
	public AbstractBulletEntity createBullet(ServerLevel level, LivingEntity owner, Vec3 spawnPosition, ItemStack ammoStack) {
		return new PistolBulletEntity(level, spawnPosition.x, spawnPosition.y, spawnPosition.z, ammoStack, owner, SPEC.damage());
	}
}
