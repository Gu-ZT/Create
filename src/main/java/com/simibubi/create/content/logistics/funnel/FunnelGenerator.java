package com.simibubi.create.content.logistics.funnel;

import com.simibubi.create.foundation.data.SpecialBlockStateGen;
import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumItemModelGenerator;
import dev.anvilcraft.lib.v2.util.nullness.NonNullBiConsumer;

import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

public class FunnelGenerator extends SpecialBlockStateGen {

	public FunnelGenerator(String type, boolean hasFilter) {
	}

	@Override
	protected int getXRotation(BlockState state) {
		return state.getValue(FunnelBlock.FACING) == Direction.DOWN ? 180 : 0;
	}

	@Override
	protected int getYRotation(BlockState state) {
		return horizontalAngle(state.getValue(FunnelBlock.FACING)) + 180;
	}

	public static NonNullBiConsumer<DataGenContext<Item, FunnelItem>, RegistrumItemModelGenerator> itemModel(
		String type) {
		return (c, p) -> {
		};
	}

}
