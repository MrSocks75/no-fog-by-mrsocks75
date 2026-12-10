package dev.mrsocks.nofog;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** One ON/OFF button per fog, plus "All on", "All off" and "Done". */
public class FogSettingsScreen extends Screen {
	private static final int BUTTON_WIDTH = 150;
	private static final int BUTTON_HEIGHT = 20;
	private static final int FOOTER_BUTTON_WIDTH = 100;
	private static final int SPACING = 4;

	private final Screen parent;
	private final FogSettings settings = NoFogByMrSocksClient.settings();

	public FogSettingsScreen(Screen parent) {
		super(Component.translatable("nofogbymrsocks.screen.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
		layout.addTitleHeader(title, font);

		GridLayout grid = new GridLayout().spacing(SPACING);
		GridLayout.RowHelper rows = grid.createRowHelper(2);
		for (FogKind kind : FogKind.values()) {
			Component name = Component.translatable("nofogbymrsocks.fog." + kind.key());
			rows.addChild(CycleButton.onOffBuilder(settings.isVisible(kind))
					.create(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT, name,
							(button, show) -> settings.setVisible(kind, show)));
		}
		layout.addToContents(grid);

		GridLayout footer = new GridLayout().spacing(SPACING);
		GridLayout.RowHelper footerRow = footer.createRowHelper(3);
		footerRow.addChild(button(Component.translatable("nofogbymrsocks.screen.all_on"), () -> setAll(true)));
		footerRow.addChild(button(Component.translatable("nofogbymrsocks.screen.all_off"), () -> setAll(false)));
		footerRow.addChild(button(CommonComponents.GUI_DONE, this::onClose));
		layout.addToFooter(footer);

		layout.visitWidgets(this::addRenderableWidget);
		layout.arrangeElements();
	}

	private static Button button(Component label, Runnable action) {
		return Button.builder(label, button -> action.run()).width(FOOTER_BUTTON_WIDTH).build();
	}

	private void setAll(boolean show) {
		settings.setAllVisible(show);
		// The toggle buttons hold their own ON/OFF state, so build them again from the settings.
		rebuildWidgets();
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}

	// Called however the screen is left, including when something else replaces it.
	@Override
	public void removed() {
		settings.save();
	}
}
