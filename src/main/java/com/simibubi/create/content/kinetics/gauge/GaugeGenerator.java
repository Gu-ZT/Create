package com.simibubi.create.content.kinetics.gauge;

import com.simibubi.create.foundation.data.DirectionalAxisBlockStateGen;
import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumBlockModelGenerator;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class GaugeGenerator extends DirectionalAxisBlockStateGen {

	@Override
	public <T extends Block> String getModelPrefix(DataGenContext<Block, T> ctx, RegistrumBlockModelGenerator prov,
		BlockState state) {
		return "block/gauge/base";
	}

}
