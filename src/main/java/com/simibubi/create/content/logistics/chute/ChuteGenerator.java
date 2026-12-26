package com.simibubi.create.content.logistics.chute;

import com.simibubi.create.foundation.data.SpecialBlockStateGen;

import net.minecraft.world.level.block.state.BlockState;

public class ChuteGenerator extends SpecialBlockStateGen {

	@Override
	protected int getXRotation(BlockState state) {
		return 0;
	}

	@Override
	protected int getYRotation(BlockState state) {
		return horizontalAngle(state.getValue(ChuteBlock.FACING));
	}

}
