package net.createmod.ponder.foundation.ui;

import net.createmod.catnip.gui.AbstractSimiScreen;
import net.createmod.catnip.gui.ScreenOpener;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class PonderTagIndexScreen extends AbstractSimiScreen {
	public PonderTagIndexScreen() {
		super(Component.literal("Ponder Index"));
	}

	@Override
	protected void init() {
		super.init();
		addRenderableWidget(
			Button.builder(CommonComponents.GUI_BACK, b -> onClose())
				.bounds(width / 2 - 100, height / 2 + 20, 200, 20)
				.build()
		);
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		graphics.centeredText(font, Component.literal("Ponder is disabled in this milestone build"), width / 2, height / 2 - 10, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		ScreenOpener.openPreviousScreen(this, null);
	}
}
