package io.github.flowingforever.sandwhichwich.food;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.flowingforever.sandwhichwich.Sandwhichwich;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import org.jspecify.annotations.NonNull;
import vectorwing.farmersdelight.common.registry.ModEffects;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public record SandwichData(
		List<ItemStack> ingredients,
		int meatCount,
		int seafoodCount,
		int vegetableCount,
		int carbCount,
		int seasoningCount,
		float balanceScore,
		int nourishmentTicks,
		SandwichVariant variant,
		int nutrition,
		float saturation
) implements TooltipProvider {
	public static final SandwichData EMPTY = new SandwichData(
			List.of(), 0, 0, 0, 0, 0, 0.0f, 0, SandwichVariant.PLAIN, 4, 2.4f
	);

	public static final Codec<SandwichData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			ItemStack.CODEC.listOf().fieldOf("ingredients").forGetter(SandwichData::ingredients),
			Codec.INT.fieldOf("meat_count").forGetter(SandwichData::meatCount),
			Codec.INT.fieldOf("seafood_count").forGetter(SandwichData::seafoodCount),
			Codec.INT.fieldOf("vegetable_count").forGetter(SandwichData::vegetableCount),
			Codec.INT.fieldOf("carb_count").forGetter(SandwichData::carbCount),
			Codec.INT.fieldOf("seasoning_count").forGetter(SandwichData::seasoningCount),
			Codec.FLOAT.fieldOf("balance_score").forGetter(SandwichData::balanceScore),
			Codec.INT.fieldOf("nourishment_ticks").forGetter(SandwichData::nourishmentTicks),
			SandwichVariant.CODEC.fieldOf("variant").forGetter(SandwichData::variant),
			Codec.INT.fieldOf("nutrition").forGetter(SandwichData::nutrition),
			Codec.FLOAT.fieldOf("saturation").forGetter(SandwichData::saturation)
	).apply(instance, SandwichData::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, SandwichData> STREAM_CODEC = new StreamCodec<>() {
		@Override
        @NonNull
		public SandwichData decode(@NonNull RegistryFriendlyByteBuf buf) {
			List<ItemStack> ingredients = ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf);
			int meat = ByteBufCodecs.VAR_INT.decode(buf);
			int seafood = ByteBufCodecs.VAR_INT.decode(buf);
			int vegetable = ByteBufCodecs.VAR_INT.decode(buf);
			int carb = ByteBufCodecs.VAR_INT.decode(buf);
			int seasoning = ByteBufCodecs.VAR_INT.decode(buf);
			float balance = ByteBufCodecs.FLOAT.decode(buf);
			int nourishment = ByteBufCodecs.VAR_INT.decode(buf);
			SandwichVariant variant = SandwichVariant.STREAM_CODEC.decode(buf);
			int nutrition = ByteBufCodecs.VAR_INT.decode(buf);
			float saturation = ByteBufCodecs.FLOAT.decode(buf);
			return new SandwichData(
					ingredients, meat, seafood, vegetable, carb, seasoning,
					balance, nourishment, variant, nutrition, saturation
			);
		}

		@Override
		public void encode(@NonNull RegistryFriendlyByteBuf buf, SandwichData data) {
			ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, data.ingredients());
			ByteBufCodecs.VAR_INT.encode(buf, data.meatCount());
			ByteBufCodecs.VAR_INT.encode(buf, data.seafoodCount());
			ByteBufCodecs.VAR_INT.encode(buf, data.vegetableCount());
			ByteBufCodecs.VAR_INT.encode(buf, data.carbCount());
			ByteBufCodecs.VAR_INT.encode(buf, data.seasoningCount());
			ByteBufCodecs.FLOAT.encode(buf, data.balanceScore());
			ByteBufCodecs.VAR_INT.encode(buf, data.nourishmentTicks());
			SandwichVariant.STREAM_CODEC.encode(buf, data.variant());
			ByteBufCodecs.VAR_INT.encode(buf, data.nutrition());
			ByteBufCodecs.FLOAT.encode(buf, data.saturation());
		}
	};

	private static final Comparator<ItemStack> CANONICAL_STACK_ORDER = Comparator
			.comparing((ItemStack stack) -> BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())
			.thenComparingInt(ItemStack::hashItemAndComponents)
			.thenComparingInt(ItemStack::getCount);

	public static SandwichData compute(List<ItemStack> baseItems, List<ItemStack> fillings) {
		int meat = 0;
		int seafood = 0;
		int vegetable = 0;
		int carb = 0;
		int seasoning = 0;

		List<ItemStack> sortedBases = new ArrayList<>(baseItems);
		sortedBases.sort(CANONICAL_STACK_ORDER);

		List<ItemStack> mergedIngredients = new ArrayList<>();
		for (ItemStack filling : fillings) {
			FoodCategory category = FoodClassifier.classify(filling);
			if (category == null) {
				continue;
			}
			switch (category) {
				case MEAT -> meat++;
				case SEAFOOD -> seafood++;
				case VEGETABLE -> vegetable++;
				case CARB -> carb++;
				case SEASONING -> seasoning++;
			}
			addMerged(mergedIngredients, filling);
		}
		mergedIngredients.sort(CANONICAL_STACK_ORDER);

		float rawNutrition = 0.0f;
		float rawSaturation = 0.0f;

		// oh bread (and ummm tortillas i guess...) How joyous...
		for (ItemStack base : sortedBases) {
			FoodProperties baseFood = base.get(DataComponents.FOOD);
			if (baseFood != null) {
				rawNutrition += baseFood.nutrition() * 0.4f;
				rawSaturation += baseFood.saturation() * 0.35f;
			} else {
				rawNutrition += 1.5f;
				rawSaturation += 1.0f;
			}
		}

		for (ItemStack merged : mergedIngredients) {
			int count = merged.getCount();
			FoodProperties food = merged.get(DataComponents.FOOD);
			if (food != null) {
				rawNutrition += food.nutrition() * 0.85f * count;
				rawSaturation += food.saturation() * 0.85f * count;
			} else {
				rawNutrition += 1.0f * count;
				rawSaturation += 0.6f * count;
			}
		}

		int mainTotal = meat + seafood + vegetable + carb;
		int distinctGroups = (meat > 0 ? 1 : 0)
				+ (seafood > 0 ? 1 : 0)
				+ (vegetable > 0 ? 1 : 0)
				+ (carb > 0 ? 1 : 0);

		float balanceScore;
		if (mainTotal == 0) {
			balanceScore = 0.10f;
		} else {
			double pMeat = (double) meat / mainTotal;
			double pSeafood = (double) seafood / mainTotal;
			double pVeg = (double) vegetable / mainTotal;
			double pCarb = (double) carb / mainTotal;
			double deviation = Math.abs(pMeat - 0.25)
					+ Math.abs(pSeafood - 0.25)
					+ Math.abs(pVeg - 0.25)
					+ Math.abs(pCarb - 0.25);
			balanceScore = (float) Math.clamp(1.0 - 0.5 * deviation, 0.10, 1.0);
		}

		SandwichVariant variant = SandwichVariant.fromCounts(meat, seafood, vegetable, carb);

		int finalNutrition = Math.clamp(Math.round(rawNutrition * (0.85f + 0.30f * balanceScore)), 2, 20);
		float saturationMultiplier = 0.55f + 1.15f * balanceScore;
		float finalSaturation = Math.clamp(rawSaturation * saturationMultiplier, 1.0f, 28.0f);

		int nourishmentTicks = 0;
		if (distinctGroups >= 2) {
			float rawTicks = 600.0f * balanceScore * distinctGroups * (1.0f + 0.125f * fillings.size());
			nourishmentTicks = Math.clamp(Math.round(rawTicks / 20.0f) * 20L, 400, 7200);
		}

		return new SandwichData(
				List.copyOf(mergedIngredients),
				meat, seafood, vegetable, carb, seasoning,
				balanceScore,
				nourishmentTicks,
				variant,
				finalNutrition,
				finalSaturation
		);
	}

	private static void addMerged(List<ItemStack> list, ItemStack incoming) {
		ItemStack single = incoming.copyWithCount(1);
        for (ItemStack itemStack : list) {
            if (ItemStack.isSameItemSameComponents(itemStack, single)) {
                itemStack.grow(1);
                return;
            }
        }
		list.add(single);
	}

	public int totalMainCount() {
		return meatCount + seafoodCount + vegetableCount + carbCount;
	}

	public int countOf(FoodCategory category) {
		return switch (category) {
			case MEAT -> meatCount;
			case SEAFOOD -> seafoodCount;
			case VEGETABLE -> vegetableCount;
			case CARB -> carbCount;
			case SEASONING -> seasoningCount;
		};
	}

	public int percentageOf(FoodCategory category) {
		int total = totalMainCount();
		if (total <= 0 || !category.isMainCategory()) {
			return 0;
		}
		return Math.round(100.0f * countOf(category) / total);
	}

	public FoodProperties toFoodProperties() {
		return new FoodProperties(nutrition, saturation, false);
	}

	public Consumable toConsumable() {
		Consumable.Builder builder = Consumable.builder()
				.consumeSeconds(balanceScore >= 0.75f ? 1.2f : 1.6f)
				.animation(ItemUseAnimation.EAT);
		for (EffectEntry entry : collectEffects()) {
			builder.onConsume(new ApplyStatusEffectsConsumeEffect(
					new MobEffectInstance(entry.instance()),
					entry.probability()
			));
		}
		return builder.build();
	}

	private List<EffectEntry> collectEffects() {
		Map<Holder<MobEffect>, EffectEntry> effects = new LinkedHashMap<>();
		if (nourishmentTicks > 0) {
			effects.put(ModEffects.NOURISHMENT, new EffectEntry(
					new MobEffectInstance(ModEffects.NOURISHMENT, nourishmentTicks, 0),
					1.0f
			));
		}

		for (ItemStack ingredient : ingredients) {
			Consumable consumable = ingredient.get(DataComponents.CONSUMABLE);
			if (consumable == null) {
				continue;
			}
			for (ConsumeEffect consumeEffect : consumable.onConsumeEffects()) {
				if (consumeEffect instanceof ApplyStatusEffectsConsumeEffect(
                        List<MobEffectInstance> effects1, float probability
                )) {
                    for (MobEffectInstance instance : effects1) {
						EffectEntry candidate = new EffectEntry(new MobEffectInstance(instance), probability);
						effects.merge(instance.getEffect(), candidate, EffectEntry::pickStronger);
					}
				}
			}
		}

		return List.copyOf(effects.values());
	}

	private record EffectEntry(MobEffectInstance instance, float probability) {
		private static EffectEntry pickStronger(EffectEntry existing, EffectEntry incoming) {
			int ampCmp = Integer.compare(incoming.instance.getAmplifier(), existing.instance.getAmplifier());
			if (ampCmp != 0) {
				return ampCmp > 0 ? incoming : existing;
			}
			int durCmp = Integer.compare(incoming.instance.getDuration(), existing.instance.getDuration());
			if (durCmp != 0) {
				return durCmp > 0 ? incoming : existing;
			}
			return incoming.probability > existing.probability ? incoming : existing;
		}
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (!(obj instanceof SandwichData(
                List<ItemStack> i, int count, int sc, int vc, int cc,
                int ssc, float score, int ticks, SandwichVariant v, int n, float s
        ))) return false;
		return meatCount == count // is there a better way to make all these comparisons ? probably
				&& seafoodCount == sc
				&& vegetableCount == vc
				&& carbCount == cc
				&& seasoningCount == ssc
				&& Float.compare(balanceScore, score) == 0
				&& nourishmentTicks == ticks
				&& variant == v
				&& nutrition == n
				&& Float.compare(saturation, s) == 0
				&& ItemStack.listMatches(ingredients, i); // i do Not care if it's deprecated If it works It works
	}

	@Override
	public int hashCode() {
		int result = ItemStack.hashStackList(ingredients); // mojang you are cruel to me
		result = 31 * result + Objects.hash(
				meatCount, seafoodCount, vegetableCount, carbCount, seasoningCount,
				balanceScore, nourishmentTicks, variant, nutrition, saturation
		);
		return result;
	}

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltip, TooltipFlag flag, DataComponentGetter components) {
        if (ingredients.isEmpty()) {
            tooltip.accept(Component.translatable("tooltip." + Sandwhichwich.MOD_ID + ".empty")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        for (EffectEntry entry : collectEffects()) {
            MobEffectInstance effect = entry.instance();
            if (effect.getEffect().equals(ModEffects.NOURISHMENT)) {
                tooltip.accept(Component.translatable(
                        "tooltip." + Sandwhichwich.MOD_ID + ".nourishment",
                        formatDuration(effect.getDuration())
                ).withStyle(ChatFormatting.GOLD));
            } else {
                MutableComponent name = effect.getEffect().value().getDisplayName().copy();
                if (effect.getAmplifier() > 0) {
                    name = Component.translatable(
                            "potion.withAmplifier",
                            name,
                            Component.translatable("potion.potency." + effect.getAmplifier())
                    );
                }
                if (effect.getDuration() > 20) {
                    name = Component.translatable("potion.withDuration", name, formatDuration(effect.getDuration()));
                }
                tooltip.accept(name.withStyle(effect.getEffect().value().getCategory().getTooltipFormatting()));
            }
        }

        if (totalMainCount() > 0) {
            for (FoodCategory category : FoodCategory.MAIN_CATEGORIES) {
                int pct = percentageOf(category);
                if (pct > 0) {
                    tooltip.accept(Component.literal("  ")
                            .append(category.displayName())
                            .append(Component.literal(": " + pct + "%").withStyle(ChatFormatting.GRAY)));
                }
            }
        }

        tooltip.accept(Component.translatable("tooltip." + Sandwhichwich.MOD_ID + ".ingredients")
                .withStyle(ChatFormatting.DARK_GRAY));
        for (ItemStack ingredient : ingredients) {
            Component line = ingredient.getCount() > 1
                    ? Component.literal("  " + ingredient.getCount() + "x ")
                    .append(ingredient.getHoverName())
                    .withStyle(ChatFormatting.GRAY)
                    : Component.literal("  ")
                    .append(ingredient.getHoverName())
                    .withStyle(ChatFormatting.GRAY);
            tooltip.accept(line);
        }
    }

    private String formatDuration(int ticks) {
        int totalSeconds = Math.max(0, ticks / 20);
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
}
