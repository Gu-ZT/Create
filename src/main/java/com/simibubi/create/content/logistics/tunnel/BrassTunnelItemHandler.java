package com.simibubi.create.content.logistics.tunnel;

import net.minecraft.world.Clearable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class BrassTunnelItemHandler implements ResourceHandler<ItemResource>, Clearable {
	private final BrassTunnelBlockEntity blockEntity;
	private final SnapshotJournal<ItemStack> snapshotJournal = new SnapshotJournal<>() {
		@Override
		protected ItemStack createSnapshot() {
			return blockEntity.stackToDistribute.copy();
		}

		@Override
		protected void revertToSnapshot(ItemStack snapshot) {
			blockEntity.stackToDistribute = snapshot;
		}

		@Override
		protected void onRootCommit(ItemStack originalState) {
			blockEntity.setStackToDistribute(blockEntity.stackToDistribute, null);
		}
	};

	public BrassTunnelItemHandler(BrassTunnelBlockEntity be) {
		this.blockEntity = be;
	}

	@Override
	public void clearContent() {
		blockEntity.stackToDistribute = ItemStack.EMPTY;
	}

	@Override
	public int size() {
		return 1;
	}

	@Override
	public ItemResource getResource(int index) {
		return index == 0 ? ItemResource.of(blockEntity.stackToDistribute) : ItemResource.EMPTY;
	}

	@Override
	public long getAmountAsLong(int index) {
		return index == 0 ? blockEntity.stackToDistribute.getCount() : 0;
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		if (!blockEntity.hasDistributionBehaviour()) {
			ResourceHandler<ItemResource> beltCapability = blockEntity.getBeltCapability();
			if (beltCapability == null || index >= beltCapability.size())
				return 0;
			return beltCapability.getCapacityAsLong(index, resource);
		}
		return resource.isEmpty() ? Item.ABSOLUTE_MAX_STACK_SIZE : resource.getMaxStackSize();
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return true;
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		if (!blockEntity.hasDistributionBehaviour()) {
			ResourceHandler<ItemResource> beltCapability = blockEntity.getBeltCapability();
			if (beltCapability == null || index >= beltCapability.size())
				return 0;
			return beltCapability.insert(index, resource, amount, transaction);
		}
		if (!blockEntity.canTakeItems())
			return 0;
		int toInsert = Math.min(amount, resource.getMaxStackSize());
		snapshotJournal.updateSnapshots(transaction);
		blockEntity.stackToDistribute = resource.toStack(toInsert);
		return toInsert;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		ResourceHandler<ItemResource> beltCapability = blockEntity.getBeltCapability();
		if (beltCapability == null || index >= beltCapability.size())
			return 0;
		return beltCapability.extract(index, resource, amount, transaction);
	}
}
