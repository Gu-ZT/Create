package com.simibubi.create.content.schematics.client;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.simibubi.create.foundation.render.BlockEntityRenderHelper;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.levelWrappers.SchematicLevel;
import net.createmod.catnip.render.ShadedBlockSbbBuilder;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class SchematicRenderer {

	private static final ThreadLocal<ThreadLocalObjects> THREAD_LOCAL_OBJECTS = ThreadLocal.withInitial(ThreadLocalObjects::new);
	private static final BlockModelLighter LIGHTER = new BlockModelLighter();

	private final Map<RenderType, SuperByteBuffer> bufferCache = new LinkedHashMap<>(ChunkSectionLayer.values().length);
	private boolean changed;
	protected final SchematicLevel schematic;
	private final BlockPos anchor;
	private final List<BlockEntity> renderedBlockEntities = new ArrayList<>();
	private final BitSet shouldRenderBlockEntities = new BitSet();
	private final BitSet scratchErroredBlockEntities = new BitSet();

	public SchematicRenderer(SchematicLevel world) {
		this.anchor = world.anchor;
		this.schematic = world;
		this.changed = true;

		for (var renderedBlockEntity : schematic.getRenderedBlockEntities()) {
			renderedBlockEntities.add(renderedBlockEntity);
		}
		shouldRenderBlockEntities.set(0, renderedBlockEntities.size());
	}

	public void update() {
		changed = true;
	}

	public void render(PoseStack ms, SuperRenderTypeBuffer buffers) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null)
			return;
		if (changed)
			redraw();
		changed = false;

		bufferCache.forEach((layer, buffer) -> {
			buffer.renderInto(ms, buffers.getBuffer(layer));
		});
		scratchErroredBlockEntities.clear();
		BlockEntityRenderHelper.renderBlockEntities(renderedBlockEntities, shouldRenderBlockEntities, scratchErroredBlockEntities, null, schematic, ms, null, buffers, AnimationTickHolder.getPartialTicks());

		// Don't bother looping over errored BEs again.
		shouldRenderBlockEntities.andNot(scratchErroredBlockEntities);
	}

	protected void redraw() {
		bufferCache.clear();

		for (ChunkSectionLayer layer : ChunkSectionLayer.values()) {
			SuperByteBuffer buffer = drawLayer(layer);
			if (!buffer.isEmpty())
				bufferCache.put(toRenderType(layer), buffer);
		}
	}

	private static RenderType toRenderType(ChunkSectionLayer layer) {
		return switch (layer) {
			case SOLID -> RenderTypes.solidMovingBlock();
			case CUTOUT -> RenderTypes.cutoutMovingBlock();
			case TRANSLUCENT -> RenderTypes.translucentMovingBlock();
		};
	}

	protected SuperByteBuffer drawLayer(ChunkSectionLayer layer) {
		var modelSet = Minecraft.getInstance().getModelManager().getBlockStateModelSet();
		ThreadLocalObjects objects = THREAD_LOCAL_OBJECTS.get();

		PoseStack poseStack = objects.poseStack;
		RandomSource random = objects.random;
		BlockPos.MutableBlockPos mutableBlockPos = objects.mutableBlockPos;
		List<BlockStateModelPart> parts = objects.parts;
		QuadInstance quadInstance = objects.quadInstance;
		SchematicLevel renderWorld = schematic;
		BoundingBox bounds = renderWorld.getBounds();

		ShadedBlockSbbBuilder sbbBuilder = objects.sbbBuilder;
		sbbBuilder.begin();

		quadInstance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
		quadInstance.setLightCoords(LightCoordsUtil.FULL_BRIGHT);
		quadInstance.setColor(0xFFFFFFFF);

		renderWorld.renderMode = true;
		for (BlockPos localPos : BlockPos.betweenClosed(bounds.minX(), bounds.minY(), bounds.minZ(), bounds.maxX(), bounds.maxY(), bounds.maxZ())) {
			BlockPos pos = mutableBlockPos.setWithOffset(localPos, anchor);
			BlockState state = renderWorld.getBlockState(pos);

			if (state.getRenderShape() == RenderShape.MODEL) {
				BlockStateModel model = modelSet.get(state);
				long seed = state.getSeed(pos);
				random.setSeed(seed);
				parts.clear();
				model.collectParts(random, parts);

				poseStack.pushPose();
				poseStack.translate(localPos.getX(), localPos.getY(), localPos.getZ());
				PoseStack.Pose pose = poseStack.last();

				for (BlockStateModelPart part : parts) {
					for (Direction dir : Direction.values()) {
						for (BakedQuad quad : part.getQuads(dir)) {
							if (quad.materialInfo().layer() != layer)
								continue;
							LIGHTER.prepareQuadFlat(BlockAndTintGetter.EMPTY, state, pos, 0, quad, quadInstance);
							sbbBuilder.putBakedQuad(pose, quad, quadInstance);
						}
					}
					for (BakedQuad quad : part.getQuads(null)) {
						if (quad.materialInfo().layer() != layer)
							continue;
						LIGHTER.prepareQuadFlat(BlockAndTintGetter.EMPTY, state, pos, 0, quad, quadInstance);
						sbbBuilder.putBakedQuad(pose, quad, quadInstance);
					}
				}

				poseStack.popPose();
			}
		}
		renderWorld.renderMode = false;

		return sbbBuilder.end();
	}

	private static class ThreadLocalObjects {
		public final PoseStack poseStack = new PoseStack();
		public final RandomSource random = RandomSource.createThreadLocalInstance();
		public final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
		public final ShadedBlockSbbBuilder sbbBuilder = ShadedBlockSbbBuilder.create();
		public final List<BlockStateModelPart> parts = new ArrayList<>();
		public final QuadInstance quadInstance = new QuadInstance();
	}

}
