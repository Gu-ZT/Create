package com.simibubi.create.foundation.model;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.neoforged.neoforge.model.data.ModelData;

public abstract class BakedModelWrapperWithData extends DelegateBlockStateModel {

	public BakedModelWrapperWithData(BlockStateModel originalModel) {
		super(originalModel);
	}

	public final ModelData getModelData(BlockAndTintGetter world, BlockPos pos, BlockState state, ModelData blockEntityData) {
		ModelData.Builder builder = ModelData.builder();
		if (delegate instanceof BakedModelWrapperWithData wrapper)
			wrapper.gatherModelData(builder, world, pos, state, blockEntityData);
		gatherModelData(builder, world, pos, state, blockEntityData);
		return builder.build();
	}

	protected abstract ModelData.Builder gatherModelData(
		ModelData.Builder builder,
		BlockAndTintGetter world,
		BlockPos pos,
		BlockState state,
		ModelData blockEntityData
	);
}
