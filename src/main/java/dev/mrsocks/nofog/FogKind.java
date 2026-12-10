package dev.mrsocks.nofog;

import java.util.Locale;

/** The kinds of fog that have their own fog toggle. */
public enum FogKind {
	RENDER_DISTANCE,
	ATMOSPHERE,
	WATER,
	LAVA,
	POWDER_SNOW,
	BLINDNESS,
	DARKNESS;

	/** The name used in the settings file and in translation keys. Renaming a constant changes both. */
	public String key() {
		return name().toLowerCase(Locale.ROOT);
	}
}
