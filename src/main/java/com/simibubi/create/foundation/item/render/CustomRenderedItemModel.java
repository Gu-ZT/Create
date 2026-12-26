package com.simibubi.create.foundation.item.render;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

/**
 * 26.4.1 marker wrapper for Create custom-rendered item models.
 */
public class CustomRenderedItemModel extends DelegateBlockStateModel {

	public CustomRenderedItemModel(BlockStateModel originalModel) {
		super(originalModel);
	}

	public BlockStateModel getOriginalModel() {
		return delegate;
	}
}
