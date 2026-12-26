package com.simibubi.create.content.logistics.funnel;

import com.simibubi.create.foundation.data.SpecialBlockStateGen;

import net.minecraft.world.level.block.state.BlockState;

public class BeltFunnelGenerator extends SpecialBlockStateGen {

	public BeltFunnelGenerator(String type) {
	}

	@Override
	protected int getXRotation(BlockState state) {
		return 0;
	}

	@Override
	protected int getYRotation(BlockState state) {
		return horizontalAngle(state.getValue(BeltFunnelBlock.HORIZONTAL_FACING)) + 180;
	}

}
