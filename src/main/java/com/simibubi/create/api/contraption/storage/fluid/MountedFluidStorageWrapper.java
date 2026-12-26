package com.simibubi.create.api.contraption.storage.fluid;

import com.google.common.collect.ImmutableMap;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;

import net.minecraft.core.BlockPos;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

/**
 * Wrapper around many MountedFluidStorages, providing access to all of them as one storage.
 * They can still be accessed individually through the map.
 */
public class MountedFluidStorageWrapper extends CombinedTankWrapper {
	public final ImmutableMap<BlockPos, MountedFluidStorage> storages;

	@SuppressWarnings("unchecked")
	public MountedFluidStorageWrapper(ImmutableMap<BlockPos, MountedFluidStorage> storages) {
		super((ResourceHandler<FluidResource>[]) storages.values().toArray(ResourceHandler[]::new));
		this.storages = storages;
	}
}
