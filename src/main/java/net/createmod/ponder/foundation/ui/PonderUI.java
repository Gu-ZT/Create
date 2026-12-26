package net.createmod.ponder.foundation.ui;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.gui.AbstractSimiScreen;
import net.createmod.catnip.gui.ScreenOpener;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class PonderUI extends AbstractSimiScreen {
	@Nullable
	private final Identifier subject;

	protected PonderUI(@Nullable Identifier subject) {
		super(Component.literal("Ponder"));
		this.subject = subject;
	}

	public static PonderUI of(Identifier id) {
		return new PonderUI(id);
	}

	public static PonderUI of(ItemStack item) {
		return new PonderUI(null);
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
		String label = subject != null ? "Ponder (" + subject + ") is disabled in this milestone build" : "Ponder is disabled in this milestone build";
		graphics.centeredText(font, Component.literal(label), width / 2, height / 2 - 10, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		ScreenOpener.openPreviousScreen(this, null);
	}
}
