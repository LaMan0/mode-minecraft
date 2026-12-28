package com.laman0.caliberforge.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;

import com.laman0.caliberforge.CaliberForge;

/**
 * Adds the ore placed features to the Overworld and the Nether.
 */
public final class ModWorldgen {
	public static final ResourceKey<PlacedFeature> LEAD_ORE_PLACED = placedKey("lead_ore");
	public static final ResourceKey<PlacedFeature> TITANIUM_ORE_PLACED = placedKey("titanium_ore");
	public static final ResourceKey<PlacedFeature> SULFUR_ORE_PLACED = placedKey("sulfur_ore");
	public static final ResourceKey<PlacedFeature> NITRE_ORE_PLACED = placedKey("nitre_ore");

	private ModWorldgen() {
	}

	private static ResourceKey<PlacedFeature> placedKey(String name) {
		return ResourceKey.create(Registries.PLACED_FEATURE, CaliberForge.id(name));
	}

	public static void initialize() {
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, LEAD_ORE_PLACED);
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, TITANIUM_ORE_PLACED);
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, NITRE_ORE_PLACED);
		BiomeModifications.addFeature(BiomeSelectors.foundInTheNether(), GenerationStep.Decoration.UNDERGROUND_ORES, SULFUR_ORE_PLACED);
		CaliberForge.LOGGER.info("Registered Caliber & Forge world generation.");
	}
}
