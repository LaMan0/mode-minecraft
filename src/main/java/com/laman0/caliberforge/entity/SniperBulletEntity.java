package com.laman0.caliberforge.entity;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.laman0.caliberforge.registry.ModDamageTypes;
import com.laman0.caliberforge.registry.ModEntityTypes;
import com.laman0.caliberforge.registry.ModItems;

/**
 * High-velocity projectile fired by the Sniper Rifle. Its damage type pierces armour and enchantments.
 */
public class SniperBulletEntity extends AbstractBulletEntity {
	public SniperBulletEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
		super(type, level);
	}

	public SniperBulletEntity(Level level, double x, double y, double z, ItemStack ammoStack, @Nullable LivingEntity owner, float damage) {
		super(ModEntityTypes.SNIPER_BULLET, level, x, y, z, ammoStack, owner, damage, ModDamageTypes.SNIPER_BULLET);
	}

	@Override
	protected int maxLifetimeTicks() {
		return 100;
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.HEAVY_ROUNDS;
	}

	private static final TracerStyle TRACER = new TracerStyle(4.4F, 0.045F, 0xEAF8FF, 0x66BCFF);

	@Override
	public TracerStyle tracerStyle() {
		return TRACER;
	}
}
