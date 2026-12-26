package net.createmod.catnip.gui.element;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public abstract class StencilElement extends AbstractRenderElement {
	@Override
	public void render(GuiGraphicsExtractor graphics) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		renderStencil(graphics);
		renderElement(graphics);
		graphics.pose().popMatrix();
	}

	protected abstract void renderStencil(GuiGraphicsExtractor graphics);

	protected abstract void renderElement(GuiGraphicsExtractor graphics);
}
