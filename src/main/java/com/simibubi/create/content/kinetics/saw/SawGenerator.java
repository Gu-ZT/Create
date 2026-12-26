package com.simibubi.create.content.kinetics.saw;

import com.simibubi.create.foundation.data.SpecialBlockStateGen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class SawGenerator extends SpecialBlockStateGen {

	@Override
	protected int getXRotation(BlockState state) {
		return state.getValue(SawBlock.FACING) == Direction.DOWN ? 180 : 0;
	}

	@Override
	protected int getYRotation(BlockState state) {
		Direction facing = state.getValue(SawBlock.FACING);
		boolean axisAlongFirst = state.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE);
		if (facing.getAxis()
			.isVertical())
			return (axisAlongFirst ? 270 : 0) + (state.getValue(SawBlock.FLIPPED) ? 180 : 0);
		return horizontalAngle(facing);
	}

}
