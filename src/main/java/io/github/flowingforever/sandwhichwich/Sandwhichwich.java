package io.github.flowingforever.sandwhichwich;

import io.github.flowingforever.sandwhichwich.registry.ModComponents;
import io.github.flowingforever.sandwhichwich.registry.ModItems;
import io.github.flowingforever.sandwhichwich.registry.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Sandwhichwich implements ModInitializer {
	public static final String MOD_ID = "sandwhichwich";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModComponents.register();
		ModItems.register();
		ModRecipes.register();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
