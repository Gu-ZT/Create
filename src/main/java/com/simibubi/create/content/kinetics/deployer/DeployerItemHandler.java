package com.simibubi.create.content.kinetics.deployer;

import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class DeployerItemHandler implements ResourceHandler<ItemResource> {
	private DeployerBlockEntity be;
	private DeployerFakePlayer player;

	public DeployerItemHandler(DeployerBlockEntity be) {
		this.be = be;
		this.player = be.player;
	}

	@Override
	public int size() {
		return 1 + be.overflowItems.size();
	}

	public ItemStack getStackInSlot(int slot) {
		return slot >= be.overflowItems.size() ? getHeld() : be.overflowItems.get(slot);
	}

	@Override
	public ItemResource getResource(int index) {
		ItemStack stack = getStackInSlot(index);
		return stack.isEmpty() ? ItemResource.EMPTY : ItemResource.of(stack);
	}

	@Override
	public long getAmountAsLong(int index) {
		return getStackInSlot(index).getCount();
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return resource.isEmpty() ? Item.ABSOLUTE_MAX_STACK_SIZE : resource.getMaxStackSize();
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		if (resource.isEmpty())
			return true;
		FilteringBehaviour filteringBehaviour = be.getBehaviour(FilteringBehaviour.TYPE);
		return filteringBehaviour == null || filteringBehaviour.test(resource.toStack(1));
	}

	public ItemStack getHeld() {
		if (player == null)
			return ItemStack.EMPTY;
		return player.getMainHandItem();
	}

	public void set(ItemStack stack) {
		if (player == null)
			return;
		if (be.getLevel().isClientSide())
			return;
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		be.setChanged();
		be.sendData();
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (resource.isEmpty() || amount <= 0)
			return 0;
		if (index < be.overflowItems.size())
			return 0;
		if (!isValid(index, resource))
			return 0;

		ItemStack held = getHeld();
		int maxStack = resource.getMaxStackSize();
		if (held.isEmpty()) {
			int toInsert = Math.min(amount, maxStack);
			ItemStack newHeld = resource.toStack(toInsert);
			new CommitCallback(() -> set(newHeld)).updateSnapshots(transaction);
			return toInsert;
		}

		if (!resource.matches(held))
			return 0;

		int space = held.getMaxStackSize() - held.getCount();
		if (space <= 0)
			return 0;

		int toInsert = Math.min(amount, space);
		ItemStack newHeld = held.copyWithCount(held.getCount() + toInsert);
		new CommitCallback(() -> set(newHeld)).updateSnapshots(transaction);
		return toInsert;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (resource.isEmpty() || amount <= 0)
			return 0;

		if (index < be.overflowItems.size()) {
			ItemStack itemStack = be.overflowItems.get(index);
			if (itemStack.isEmpty() || !resource.matches(itemStack))
				return 0;
			int toExtract = Math.min(amount, itemStack.getCount());
			new CommitCallback(() -> {
				itemStack.shrink(toExtract);
				if (itemStack.isEmpty())
					be.overflowItems.remove(index);
				be.setChanged();
			}).updateSnapshots(transaction);
			return toExtract;
		}

		ItemStack held = getHeld();
		if (held.isEmpty() || !resource.matches(held))
			return 0;
		if (!be.filtering.getFilter()
			.isEmpty() && be.filtering.test(held))
			return 0;

		int toExtract = Math.min(amount, held.getCount());
		new CommitCallback(() -> {
			held.shrink(toExtract);
			be.setChanged();
			be.sendData();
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
