package com.simibubi.create.content.redstone.rail;

import com.simibubi.create.foundation.data.SpecialBlockStateGen;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;

public class ControllerRailGenerator extends SpecialBlockStateGen {

	@Override
	protected Property<?>[] getIgnoredProperties() {
		return new Property<?>[] { ControllerRailBlock.POWER };
	}

	@Override
	protected int getXRotation(BlockState state) {
		return 0;
	}

	@Override
	protected int getYRotation(BlockState state) {
		RailShape shape = state.getValue(ControllerRailBlock.SHAPE);
		boolean backwards = ControllerRailBlock.isStateBackwards(state);
		int rotation = backwards ? 180 : 0;

		switch (shape) {
		case EAST_WEST:
		case ASCENDING_WEST:
			return rotation + 270;
		case ASCENDING_EAST:
			return rotation + 90;
		case ASCENDING_SOUTH:
			return rotation + 180;
		default:
			return rotation;
		}
	}

}
