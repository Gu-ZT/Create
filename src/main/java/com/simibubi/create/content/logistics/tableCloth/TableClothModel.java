package com.simibubi.create.content.logistics.tableCloth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.model.BakedModelWrapperWithData;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.render.SpriteShiftEntry;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelData.Builder;

public class TableClothModel extends BakedModelWrapperWithData {

	private static final Map<TableClothBlock, List<BlockStateModelPart>> CORNERS = new HashMap<>();

	public TableClothModel(BlockStateModel originalModel) {
		super(originalModel);
	}

	public static void reload() {
		CORNERS.clear();
	}

	private BlockStateModelPart getCorner(TableClothBlock block, int corner, RandomSource rand) {
		if (!CORNERS.containsKey(block)) {
			Material.Baked particleMat = particleMaterial();
			TextureAtlasSprite targetSprite = particleMat.sprite();
			List<BlockStateModelPart> list = new ArrayList<>();

			for (PartialModel pm : List.of(AllPartialModels.TABLE_CLOTH_SW, AllPartialModels.TABLE_CLOTH_NW,
				AllPartialModels.TABLE_CLOTH_NE, AllPartialModels.TABLE_CLOTH_SE))
				list.add(buildCornerPart(rand, particleMat, targetSprite, pm));

			CORNERS.put(block, list);
		}

		return CORNERS.get(block)
			.get(corner);
	}

	private BlockStateModelPart buildCornerPart(RandomSource rand, Material.Baked particleMat,
		TextureAtlasSprite targetSprite, PartialModel pm) {
		QuadCollection.Builder builder = new QuadCollection.Builder();
		BlockStateModel model = pm.get();
		if (model != null) {
			List<BlockStateModelPart> parts = new ArrayList<>();
			model.collectParts(rand, parts);
			for (BlockStateModelPart part : parts) {
				for (BakedQuad quad : part.getQuads(null)) {
					builder.addUnculledFace(remapQuad(quad, targetSprite));
				}
				for (Direction d : Direction.values()) {
					for (BakedQuad quad : part.getQuads(d)) {
						builder.addCulledFace(d, remapQuad(quad, targetSprite));
					}
				}
			}
		}
		return new SimpleModelWrapper(builder.build(), false, particleMat);
	}

	private static BakedQuad remapQuad(BakedQuad quad, TextureAtlasSprite targetSprite) {
		BakedQuad.MaterialInfo origInfo = quad.materialInfo();
		TextureAtlasSprite original = origInfo.sprite();
		long[] uvs = new long[4];
		for (int v = 0; v < 4; v++) {
			long packed = quad.packedUV(v);
			float newU = targetSprite.getU(SpriteShiftEntry.getUnInterpolatedU(original, UVPair.unpackU(packed)));
			float newV = targetSprite.getV(SpriteShiftEntry.getUnInterpolatedV(original, UVPair.unpackV(packed)));
			uvs[v] = UVPair.pack(newU, newV);
		}
		BakedQuad.MaterialInfo newInfo = new BakedQuad.MaterialInfo(
			targetSprite,
			origInfo.layer(),
			origInfo.itemRenderType(),
			origInfo.itemGlintRenderType(),
			origInfo.itemGlintSpecialRenderType(),
			origInfo.tintIndex(),
			origInfo.shadeDirectionOverride(),
			origInfo.lightEmission(),
			origInfo.ambientOcclusion()
		);
		return new BakedQuad(
			quad.position0(), quad.position1(), quad.position2(), quad.position3(),
			uvs[0], uvs[1], uvs[2], uvs[3],
			quad.direction(), newInfo
		);
	}

	@Override
	protected Builder gatherModelData(Builder builder, BlockAndTintGetter world, BlockPos pos, BlockState state,
									  ModelData blockEntityData) {
		return builder;
	}

	@Override
	public void collectParts(BlockAndTintGetter world, BlockPos pos, BlockState state, RandomSource rand,
		List<BlockStateModelPart> parts) {
		super.collectParts(world, pos, state, rand, parts);
		if (!(state.getBlock() instanceof TableClothBlock dcb))
			return;
		for (Direction side : Iterate.horizontalDirections) {
			Direction cw = side.getClockWise();
			if (Block.shouldRenderFace(state, world.getBlockState(pos.relative(cw)), cw)) {
				parts.add(getCorner(dcb, side.get2DDataValue(), rand));
			}
		}
	}

}
