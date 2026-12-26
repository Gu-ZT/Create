package com.simibubi.create.content.logistics.crate;

import java.util.function.Supplier;

import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class BottomlessItemHandler implements ResourceHandler<ItemResource> {

	private final Supplier<ItemStack> suppliedItemStack;

	public BottomlessItemHandler(Supplier<ItemStack> suppliedItemStack) {
		this.suppliedItemStack = suppliedItemStack;
	}

	@Override
	public int size() {
		return 2;
	}

	@Override
	public ItemResource getResource(int index) {
		if (index == 1)
			return ItemResource.EMPTY;
		ItemStack stack = suppliedItemStack.get();
		if (stack == null || stack.isEmpty())
			return ItemResource.EMPTY;
		return ItemResource.of(stack);
	}

	@Override
	public long getAmountAsLong(int index) {
		if (index == 1)
			return 0;
		ItemStack stack = suppliedItemStack.get();
		if (stack == null || stack.isEmpty())
			return 0;
		return stack.getMaxStackSize();
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return resource.isEmpty() ? 64 : resource.getMaxStackSize();
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return true;
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		return amount;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		if (index == 1)
			return 0;
		ItemStack stack = suppliedItemStack.get();
		if (stack == null || stack.isEmpty() || !resource.matches(stack))
			return 0;
		return Math.min(stack.getMaxStackSize(), amount);
	}

	public int getSlots() {
		return 2;
	}

	public ItemStack getStackInSlot(int slot) {
		ItemStack stack = suppliedItemStack.get();
		if (slot == 1)
			return ItemStack.EMPTY;
		if (stack == null)
			return ItemStack.EMPTY;
		if (!stack.isEmpty())
			return stack.copyWithCount(stack.getMaxStackSize());
		return stack;
	}

	public void setStackInSlot(int slot, ItemStack stack) {}

	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		return ItemStack.EMPTY;
	}

	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		ItemStack stack = suppliedItemStack.get();
		if (slot == 1)
			return ItemStack.EMPTY;
		if (stack == null)
			return ItemStack.EMPTY;
		if (!stack.isEmpty())
			return stack.copyWithCount(Math.min(stack.getMaxStackSize(), amount));
		return ItemStack.EMPTY;
	}

	public boolean isItemValid(int slot, ItemStack stack) {
		return true;
	}
}
