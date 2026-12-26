package com.simibubi.create.content.fluids;

import java.util.function.Supplier;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

import net.neoforged.neoforge.fluids.BaseFlowingFluid;

public class VirtualFluid extends BaseFlowingFluid {

	public static VirtualFluid create(Fluid.Properties properties, Supplier<? extends LiquidBlock> block) {
		return new VirtualFluid(properties, block);
	}

	public VirtualFluid(Fluid.Properties properties, Supplier<? extends LiquidBlock> block) {
		super(properties, block);
	}

	@Override
	protected BlockState createLegacyBlock(FluidState state) {
		return Blocks.AIR.defaultBlockState();
	}

	@Override
	public int getAmount(FluidState state) {
		return 0;
	}
}
