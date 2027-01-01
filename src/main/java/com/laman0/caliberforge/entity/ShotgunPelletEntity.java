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
 * One pellet fired by the Pump Shotgun. Six of them leave the barrel in a cone.
 */
public class ShotgunPelletEntity extends AbstractBulletEntity {
	public ShotgunPelletEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
		super(type, level);
	}

	public ShotgunPelletEntity(Level level, double x, double y, double z, ItemStack ammoStack, @Nullable LivingEntity owner, float damage) {
		super(ModEntityTypes.SHOTGUN_PELLET, level, x, y, z, ammoStack, owner, damage, ModDamageTypes.SHOTGUN_PELLET);
	}

	@Override
	protected int maxLifetimeTicks() {
		return 10;
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.SHOTGUN_SHELLS;
	}

	private static final TracerStyle TRACER = new TracerStyle(1.1F, 0.022F, 0xFFE0A0, 0xFF7F2A);

	@Override
	public TracerStyle tracerStyle() {
		return TRACER;
	}
}
