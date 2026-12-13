package io.github.flowingforever.sandwhichwich.registry;

import io.github.flowingforever.sandwhichwich.Sandwhichwich;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModTags {
	public static final TagKey<Item> SANDWICH_BREAD = itemTag("sandwich_bread");
	public static final TagKey<Item> WRAP_BASE = itemTag("wrap_base");

	public static final TagKey<Item> CARB_INGREDIENTS = itemTag("ingredients/carb");
	public static final TagKey<Item> SEAFOOD_INGREDIENTS = itemTag("ingredients/seafood");
	public static final TagKey<Item> MEAT_INGREDIENTS = itemTag("ingredients/meat");
	public static final TagKey<Item> VEGETABLE_INGREDIENTS = itemTag("ingredients/vegetable");
	public static final TagKey<Item> SEASONING_INGREDIENTS = itemTag("ingredients/seasoning");
	public static final TagKey<Item> BLACKLISTED_INGREDIENTS = itemTag("ingredients/blacklisted");

	private ModTags() {
	}

	private static TagKey<Item> itemTag(String path) {
		return TagKey.create(Registries.ITEM, Sandwhichwich.id(path));
	}
}
