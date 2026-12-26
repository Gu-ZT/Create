package com.simibubi.create.content.logistics.packagePort;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.item.ItemHandlerWrapper;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class PackagePortAutomationInventoryWrapper extends ItemHandlerWrapper {
	private final PackagePortBlockEntity ppbe;

	public PackagePortAutomationInventoryWrapper(ResourceHandler<ItemResource> wrapped, PackagePortBlockEntity ppbe) {
		super(wrapped);
		this.ppbe = ppbe;
	}

	private boolean canExtractResource(ItemResource resource) {
		if (resource.isEmpty() || !(resource.getItem() instanceof PackageItem))
			return false;
		String filterString = ppbe.getFilterString();
		if (filterString == null)
			return false;
		return PackageItem.matchAddress(resource.toStack(1), filterString);
	}

	private boolean canInsertResource(ItemResource resource) {
		if (resource.isEmpty() || !(resource.getItem() instanceof PackageItem))
			return false;
		String filterString = ppbe.getFilterString();
		return filterString == null || !PackageItem.matchAddress(resource.toStack(1), filterString);
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (!canExtractResource(resource))
			return 0;
		return super.extract(index, resource, amount, transaction);
	}

	@Override
	public int extract(ItemResource resource, int amount, TransactionContext transaction) {
		if (!canExtractResource(resource))
			return 0;
		return super.extract(resource, amount, transaction);
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (!canInsertResource(resource))
			return 0;
		return super.insert(index, resource, amount, transaction);
	}

	@Override
	public int insert(ItemResource resource, int amount, TransactionContext transaction) {
		if (!canInsertResource(resource))
			return 0;
		return super.insert(resource, amount, transaction);
	}
}
