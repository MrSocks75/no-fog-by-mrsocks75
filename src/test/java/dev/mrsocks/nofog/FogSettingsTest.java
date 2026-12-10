package dev.mrsocks.nofog;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FogSettingsTest {
	@TempDir
	Path folder;

	@Test
	void everyFogIsOffOnAFreshInstall() {
		FogSettings settings = FogSettings.load(folder.resolve("nofog.json"));

		for (FogKind kind : FogKind.values()) {
			assertFalse(settings.isVisible(kind), kind.name());
		}
	}

	@Test
	void turningOneFogOnLeavesTheOthersOff() {
		FogSettings settings = FogSettings.load(folder.resolve("nofog.json"));

		settings.setVisible(FogKind.WATER, true);

		for (FogKind kind : FogKind.values()) {
			assertEquals(kind == FogKind.WATER, settings.isVisible(kind), kind.name());
		}
	}

	@Test
	void allOnAndAllOffChangeEveryFog() {
		FogSettings settings = FogSettings.load(folder.resolve("nofog.json"));

		settings.setAllVisible(true);
		for (FogKind kind : FogKind.values()) {
			assertTrue(settings.isVisible(kind), kind.name());
		}

		settings.setAllVisible(false);
		for (FogKind kind : FogKind.values()) {
			assertFalse(settings.isVisible(kind), kind.name());
		}
	}

	@Test
	void savedChoicesAreStillThereAfterLoadingAgain() {
		Path file = folder.resolve("nofog.json");
		FogSettings settings = FogSettings.load(file);
		settings.setVisible(FogKind.LAVA, true);
		settings.setVisible(FogKind.DARKNESS, true);

		settings.save();
		FogSettings reloaded = FogSettings.load(file);

		for (FogKind kind : FogKind.values()) {
			boolean expected = kind == FogKind.LAVA || kind == FogKind.DARKNESS;
			assertEquals(expected, reloaded.isVisible(kind), kind.name());
		}
	}

	@Test
	void aBrokenFileGivesAllOffAndIsKeptUntilAToggleChanges() throws IOException {
		Path file = folder.resolve("nofog.json");
		Files.writeString(file, "{ \"water\": tru");

		FogSettings settings = FogSettings.load(file);
		settings.save();

		for (FogKind kind : FogKind.values()) {
			assertFalse(settings.isVisible(kind), kind.name());
		}
		assertEquals("{ \"water\": tru", Files.readString(file));

		settings.setVisible(FogKind.WATER, true);
		settings.save();

		assertTrue(FogSettings.load(file).isVisible(FogKind.WATER));
	}

	@Test
	void missingAndUnknownValuesDoNotDisturbTheOtherChoices() throws IOException {
		Path file = folder.resolve("nofog.json");
		Files.writeString(file, "{ \"water\": true, \"somethingNew\": true }");

		FogSettings settings = FogSettings.load(file);

		for (FogKind kind : FogKind.values()) {
			assertEquals(kind == FogKind.WATER, settings.isVisible(kind), kind.name());
		}
	}

	@Test
	void aValueThatIsNotTrueOrFalseIsTreatedAsOff() throws IOException {
		Path file = folder.resolve("nofog.json");
		Files.writeString(file, "{ \"water\": {}, \"darkness\": \"ture\", \"lava\": true }");

		FogSettings settings = FogSettings.load(file);

		assertFalse(settings.isVisible(FogKind.WATER));
		assertFalse(settings.isVisible(FogKind.DARKNESS));
		assertTrue(settings.isVisible(FogKind.LAVA));
	}

	@Test
	void savingToAPlaceThatCannotBeWrittenDoesNotThrow() throws IOException {
		Path blocker = Files.writeString(folder.resolve("not-a-folder"), "");
		FogSettings settings = FogSettings.load(blocker.resolve("nofog.json"));
		settings.setVisible(FogKind.WATER, true);

		assertDoesNotThrow(settings::save);
	}
}
