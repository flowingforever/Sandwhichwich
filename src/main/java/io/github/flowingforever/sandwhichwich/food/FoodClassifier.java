package io.github.flowingforever.sandwhichwich.food;

import io.github.flowingforever.sandwhichwich.item.CustomMealItem;
import io.github.flowingforever.sandwhichwich.registry.ModTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class FoodClassifier {
	private FoodClassifier() {
	}

	public static boolean isSandwichBread(ItemStack stack) {
		return !stack.isEmpty() && stack.is(ModTags.SANDWICH_BREAD);
	}

	public static boolean isWrapBase(ItemStack stack) {
		return !stack.isEmpty() && stack.is(ModTags.WRAP_BASE);
	}

	public static boolean isValidFilling(ItemStack stack) {
		return classify(stack) != null;
	}

	@Nullable
	public static FoodCategory classify(ItemStack stack) {
		if (stack.isEmpty()) {
			return null;
		}
		if (stack.getItem() instanceof CustomMealItem) {
			return null;
		}
		if (stack.is(ModTags.BLACKLISTED_INGREDIENTS)) {
			return null;
		}
		for (FoodCategory category : FoodCategory.MAIN_CATEGORIES) {
			if (stack.is(category.tag())) {
				return category;
			}
		}
		if (stack.is(ModTags.SEASONING_INGREDIENTS)) {
			return FoodCategory.SEASONING;
		}
		if (stack.has(DataComponents.FOOD)) {
			return FoodCategory.SEASONING;
		}
		return null;
	}
}
