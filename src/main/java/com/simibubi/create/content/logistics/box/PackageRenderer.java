package com.simibubi.create.content.logistics.box;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public class PackageRenderer extends EntityRenderer<PackageEntity, PackageRenderer.PackageRenderState> {

	public static class PackageRenderState extends EntityRenderState {
		public ItemStack box = ItemStack.EMPTY;
		public float yRot;
		public int entityId;
		public boolean skipRender;
	}

	public PackageRenderer(Context pContext) {
		super(pContext);
		shadowRadius = 0.5f;
	}

	@Override
	public PackageRenderState createRenderState() {
		return new PackageRenderState();
	}

	@Override
	public void extractRenderState(PackageEntity entity, PackageRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.skipRender = VisualizationManager.supportsVisualization(entity.level());
		ItemStack box = entity.box;
		if (box.isEmpty() || !PackageItem.isPackage(box))
			box = AllBlocks.CARDBOARD_BLOCK.asStack();
		state.box = box;
		state.yRot = entity.getYRot(partialTicks);
		state.entityId = entity.getId();
	}

	@Override
	public void submit(PackageRenderState state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
		if (!state.skipRender) {
			PartialModel model = AllPartialModels.PACKAGES.get(BuiltInRegistries.ITEM.getKey(state.box.getItem()));
			renderBox(state.entityId, state.yRot, ms, collector, state.lightCoords, model);
		}
		super.submit(state, ms, collector, cameraRenderState);
	}

	public static void renderBox(int entityId, float yaw, PoseStack ms, SubmitNodeCollector collector, int light,
		PartialModel model) {
		if (model == null)
			return;
		SuperByteBuffer sbb = CachedBuffers.partial(model, Blocks.AIR.defaultBlockState());
		sbb.translate(-.5, 0, -.5)
			.rotateCentered(-AngleHelper.rad(yaw + 90), Direction.UP)
			.light(light)
			.nudge(entityId);
		sbb.submitInto(ms, collector, RenderTypes.solidMovingBlock());
	}

}
