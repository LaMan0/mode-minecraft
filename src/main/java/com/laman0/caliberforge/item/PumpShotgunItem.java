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

	public PumpShotgunItem(Item.Properties properties) {
		super(SPEC, properties);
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
