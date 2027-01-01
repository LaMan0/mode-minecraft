package com.laman0.caliberforge.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import com.laman0.caliberforge.entity.AbstractBulletEntity;
import com.laman0.caliberforge.entity.ShotgunPelletEntity;
import com.laman0.caliberforge.registry.ModSounds;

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
			1.0F
	);

	/**
	 * Shouldered pose: the top of the receiver sits at the screen centre on the view axis, the
	 * barrel stays level and the front bead lines up just above the crosshair.
	 */
	private static final AimPose AIM_RIGHT = new AimPose(
			-0.54313F, 0.36258F, -0.22112F, -0.05214F, -0.08704F, -0.00456F, 0.99483F);
	private static final AimPose AIM_LEFT = new AimPose(
			0.54313F, 0.36258F, -0.22112F, -0.05214F, 0.08704F, 0.00456F, 0.99483F);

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
		return ModSounds.PUMP_SHOTGUN_SHOOT;
	}

	@Override
	public SoundEvent reloadSound() {
		return ModSounds.PUMP_SHOTGUN_RELOAD;
	}

	@Override
	public float fireVolume() {
		return 1.5F;
	}

	@Override
	public int muzzleFlashCount() {
		return 2;
	}

	@Override
	public int muzzleSmokeCount() {
		return 4;
	}

	@Override
	public AbstractBulletEntity createBullet(ServerLevel level, LivingEntity owner, Vec3 spawnPosition, ItemStack ammoStack) {
		return new ShotgunPelletEntity(level, spawnPosition.x, spawnPosition.y, spawnPosition.z, ammoStack, owner, SPEC.damage());
	}
}
