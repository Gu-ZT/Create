package com.simibubi.create.content.decoration.slidingDoor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

public class SlidingDoorRenderer extends SafeBlockEntityRenderer<SlidingDoorBlockEntity> {

	public SlidingDoorRenderer(Context context) {}

	@Override
	protected void renderSafe(SlidingDoorBlockEntity be, float partialTicks, PoseStack ms, SubmitNodeCollector collector,
		int light, int overlay) {
		BlockState blockState = be.getBlockState();
		if (!be.shouldRenderSpecial(blockState))
			return;

		Direction facing = blockState.getValue(DoorBlock.FACING);
		Direction movementDirection = facing.getClockWise();

		if (blockState.getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT)
			movementDirection = movementDirection.getOpposite();

		float value = be.animation.getValue(partialTicks);
		float value2 = Math.clamp(value * 10, 0, 1);

		RenderType renderType = RenderTypes.cutoutMovingBlock();
		Vec3 offset = Vec3.atLowerCornerOf(movementDirection.getUnitVec3i())
			.scale(value * value * 13 / 16f)
			.add(Vec3.atLowerCornerOf(facing.getUnitVec3i())
				.scale(value2 * 1 / 32f));

		if (((SlidingDoorBlock) blockState.getBlock()).isFoldingDoor()) {
			Couple<PartialModel> partials =
				AllPartialModels.FOLDING_DOORS.get(BuiltInRegistries.BLOCK.getKey(blockState.getBlock()));

			boolean flip = blockState.getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT;
			for (boolean left : Iterate.trueAndFalse) {
				SuperByteBuffer partial = CachedBuffers.partial(partials.get(left ^ flip), blockState);
				float f = flip ? -1 : 1;

				partial.translate(0, -1 / 512f, 0)
					.translate(Vec3.atLowerCornerOf(facing.getUnitVec3i())
						.scale(value2 * 1 / 32f));
				partial.rotateCentered(
					Mth.DEG_TO_RAD * AngleHelper.horizontalAngle(facing.getClockWise()), Direction.UP);

				if (flip)
					partial.translate(0, 0, 1);
				partial.rotateYDegrees(91 * f * value * value);

				if (!left)
					partial.translate(0, 0, f / 2f)
						.rotateYDegrees(-181 * f * value * value);

				if (flip)
					partial.translate(0, 0, -1 / 2f);

				partial.light(light)
					.submitInto(ms, collector, renderType);
			}

			return;
		}

		for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
			CachedBuffers.block(blockState.setValue(DoorBlock.OPEN, false)
				.setValue(DoorBlock.HALF, half))
				.translate(0, half == DoubleBlockHalf.UPPER ? 1 - 1 / 512f : 0, 0)
				.translate(offset)
				.light(light)
				.submitInto(ms, collector, renderType);
		}

	}

}
