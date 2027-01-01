package com.simibubi.create.content.processing.recipe;

import java.util.function.Consumer;

import org.jetbrains.annotations.NotNull;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class ProcessingInventory extends ItemStacksResourceHandler {
	public float remainingTime;
	public float recipeDuration;
	public boolean appliedRecipe;
	public Consumer<ItemStack> callback;
	private boolean limit;

	public ProcessingInventory(Consumer<ItemStack> callback) {
		super(32);
		this.callback = callback;
	}

	public ProcessingInventory withSlotLimit(boolean limit) {
		this.limit = limit;
		return this;
	}

	@Override
	protected int getCapacity(int index, ItemResource resource) {
		return limit ? 1 : super.getCapacity(index, resource);
	}

	public int getSlots() {
		return size();
	}

	public int getSlotLimit(int slot) {
		return !limit ? 64 : 1;
	}

	public ItemStack getStackInSlot(int slot) {
		ItemResource res = getResource(slot);
		int amount = getAmountAsInt(slot);
		return res.isEmpty() || amount <= 0 ? ItemStack.EMPTY : res.toStack(amount);
	}

	public void setStackInSlot(int slot, ItemStack stack) {
		if (stack.isEmpty()) {
			set(slot, ItemResource.EMPTY, 0);
		} else {
			set(slot, ItemResource.of(stack), stack.getCount());
		}
	}

	public void clear() {
		for (int i = 0; i < getSlots(); i++)
			setStackInSlot(i, ItemStack.EMPTY);
		remainingTime = 0;
		recipeDuration = 0;
		appliedRecipe = false;
	}

	public boolean isEmpty() {
		for (int i = 0; i < getSlots(); i++)
			if (!getStackInSlot(i).isEmpty())
				return false;
		return true;
	}

	@Override
	protected void onContentsChanged(int index, ItemStack previousContents) {
		super.onContentsChanged(index, previousContents);
		if (index == 0) {
			ItemStack current = getStackInSlot(0);
			if (!current.isEmpty() && !(current.getCount() == previousContents.getCount() && ItemStack.isSameItem(current, previousContents))) {
				callback.accept(current);
			}
		}
	}

	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		if (stack.isEmpty())
			return ItemStack.EMPTY;
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			int inserted = insert(slot, ItemResource.of(stack), stack.getCount(), tx);
			if (!simulate)
				tx.commit();
			if (inserted >= stack.getCount())
				return ItemStack.EMPTY;
			return stack.copyWithCount(stack.getCount() - inserted);
		}
	}

	@Override
	public void serialize(ValueOutput output) {
		super.serialize(output);
		output.putFloat("ProcessingTime", remainingTime);
		output.putFloat("RecipeTime", recipeDuration);
		output.putBoolean("AppliedRecipe", appliedRecipe);
	}

	@Override
	public void deserialize(ValueInput input) {
		remainingTime = input.getFloatOr("ProcessingTime", 0f);
		recipeDuration = input.getFloatOr("RecipeTime", 0f);
		appliedRecipe = input.getBooleanOr("AppliedRecipe", false);
		super.deserialize(input);
		if (isEmpty())
			appliedRecipe = false;
	}

	public @NotNull CompoundTag serializeNBT(@NotNull HolderLookup.Provider registries) {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
		serialize(output);
		return output.buildResult();
	}

	public void deserializeNBT(@NotNull HolderLookup.Provider registries, CompoundTag nbt) {
		remainingTime = nbt.getFloatOr("ProcessingTime", 0f);
		recipeDuration = nbt.getFloatOr("RecipeTime", 0f);
		appliedRecipe = nbt.getBooleanOr("AppliedRecipe", false);
		super.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, registries, nbt));
		if (isEmpty())
			appliedRecipe = false;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		return 0;
	}

	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return index == 0 && isEmpty();
	}

	public boolean isItemValid(int slot, ItemStack stack) {
		return slot == 0 && isEmpty();
	}

}
