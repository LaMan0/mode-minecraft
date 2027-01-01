package com.laman0.caliberforge.registry;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

import com.laman0.caliberforge.CaliberForge;

/**
 * Custom particle types of the mod: a tiny muzzle flash, small smoke wisps, impact sparks and
 * impact dust. They are rendered by dedicated client particles that stay small and short-lived,
 * unlike the large vanilla flame and crit particles.
 */
public final class ModParticles {
	public static final SimpleParticleType MUZZLE_FLASH = register("muzzle_flash");
	public static final SimpleParticleType MUZZLE_SMOKE = register("muzzle_smoke");
	public static final SimpleParticleType IMPACT_SPARK = register("impact_spark");
	public static final SimpleParticleType IMPACT_DUST = register("impact_dust");

	private ModParticles() {
	}

	private static SimpleParticleType register(String name) {
		return Registry.register(BuiltInRegistries.PARTICLE_TYPE, CaliberForge.id(name), FabricParticleTypes.simple());
	}

	public static void initialize() {
	}
}
