package io.github.flowingforever.sandwhichwich.food;

import io.github.flowingforever.sandwhichwich.Sandwhichwich;
import io.github.flowingforever.sandwhichwich.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public enum FoodCategory {
	MEAT("meat", ChatFormatting.RED, ModTags.MEAT_INGREDIENTS, true),
	SEAFOOD("seafood", ChatFormatting.AQUA, ModTags.SEAFOOD_INGREDIENTS, true),
	VEGETABLE("vegetable", ChatFormatting.GREEN, ModTags.VEGETABLE_INGREDIENTS, true),
	CARB("carb", ChatFormatting.YELLOW, ModTags.CARB_INGREDIENTS, true),
	SEASONING("seasoning", ChatFormatting.GRAY, ModTags.SEASONING_INGREDIENTS, false);

	public static final FoodCategory[] MAIN_CATEGORIES = {MEAT, SEAFOOD, VEGETABLE, CARB};

	private final String id;
	private final ChatFormatting color;
	private final TagKey<Item> tag;
	private final boolean mainCategory;

	FoodCategory(String id, ChatFormatting color, TagKey<Item> tag, boolean mainCategory) {
		this.id = id;
		this.color = color;
		this.tag = tag;
		this.mainCategory = mainCategory;
	}

	public String id() {
		return id;
	}

	public ChatFormatting color() {
		return color;
	}

	public TagKey<Item> tag() {
		return tag;
	}

	public boolean isMainCategory() {
		return mainCategory;
	}

	public MutableComponent displayName() {
		return Component.translatable("category." + Sandwhichwich.MOD_ID + "." + id).withStyle(color);
	}
}
