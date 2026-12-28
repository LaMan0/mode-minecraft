package com.laman0.caliberforge.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.recipe.GunsmithingRecipe;

public final class ModRecipes {
	public static final RecipeSerializer<GunsmithingRecipe> GUNSMITHING_SERIALIZER = Registry.register(
			BuiltInRegistries.RECIPE_SERIALIZER,
			CaliberForge.id("gunsmithing"),
			new RecipeSerializer<>(GunsmithingRecipe.CODEC, GunsmithingRecipe.STREAM_CODEC)
	);

	public static final RecipeType<GunsmithingRecipe> GUNSMITHING_TYPE = Registry.register(
			BuiltInRegistries.RECIPE_TYPE,
			CaliberForge.id("gunsmithing"),
			new RecipeType<GunsmithingRecipe>() {
			}
	);

	private ModRecipes() {
	}

	public static void initialize() {
		RecipeSynchronization.synchronizeRecipeSerializer(GUNSMITHING_SERIALIZER);
		CaliberForge.LOGGER.info("Registered Caliber & Forge recipes.");
	}
}
