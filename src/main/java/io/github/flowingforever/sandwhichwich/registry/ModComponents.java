package io.github.flowingforever.sandwhichwich.registry;

import io.github.flowingforever.sandwhichwich.Sandwhichwich;
import io.github.flowingforever.sandwhichwich.food.SandwichData;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModComponents {
	public static final DataComponentType<SandwichData> SANDWICH_DATA = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			Sandwhichwich.id("sandwich_data"),
			DataComponentType.<SandwichData>builder()
					.persistent(SandwichData.CODEC)
					.networkSynchronized(SandwichData.STREAM_CODEC)
					.build()
	);

	private ModComponents() {
	}

	public static void register() {
        ItemComponentTooltipProviderRegistry.addAfter(DataComponents.DAMAGE, SANDWICH_DATA);
	}
}
