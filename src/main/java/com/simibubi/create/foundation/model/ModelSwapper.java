package com.simibubi.create.foundation.model;

import java.util.Map;
import java.util.function.Function;

import com.simibubi.create.foundation.block.render.CustomBlockModels;
import com.simibubi.create.foundation.item.render.CustomItemModels;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModelWrapper;
import com.simibubi.create.foundation.item.render.CustomRenderedItems;

import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ModelEvent;

public class ModelSwapper {

	protected CustomBlockModels customBlockModels = new CustomBlockModels();
	protected CustomItemModels customItemModels = new CustomItemModels();

	public CustomBlockModels getCustomBlockModels() {
		return customBlockModels;
	}

	public CustomItemModels getCustomItemModels() {
		return customItemModels;
	}

	public void onModelBake(ModelEvent.ModifyBakingResult event) {
		Map<BlockState, BlockStateModel> blockModels = event.getBakingResult().blockStateModels();
		customBlockModels.forEach((block, modelFunc) -> {
			for (BlockState state : block.getStateDefinition().getPossibleStates()) {
				swapBlockModel(blockModels, state, modelFunc);
			}
		});

		Map<Identifier, ItemModel> itemModels = event.getBakingResult().itemStackModels();
		customItemModels.forEach((item, modelFunc) -> {
			Identifier id = RegisteredObjectsHelper.getKeyOrThrow(item);
			swapItemModel(itemModels, id, modelFunc);
		});
		CustomRenderedItems.forEachRenderer((item, entry) -> {
			Identifier id = RegisteredObjectsHelper.getKeyOrThrow(item);
			swapItemModel(
				itemModels,
				id,
				existing -> new CustomRenderedItemModelWrapper(
					existing,
					entry.renderer(),
					entry.baseModel(),
					entry.keepDelegateInGui()
				)
			);
		});
	}

	public void registerListeners(IEventBus modEventBus) {
		modEventBus.addListener(this::onModelBake);
	}

	public static <T extends BlockStateModel> void swapBlockModel(
		Map<BlockState, BlockStateModel> modelRegistry,
		BlockState state,
		Function<BlockStateModel, T> factory
	) {
		BlockStateModel existing = modelRegistry.get(state);
		if (existing != null) {
			modelRegistry.put(state, factory.apply(existing));
		}
	}

	public static <T extends ItemModel> void swapItemModel(
		Map<Identifier, ItemModel> modelRegistry,
		Identifier location,
		Function<ItemModel, T> factory
	) {
		ItemModel existing = modelRegistry.get(location);
		if (existing != null) {
			modelRegistry.put(location, factory.apply(existing));
		}
	}
}
