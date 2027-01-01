package com.simibubi.create.content.logistics.depot;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class DepotItemHandler implements ResourceHandler<ItemResource> {

	private static final int MAIN_SLOT = 0;
	private final DepotBehaviour behaviour;

	private record DepotSnapshot(TransportedItemStack heldItem, List<TransportedItemStack> incoming) {}

	private final SnapshotJournal<DepotSnapshot> snapshotJournal = new SnapshotJournal<>() {
		@Override
		protected DepotSnapshot createSnapshot() {
			List<TransportedItemStack> incomingCopy = new ArrayList<>(behaviour.incoming.size());
			for (TransportedItemStack tis : behaviour.incoming)
				incomingCopy.add(tis.copy());
			return new DepotSnapshot(behaviour.heldItem == null ? null : behaviour.heldItem.copy(), incomingCopy);
		}

		@Override
		protected void revertToSnapshot(DepotSnapshot snapshot) {
			behaviour.heldItem = snapshot.heldItem;
			behaviour.incoming.clear();
			behaviour.incoming.addAll(snapshot.incoming);
		}

		@Override
		protected void onRootCommit(DepotSnapshot originalState) {
			behaviour.blockEntity.notifyUpdate();
		}
	};

	public DepotItemHandler(DepotBehaviour behaviour) {
		this.behaviour = behaviour;
	}

	@Override
	public int size() {
		return 9;
	}

	@Override
	public ItemResource getResource(int index) {
		if (index == MAIN_SLOT)
			return ItemResource.of(behaviour.getHeldItemStack());
		return behaviour.processingOutputBuffer.getResource(index - 1);
	}

	@Override
	public long getAmountAsLong(int index) {
		if (index == MAIN_SLOT)
			return behaviour.getHeldItemStack().getCount();
		return behaviour.processingOutputBuffer.getAmountAsLong(index - 1);
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		if (index != MAIN_SLOT)
			return behaviour.processingOutputBuffer.getCapacityAsLong(index - 1, resource);
		int max = behaviour.maxStackSize.get();
		int limit = max == 0 ? Item.ABSOLUTE_MAX_STACK_SIZE : max;
		return resource.isEmpty() ? limit : Math.min(limit, resource.getMaxStackSize());
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return index == MAIN_SLOT && (resource.isEmpty() || behaviour.isItemValid(resource.toStack()));
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		if (index != MAIN_SLOT)
			return 0;
		if (!behaviour.getHeldItemStack().isEmpty() && !behaviour.canMergeItems())
			return 0;
		if (!behaviour.isOutputEmpty() && !behaviour.canMergeItems())
			return 0;
		ItemStack stack = resource.toStack(amount);
		ItemStack simRemainder = behaviour.insert(new TransportedItemStack(stack), true);
		int inserted = amount - simRemainder.getCount();
		if (inserted <= 0)
			return 0;
		snapshotJournal.updateSnapshots(transaction);
		behaviour.insert(new TransportedItemStack(resource.toStack(inserted)), false);
		return inserted;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		if (index != MAIN_SLOT)
			return behaviour.processingOutputBuffer.extract(index - 1, resource, amount, transaction);
		TransportedItemStack held = behaviour.heldItem;
		if (held == null || held.stack.isEmpty() || !resource.matches(held.stack))
			return 0;
		int extracted = Math.min(amount, held.stack.getCount());
		if (extracted <= 0)
			return 0;
		snapshotJournal.updateSnapshots(transaction);
		ItemStack remaining = held.stack.copy();
		remaining.shrink(extracted);
		behaviour.heldItem.stack = remaining;
		if (remaining.isEmpty())
			behaviour.heldItem = null;
		return extracted;
	}

	public int getSlots() {
		return 9;
	}

	public ItemStack getStackInSlot(int slot) {
		if (slot == MAIN_SLOT)
			return behaviour.getHeldItemStack();
		int amt = behaviour.processingOutputBuffer.getAmountAsInt(slot - 1);
		return amt <= 0 ? ItemStack.EMPTY : behaviour.processingOutputBuffer.getResource(slot - 1).toStack(amt);
	}

	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		if (slot != MAIN_SLOT)
			return stack;
		if (!behaviour.getHeldItemStack()
			.isEmpty() && !behaviour.canMergeItems())
			return stack;
		if (!behaviour.isOutputEmpty() && !behaviour.canMergeItems())
			return stack;

		ItemStack remainder = behaviour.insert(new TransportedItemStack(stack), simulate);
		if (!simulate && remainder != stack)
			behaviour.blockEntity.notifyUpdate();
		return remainder;
	}

	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		if (slot != MAIN_SLOT) {
			ItemResource res = behaviour.processingOutputBuffer.getResource(slot - 1);
			if (res.isEmpty())
				return ItemStack.EMPTY;
			try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
				int extracted = behaviour.processingOutputBuffer.extract(slot - 1, res, amount, tx);
				if (!simulate && extracted > 0)
					tx.commit();
				return extracted <= 0 ? ItemStack.EMPTY : res.toStack(extracted);
			}
		}

		TransportedItemStack held = behaviour.heldItem;
		if (held == null)
			return ItemStack.EMPTY;
		ItemStack stack = held.stack.copy();
		ItemStack extracted = stack.split(amount);
		if (!simulate) {
			behaviour.heldItem.stack = stack;
			if (stack.isEmpty())
				behaviour.heldItem = null;
			behaviour.blockEntity.notifyUpdate();
		}
		return extracted;
	}

	public int getSlotLimit(int slot) {
		if (slot != MAIN_SLOT)
			return behaviour.processingOutputBuffer.getCapacityAsInt(slot - 1, ItemResource.EMPTY);

		int max = behaviour.maxStackSize.get();
		return max == 0 ? Item.ABSOLUTE_MAX_STACK_SIZE : max;
	}

	public boolean isItemValid(int slot, ItemStack stack) {
		return slot == MAIN_SLOT && behaviour.isItemValid(stack);
	}

}
