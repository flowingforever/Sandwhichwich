package io.github.flowingforever.sandwhichwich.recipe;

import com.mojang.serialization.MapCodec;
import io.github.flowingforever.sandwhichwich.compat.CulturalDelightsCompat;
import io.github.flowingforever.sandwhichwich.food.FoodClassifier;
import io.github.flowingforever.sandwhichwich.item.CustomMealItem;
import io.github.flowingforever.sandwhichwich.registry.ModItems;
import io.github.flowingforever.sandwhichwich.registry.ModRecipes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class WrapCraftingRecipe extends AbstractMealCraftingRecipe {
	public static final WrapCraftingRecipe INSTANCE = new WrapCraftingRecipe();
	public static final MapCodec<WrapCraftingRecipe> CODEC = MapCodec.unit(INSTANCE);
	public static final StreamCodec<RegistryFriendlyByteBuf, WrapCraftingRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	@Override
	protected boolean isEnabled() {
		return CulturalDelightsCompat.isLoaded();
	}

	@Override
	protected int requiredBaseCount() {
		return 1;
	}

	@Override
	protected boolean isBaseItem(ItemStack stack) {
		return FoodClassifier.isWrapBase(stack);
	}

	@Override
	@Nullable
	protected CustomMealItem resultItem() {
		//return ModItems.WRAP;
        return null;
	}

	@Override
    @NonNull
	public RecipeSerializer<? extends CustomRecipe> getSerializer() {
		return ModRecipes.WRAP_CRAFTING;
	}
}
