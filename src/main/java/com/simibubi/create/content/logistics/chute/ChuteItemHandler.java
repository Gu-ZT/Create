package com.simibubi.create.content.logistics.chute;

import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class ChuteItemHandler implements ResourceHandler<ItemResource> {
	private final ChuteBlockEntity blockEntity;
	private final SnapshotJournal<ItemStack> snapshotJournal = new SnapshotJournal<>() {
		@Override
		protected ItemStack createSnapshot() {
			return blockEntity.item.copy();
		}

		@Override
		protected void revertToSnapshot(ItemStack snapshot) {
			blockEntity.item = snapshot;
		}

		@Override
		protected void onRootCommit(ItemStack originalState) {
			blockEntity.setItem(blockEntity.item);
		}
	};

	public ChuteItemHandler(ChuteBlockEntity be) {
		this.blockEntity = be;
	}

	@Override
	public int size() {
		return 1;
	}

	@Override
	public ItemResource getResource(int index) {
		return index == 0 ? ItemResource.of(blockEntity.item) : ItemResource.EMPTY;
	}

	@Override
	public long getAmountAsLong(int index) {
		return index == 0 ? blockEntity.item.getCount() : 0;
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		if (index != 0)
			return 0;
		return resource.isEmpty() ? Item.ABSOLUTE_MAX_STACK_SIZE : resource.getMaxStackSize();
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return index == 0;
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		if (index != 0)
			return 0;
		int toInsert = Math.min(amount, resource.getMaxStackSize());
		ItemStack stack = resource.toStack(toInsert);
		if (!blockEntity.canAcceptItem(stack))
			return 0;
		snapshotJournal.updateSnapshots(transaction);
		blockEntity.item = stack;
		return toInsert;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		if (index != 0 || blockEntity.item.isEmpty() || !resource.matches(blockEntity.item))
			return 0;
		int extracted = Math.min(amount, blockEntity.item.getCount());
		if (extracted <= 0)
			return 0;
		snapshotJournal.updateSnapshots(transaction);
		ItemStack remainder = blockEntity.item.copy();
		remainder.shrink(extracted);
		blockEntity.item = remainder;
		return extracted;
	}

	public int getSlots() {
		return 1;
	}

	public ItemStack getStackInSlot(int slot) {
		return blockEntity.item;
	}

	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		if (!blockEntity.canAcceptItem(stack))
			return stack;
		ItemStack remainder = ItemHelper.limitCountToMaxStackSize(stack, simulate);
		if (!simulate)
			blockEntity.setItem(stack);
		return remainder;
	}

	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		ItemStack remainder = blockEntity.item.copy();
		ItemStack split = remainder.split(amount);
		if (!simulate)
			blockEntity.setItem(remainder);
		return split;
	}

	public int getSlotLimit(int slot) {
		return Item.ABSOLUTE_MAX_STACK_SIZE;
	}

	public boolean isItemValid(int slot, ItemStack stack) {
		return true;
	}
}
