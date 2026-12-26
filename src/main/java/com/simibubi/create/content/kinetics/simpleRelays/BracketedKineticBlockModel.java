package com.simibubi.create.content.kinetics.simpleRelays;

import java.util.List;

import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

public class BracketedKineticBlockModel extends DelegateBlockStateModel {

	public BracketedKineticBlockModel(BlockStateModel template) {
		super(template);
	}

	@Override
	public void collectParts(BlockAndTintGetter world, BlockPos pos, BlockState state, RandomSource rand,
		List<BlockStateModelPart> parts) {
		BracketedBlockEntityBehaviour attachmentBehaviour =
			BlockEntityBehaviour.get(world, pos, BracketedBlockEntityBehaviour.TYPE);
		if (attachmentBehaviour != null) {
			BlockState bracketState = attachmentBehaviour.getBracket();
			if (bracketState != null) {
				BlockStateModel bracket = Minecraft.getInstance()
					.getModelManager()
					.getBlockStateModelSet()
					.get(bracketState);
				if (bracket != null)
					bracket.collectParts(world, pos, bracketState, rand, parts);
			}
		}
	}

}
