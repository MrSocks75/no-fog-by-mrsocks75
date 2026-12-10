package dev.mrsocks.nofog;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Set;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The player's fog toggles and the JSON file that remembers them. A fog that is "visible" has its
 * toggle ON; every fog is OFF until the player says otherwise.
 *
 * <p>Deliberately free of Minecraft classes, so it can be tested without starting the game and the
 * settings screen can be replaced without changing what is saved.
 */
public final class FogSettings {
	private static final Logger LOGGER = LoggerFactory.getLogger(NoFogByMrSocksClient.MOD_ID);

	private final Path file;
	private final Set<FogKind> visible = EnumSet.noneOf(FogKind.class);
	// Only a real change is written, so a file with a typo in it survives until the player picks something.
	private boolean changed;

	private FogSettings(Path file) {
		this.file = file;
	}

	/** Reads the toggles from {@code file}. A missing or unreadable file gives all OFF. */
	public static FogSettings load(Path file) {
		FogSettings settings = new FogSettings(file);
		try {
			JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			for (FogKind kind : FogKind.values()) {
				JsonElement value = json.get(kind.key());
				if (value == null) {
					continue;
				}
				if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
					LOGGER.warn("{} in {} should be true or false, so that fog is off", kind.key(), file);
				} else if (value.getAsBoolean()) {
					settings.visible.add(kind);
				}
			}
		} catch (NoSuchFileException e) {
			// First start: nothing has been saved yet.
		} catch (IOException | JsonParseException | IllegalStateException e) {
			LOGGER.warn("Could not read {}, so every fog is off", file, e);
		}
		return settings;
	}

	public boolean isVisible(FogKind kind) {
		return visible.contains(kind);
	}

	public void setVisible(FogKind kind, boolean show) {
		changed |= show ? visible.add(kind) : visible.remove(kind);
	}

	public void setAllVisible(boolean show) {
		for (FogKind kind : FogKind.values()) {
			setVisible(kind, show);
		}
	}

	/** Writes the toggles if any changed since the last save. Failures are logged, never thrown. */
	public void save() {
		if (!changed) {
			return;
		}
		JsonObject json = new JsonObject();
		for (FogKind kind : FogKind.values()) {
			json.addProperty(kind.key(), isVisible(kind));
		}
		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(json));
			changed = false;
		} catch (IOException e) {
			LOGGER.warn("Could not save {}", file, e);
		}
	}
}
