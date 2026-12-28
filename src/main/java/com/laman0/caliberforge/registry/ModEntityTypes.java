package com.laman0.caliberforge.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.entity.PistolBulletEntity;
import com.laman0.caliberforge.entity.ShotgunPelletEntity;
import com.laman0.caliberforge.entity.SmgBulletEntity;
import com.laman0.caliberforge.entity.SniperBulletEntity;

public final class ModEntityTypes {
	public static final EntityType<PistolBulletEntity> PISTOL_BULLET = register("pistol_bullet",
			EntityType.Builder.<PistolBulletEntity>of(PistolBulletEntity::new, MobCategory.MISC)
					.sized(0.2F, 0.2F)
					.eyeHeight(0.1F)
					.clientTrackingRange(8)
					.updateInterval(1)
					.noSave());

	public static final EntityType<SmgBulletEntity> SMG_BULLET = register("smg_bullet",
			EntityType.Builder.<SmgBulletEntity>of(SmgBulletEntity::new, MobCategory.MISC)
					.sized(0.2F, 0.2F)
					.eyeHeight(0.1F)
					.clientTrackingRange(8)
					.updateInterval(1)
					.noSave());

	public static final EntityType<ShotgunPelletEntity> SHOTGUN_PELLET = register("shotgun_pellet",
			EntityType.Builder.<ShotgunPelletEntity>of(ShotgunPelletEntity::new, MobCategory.MISC)
					.sized(0.2F, 0.2F)
					.eyeHeight(0.1F)
					.clientTrackingRange(8)
					.updateInterval(1)
					.noSave());

	public static final EntityType<SniperBulletEntity> SNIPER_BULLET = register("sniper_bullet",
			EntityType.Builder.<SniperBulletEntity>of(SniperBulletEntity::new, MobCategory.MISC)
					.sized(0.2F, 0.2F)
					.eyeHeight(0.1F)
					.clientTrackingRange(12)
					.updateInterval(1)
					.noSave());

	private ModEntityTypes() {
	}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, CaliberForge.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void initialize() {
		CaliberForge.LOGGER.info("Registered Caliber & Forge projectile entities.");
	}
}
