package com.simibubi.create.content.redstone.diodes;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.data.SpecialBlockStateGen;
import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumItemModelGenerator;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public abstract class AbstractDiodeGenerator extends SpecialBlockStateGen {

	public static <I extends BlockItem> void diodeItemModel(DataGenContext<Item, I> c, RegistrumItemModelGenerator p) {
		// Datagen model generation deferred for Milestone 1
	}

	@Override
	protected final int getXRotation(BlockState state) {
		return 0;
	}

	@Override
	protected final int getYRotation(BlockState state) {
		return horizontalAngle(state.getValue(AbstractDiodeBlock.FACING));
	}

	protected abstract int getModelIndex(BlockState state);

	protected Identifier existing(String name) {
		return Create.asResource("block/diodes/" + name);
	}

	protected <T extends Block> Identifier texture(DataGenContext<Block, T> ctx, String name) {
		return Create.asResource("block/diodes/" + ctx.getName() + "/" + name);
	}

	protected Identifier poweredTorch() {
		return Identifier.withDefaultNamespace("block/redstone_torch");
	}

}
