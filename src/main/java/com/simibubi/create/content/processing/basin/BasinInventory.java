package com.simibubi.create.content.processing.basin;

import com.simibubi.create.foundation.item.SmartInventory;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class BasinInventory extends SmartInventory {
	private BasinBlockEntity blockEntity;

	public boolean packagerMode;

	public BasinInventory(int slots, BasinBlockEntity be) {
		super(slots, be, Item.ABSOLUTE_MAX_STACK_SIZE, true);
		this.blockEntity = be;
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (packagerMode) // Unique stack insertion only matters for belt setups
			return inv.insert(index, resource, amount, transaction);

		int firstFreeSlot = -1;

		for (int i = 0; i < size(); i++) {
			ItemResource existing = inv.getResource(i);
			int existingAmount = inv.getAmountAsInt(i);
			// Only insert if no other slot already has a stack of this item
			if (i != index && existingAmount > 0 && resource.equals(existing))
				return 0;
			if ((existing.isEmpty() || existingAmount <= 0) && firstFreeSlot == -1)
				firstFreeSlot = i;
		}

		// Only insert if this is the first empty slot, prevents overfilling in the
		// simulation pass
		if ((inv.getResource(index).isEmpty() || inv.getAmountAsInt(index) <= 0) && firstFreeSlot != index)
			return 0;

		return super.insert(index, resource, amount, transaction);
	}

	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		ItemStack extractItem = super.extractItem(slot, amount, simulate);
		if (!simulate && !extractItem.isEmpty())
			blockEntity.notifyChangeOfContents();
		return extractItem;
	}
}
