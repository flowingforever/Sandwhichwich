package io.github.flowingforever.sandwhichwich.registry;

import io.github.flowingforever.sandwhichwich.Sandwhichwich;
import io.github.flowingforever.sandwhichwich.compat.CulturalDelightsCompat;
import io.github.flowingforever.sandwhichwich.food.SandwichData;
import io.github.flowingforever.sandwhichwich.item.CustomMealItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

public final class ModItems {
	public static final CustomMealItem SANDWICH = registerMeal("sandwich", CustomMealItem.MealKind.SANDWICH);

//	@Nullable
//	public static final CustomMealItem WRAP = CulturalDelightsCompat.isLoaded()
//			? registerMeal("wrap", CustomMealItem.MealKind.WRAP)
//			: null;

	private ModItems() {
	}

	private static CustomMealItem registerMeal(String path, CustomMealItem.MealKind kind) {
		Identifier id = Sandwhichwich.id(path);
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
		Item.Properties properties = new Item.Properties()
				.setId(key)
				.stacksTo(64)
				.component(DataComponents.FOOD, SandwichData.EMPTY.toFoodProperties())
				.component(DataComponents.CONSUMABLE, SandwichData.EMPTY.toConsumable());
		return Registry.register(BuiltInRegistries.ITEM, key, new CustomMealItem(kind, properties));
	}

	public static void register() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries -> {
			entries.accept(SANDWICH);
//			if (WRAP != null) {
//				entries.accept(WRAP);
//			}
		});
	}
}
