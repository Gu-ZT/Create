package com.simibubi.create.api.contraption.storage.fluid;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Partial implementation of a MountedFluidStorage that wraps a fluid handler.
 */
public abstract class WrapperMountedFluidStorage<T extends ResourceHandler<FluidResource>> extends MountedFluidStorage {
	protected final T wrapped;

	protected WrapperMountedFluidStorage(MountedFluidStorageType<?> type, T wrapped) {
		super(type);
		this.wrapped = wrapped;
	}

	@Override
	public int size() {
		return this.wrapped.size();
	}

	@Override
	public FluidResource getResource(int index) {
		return this.wrapped.getResource(index);
	}

	@Override
	public long getAmountAsLong(int index) {
		return this.wrapped.getAmountAsLong(index);
	}

	@Override
	public long getCapacityAsLong(int index, FluidResource resource) {
		return this.wrapped.getCapacityAsLong(index, resource);
	}

	@Override
	public boolean isValid(int index, FluidResource resource) {
		return this.wrapped.isValid(index, resource);
	}

	@Override
	public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
		return this.wrapped.insert(index, resource, amount, transaction);
	}

	@Override
	public int insert(FluidResource resource, int amount, TransactionContext transaction) {
		return this.wrapped.insert(resource, amount, transaction);
	}

	@Override
	public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
		return this.wrapped.extract(index, resource, amount, transaction);
	}

	@Override
	public int extract(FluidResource resource, int amount, TransactionContext transaction) {
		return this.wrapped.extract(resource, amount, transaction);
	}
}
