package com.simibubi.create.content.equipment.potatoCannon;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class PotatoProjectileRenderer extends EntityRenderer<PotatoProjectileEntity, PotatoProjectileRenderer.PotatoProjectileRenderState> {

	private final ItemModelResolver itemModelResolver;

	public PotatoProjectileRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.itemModelResolver = context.getItemModelResolver();
	}

	@Override
	public PotatoProjectileRenderState createRenderState() {
		return new PotatoProjectileRenderState();
	}

	@Override
	public void extractRenderState(PotatoProjectileEntity entity, PotatoProjectileRenderState state, float pt) {
		super.extractRenderState(entity, state, pt);
		state.entity = entity;
		state.yOffset = (float) (entity.getBoundingBox().getYsize() / 2 - 1 / 8f);
		ItemStack item = entity.getItem();
		if (!item.isEmpty()) {
			itemModelResolver.updateForNonLiving(state.item, item, ItemDisplayContext.GROUND, entity);
		} else {
			state.item.clear();
		}
	}

	@Override
	public void submit(PotatoProjectileRenderState state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.item.isEmpty() || state.entity == null)
			return;
		ms.pushPose();
		ms.translate(0, state.yOffset, 0);
		state.entity.getRenderMode()
			.transform(ms, state.entity, state.partialTick);

		state.item.submit(ms, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		ms.popPose();
	}

	public static class PotatoProjectileRenderState extends EntityRenderState {
		public final ItemStackRenderState item = new ItemStackRenderState();
		public float yOffset;
		@Nullable
		public PotatoProjectileEntity entity;
	}

}
