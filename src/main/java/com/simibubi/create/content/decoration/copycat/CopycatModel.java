package com.simibubi.create.content.decoration.copycat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.model.BakedModelWrapperWithData;

import net.createmod.catnip.data.Iterate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelData.Builder;
import net.neoforged.neoforge.model.data.ModelProperty;

public abstract class CopycatModel extends BakedModelWrapperWithData {

	public static final ModelProperty<BlockState> MATERIAL_PROPERTY = new ModelProperty<>();
	private static final ModelProperty<OcclusionData> OCCLUSION_PROPERTY = new ModelProperty<>();
	private static final ModelProperty<ModelData> WRAPPED_DATA_PROPERTY = new ModelProperty<>();
	private static final ModelProperty<Boolean> IS_EMISSIVE_PROPERTY = new ModelProperty<>();

	public CopycatModel(BlockStateModel originalModel) {
		super(originalModel);
	}

	protected boolean useAmbientOcclusion() {
		return true;
	}

	@Override
	protected Builder gatherModelData(Builder builder, BlockAndTintGetter world, BlockPos pos, BlockState state,
		ModelData blockEntityData) {
		BlockState material = getMaterial(blockEntityData);
		builder.with(MATERIAL_PROPERTY, material);

		if (!(state.getBlock() instanceof CopycatBlock copycatBlock))
			return builder;

		OcclusionData occlusionData = new OcclusionData();
		gatherOcclusionData(world, pos, state, material, occlusionData, copycatBlock);
		builder.with(OCCLUSION_PROPERTY, occlusionData);

		BlockStateModel materialModel = getModelOf(material);
		ModelData wrappedData = materialModel instanceof BakedModelWrapperWithData wrapper
			? wrapper.getModelData(
				new FilteredBlockAndTintGetter(world,
					targetPos -> copycatBlock.canConnectTexturesToward(world, pos, targetPos, state)),
				pos, material, ModelData.EMPTY)
			: ModelData.EMPTY;
		builder.with(WRAPPED_DATA_PROPERTY, wrappedData);

		boolean isEmissive = material.emissiveRendering();
		builder.with(IS_EMISSIVE_PROPERTY, isEmissive);

		return builder;
	}

	private void gatherOcclusionData(BlockAndTintGetter level, BlockPos pos, BlockState state, BlockState material,
		OcclusionData occlusionData, CopycatBlock copycatBlock) {
		MutableBlockPos mutablePos = new MutableBlockPos();
		for (Direction face : Iterate.directions) {
			MutableBlockPos neighbourPos = mutablePos.setWithOffset(pos, face);
			BlockState neighbourState = level.getBlockState(neighbourPos);
			if (state.supportsExternalFaceHiding()
				&& neighbourState.hidesNeighborFace(level, neighbourPos, state, face.getOpposite())) {
				occlusionData.occlude(face);
				continue;
			}

			if (!copycatBlock.canFaceBeOccluded(state, face))
				continue;
			if (!Block.shouldRenderFace(material, neighbourState, face))
				occlusionData.occlude(face);
		}
	}

	@Override
	public void collectParts(RandomSource rand, List<BlockStateModelPart> parts) {
		BlockState material = getMaterial(ModelData.EMPTY);
		BlockStateModel materialModel = getModelOf(material);
		List<BlockStateModelPart> materialParts = new ArrayList<>();
		materialModel.collectParts(rand, materialParts);

		QuadCollection.Builder builder = new QuadCollection.Builder();
		for (Direction side : Iterate.directions) {
			for (BakedQuad quad : getCroppedQuads(AllBlocks.COPYCAT_BASE.getDefaultState(), side, rand, material, materialParts)) {
				builder.addCulledFace(side, quad);
			}
		}
		for (BakedQuad quad : getCroppedQuads(AllBlocks.COPYCAT_BASE.getDefaultState(), null, rand, material, materialParts)) {
			builder.addUnculledFace(quad);
		}
		parts.add(new SimpleModelWrapper(builder.build(), useAmbientOcclusion(), materialModel.particleMaterial()));
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource rand,
		List<BlockStateModelPart> parts) {
		ModelData data = level.getModelData(pos);
		BlockState material = getMaterial(data);
		if (material == null) {
			super.collectParts(level, pos, state, rand, parts);
			return;
		}

		CopycatBlock copycatBlock = state.getBlock() instanceof CopycatBlock cb ? cb : null;
		OcclusionData occlusionData = new OcclusionData();
		BlockAndTintGetter filteredLevel = level;
		if (copycatBlock != null) {
			gatherOcclusionData(level, pos, state, material, occlusionData, copycatBlock);
			filteredLevel = new FilteredBlockAndTintGetter(level,
				targetPos -> copycatBlock.canConnectTexturesToward(level, pos, targetPos, state));
		}

		BlockStateModel materialModel = getModelOf(material);
		List<BlockStateModelPart> materialParts = new ArrayList<>();
		materialModel.collectParts(filteredLevel, pos, material, rand, materialParts);
		boolean isEmissive = material.emissiveRendering();

		QuadCollection.Builder builder = new QuadCollection.Builder();

		for (Direction side : Iterate.directions) {
			if (copycatBlock != null && copycatBlock.shouldFaceAlwaysRender(state, side))
				continue;
			if (occlusionData.isOccluded(side))
				continue;
			for (BakedQuad quad : getCroppedQuads(state, side, rand, material, materialParts)) {
				builder.addCulledFace(side, isEmissive ? withMaxEmissivity(quad) : quad);
			}
		}

		for (BakedQuad quad : getCroppedQuads(state, null, rand, material, materialParts)) {
			builder.addUnculledFace(isEmissive ? withMaxEmissivity(quad) : quad);
		}

		if (copycatBlock != null) {
			for (Direction nonOcclusionSide : Iterate.directions) {
				if (copycatBlock.shouldFaceAlwaysRender(state, nonOcclusionSide)) {
					for (BakedQuad quad : getCroppedQuads(state, nonOcclusionSide, rand, material, materialParts)) {
						builder.addUnculledFace(isEmissive ? withMaxEmissivity(quad) : quad);
					}
				}
			}
		}

		Material.Baked particle = materialModel.particleMaterial(filteredLevel, pos, material);
		parts.add(new SimpleModelWrapper(builder.build(), useAmbientOcclusion(), particle));
	}

	/**
	 * The returned list must not be mutated.
	 */
	protected abstract List<BakedQuad> getCroppedQuads(BlockState state, @Nullable Direction side, RandomSource rand,
		BlockState material, List<BlockStateModelPart> materialParts);

	protected static List<BakedQuad> collectQuads(List<BlockStateModelPart> parts, @Nullable Direction side) {
		if (parts.isEmpty())
			return Collections.emptyList();
		if (parts.size() == 1)
			return parts.get(0).getQuads(side);
		List<BakedQuad> quads = new ArrayList<>();
		for (BlockStateModelPart part : parts) {
			quads.addAll(part.getQuads(side));
		}
		return quads;
	}

	private static BakedQuad withMaxEmissivity(BakedQuad quad) {
		BakedQuad.MaterialInfo info = quad.materialInfo();
		if (info.lightEmission() == 15)
			return quad;
		BakedQuad.MaterialInfo emissiveInfo = new BakedQuad.MaterialInfo(
			info.sprite(),
			info.layer(),
			info.itemRenderType(),
			info.itemGlintRenderType(),
			info.itemGlintSpecialRenderType(),
			info.tintIndex(),
			info.shadeDirectionOverride(),
			15,
			info.ambientOcclusion()
		);
		return new BakedQuad(
			quad.position0(),
			quad.position1(),
			quad.position2(),
			quad.position3(),
			quad.packedUV0(),
			quad.packedUV1(),
			quad.packedUV2(),
			quad.packedUV3(),
			quad.direction(),
			emissiveInfo,
			quad.bakedNormals(),
			quad.bakedColors()
		);
	}

	@Override
	public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		BlockState material = getMaterial(level.getModelData(pos));
		return getModelOf(material).particleMaterial(level, pos, material);
	}

	@NotNull
	public static BlockState getMaterial(ModelData data) {
		BlockState material = data == null ? null : data.get(MATERIAL_PROPERTY);
		return material == null ? AllBlocks.COPYCAT_BASE.getDefaultState() : material;
	}

	public static BlockStateModel getModelOf(BlockState state) {
		return Minecraft.getInstance()
			.getModelManager()
			.getBlockStateModelSet()
			.get(state);
	}

	private static class OcclusionData {
		private final boolean[] occluded;

		public OcclusionData() {
			occluded = new boolean[6];
		}

		public void occlude(Direction face) {
			occluded[face.get3DDataValue()] = true;
		}

		public boolean isOccluded(Direction face) {
			return face != null && occluded[face.get3DDataValue()];
		}
	}

}
