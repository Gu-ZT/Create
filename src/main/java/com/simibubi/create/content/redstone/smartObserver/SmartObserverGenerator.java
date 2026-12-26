package com.simibubi.create.content.redstone.smartObserver;

import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlock;
import com.simibubi.create.foundation.data.SpecialBlockStateGen;

import net.minecraft.world.level.block.state.BlockState;

public class SmartObserverGenerator extends SpecialBlockStateGen {

	@Override
	protected int getXRotation(BlockState state) {
		return switch (state.getValue(SmartObserverBlock.TARGET)) {
		case CEILING -> -90;
		case WALL -> 0;
		case FLOOR -> 90;
		};
	}

	@Override
	protected int getYRotation(BlockState state) {
		return horizontalAngle(state.getValue(ThresholdSwitchBlock.FACING)) + 180;
	}

}
