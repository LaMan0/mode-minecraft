package com.laman0.caliberforge.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import com.laman0.caliberforge.entity.AbstractBulletEntity;
import com.laman0.caliberforge.entity.SmgBulletEntity;
import com.laman0.caliberforge.registry.ModSounds;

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
			1.0F
	);

	/**
	 * Shouldered pose: the rear sight is centred on the view axis, the SMG stays level and both
	 * sights line up with the crosshair.
	 */
	private static final AimPose AIM_RIGHT = new AimPose(
			-0.54238F, 0.33631F, -0.07812F, -0.05214F, -0.08704F, -0.00456F, 0.99483F);
	private static final AimPose AIM_LEFT = new AimPose(
			0.54238F, 0.33631F, -0.07812F, -0.05214F, 0.08704F, 0.00456F, 0.99483F);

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
		return ModSounds.SMG_SHOOT;
	}

	@Override
	public SoundEvent reloadSound() {
		return ModSounds.SMG_RELOAD;
	}

	@Override
	public float fireVolume() {
		return 0.75F;
	}

	@Override
	public int muzzleSmokeCount() {
		return 1;
	}

	@Override
	public AbstractBulletEntity createBullet(ServerLevel level, LivingEntity owner, Vec3 spawnPosition, ItemStack ammoStack) {
		return new SmgBulletEntity(level, spawnPosition.x, spawnPosition.y, spawnPosition.z, ammoStack, owner, SPEC.damage());
	}
}
