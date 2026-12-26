package com.simibubi.create.content.kinetics.belt.transport;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class ItemHandlerBeltSegment implements ResourceHandler<ItemResource> {
	private final BeltInventory beltInventory;
	int offset;

	public ItemHandlerBeltSegment(BeltInventory beltInventory, int offset) {
		this.beltInventory = beltInventory;
		this.offset = offset;
	}

	@Override
	public int size() {
		return 1;
	}

	@Override
	public ItemResource getResource(int index) {
		TransportedItemStack stackAtOffset = this.beltInventory.getStackAtOffset(offset);
		if (stackAtOffset == null || stackAtOffset.stack.isEmpty())
			return ItemResource.EMPTY;
		return ItemResource.of(stackAtOffset.stack);
	}

	@Override
	public long getAmountAsLong(int index) {
		TransportedItemStack stackAtOffset = this.beltInventory.getStackAtOffset(offset);
		if (stackAtOffset == null)
			return 0;
		return stackAtOffset.stack.getCount();
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return resource.isEmpty() ? Item.ABSOLUTE_MAX_STACK_SIZE : resource.getMaxStackSize();
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return true;
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (resource.isEmpty() || amount <= 0)
			return 0;
		if (!this.beltInventory.canInsertAt(offset))
			return 0;

		int toInsert = Math.min(amount, resource.getMaxStackSize());
		if (toInsert <= 0)
			return 0;

		ItemStack stack = resource.toStack(toInsert);
		new CommitCallback(() -> {
			TransportedItemStack newStack = new TransportedItemStack(stack);
			newStack.insertedAt = offset;
			newStack.beltPosition = offset + .5f + (beltInventory.beltMovementPositive ? -1 : 1) / 16f;
			newStack.prevBeltPosition = newStack.beltPosition;
			this.beltInventory.addItem(newStack);
			this.beltInventory.belt.setChanged();
			this.beltInventory.belt.sendData();
		}).updateSnapshots(transaction);
		return toInsert;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (resource.isEmpty() || amount <= 0)
			return 0;
		TransportedItemStack transported = this.beltInventory.getStackAtOffset(offset);
		if (transported == null || transported.stack.isEmpty())
			return 0;
		if (!resource.matches(transported.stack))
			return 0;

		int toExtract = Math.min(amount, transported.stack.getCount());
		if (toExtract <= 0)
			return 0;

		new CommitCallback(() -> {
			transported.stack.shrink(toExtract);
			if (transported.stack.isEmpty())
				beltInventory.toRemove.add(transported);
			else
				beltInventory.belt.notifyUpdate();
		}).updateSnapshots(transaction);
		return toExtract;
	}

	private static final class CommitCallback extends SnapshotJournal<Void> {
		private final Runnable action;

		private CommitCallback(Runnable action) {
			this.action = action;
		}

		@Override
		protected Void createSnapshot() {
			return null;
		}

		@Override
		protected void revertToSnapshot(Void snapshot) {
		}

		@Override
		protected void onRootCommit(Void originalState) {
			action.run();
		}
	}
}
