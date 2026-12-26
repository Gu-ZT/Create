package com.simibubi.create.foundation.blockEntity.renderer;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.CachedRenderBBBlockEntity;

import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 26.4.1 RenderState-bridged base BlockEntityRenderer for Create block entities.
 */
public abstract class SafeBlockEntityRenderer<T extends BlockEntity>
	implements BlockEntityRenderer<T, SafeBlockEntityRenderer.SafeRenderState<T>> {

	public static class SafeRenderState<T extends BlockEntity> extends BlockEntityRenderState {
		public @Nullable T blockEntity;
		public float partialTicks;
	}

	@Override
	public SafeRenderState<T> createRenderState() {
		return new SafeRenderState<>();
	}

	@Override
	public void extractRenderState(
		T be,
		SafeRenderState<T> state,
		float partialTicks,
		Vec3 cameraPosition,
		@Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress
	) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.blockEntity = be;
		state.partialTicks = partialTicks;
	}

	@Override
	public final void submit(
		SafeRenderState<T> state,
		PoseStack ms,
		SubmitNodeCollector collector,
		CameraRenderState cameraRenderState
	) {
		T be = state.blockEntity;
		if (be == null || isInvalid(be))
			return;
		renderSafe(be, state.partialTicks, ms, collector, state.lightCoords, OverlayTexture.NO_OVERLAY);
	}

	protected abstract void renderSafe(
		T be,
		float partialTicks,
		PoseStack ms,
		SubmitNodeCollector collector,
		int light,
		int overlay
	);

	public boolean isInvalid(T be) {
		return !be.hasLevel() || be.getBlockState().getBlock() == Blocks.AIR;
	}

	public boolean shouldCullItem(Vec3 itemPos, Level level) {
		if (level instanceof PonderLevel)
			return false;
		// Frustum culling is handled at section/block-entity level by LevelExtractor in 26.4.1
		return false;
	}

	@Override
	public @NotNull AABB getRenderBoundingBox(@NotNull T blockEntity) {
		if (blockEntity instanceof CachedRenderBBBlockEntity cbe)
			return cbe.getRenderBoundingBox();

		return BlockEntityRenderer.super.getRenderBoundingBox(blockEntity);
	}
}
