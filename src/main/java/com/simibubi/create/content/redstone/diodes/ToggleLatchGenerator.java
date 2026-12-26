package com.simibubi.create.content.redstone.diodes;

import net.minecraft.world.level.block.state.BlockState;

public class ToggleLatchGenerator extends AbstractDiodeGenerator {

	@Override
	protected int getModelIndex(BlockState state) {
		return (state.getValue(ToggleLatchBlock.POWERING) ? 2 : 0) + (state.getValue(ToggleLatchBlock.POWERED) ? 1 : 0);
	}

}
