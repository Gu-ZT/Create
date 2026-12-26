package com.simibubi.create.content.kinetics.motor;

import com.simibubi.create.foundation.data.SpecialBlockStateGen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class CreativeMotorGenerator extends SpecialBlockStateGen {

	@Override
	protected int getXRotation(BlockState state) {
		return state.getValue(CreativeMotorBlock.FACING) == Direction.DOWN ? 180 : 0;
	}

	@Override
	protected int getYRotation(BlockState state) {
		return state.getValue(CreativeMotorBlock.FACING)
			.getAxis()
			.isVertical() ? 0 : horizontalAngle(state.getValue(CreativeMotorBlock.FACING));
	}

}
