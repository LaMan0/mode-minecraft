package com.laman0.caliberforge.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

import com.laman0.caliberforge.CaliberForge;

/**
 * Resource keys of the data-driven damage types. The matching JSON files live in
 * {@code data/caliberforge/damage_type/}.
 */
public final class ModDamageTypes {
	public static final ResourceKey<DamageType> PISTOL_BULLET = key("pistol_bullet");
	public static final ResourceKey<DamageType> SMG_BULLET = key("smg_bullet");
	public static final ResourceKey<DamageType> SHOTGUN_PELLET = key("shotgun_pellet");
	public static final ResourceKey<DamageType> SNIPER_BULLET = key("sniper_bullet");

	private ModDamageTypes() {
	}

	private static ResourceKey<DamageType> key(String name) {
		return ResourceKey.create(Registries.DAMAGE_TYPE, CaliberForge.id(name));
	}
}
