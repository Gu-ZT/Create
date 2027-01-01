package com.simibubi.create.foundation.item.render;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 26.4.1 base class for Create's custom animated item model renderers (replaces 1.21.1 BlockEntityWithoutLevelRenderer).
 */
public abstract class CustomRenderedItemModelRenderer {

	public void renderByItem(
		ItemStack stack,
		ItemDisplayContext transformType,
		PoseStack ms,
		SubmitNodeCollector collector,
		int light,
		int overlay
	) {
		renderByItem(stack, null, transformType, ms, collector, light, overlay);
	}

	public void renderByItem(
		ItemStack stack,
		CustomRenderedItemModel model,
		ItemDisplayContext transformType,
		PoseStack ms,
		SubmitNodeCollector collector,
		int light,
		int overlay
	) {
		PartialItemModelRenderer renderer = PartialItemModelRenderer.of(stack, transformType, ms, collector, overlay);
		ms.pushPose();
		ms.translate(0.5F, 0.5F, 0.5F);
		render(stack, model, renderer, transformType, ms, collector, light, overlay);
		ms.popPose();
	}

	protected abstract void render(
		ItemStack stack,
		CustomRenderedItemModel model,
		PartialItemModelRenderer renderer,
		ItemDisplayContext transformType,
		PoseStack ms,
		SubmitNodeCollector collector,
		int light,
		int overlay
	);
}
