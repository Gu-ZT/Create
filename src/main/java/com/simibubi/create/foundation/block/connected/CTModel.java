package com.simibubi.create.foundation.block.connected;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour.CTContext;
import com.simibubi.create.foundation.model.BakedModelWrapperWithData;
import com.simibubi.create.foundation.model.BakedQuadHelper;

import net.createmod.catnip.data.Iterate;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelData.Builder;
import net.neoforged.neoforge.model.data.ModelProperty;

public class CTModel extends BakedModelWrapperWithData {

	private static final ModelProperty<CTData> CT_PROPERTY = new ModelProperty<>();

	private final ConnectedTextureBehaviour behaviour;

	public CTModel(BlockStateModel originalModel, ConnectedTextureBehaviour behaviour) {
		super(originalModel);
		this.behaviour = behaviour;
	}

	@Override
	protected ModelData.Builder gatherModelData(Builder builder, BlockAndTintGetter world, BlockPos pos, BlockState state,
		ModelData blockEntityData) {
		return builder.with(CT_PROPERTY, createCTData(world, pos, state));
	}

	protected CTData createCTData(BlockAndTintGetter world, BlockPos pos, BlockState state) {
		CTData data = new CTData();
		MutableBlockPos mutablePos = new MutableBlockPos();
		for (Direction face : Iterate.directions) {
			BlockState actualState = world.getBlockState(pos);
			if (!behaviour.buildContextForOccludedDirections()
				&& !Block.shouldRenderFace(state, world.getBlockState(mutablePos.setWithOffset(pos, face)), face)
				&& !(actualState.getBlock() instanceof CopycatBlock ufb
					&& !ufb.canFaceBeOccluded(actualState, face)))
				continue;
			CTType dataType = behaviour.getDataType(world, pos, state, face);
			if (dataType == null)
				continue;
			CTContext context = behaviour.buildContext(world, pos, state, face, dataType.getContextRequirement());
			data.put(face, dataType.getTextureIndex(context));
		}
		return data;
	}

	@Override
	public void collectParts(
		BlockAndTintGetter level,
		BlockPos pos,
		BlockState state,
		RandomSource rand,
		List<BlockStateModelPart> parts
	) {
		List<BlockStateModelPart> originalParts = new ArrayList<>();
		super.collectParts(level, pos, state, rand, originalParts);
		if (originalParts.isEmpty())
			return;

		CTData data = createCTData(level, pos, state);
		for (BlockStateModelPart part : originalParts) {
			parts.add(transformPart(part, state, rand, data));
		}
	}

	private BlockStateModelPart transformPart(BlockStateModelPart part, BlockState state, RandomSource rand, CTData data) {
		QuadCollection.Builder builder = new QuadCollection.Builder();
		boolean changed = false;

		for (Direction side : Iterate.directions) {
			for (BakedQuad quad : part.getQuads(side)) {
				BakedQuad transformed = transformQuad(quad, state, rand, data);
				if (transformed != quad)
					changed = true;
				builder.addCulledFace(side, transformed);
			}
		}
		for (BakedQuad quad : part.getQuads(null)) {
			BakedQuad transformed = transformQuad(quad, state, rand, data);
			if (transformed != quad)
				changed = true;
			builder.addUnculledFace(transformed);
		}

		if (!changed)
			return part;
		return new SimpleModelWrapper(builder.build(), part.useAmbientOcclusion(), part.particleMaterial());
	}

	private BakedQuad transformQuad(BakedQuad quad, BlockState state, RandomSource rand, CTData data) {
		int index = data.get(quad.direction());
		if (index == -1)
			return quad;

		TextureAtlasSprite sprite = quad.materialInfo().sprite();
		CTSpriteShiftEntry spriteShift = behaviour.getShift(state, rand, quad.direction(), sprite);
		if (spriteShift == null)
			return quad;
		if (sprite != spriteShift.getOriginal())
			return quad;

		long[] newUvs = new long[4];
		for (int vertex = 0; vertex < 4; vertex++) {
			float u = BakedQuadHelper.getU(quad, vertex);
			float v = BakedQuadHelper.getV(quad, vertex);
			newUvs[vertex] = UVPair.pack(
				spriteShift.getTargetU(u, index),
				spriteShift.getTargetV(v, index)
			);
		}

		return BakedQuadHelper.withSprite(quad, spriteShift.getTarget(), newUvs[0], newUvs[1], newUvs[2], newUvs[3]);
	}

	private static class CTData {
		private final int[] indices;

		public CTData() {
			indices = new int[6];
			Arrays.fill(indices, -1);
		}

		public void put(Direction face, int texture) {
			indices[face.get3DDataValue()] = texture;
		}

		public int get(Direction face) {
			return indices[face.get3DDataValue()];
		}
	}

}
