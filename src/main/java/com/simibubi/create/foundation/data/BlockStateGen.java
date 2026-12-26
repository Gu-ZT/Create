package com.simibubi.create.foundation.data;

import com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock;
import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumBlockModelGenerator;
import dev.anvilcraft.lib.v2.util.nullness.NonNullBiConsumer;
import dev.anvilcraft.lib.v2.util.nullness.NonNullSupplier;

import net.minecraft.world.level.block.Block;

public class BlockStateGen {

	public static <T extends Block> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, T>, RegistrumBlockModelGenerator>> axisBlockProvider(
		boolean customItem) {
		return () -> (c, p) -> {
		};
	}

	public static <T extends Block> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, T>, RegistrumBlockModelGenerator>> directionalBlockProvider(
		boolean customItem) {
		return () -> (c, p) -> {
		};
	}

	public static <T extends Block> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, T>, RegistrumBlockModelGenerator>> directionalBlockProviderIgnoresWaterlogged(
		boolean customItem) {
		return () -> (c, p) -> {
		};
	}

	public static <T extends Block> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, T>, RegistrumBlockModelGenerator>> horizontalBlockProvider(
		boolean customItem) {
		return () -> (c, p) -> {
		};
	}

	public static <T extends Block> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, T>, RegistrumBlockModelGenerator>> horizontalAxisBlockProvider(
		boolean customItem) {
		return () -> (c, p) -> {
		};
	}

	public static <T extends Block> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, T>, RegistrumBlockModelGenerator>> simpleCubeAll(
		String path) {
		return () -> (c, p) -> {
		};
	}

	public static <T extends DirectionalAxisKineticBlock> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, T>, RegistrumBlockModelGenerator>> directionalAxisBlockProvider() {
		return () -> (c, p) -> {
		};
	}

	public static <T extends Block> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, T>, RegistrumBlockModelGenerator>> horizontalWheelProvider(
		boolean customItem) {
		return () -> (c, p) -> {
		};
	}

	public static <T extends Block> void cubeAll(DataGenContext<Block, T> ctx, RegistrumBlockModelGenerator prov,
		String textureSubDir) {
	}

	public static <T extends Block> void cubeAll(DataGenContext<Block, T> ctx, RegistrumBlockModelGenerator prov,
		String textureSubDir, String name) {
	}

}
