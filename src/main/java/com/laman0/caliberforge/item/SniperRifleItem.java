package com.laman0.caliberforge.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import com.laman0.caliberforge.entity.AbstractBulletEntity;
import com.laman0.caliberforge.entity.SniperBulletEntity;
import com.laman0.caliberforge.registry.ModSounds;

/**
 * Sniper Rifle: extreme damage at long range, armour and enchantment piercing, and a telescopic
 * scope. Holding right click raises the rifle to the centre, then a circular scope view with a
 * crosshair reticle fades in and zooms the field of view strongly.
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
			1.0F
	);

	/**
	 * Shouldered pose: the scope axis sits on the view axis so the rifle stays level while it rises
	 * and the scope tube lines up with the screen centre.
	 */
	private static final AimPose AIM_RIGHT = new AimPose(
			-0.54311F, 0.32476F, -0.27003F, -0.05214F, -0.08704F, -0.00456F, 0.99483F);
	private static final AimPose AIM_LEFT = new AimPose(
			0.54311F, 0.32476F, -0.27003F, -0.05214F, 0.08704F, 0.00456F, 0.99483F);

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
		return 0.40F;
	}

	@Override
	public SoundEvent fireSound() {
		return ModSounds.SNIPER_RIFLE_SHOOT;
	}

	@Override
	public SoundEvent reloadSound() {
		return ModSounds.SNIPER_RIFLE_RELOAD;
	}

	@Override
	public float fireVolume() {
		return 1.35F;
	}

	@Override
	public int muzzleSmokeCount() {
		return 3;
	}

	@Override
	public AbstractBulletEntity createBullet(ServerLevel level, LivingEntity owner, Vec3 spawnPosition, ItemStack ammoStack) {
		return new SniperBulletEntity(level, spawnPosition.x, spawnPosition.y, spawnPosition.z, ammoStack, owner, SPEC.damage());
	}
}
