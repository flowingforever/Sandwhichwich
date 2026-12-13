package io.github.flowingforever.sandwhichwich.recipe;

import io.github.flowingforever.sandwhichwich.food.FoodClassifier;
import io.github.flowingforever.sandwhichwich.food.SandwichData;
import io.github.flowingforever.sandwhichwich.item.CustomMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractMealCraftingRecipe extends CustomRecipe {
	protected abstract boolean isEnabled();

	protected abstract int requiredBaseCount();

	protected abstract boolean isBaseItem(ItemStack stack);

	@Nullable
	protected abstract CustomMealItem resultItem();

	@Override
	public boolean matches(@NonNull CraftingInput input, @NonNull Level level) {
		if (!isEnabled() || resultItem() == null) {
			return false;
		}
		return parseIngredients(input) != null;
	}

	@Override
    @NonNull
	public ItemStack assemble(@NonNull CraftingInput input) {
		CustomMealItem item = resultItem();
		if (!isEnabled() || item == null) {
			return ItemStack.EMPTY;
		}
		ParsedMeal parsed = parseIngredients(input);
		if (parsed == null) {
			return ItemStack.EMPTY;
		}
		SandwichData data = SandwichData.compute(parsed.bases(), parsed.fillings());
		return CustomMealItem.applyData(new ItemStack(item), data);
	}

	@Nullable
	private ParsedMeal parseIngredients(CraftingInput input) {
		int requiredBases = requiredBaseCount();
		List<ItemStack> bases = new ArrayList<>(requiredBases);
		List<ItemStack> fillings = new ArrayList<>();

		for (int i = 0; i < input.size(); i++) {
			ItemStack stack = input.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			if (bases.size() < requiredBases && isBaseItem(stack)) {
				bases.add(stack);
				continue;
			}
			if (!FoodClassifier.isValidFilling(stack)) {
				return null;
			}
			fillings.add(stack);
		}

		if (bases.size() != requiredBases || fillings.isEmpty()) {
			return null;
		}
		return new ParsedMeal(bases, fillings);
	}

	private record ParsedMeal(List<ItemStack> bases, List<ItemStack> fillings) {
	}
}
