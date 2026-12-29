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

	public SniperRifleItem(Item.Properties properties) {
		super(SPEC, properties);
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
