package io.github.flowingforever.sandwhichwich.compat;

import net.fabricmc.loader.api.FabricLoader;

public final class CulturalDelightsCompat {
	public static final String MOD_ID = "culturaldelights";

	private static final boolean LOADED = FabricLoader.getInstance().isModLoaded(MOD_ID);

	private CulturalDelightsCompat() {
	}

	public static boolean isLoaded() {
		return LOADED;
	}
}
