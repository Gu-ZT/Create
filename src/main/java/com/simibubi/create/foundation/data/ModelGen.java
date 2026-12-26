package com.simibubi.create.foundation.data;

import dev.anvilcraft.lib.v2.registrum.builders.ItemBuilder;
import dev.anvilcraft.lib.v2.util.nullness.NonNullFunction;

import net.minecraft.world.item.BlockItem;

public class ModelGen {

	public static <I extends BlockItem, P> NonNullFunction<ItemBuilder<I, P>, P> customItemModel() {
		return ItemBuilder::build;
	}

	public static <I extends BlockItem, P> NonNullFunction<ItemBuilder<I, P>, P> customItemModel(String... path) {
		return ItemBuilder::build;
	}

}
