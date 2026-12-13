package io.github.flowingforever.sandwhichwich.recipe;

import com.mojang.serialization.MapCodec;
import io.github.flowingforever.sandwhichwich.food.FoodClassifier;
import io.github.flowingforever.sandwhichwich.item.CustomMealItem;
import io.github.flowingforever.sandwhichwich.registry.ModItems;
import io.github.flowingforever.sandwhichwich.registry.ModRecipes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jspecify.annotations.NonNull;

public class SandwichCraftingRecipe extends AbstractMealCraftingRecipe {
	public static final SandwichCraftingRecipe INSTANCE = new SandwichCraftingRecipe();
	public static final MapCodec<SandwichCraftingRecipe> CODEC = MapCodec.unit(INSTANCE);
	public static final StreamCodec<RegistryFriendlyByteBuf, SandwichCraftingRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	@Override
	protected boolean isEnabled() {
		return true;
	}

	@Override
	protected int requiredBaseCount() {
		return 2;
	}

	@Override
	protected boolean isBaseItem(ItemStack stack) {
		return FoodClassifier.isSandwichBread(stack);
	}

	@Override
	protected CustomMealItem resultItem() {
		return ModItems.SANDWICH;
	}

	@Override
    @NonNull
	public RecipeSerializer<? extends CustomRecipe> getSerializer() {
		return ModRecipes.SANDWICH_CRAFTING;
	}
}
