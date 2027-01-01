package com.simibubi.create.foundation.fluid;

import java.util.function.Consumer;
import java.util.function.Predicate;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Single-tank fluid handler backed by NeoForge 26.4.1 {@link FluidStacksResourceHandler}.
 */
public class SmartFluidTank extends FluidStacksResourceHandler {

	private final Consumer<FluidStack> updateCallback;
	private Predicate<FluidStack> validator = fs -> true;

	public SmartFluidTank(int capacity, Consumer<FluidStack> updateCallback) {
		super(1, capacity);
		this.updateCallback = updateCallback;
	}

	public SmartFluidTank setValidator(Predicate<FluidStack> validator) {
		this.validator = validator;
		return this;
	}

	public SmartFluidTank setCapacity(int capacity) {
		this.capacity = capacity;
		return this;
	}

	@Override
	public boolean isValid(int index, FluidResource resource) {
		return resource.isEmpty() || validator.test(resource.toStack(1));
	}

	@Override
	protected void onContentsChanged(int index, FluidStack previousContents) {
		super.onContentsChanged(index, previousContents);
		if (updateCallback != null)
			updateCallback.accept(getFluid());
	}

	public FluidStack getFluid() {
		FluidResource res = getResource(0);
		int amount = getAmountAsInt(0);
		return res.isEmpty() || amount <= 0 ? FluidStack.EMPTY : res.toStack(amount);
	}

	public void setFluid(FluidStack stack) {
		if (stack.isEmpty()) {
			set(0, FluidResource.EMPTY, 0);
		} else {
			set(0, FluidResource.of(stack), stack.getAmount());
		}
		if (updateCallback != null)
			updateCallback.accept(getFluid());
	}

	public int getFluidAmount() {
		return getAmountAsInt(0);
	}

	public int getCapacity() {
		return capacity;
	}

	public int getSpace() {
		return Math.max(0, capacity - getFluidAmount());
	}

	public boolean isEmpty() {
		return getFluidAmount() <= 0 || getResource(0).isEmpty();
	}

	public int fill(FluidStack resource, boolean simulate) {
		if (resource.isEmpty())
			return 0;
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			int filled = insert(0, FluidResource.of(resource), resource.getAmount(), tx);
			if (!simulate)
				tx.commit();
			return filled;
		}
	}

	public FluidStack drain(int maxDrain, boolean simulate) {
		FluidResource res = getResource(0);
		if (res.isEmpty() || maxDrain <= 0)
			return FluidStack.EMPTY;
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			int drained = extract(0, res, maxDrain, tx);
			if (!simulate)
				tx.commit();
			return drained <= 0 ? FluidStack.EMPTY : res.toStack(drained);
		}
	}

	public FluidStack drain(FluidStack resource, boolean simulate) {
		if (resource.isEmpty() || !getResource(0).equals(FluidResource.of(resource)))
			return FluidStack.EMPTY;
		return drain(resource.getAmount(), simulate);
	}

	public CompoundTag writeToNBT(HolderLookup.Provider registries, CompoundTag nbt) {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
		serialize(output);
		nbt.merge(output.buildResult());
		return nbt;
	}

	public SmartFluidTank readFromNBT(HolderLookup.Provider registries, CompoundTag nbt) {
		deserialize(TagValueInput.create(ProblemReporter.DISCARDING, registries, nbt));
		return this;
	}
}
