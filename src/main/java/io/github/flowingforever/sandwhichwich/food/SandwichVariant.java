package io.github.flowingforever.sandwhichwich.food;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;

import java.util.*;
import java.util.function.IntFunction;

public enum SandwichVariant {
	PLAIN("plain"),
	MEAT("meat"),
	SEAFOOD("seafood"),
	VEGETABLE("vegetable"),
	CARB("carb"),
	MEAT_VEGETABLE("meat_vegetable"),
	MEAT_SEAFOOD("meat_seafood"),
	MEAT_CARB("meat_carb"),
	SEAFOOD_VEGETABLE("seafood_vegetable"),
	SEAFOOD_CARB("seafood_carb"),
	VEGETABLE_CARB("vegetable_carb"),
	MIXED("mixed"),
	HEAVENLY("heavenly");

	public static final Codec<SandwichVariant> CODEC = Codec.STRING.xmap(
			s -> SandwichVariant.valueOf(s.toUpperCase(Locale.ROOT)),
			Enum::name
	);
	public static final IntFunction<SandwichVariant> BY_ID = ByIdMap.continuous(
			Enum::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO
	);
	public static final StreamCodec<ByteBuf, SandwichVariant> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Enum::ordinal);

	private static final double MIN_REPRESENTATION = 0.12;
	private static final double TWO_GROUP_DOMINANCE = 0.70;
	private static final double THREE_GROUP_DOMINANCE = 0.65;
    // i thought dominance was a really funny word to use here

	private final String id;

	SandwichVariant(String id) {
		this.id = id;
	}

	public String id() {
		return id;
	}

	public static SandwichVariant fromCounts(int meat, int seafood, int vegetable, int carb) {
		int total = meat + seafood + vegetable + carb;
		if (total <= 0) {
			return PLAIN;
		}

		EnumMap<FoodCategory, Double> ratios = new EnumMap<>(FoodCategory.class);
		ratios.put(FoodCategory.MEAT, (double) meat / total);
		ratios.put(FoodCategory.SEAFOOD, (double) seafood / total);
		ratios.put(FoodCategory.VEGETABLE, (double) vegetable / total);
		ratios.put(FoodCategory.CARB, (double) carb / total);

		List<Map.Entry<FoodCategory, Double>> active = new ArrayList<>();
		for (FoodCategory cat : FoodCategory.MAIN_CATEGORIES) {  // those who cat
			double ratio = ratios.get(cat);
			if (ratio >= MIN_REPRESENTATION) {
				active.add(Map.entry(cat, ratio));
			}
		}

		if (active.isEmpty()) {
			return PLAIN;
		}

		active.sort(Comparator.<Map.Entry<FoodCategory, Double>>comparingDouble(Map.Entry::getValue)
				.reversed()
				.thenComparingInt(e -> e.getKey().ordinal()));

		FoodCategory top = active.getFirst().getKey();
		double topRatio = active.getFirst().getValue();

		if (active.size() == 1) {
			return singleOf(top);
		}

		if (active.size() == 2) {
			if (topRatio >= TWO_GROUP_DOMINANCE) {
				return singleOf(top);
			}
			return pairOf(top, active.get(1).getKey());
		}

		if (active.size() == 3) {
			if (topRatio >= THREE_GROUP_DOMINANCE) {
				return singleOf(top);
			}
			return MIXED;
		}

		return HEAVENLY; // 99% of players will NOT make it here...
	}

	private static SandwichVariant singleOf(FoodCategory category) {
		return switch (category) {
			case MEAT -> MEAT;
			case SEAFOOD -> SEAFOOD;
			case VEGETABLE -> VEGETABLE;
			case CARB -> CARB;
			case SEASONING -> PLAIN;
		};
	}

	private static SandwichVariant pairOf(FoodCategory a, FoodCategory b) {
		FoodCategory first = a.ordinal() < b.ordinal() ? a : b;
		FoodCategory second = a.ordinal() < b.ordinal() ? b : a;
		if (first == FoodCategory.MEAT && second == FoodCategory.SEAFOOD) return MEAT_SEAFOOD;
		if (first == FoodCategory.MEAT && second == FoodCategory.VEGETABLE) return MEAT_VEGETABLE;
		if (first == FoodCategory.MEAT && second == FoodCategory.CARB) return MEAT_CARB;
		if (first == FoodCategory.SEAFOOD && second == FoodCategory.VEGETABLE) return SEAFOOD_VEGETABLE;
		if (first == FoodCategory.SEAFOOD && second == FoodCategory.CARB) return SEAFOOD_CARB;
		if (first == FoodCategory.VEGETABLE && second == FoodCategory.CARB) return VEGETABLE_CARB;
		return MIXED;
	}
}
