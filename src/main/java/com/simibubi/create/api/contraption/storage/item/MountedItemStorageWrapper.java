package com.simibubi.create.api.contraption.storage.item;

import java.util.List;

import com.google.common.collect.ImmutableMap;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Wrapper around many MountedItemStorages, providing access to all of them as one storage.
 * They can still be accessed individually through the map.
 *
 * Uses O(1) lookup arrays instead of O(n) linear scan.
 */
public class MountedItemStorageWrapper extends CombinedResourceHandler<ItemResource> {
	public final ImmutableMap<BlockPos, MountedItemStorage> storages;

	// Lookup arrays
	private final int[] slotToStorage;   // Maps each slot to its storage index
	private final int[] slotOffsets;     // Starting slot for each storage

	public MountedItemStorageWrapper(ImmutableMap<BlockPos, MountedItemStorage> storages) {
		super(List.copyOf(storages.values()));
		this.storages = storages;

		int totalSlots = size();
		this.slotToStorage = new int[totalSlots];
		int handlerCount = storages.size();
		this.slotOffsets = new int[handlerCount];

		int currentSlot = 0;
		int storageIdx = 0;
		for (MountedItemStorage storage : storages.values()) {
			slotOffsets[storageIdx] = currentSlot;
			int slotsInStorage = storage.size();

			for (int i = 0; i < slotsInStorage; i++) {
				slotToStorage[currentSlot + i] = storageIdx;
			}

			currentSlot += slotsInStorage;
			storageIdx++;
		}
	}

	@Override
	protected int getHandlerIndex(int index) {
		if (index < 0 || index >= slotToStorage.length) {
			return -1;
		}
		return slotToStorage[index];
	}

	@Override
	protected int getSlotFromIndex(int index, int handlerIndex) {
		return index - slotOffsets[handlerIndex];
	}

	// --- Ergonomic Create helpers ---

	public int getSlots() {
		return size();
	}

	public ItemStack getStackInSlot(int slot) {
		return ItemUtil.getStack(this, slot);
	}

	public void setStackInSlot(int slot, ItemStack stack) {
		int handlerIdx = getHandlerIndex(slot);
		if (handlerIdx < 0)
			return;
		ResourceHandler<ItemResource> handler = getHandlerFromIndex(handlerIdx);
		int localSlot = getSlotFromIndex(slot, handlerIdx);
		if (handler instanceof MountedItemStorage mis) {
			mis.setStackInSlot(localSlot, stack);
			return;
		}
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			ItemResource existing = handler.getResource(localSlot);
			int existingAmount = handler.getAmountAsInt(localSlot);
			if (!existing.isEmpty() && existingAmount > 0) {
				handler.extract(localSlot, existing, existingAmount, tx);
			}
			if (!stack.isEmpty()) {
				handler.insert(localSlot, ItemResource.of(stack), stack.getCount(), tx);
			}
			tx.commit();
		}
	}

	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		if (stack.isEmpty())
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
		if (amount <= 0)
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
}
