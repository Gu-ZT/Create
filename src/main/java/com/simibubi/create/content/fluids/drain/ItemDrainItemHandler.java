package com.simibubi.create.content.fluids.drain;

import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;

import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class ItemDrainItemHandler implements ResourceHandler<ItemResource> {

	private ItemDrainBlockEntity blockEntity;
	private Direction side;

	public ItemDrainItemHandler(ItemDrainBlockEntity be, Direction side) {
		this.blockEntity = be;
		this.side = side;
	}

	private static void onCommit(TransactionContext transaction, Runnable action) {
		new SnapshotJournal<Boolean>() {
			@Override
			protected Boolean createSnapshot() {
				return Boolean.TRUE;
			}

			@Override
			protected void revertToSnapshot(Boolean snapshot) {
			}

			@Override
			protected void onRootCommit(Boolean originalState) {
				action.run();
			}
		}.updateSnapshots(transaction);
	}

	@Override
	public int size() {
		return 1;
	}

	@Override
	public ItemResource getResource(int index) {
		ItemStack stack = blockEntity.getHeldItemStack();
		return stack.isEmpty() ? ItemResource.EMPTY : ItemResource.of(stack);
	}

	@Override
	public long getAmountAsLong(int index) {
		return blockEntity.getHeldItemStack().getCount();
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
		if (index != 0 || resource.isEmpty() || amount <= 0)
			return 0;
		if (!blockEntity.getHeldItemStack().isEmpty())
			return 0;

		ItemStack fullStack = resource.toStack(amount);
		int accepted;
		if (amount > 1 && GenericItemEmptying.canItemBeEmptied(blockEntity.getLevel(), fullStack)) {
			accepted = 1;
		} else {
			accepted = Math.min(amount, resource.getMaxStackSize());
		}

		ItemStack toInsert = resource.toStack(accepted);
		onCommit(transaction, () -> {
			TransportedItemStack heldItem = new TransportedItemStack(toInsert);
			heldItem.prevBeltPosition = 0;
			blockEntity.setHeldItem(heldItem, side.getOpposite());
			blockEntity.notifyUpdate();
		});

		return accepted;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (index != 0 || resource.isEmpty() || amount <= 0)
			return 0;
		TransportedItemStack held = blockEntity.heldItem;
		if (held == null || !resource.matches(held.stack))
			return 0;

		int extracted = Math.min(amount, held.stack.getCount());
		if (extracted <= 0)
			return 0;

		onCommit(transaction, () -> {
			if (blockEntity.heldItem == null)
				return;
			ItemStack stack = blockEntity.heldItem.stack.copy();
			stack.shrink(extracted);
			blockEntity.heldItem.stack = stack;
			if (stack.isEmpty())
				blockEntity.heldItem = null;
			blockEntity.notifyUpdate();
		});
		return extracted;
	}

}
