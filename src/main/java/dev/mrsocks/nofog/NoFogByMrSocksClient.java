package dev.mrsocks.nofog;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class NoFogByMrSocksClient implements ClientModInitializer {
	public static final String MOD_ID = "nofogbymrsocks";

	// Loaded with the class, so the rendering mixins can never see it missing.
	private static final FogSettings SETTINGS =
			FogSettings.load(FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".json"));

	/** The fog toggles shared by the settings screen and the rendering mixins. */
	public static FogSettings settings() {
		return SETTINGS;
	}

	@Override
	public void onInitializeClient() {
	}
}
