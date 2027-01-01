package com.laman0.caliberforge.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import com.laman0.caliberforge.entity.AbstractBulletEntity;
import com.laman0.caliberforge.entity.PistolBulletEntity;
import com.laman0.caliberforge.registry.ModSounds;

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
			1.0F
	);

	/**
	 * Shouldered pose: the rear-sight notch sits at the screen centre on the view axis, so the
	 * pistol stays level and its sights line up with the crosshair.
	 */
	private static final AimPose AIM_RIGHT = new AimPose(
			-0.54043F, 0.36651F, 0.04213F, -0.05214F, -0.08704F, -0.00456F, 0.99483F);
	private static final AimPose AIM_LEFT = new AimPose(
			0.54043F, 0.36651F, 0.04213F, -0.05214F, 0.08704F, 0.00456F, 0.99483F);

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
		return ModSounds.TACTICAL_PISTOL_SHOOT;
	}

	@Override
	public SoundEvent reloadSound() {
		return ModSounds.TACTICAL_PISTOL_RELOAD;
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
