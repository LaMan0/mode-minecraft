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
 * Projectile fired by the Submachine Gun.
 */
public class SmgBulletEntity extends AbstractBulletEntity {
	public SmgBulletEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
		super(type, level);
	}

	public SmgBulletEntity(Level level, double x, double y, double z, ItemStack ammoStack, @Nullable LivingEntity owner, float damage) {
		super(ModEntityTypes.SMG_BULLET, level, x, y, z, ammoStack, owner, damage, ModDamageTypes.SMG_BULLET);
	}

	@Override
	protected int maxLifetimeTicks() {
		return 35;
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.LIGHT_ROUNDS;
	}

	private static final TracerStyle TRACER = new TracerStyle(2.2F, 0.024F, 0xFFF0B4, 0xFF9838);

	@Override
	public TracerStyle tracerStyle() {
		return TRACER;
	}
}
