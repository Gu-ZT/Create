package com.simibubi.create.foundation.item.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.render.RenderTypes;

import net.createmod.catnip.render.SuperBufferFactory;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public class PartialItemModelRenderer {

	private static final PartialItemModelRenderer INSTANCE = new PartialItemModelRenderer();

	private ItemStack stack;
	private ItemDisplayContext transformType;
	private PoseStack ms;
	private SubmitNodeCollector collector;
	private int overlay;

	public static PartialItemModelRenderer of(
		ItemStack stack,
		ItemDisplayContext transformType,
		PoseStack ms,
		SubmitNodeCollector collector,
		int overlay
	) {
		PartialItemModelRenderer instance = INSTANCE;
		instance.stack = stack;
		instance.transformType = transformType;
		instance.ms = ms;
		instance.collector = collector;
		instance.overlay = overlay;
		return instance;
	}

	public void render(BlockStateModel model, int light) {
		render(model, Sheets.translucentBlockItemSheet(), light);
	}

	public void renderSolid(BlockStateModel model, int light) {
		render(model, Sheets.cutoutBlockItemSheet(), light);
	}

	public void renderGlowing(BlockStateModel model, int light) {
		render(model, RenderTypes.itemGlowingTranslucent(), light);
	}

	public void renderSolidGlowing(BlockStateModel model, int light) {
		render(model, RenderTypes.itemGlowingSolid(), light);
	}

	public void render(BlockStateModel model, RenderType type, int light) {
		if (stack.isEmpty() || model == null || collector == null)
			return;

		ms.pushPose();
		ms.translate(-0.5D, -0.5D, -0.5D);
		SuperBufferFactory.getInstance()
			.createForBlock(model, Blocks.AIR.defaultBlockState())
			.light(light)
			.overlay(overlay)
			.submitInto(ms, collector, type);
		ms.popPose();
	}
}
