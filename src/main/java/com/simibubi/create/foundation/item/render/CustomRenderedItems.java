package com.simibubi.create.foundation.item.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

public class CustomRenderedItems {

	public record RenderEntry(
		Supplier<? extends Item> itemSupplier,
		CustomRenderedItemModelRenderer renderer,
		@Nullable PartialModel baseModel,
		boolean keepDelegateInGui
	) {
	}

	private static final Set<Item> ITEMS = new ReferenceOpenHashSet<>();
	private static final List<RenderEntry> RENDERERS = new ArrayList<>();
	private static boolean itemsFiltered = false;

	/**
	 * Track an item that uses a subclass of {@link CustomRenderedItemModelRenderer} as its custom renderer
	 * to automatically wrap its model with {@link CustomRenderedItemModel}.
	 * @param item The item that should have its model swapped.
	 */
	public static void register(Item item) {
		ITEMS.add(item);
	}

	public static void register(
		Supplier<? extends Item> itemSupplier,
		CustomRenderedItemModelRenderer renderer,
		@Nullable PartialModel baseModel
	) {
		register(itemSupplier, renderer, baseModel, false);
	}

	public static void register(
		Supplier<? extends Item> itemSupplier,
		CustomRenderedItemModelRenderer renderer,
		@Nullable PartialModel baseModel,
		boolean keepDelegateInGui
	) {
		RENDERERS.add(new RenderEntry(itemSupplier, renderer, baseModel, keepDelegateInGui));
	}

	/**
	 * This method must not be called before item registration is finished!
	 */
	public static void forEach(Consumer<Item> consumer) {
		if (!itemsFiltered) {
			for (RenderEntry entry : RENDERERS) {
				ITEMS.add(entry.itemSupplier().get());
			}
			Iterator<Item> iterator = ITEMS.iterator();
			while (iterator.hasNext()) {
				Item item = iterator.next();
				if (!BuiltInRegistries.ITEM.containsValue(item)) {
					iterator.remove();
				}
			}
			itemsFiltered = true;
		}
		ITEMS.forEach(consumer);
	}

	public static void forEachRenderer(BiConsumer<Item, RenderEntry> consumer) {
		for (RenderEntry entry : RENDERERS) {
			Item item = entry.itemSupplier().get();
			if (BuiltInRegistries.ITEM.containsValue(item)) {
				consumer.accept(item, entry);
			}
		}
	}

}
