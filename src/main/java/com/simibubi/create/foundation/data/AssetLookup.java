package com.simibubi.create.foundation.data;

import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumItemModelGenerator;
import dev.anvilcraft.lib.v2.util.nullness.NonNullBiConsumer;
import dev.anvilcraft.lib.v2.util.nullness.NonNullSupplier;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public class AssetLookup {

	public static <I extends BlockItem> void customItemModel(DataGenContext<Item, I> ctx,
		RegistrumItemModelGenerator prov) {
	}

	public static <I extends BlockItem> NonNullSupplier<NonNullBiConsumer<DataGenContext<Item, I>, RegistrumItemModelGenerator>> customBlockItemModel(
		String... folders) {
		return () -> (c, p) -> {
		};
	}

	public static <I extends Item> NonNullSupplier<NonNullBiConsumer<DataGenContext<Item, I>, RegistrumItemModelGenerator>> customGenericItemModel(
		String... folders) {
		return () -> (c, p) -> {
		};
	}

	public static <T extends Item> NonNullSupplier<NonNullBiConsumer<DataGenContext<Item, T>, RegistrumItemModelGenerator>> existingItemModel() {
		return () -> (c, p) -> {
		};
	}

	public static <T extends Item> NonNullSupplier<NonNullBiConsumer<DataGenContext<Item, T>, RegistrumItemModelGenerator>> itemModel(String name) {
		return () -> (c, p) -> {
		};
	}

	public static <T extends Item> NonNullSupplier<NonNullBiConsumer<DataGenContext<Item, T>, RegistrumItemModelGenerator>> itemModelWithPartials() {
		return () -> (c, p) -> {
		};
	}

}
