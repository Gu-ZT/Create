package com.simibubi.create.content.redstone.diodes;

import net.minecraft.world.level.block.state.BlockState;

public class BrassDiodeGenerator extends AbstractDiodeGenerator {

	@Override
	protected int getModelIndex(BlockState state) {
		return (state.getValue(BrassDiodeBlock.POWERING) ^ state.getValue(BrassDiodeBlock.INVERTED) ? 2 : 0)
			+ (state.getValue(BrassDiodeBlock.POWERED) ? 1 : 0);
	}

}
