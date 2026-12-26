package com.simibubi.create.content.equipment.zapper;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.CreateClient;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModel;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModelRenderer;
import com.simibubi.create.foundation.item.render.PartialItemModelRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ZapperItemRenderer extends CustomRenderedItemModelRenderer {

	private final ItemStackRenderState blockUsedRenderState = new ItemStackRenderState();

	@Override
	protected void render(ItemStack stack, CustomRenderedItemModel model, PartialItemModelRenderer renderer, ItemDisplayContext transformType,
		PoseStack ms, SubmitNodeCollector collector, int light, int overlay) {
		// Block indicator
		if (transformType == ItemDisplayContext.GUI && stack.has(AllDataComponents.SHAPER_BLOCK_USED))
			renderBlockUsed(stack, ms, collector, light, overlay);
	}

	private void renderBlockUsed(ItemStack stack, PoseStack ms, SubmitNodeCollector collector, int light, int overlay) {
		BlockState state = stack.get(AllDataComponents.SHAPER_BLOCK_USED);
		if (state == null)
			return;

		ms.pushPose();
		ms.translate(-0.3F, -0.45F, -0.0F);
		ms.scale(0.25F, 0.25F, 0.25F);
		Minecraft.getInstance()
			.getItemModelResolver()
			.updateForTopItem(blockUsedRenderState, new ItemStack(state.getBlock()), ItemDisplayContext.NONE, null, null, 0);
		blockUsedRenderState.submit(ms, collector, light, overlay, 0);
		ms.popPose();
	}

	protected float getAnimationProgress(float pt, boolean leftHanded, boolean mainHand) {
		float animation = CreateClient.ZAPPER_RENDER_HANDLER.getAnimation(mainHand ^ leftHanded, pt);
		return Math.clamp(animation * 5, 0, 1);
	}

}
