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
 * Projectile fired by the Tactical Pistol.
 */
public class PistolBulletEntity extends AbstractBulletEntity {
	public PistolBulletEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
		super(type, level);
	}

	public PistolBulletEntity(Level level, double x, double y, double z, ItemStack ammoStack, @Nullable LivingEntity owner, float damage) {
		super(ModEntityTypes.PISTOL_BULLET, level, x, y, z, ammoStack, owner, damage, ModDamageTypes.PISTOL_BULLET);
	}

	@Override
	protected int maxLifetimeTicks() {
		return 40;
	}

	private static final TracerStyle TRACER = new TracerStyle(2.0F, 0.028F, 0xFFF1C4, 0xFFAE4E);

	@Override
	protected Item getDefaultItem() {
		return ModItems.LIGHT_ROUNDS;
	}

	@Override
	public TracerStyle tracerStyle() {
		return TRACER;
	}
}
