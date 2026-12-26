package com.simibubi.create.content.equipment.toolbox;

import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * For inserting items into a players' inventory anywhere except the hotbar
 */
public class ItemReturnInvWrapper extends DelegatingResourceHandler<ItemResource> {

	public ItemReturnInvWrapper(Inventory inv) {
		super(PlayerInventoryWrapper.of(inv).getMainSlots());
	}

	@Override
	public int insert(int slot, ItemResource resource, int amount, TransactionContext transaction) {
		if (slot >= 0 && slot < 9)
			return 0;
		return super.insert(slot, resource, amount, transaction);
	}

	@Override
	public int insert(ItemResource resource, int amount, TransactionContext transaction) {
		int remaining = amount;
		int slots = size();
		for (int i = 9; i < slots && remaining > 0; i++) {
			remaining -= super.insert(i, resource, remaining, transaction);
		}
		return amount - remaining;
	}

}
