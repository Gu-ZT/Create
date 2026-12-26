package com.simibubi.create.content.decoration.copycat;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.foundation.model.BakedQuadHelper;

import net.createmod.catnip.render.SpriteShiftEntry;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class CopycatBarsModel extends CopycatModel {

	public CopycatBarsModel(BlockStateModel originalModel) {
		super(originalModel);
	}

	@Override
	protected boolean useAmbientOcclusion() {
		return false;
	}

	@Override
	protected List<BakedQuad> getCroppedQuads(BlockState state, @Nullable Direction side, RandomSource rand,
		BlockState material, List<BlockStateModelPart> materialParts) {
		BlockStateModel model = getModelOf(material);
		List<BlockStateModelPart> origParts = new ArrayList<>();
		delegate.collectParts(rand, origParts);
		List<BakedQuad> superQuads = collectQuads(origParts, side);

		Material.Baked particleMaterial = model.particleMaterial();
		TextureAtlasSprite targetSprite = particleMaterial != null ? particleMaterial.sprite() : null;

		boolean vertical = state.getOptionalValue(CopycatPanelBlock.FACING)
			.orElse(Direction.UP)
			.getAxis() == Axis.Y;

		if (side != null && (vertical || side.getAxis() == Axis.Y)) {
			List<BakedQuad> templateQuads = collectQuads(materialParts, null);
			for (BakedQuad quad : templateQuads) {
				if (quad.direction() != Direction.UP)
					continue;
				targetSprite = quad.materialInfo().sprite();
				break;
			}
		}

		if (targetSprite == null)
			return superQuads;

		List<BakedQuad> quads = new ArrayList<>();

		for (BakedQuad quad : superQuads) {
			TextureAtlasSprite original = quad.materialInfo().sprite();
			long[] newUvs = new long[4];
			for (int vertex = 0; vertex < 4; vertex++) {
				float u = targetSprite
					.getU(SpriteShiftEntry.getUnInterpolatedU(original, BakedQuadHelper.getU(quad, vertex)));
				float v = targetSprite
					.getV(SpriteShiftEntry.getUnInterpolatedV(original, BakedQuadHelper.getV(quad, vertex)));
				newUvs[vertex] = UVPair.pack(u, v);
			}
			quads.add(BakedQuadHelper.withSprite(quad, targetSprite, newUvs[0], newUvs[1], newUvs[2], newUvs[3]));
		}

		return quads;
	}

}
