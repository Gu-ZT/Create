package com.simibubi.create.content.schematics.cannon;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class SchematicannonInventory extends ItemStacksResourceHandler {
	private final SchematicannonBlockEntity blockEntity;

	public SchematicannonInventory(SchematicannonBlockEntity blockEntity) {
		super(5);
		this.blockEntity = blockEntity;
	}

	@Override
	protected void onContentsChanged(int slot, ItemStack previousContents) {
		super.onContentsChanged(slot, previousContents);
		blockEntity.setChanged();
	}

	@Override
	public boolean isValid(int slot, ItemResource resource) {
		if (resource.isEmpty())
			return true;
		return isItemValid(slot, resource.toStack(1));
	}

	public boolean isItemValid(int slot, ItemStack stack) {
		switch (slot) {
		case 0: // Blueprint Slot
			return AllItems.SCHEMATIC.isIn(stack);
		case 1: // Blueprint output
			return false;
		case 2: // Book input
			return AllBlocks.CLIPBOARD.isIn(stack) || stack.is(Items.BOOK)
				|| stack.is(Items.WRITTEN_BOOK);
		case 3: // Material List output
			return false;
		case 4: // Gunpowder
			return stack.is(Items.GUNPOWDER);
		default:
			return true;
		}
	}

	public ItemStack getStackInSlot(int slot) {
		ItemResource res = getResource(slot);
		int amount = getAmountAsInt(slot);
		return res.isEmpty() || amount <= 0 ? ItemStack.EMPTY : res.toStack(amount);
	}

	public void setStackInSlot(int slot, ItemStack stack) {
		if (stack.isEmpty())
			set(slot, ItemResource.EMPTY, 0);
		else
			set(slot, ItemResource.of(stack), stack.getCount());
	}

	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		ItemResource res = getResource(slot);
		if (res.isEmpty() || amount <= 0)
			return ItemStack.EMPTY;
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			int extracted = extract(slot, res, amount, tx);
			if (!simulate)
				tx.commit();
			return extracted <= 0 ? ItemStack.EMPTY : res.toStack(extracted);
		}
	}

	public int getSlotLimit(int slot) {
		return getCapacityAsInt(slot, getResource(slot));
	}

	public CompoundTag serializeNBT(HolderLookup.Provider registries) {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
		serialize(output);
		return output.buildResult();
	}

	public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
		deserialize(TagValueInput.create(ProblemReporter.DISCARDING, registries, tag));
	}

	public void clear() {
		for (int i = 0; i < size(); i++)
			set(i, ItemResource.EMPTY, 0);
	}
}
