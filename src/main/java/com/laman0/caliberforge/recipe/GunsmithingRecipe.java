package com.laman0.caliberforge.recipe;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

import com.laman0.caliberforge.registry.ModRecipes;

/**
 * Shaped 3x3 recipe used exclusively by the Armory Bench.
 */
public class GunsmithingRecipe implements Recipe<CraftingInput> {
	private final ShapedRecipePattern pattern;
	private final ItemStackTemplate result;

	public GunsmithingRecipe(ShapedRecipePattern pattern, ItemStackTemplate result) {
		this.pattern = pattern;
		this.result = result;
	}

	public ShapedRecipePattern pattern() {
		return this.pattern;
	}

	public ItemStackTemplate result() {
		return this.result;
	}

	@Override
	public boolean matches(CraftingInput input, Level level) {
		return this.pattern.matches(input);
	}

	@Override
	public ItemStack assemble(CraftingInput input) {
		return this.result.create();
	}

	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public boolean showNotification() {
		return true;
	}

	@Override
	public String group() {
		return "gunsmithing";
	}

	@Override
	public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
		return ModRecipes.GUNSMITHING_SERIALIZER;
	}

	@Override
	public RecipeType<? extends Recipe<CraftingInput>> getType() {
		return ModRecipes.GUNSMITHING_TYPE;
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.NOT_PLACEABLE;
	}

	@Override
	public @Nullable RecipeBookCategory recipeBookCategory() {
		return null;
	}

	public static final MapCodec<GunsmithingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			ShapedRecipePattern.MAP_CODEC.forGetter(GunsmithingRecipe::pattern),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(GunsmithingRecipe::result)
	).apply(instance, GunsmithingRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, GunsmithingRecipe> STREAM_CODEC = StreamCodec.composite(
			ShapedRecipePattern.STREAM_CODEC,
			GunsmithingRecipe::pattern,
			ItemStackTemplate.STREAM_CODEC,
			GunsmithingRecipe::result,
			GunsmithingRecipe::new
	);
}
