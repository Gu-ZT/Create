package com.simibubi.create.content.trains.track;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

import org.joml.Vector3f;

import com.simibubi.create.foundation.model.BakedQuadHelper;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.neoforged.neoforge.model.data.ModelData;

public class TrackModel extends DelegateBlockStateModel {

	public TrackModel(BlockStateModel originalModel) {
		super(originalModel);
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource rand,
		List<BlockStateModelPart> parts) {
		List<BlockStateModelPart> originalParts = new ArrayList<>();
		super.collectParts(level, pos, state, rand, originalParts);
		if (originalParts.isEmpty())
			return;

		ModelData extraData = level.getModelData(pos);
		if (!extraData.has(TrackBlockEntityTilt.ASCENDING_PROPERTY)) {
			parts.addAll(originalParts);
			return;
		}

		double angleIn = extraData.get(TrackBlockEntityTilt.ASCENDING_PROPERTY);
		double angle = Math.abs(angleIn);
		boolean flip = angleIn < 0;

		TrackShape trackShape = state.getValue(TrackBlock.SHAPE);
		double hAngle = switch (trackShape) {
			case XO -> 0;
			case PD -> 45;
			case ZO -> 90;
			case ND -> 135;
			default -> 0;
		};

		Vec3 verticalOffset = new Vec3(0, -0.25, 0);
		Vec3 diagonalRotationPoint =
			(trackShape == TrackShape.ND || trackShape == TrackShape.PD) ? new Vec3((Mth.SQRT_OF_TWO - 1) / 2, 0, 0)
				: Vec3.ZERO;

		UnaryOperator<Vec3> transform = v -> {
			v = v.add(verticalOffset);
			v = VecHelper.rotateCentered(v, hAngle, Axis.Y);
			v = v.add(diagonalRotationPoint);
			v = VecHelper.rotate(v, angle, Axis.Z);
			v = v.subtract(diagonalRotationPoint);
			v = VecHelper.rotateCentered(v, -hAngle + (flip ? 180 : 0), Axis.Y);
			v = v.subtract(verticalOffset);
			return v;
		};

		for (BlockStateModelPart part : originalParts) {
			QuadCollection.Builder builder = new QuadCollection.Builder();
			for (Direction side : Iterate.directions) {
				for (BakedQuad templateQuad : part.getQuads(side)) {
					builder.addCulledFace(side, transformQuad(templateQuad, transform));
				}
			}
			for (BakedQuad templateQuad : part.getQuads(null)) {
				builder.addUnculledFace(transformQuad(templateQuad, transform));
			}
			parts.add(new SimpleModelWrapper(builder.build(), part.useAmbientOcclusion(), part.particleMaterial()));
		}
	}

	private static BakedQuad transformQuad(BakedQuad templateQuad, UnaryOperator<Vec3> transform) {
		Vector3f[] positions = new Vector3f[4];
		for (int j = 0; j < 4; j++) {
			Vec3 v = transform.apply(BakedQuadHelper.getXYZ(templateQuad, j));
			positions[j] = new Vector3f((float) v.x, (float) v.y, (float) v.z);
		}
		return BakedQuadHelper.withPositions(templateQuad, positions[0], positions[1], positions[2], positions[3]);
	}

}
