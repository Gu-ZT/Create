package com.simibubi.create.foundation.item;

import java.util.function.BiPredicate;
import java.util.function.Consumer;

import org.jetbrains.annotations.NotNull;

import com.simibubi.create.foundation.blockEntity.ItemHandlerContainer;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class SmartInventory extends ItemHandlerContainer
	implements ResourceHandler<ItemResource>, ValueIOSerializable {

	protected boolean extractionAllowed;
	protected boolean insertionAllowed;
	protected boolean stackNonStackables;
	protected SyncedStackHandler wrapped;
	protected int stackSize;

	public SmartInventory(int slots, SyncedBlockEntity be) {
		this(slots, be, Item.ABSOLUTE_MAX_STACK_SIZE, false);
	}

	public SmartInventory(int slots, SyncedBlockEntity be, BiPredicate<Integer, ItemStack> isValid) {
		this(slots, be, Item.ABSOLUTE_MAX_STACK_SIZE, false, isValid);
	}

	public SmartInventory(int slots, SyncedBlockEntity be, int stackSize, boolean stackNonStackables) {
		this(new SyncedStackHandler(slots, be, stackNonStackables, stackSize), stackSize, stackNonStackables);
	}

	public SmartInventory(int slots, SyncedBlockEntity be, int stackSize, boolean stackNonStackables, BiPredicate<Integer, ItemStack> isValid) {
		this(new SyncedStackHandler(slots, be, stackNonStackables, stackSize, isValid), stackSize, stackNonStackables);
	}

	public SmartInventory(SyncedStackHandler inv, int stackSize, boolean stackNonStackables) {
		super(inv);
		this.stackNonStackables = stackNonStackables;
		this.insertionAllowed = true;
		this.extractionAllowed = true;
		this.stackSize = stackSize;
		this.wrapped = inv;
	}

	public SmartInventory withMaxStackSize(int maxStackSize) {
		stackSize = maxStackSize;
		wrapped.stackSize = maxStackSize;
		return this;
	}

	public SmartInventory whenContentsChanged(Consumer<Integer> updateCallback) {
		wrapped.whenContentsChange(updateCallback);
		return this;
	}

	public SmartInventory allowInsertion() {
		insertionAllowed = true;
		return this;
	}

	public SmartInventory allowExtraction() {
		extractionAllowed = true;
		return this;
	}

	public SmartInventory forbidInsertion() {
		insertionAllowed = false;
		return this;
	}

	public SmartInventory forbidExtraction() {
		extractionAllowed = false;
		return this;
	}

	// --- NeoForge 26.4.1 ResourceHandler<ItemResource> ---

	@Override
	public int size() {
		return inv.size();
	}

	@Override
	public ItemResource getResource(int index) {
		return inv.getResource(index);
	}

	@Override
	public long getAmountAsLong(int index) {
		return inv.getAmountAsLong(index);
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return Math.min(inv.getCapacityAsLong(index, resource), stackSize);
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return inv.isValid(index, resource);
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (!insertionAllowed)
			return 0;
		return inv.insert(index, resource, amount, transaction);
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (!extractionAllowed)
			return 0;
		if (stackNonStackables) {
			ItemResource existing = inv.getResource(index);
			if (!existing.isEmpty()) {
				int maxStack = existing.toStack(1).getMaxStackSize();
				if (maxStack < amount)
					amount = maxStack;
			}
		}
		return inv.extract(index, resource, amount, transaction);
	}

	// --- Ergonomic Create helpers ---

	public int getSlots() {
		return size();
	}

	public ItemStack getStackInSlot(int slot) {
		return getItem(slot);
	}

	public void setStackInSlot(int slot, ItemStack stack) {
		setItem(slot, stack);
	}

	public int getSlotLimit(int slot) {
		return stackSize;
	}

	public boolean isItemValid(int slot, ItemStack stack) {
		return isValid(slot, ItemResource.of(stack));
	}

	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		if (!insertionAllowed || stack.isEmpty())
			return stack;
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			int inserted = insert(slot, ItemResource.of(stack), stack.getCount(), tx);
			if (!simulate)
				tx.commit();
			if (inserted == stack.getCount())
				return ItemStack.EMPTY;
			return stack.copyWithCount(stack.getCount() - inserted);
		}
	}

	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		if (!extractionAllowed || amount <= 0)
			return ItemStack.EMPTY;
		ItemResource res = getResource(slot);
		if (res.isEmpty())
			return ItemStack.EMPTY;
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			int extracted = extract(slot, res, amount, tx);
			if (!simulate)
				tx.commit();
			return extracted <= 0 ? ItemStack.EMPTY : res.toStack(extracted);
		}
	}

	// --- Persistence ---

	@Override
	public void serialize(ValueOutput output) {
		wrapped.serialize(output);
	}

	@Override
	public void deserialize(ValueInput input) {
		wrapped.deserialize(input);
	}

	public CompoundTag serializeNBT(HolderLookup.Provider registries) {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
		wrapped.serialize(output);
		return output.buildResult();
	}

	public void deserializeNBT(HolderLookup.Provider registries, CompoundTag nbt) {
		ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, registries, nbt);
		wrapped.deserialize(input);
	}

	protected static class SyncedStackHandler extends ItemStacksResourceHandler {
		private final SyncedBlockEntity blockEntity;
		private final boolean stackNonStackables;
		private int stackSize;
		private final BiPredicate<Integer, ItemStack> isValid;
		private Consumer<Integer> updateCallback;

		public SyncedStackHandler(int slots, SyncedBlockEntity be, boolean stackNonStackables, int stackSize) {
			this(slots, be, stackNonStackables, stackSize, (s, st) -> true);
		}

		public SyncedStackHandler(int slots, SyncedBlockEntity be, boolean stackNonStackables, int stackSize, BiPredicate<Integer, ItemStack> isValid) {
			super(slots);
			this.blockEntity = be;
			this.stackNonStackables = stackNonStackables;
			this.stackSize = stackSize;
			this.isValid = isValid;
		}

		@Override
		protected void onContentsChanged(int index, ItemStack previousContents) {
			super.onContentsChanged(index, previousContents);
			if (updateCallback != null)
				updateCallback.accept(index);
			blockEntity.notifyUpdate();
		}

		@Override
		protected int getCapacity(int index, ItemResource resource) {
			if (stackNonStackables || resource.isEmpty())
				return stackSize;
			return Math.min(stackSize, resource.toStack(1).getMaxStackSize());
		}

		@Override
		public boolean isValid(int index, @NotNull ItemResource resource) {
			return resource.isEmpty() || isValid.test(index, resource.toStack(1));
		}

		public void whenContentsChange(Consumer<Integer> updateCallback) {
			this.updateCallback = updateCallback;
		}
	}
}
