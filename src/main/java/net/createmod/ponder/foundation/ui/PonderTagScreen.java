package net.createmod.ponder.foundation.ui;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.gui.AbstractSimiScreen;
import net.createmod.catnip.gui.ScreenOpener;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class PonderTagScreen extends AbstractSimiScreen {
	@Nullable
	private final Identifier tagId;

	public PonderTagScreen(@Nullable Identifier tagId) {
		super(Component.literal("Ponder Tag"));
		this.tagId = tagId;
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
		String label = tagId != null ? "Ponder tag (" + tagId + ") is disabled in this milestone build" : "Ponder is disabled in this milestone build";
		graphics.centeredText(font, Component.literal(label), width / 2, height / 2 - 10, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		ScreenOpener.openPreviousScreen(this, null);
	}
}
