package com.simibubi.create.content.contraptions.render;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.tuple.Pair;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ClientContraption.RenderedBlocks;
import com.simibubi.create.foundation.render.BlockEntityRenderHelper;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.render.ShadedBlockSbbBuilder;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.render.SuperByteBufferCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class ContraptionEntityRenderer<C extends AbstractContraptionEntity>
	extends EntityRenderer<C, ContraptionEntityRenderer.ContraptionRenderState<C>> {

	public static final List<RenderType> CHUNK_LAYERS = List.of(
		RenderTypes.solidMovingBlock(),
		RenderTypes.cutoutMovingBlock(),
		RenderTypes.translucentMovingBlock()
	);
	public static final SuperByteBufferCache.Compartment<Pair<Contraption, RenderType>> CONTRAPTION = new SuperByteBufferCache.Compartment<>();
	private static final ThreadLocal<ThreadLocalObjects> THREAD_LOCAL_OBJECTS = ThreadLocal.withInitial(ThreadLocalObjects::new);
	private static final BlockModelLighter LIGHTER = new BlockModelLighter();

	public static class ContraptionRenderState<C extends AbstractContraptionEntity> extends EntityRenderState {
		public @Nullable C entity;
		public float partialTicks;
	}

	public ContraptionEntityRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public ContraptionRenderState<C> createRenderState() {
		return new ContraptionRenderState<>();
	}

	@Override
	public void extractRenderState(C entity, ContraptionRenderState<C> state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.entity = entity;
		state.partialTicks = partialTicks;
	}

	public static SuperByteBuffer getBuffer(Contraption contraption, VirtualRenderWorld renderWorld, RenderType renderType) {
		return SuperByteBufferCache.getInstance().get(CONTRAPTION, Pair.of(contraption, renderType), () -> buildStructureBuffer(contraption, renderWorld, renderType));
	}

	private static ChunkSectionLayer toSectionLayer(RenderType renderType) {
		if (renderType == RenderTypes.translucentMovingBlock())
			return ChunkSectionLayer.TRANSLUCENT;
		if (renderType == RenderTypes.cutoutMovingBlock())
			return ChunkSectionLayer.CUTOUT;
		return ChunkSectionLayer.SOLID;
	}

	private static SuperByteBuffer buildStructureBuffer(Contraption contraption, VirtualRenderWorld renderWorld, RenderType layer) {
		var modelSet = Minecraft.getInstance().getModelManager().getBlockStateModelSet();
		ThreadLocalObjects objects = THREAD_LOCAL_OBJECTS.get();

		PoseStack poseStack = objects.poseStack;
		RandomSource random = objects.random;
		QuadInstance quadInstance = objects.quadInstance;
		ChunkSectionLayer targetLayer = toSectionLayer(layer);
		var clientContraption = contraption.getOrCreateClientContraptionLazy();
		RenderedBlocks blocks = clientContraption.getRenderedBlocks();

		ShadedBlockSbbBuilder sbbBuilder = objects.sbbBuilder;
		sbbBuilder.begin();

		List<BlockStateModelPart> parts = new ArrayList<>();
		BlockAndTintGetter lightGetter = renderWorld instanceof BlockAndTintGetter btg ? btg : BlockAndTintGetter.EMPTY;

		for (BlockPos pos : blocks.positions()) {
			BlockState state = blocks.lookup().apply(pos);
			if (state.getRenderShape() == RenderShape.MODEL) {
				BlockStateModel model = modelSet.get(state);
				long randomSeed = state.getSeed(pos);
				random.setSeed(randomSeed);
				parts.clear();
				model.collectParts(random, parts);
				if (parts.isEmpty())
					continue;

				poseStack.pushPose();
				poseStack.translate(pos.getX(), pos.getY(), pos.getZ());
				PoseStack.Pose pose = poseStack.last();
				quadInstance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
				quadInstance.setLightCoords(LightCoordsUtil.getLightCoords(renderWorld, pos));
				quadInstance.setColor(0xFFFFFFFF);

				for (Direction dir : Direction.values()) {
					for (BlockStateModelPart part : parts) {
						for (BakedQuad quad : part.getQuads(dir)) {
							if (quad.materialInfo().layer() != targetLayer)
								continue;
							LIGHTER.prepareQuadFlat(lightGetter, state, pos, 0, quad, quadInstance);
							sbbBuilder.putBakedQuad(pose, quad, quadInstance);
						}
					}
				}
				for (BlockStateModelPart part : parts) {
					for (BakedQuad quad : part.getQuads(null)) {
						if (quad.materialInfo().layer() != targetLayer)
							continue;
						LIGHTER.prepareQuadFlat(lightGetter, state, pos, 0, quad, quadInstance);
						sbbBuilder.putBakedQuad(pose, quad, quadInstance);
					}
				}
				poseStack.popPose();
			}
		}

		return sbbBuilder.end();
	}

	@Override
	public boolean shouldRender(C entity, Frustum frustum, double cameraX, double cameraY,
		double cameraZ, float partialTick) {
		if (entity.getContraption() == null)
			return false;
		if (!entity.isAliveOrStale())
			return false;
		if (!entity.isReadyForRender())
			return false;

		return super.shouldRender(entity, frustum, cameraX, cameraY, cameraZ, partialTick);
	}

	@Override
	public void submit(ContraptionRenderState<C> state, PoseStack poseStack, SubmitNodeCollector collector,
		CameraRenderState cameraRenderState) {
		super.submit(state, poseStack, collector, cameraRenderState);

		C entity = state.entity;
		if (entity == null)
			return;

		Contraption contraption = entity.getContraption();
		if (contraption == null) {
			return;
		}

		Level level = entity.level();
		ClientContraption clientContraption = contraption.getOrCreateClientContraptionLazy();
		VirtualRenderWorld renderWorld = clientContraption.getRenderLevel();
		ContraptionMatrices matrices = clientContraption.getMatrices();
		matrices.setup(poseStack, entity);

		if (!VisualizationManager.supportsVisualization(level)) {
			for (RenderType renderType : CHUNK_LAYERS) {
				SuperByteBuffer sbb = getBuffer(contraption, renderWorld, renderType);
				if (!sbb.isEmpty()) {
					sbb.transform(matrices.getModel())
						.useLevelLight(level, matrices.getWorld())
						.submitInto(poseStack, collector, renderType);
				}
			}
		}

		var adjustRenderedBlockEntities = clientContraption.getAndAdjustShouldRenderBlockEntities();

		clientContraption.scratchErroredBlockEntities.clear();

		BlockEntityRenderHelper.renderBlockEntities(clientContraption.renderedBlockEntityView, adjustRenderedBlockEntities, clientContraption.scratchErroredBlockEntities, renderWorld, level, matrices.getModelViewProjection(), matrices.getLight(), collector, state.partialTicks);

		clientContraption.shouldRenderBlockEntities.andNot(clientContraption.scratchErroredBlockEntities);
		renderActors(level, renderWorld, contraption, matrices, collector);

		matrices.clear();
	}

	private static void renderActors(Level level, VirtualRenderWorld renderWorld, Contraption c,
		ContraptionMatrices matrices, SubmitNodeCollector buffer) {
		PoseStack m = matrices.getModel();

		for (Pair<StructureTemplate.StructureBlockInfo, MovementContext> actor : c.getActors()) {
			MovementContext context = actor.getRight();
			if (context == null)
				continue;
			if (context.world == null)
				context.world = level;
			StructureTemplate.StructureBlockInfo blockInfo = actor.getLeft();

			MovementBehaviour movementBehaviour = MovementBehaviour.REGISTRY.get(blockInfo.state());
			if (movementBehaviour != null) {
				if (c.isHiddenInPortal(blockInfo.pos()))
					continue;
				m.pushPose();
				TransformStack.of(m)
					.translate(blockInfo.pos());
				movementBehaviour.renderInContraption(context, renderWorld, matrices, buffer);
				m.popPose();
			}
		}
	}

	private static class ThreadLocalObjects {
		public final PoseStack poseStack = new PoseStack();
		public final RandomSource random = RandomSource.createThreadLocalInstance();
		public final ShadedBlockSbbBuilder sbbBuilder = ShadedBlockSbbBuilder.create();
		public final QuadInstance quadInstance = new QuadInstance();
	}
}
