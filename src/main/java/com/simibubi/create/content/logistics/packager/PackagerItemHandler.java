package com.simibubi.create.content.logistics.packager;

import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class PackagerItemHandler implements ResourceHandler<ItemResource> {

	private final PackagerBlockEntity blockEntity;
	private ItemStack pendingUnwrap = ItemStack.EMPTY;

	private final SnapshotJournal<ItemStack> heldBoxJournal = new SnapshotJournal<>() {
		@Override
		protected ItemStack createSnapshot() {
			return blockEntity.heldBox;
		}

		@Override
		protected void revertToSnapshot(ItemStack snapshot) {
			blockEntity.heldBox = snapshot;
		}

		@Override
		protected void onRootCommit(ItemStack originalState) {
			blockEntity.notifyUpdate();
		}
	};

	private final SnapshotJournal<ItemStack> unwrapJournal = new SnapshotJournal<>() {
		@Override
		protected ItemStack createSnapshot() {
			return pendingUnwrap;
		}

		@Override
		protected void revertToSnapshot(ItemStack snapshot) {
			pendingUnwrap = snapshot;
		}

		@Override
		protected void onRootCommit(ItemStack originalState) {
			if (!pendingUnwrap.isEmpty()) {
				ItemStack toUnwrap = pendingUnwrap;
				pendingUnwrap = ItemStack.EMPTY;
				blockEntity.unwrapBox(toUnwrap, false);
				blockEntity.triggerStockCheck();
			}
		}
	};

	public PackagerItemHandler(PackagerBlockEntity blockEntity) {
		this.blockEntity = blockEntity;
	}

	@Override
	public int size() {
		return 1;
	}

	@Override
	public ItemResource getResource(int index) {
		return index == 0 ? ItemResource.of(blockEntity.heldBox) : ItemResource.EMPTY;
	}

	@Override
	public long getAmountAsLong(int index) {
		return index == 0 ? blockEntity.heldBox.getCount() : 0;
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return index == 0 ? 1 : 0;
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return index == 0 && (resource.isEmpty() || resource.getItem() instanceof PackageItem);
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (index != 0 || amount <= 0 || resource.isEmpty())
			return 0;
		if (!blockEntity.heldBox.isEmpty() || !blockEntity.queuedExitingPackages.isEmpty() || !pendingUnwrap.isEmpty())
			return 0;
		if (!isValid(index, resource))
			return 0;
		ItemStack single = resource.toStack(1);
		if (!blockEntity.unwrapBox(single, true))
			return 0;
		unwrapJournal.updateSnapshots(transaction);
		pendingUnwrap = single;
		return 1;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (index != 0 || amount <= 0 || blockEntity.animationTicks != 0)
			return 0;
		ItemStack box = blockEntity.heldBox;
		if (box.isEmpty() || !resource.matches(box))
			return 0;
		int extracted = Math.min(amount, box.getCount());
		heldBoxJournal.updateSnapshots(transaction);
		blockEntity.heldBox = box.getCount() > extracted ? box.copyWithCount(box.getCount() - extracted) : ItemStack.EMPTY;
		return extracted;
	}

	// Ergonomic helpers
	public int getSlots() {
		return 1;
	}

	public ItemStack getStackInSlot(int slot) {
		return slot == 0 ? blockEntity.heldBox : ItemStack.EMPTY;
	}

	public void setStackInSlot(int slot, ItemStack stack) {
		if (slot != 0)
			return;
		blockEntity.heldBox = stack;
		blockEntity.notifyUpdate();
	}

}
