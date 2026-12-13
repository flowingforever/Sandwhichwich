package io.github.flowingforever.sandwhichwich.item;

import io.github.flowingforever.sandwhichwich.Sandwhichwich;
import io.github.flowingforever.sandwhichwich.food.FoodCategory;
import io.github.flowingforever.sandwhichwich.food.SandwichData;
import io.github.flowingforever.sandwhichwich.food.SandwichVariant;
import io.github.flowingforever.sandwhichwich.registry.ModComponents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public class CustomMealItem extends Item {
	public enum MealKind {
		SANDWICH("sandwich");
		//WRAP("wrap");

		private final String id;

		MealKind(String id) {
			this.id = id;
		}

		public String id() {
			return id;
		}
	}

	private final MealKind kind;

	public CustomMealItem(MealKind kind, Properties properties) {
		super(properties);
		this.kind = kind;
	}

	public MealKind kind() {
		return kind;
	}

	@Nullable
	public static SandwichData getData(ItemStack stack) {
		return stack.get(ModComponents.SANDWICH_DATA);
	}

	public static ItemStack applyData(ItemStack stack, SandwichData data) {
		stack.set(ModComponents.SANDWICH_DATA, data);
		stack.set(DataComponents.FOOD, data.toFoodProperties());
		stack.set(DataComponents.CONSUMABLE, data.toConsumable());
		if (stack.getItem() instanceof CustomMealItem meal) {
			stack.set(DataComponents.ITEM_MODEL, Sandwhichwich.id(meal.kind().id() + "_" + data.variant().id()));
		}
		return stack;
	}

	@Override
    @NonNull
	public Component getName(@NonNull ItemStack stack) {
		SandwichData data = getData(stack);
		if (data != null && data.variant() != SandwichVariant.PLAIN) {
			return Component.translatable("item." + Sandwhichwich.MOD_ID + "." + kind.id() + "." + data.variant().id());
		}
		return super.getName(stack);
	}

}
