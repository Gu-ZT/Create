package com.simibubi.create.content.kinetics.belt;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity.CasingType;

import net.createmod.catnip.render.SpriteShiftEntry;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelProperty;

public class BeltModel extends DelegateBlockStateModel {

	public static final ModelProperty<CasingType> CASING_PROPERTY = new ModelProperty<>();
	public static final ModelProperty<Boolean> COVER_PROPERTY = new ModelProperty<>();

	private static final SpriteShiftEntry SPRITE_SHIFT = AllSpriteShifts.ANDESIDE_BELT_CASING;

	public BeltModel(BlockStateModel template) {
		super(template);
	}

	@Override
	public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		ModelData data = level.getModelData(pos);
		if (!data.has(CASING_PROPERTY))
			return super.particleMaterial(level, pos, state);
		CasingType type = data.get(CASING_PROPERTY);
		if (type == CasingType.NONE || type == CasingType.BRASS)
			return super.particleMaterial(level, pos, state);
		return new Material.Baked(AllSpriteShifts.ANDESITE_CASING.getOriginal(), false);
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource rand,
		List<BlockStateModelPart> parts) {
		ModelData extraData = level.getModelData(pos);
		if (!extraData.has(CASING_PROPERTY)) {
			super.collectParts(level, pos, state, rand, parts);
			return;
		}

		boolean cover = Boolean.TRUE.equals(extraData.get(COVER_PROPERTY));
		CasingType type = extraData.get(CASING_PROPERTY);
		boolean brassCasing = type == CasingType.BRASS;

		if (type == CasingType.NONE || (brassCasing && !cover)) {
			super.collectParts(level, pos, state, rand, parts);
			return;
		}

		List<BlockStateModelPart> collected = new ArrayList<>();
		super.collectParts(level, pos, state, rand, collected);

		if (cover) {
			boolean alongX = state.getValue(BeltBlock.HORIZONTAL_FACING)
				.getAxis() == Axis.X;
			BlockStateModel coverModel =
				(brassCasing ? alongX ? AllPartialModels.BRASS_BELT_COVER_X : AllPartialModels.BRASS_BELT_COVER_Z
					: alongX ? AllPartialModels.ANDESITE_BELT_COVER_X : AllPartialModels.ANDESITE_BELT_COVER_Z).get();
			if (coverModel != null)
				coverModel.collectParts(level, pos, state, rand, collected);
		}

		if (brassCasing) {
			parts.addAll(collected);
			return;
		}

		for (BlockStateModelPart part : collected) {
			parts.add(new ShiftedModelPart(part));
		}
	}

	private static BakedQuad shiftQuad(BakedQuad quad) {
		BakedQuad.MaterialInfo mat = quad.materialInfo();
		TextureAtlasSprite original = mat.sprite();
		if (original != SPRITE_SHIFT.getOriginal())
			return quad;

		long uv0 = shiftUv(quad.packedUV0());
		long uv1 = shiftUv(quad.packedUV1());
		long uv2 = shiftUv(quad.packedUV2());
		long uv3 = shiftUv(quad.packedUV3());

		BakedQuad.MaterialInfo shiftedMat = new BakedQuad.MaterialInfo(
			SPRITE_SHIFT.getTarget(),
			mat.layer(),
			mat.itemRenderType(),
			mat.itemGlintRenderType(),
			mat.itemGlintSpecialRenderType(),
			mat.tintIndex(),
			mat.shadeDirectionOverride(),
			mat.lightEmission(),
			mat.ambientOcclusion()
		);

		return new BakedQuad(
			quad.position0(),
			quad.position1(),
			quad.position2(),
			quad.position3(),
			uv0, uv1, uv2, uv3,
			quad.direction(),
			shiftedMat,
			quad.bakedNormals(),
			quad.bakedColors()
		);
	}

	private static long shiftUv(long packedUv) {
		float u = UVPair.unpackU(packedUv);
		float v = UVPair.unpackV(packedUv);
		return UVPair.pack(SPRITE_SHIFT.getTargetU(u), SPRITE_SHIFT.getTargetV(v));
	}

	private static final class ShiftedModelPart implements BlockStateModelPart {
		private final BlockStateModelPart delegate;

		private ShiftedModelPart(BlockStateModelPart delegate) {
			this.delegate = delegate;
		}

		@Override
		public List<BakedQuad> getQuads(@Nullable Direction side) {
			List<BakedQuad> original = delegate.getQuads(side);
			if (original.isEmpty())
				return original;
			List<BakedQuad> shifted = new ArrayList<>(original.size());
			for (BakedQuad quad : original) {
				shifted.add(shiftQuad(quad));
			}
			return shifted;
		}

		@Override
		public boolean useAmbientOcclusion() {
			return delegate.useAmbientOcclusion();
		}

		@Override
		public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial() {
			return delegate.particleMaterial();
		}

		@Override
		public int materialFlags() {
			return delegate.materialFlags();
		}
	}

}
