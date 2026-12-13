package io.github.flowingforever.sandwhichwich.registry;

import io.github.flowingforever.sandwhichwich.Sandwhichwich;
import io.github.flowingforever.sandwhichwich.recipe.SandwichCraftingRecipe;
import io.github.flowingforever.sandwhichwich.recipe.WrapCraftingRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class ModRecipes {
	public static final RecipeSerializer<SandwichCraftingRecipe> SANDWICH_CRAFTING = Registry.register(
			BuiltInRegistries.RECIPE_SERIALIZER,
			Sandwhichwich.id("crafting_special_sandwich"),
			new RecipeSerializer<>(SandwichCraftingRecipe.CODEC, SandwichCraftingRecipe.STREAM_CODEC)
	);

//	public static final RecipeSerializer<WrapCraftingRecipe> WRAP_CRAFTING = Registry.register(
//			BuiltInRegistries.RECIPE_SERIALIZER,
//			Sandwhichwich.id("crafting_special_wrap"),
//			new RecipeSerializer<>(WrapCraftingRecipe.CODEC, WrapCraftingRecipe.STREAM_CODEC)
//	);

	private ModRecipes() {
	}

	public static void register() {
	}
}
