package com.simibubi.create.foundation.blockEntity;

import net.minecraft.world.Container;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class ItemHandlerContainer implements Container {
	protected final ItemStacksResourceHandler inv;

	public ItemHandlerContainer(ItemStacksResourceHandler inv) {
		this.inv = inv;
	}

	@Override
	public int getContainerSize() {
		return inv.size();
	}

	@Override
	public ItemStack getItem(int slot) {
		ItemResource res = inv.getResource(slot);
		int amount = inv.getAmountAsInt(slot);
		return res.isEmpty() || amount <= 0 ? ItemStack.EMPTY : res.toStack(amount);
	}

	@Override
	public ItemStack removeItem(int slot, int count) {
		ItemStack stack = getItem(slot);
		if (stack.isEmpty())
			return ItemStack.EMPTY;
		ItemStack removed = stack.split(count);
		setItem(slot, stack);
		return removed;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		if (stack.isEmpty()) {
			inv.set(slot, ItemResource.EMPTY, 0);
		} else {
			inv.set(slot, ItemResource.of(stack), stack.getCount());
		}
	}

	@Override
	public ItemStack removeItemNoUpdate(int index) {
		ItemStack s = getItem(index);
		if (s.isEmpty())
			return ItemStack.EMPTY;
		setItem(index, ItemStack.EMPTY);
		return s;
	}

	@Override
	public boolean isEmpty() {
		for (int i = 0; i < inv.size(); i++) {
			if (!inv.getResource(i).isEmpty() && inv.getAmountAsInt(i) > 0)
				return false;
		}
		return true;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return inv.isValid(slot, ItemResource.of(stack));
	}

	@Override
	public void clearContent() {
		for (int i = 0; i < inv.size(); i++)
			inv.set(i, ItemResource.EMPTY, 0);
	}

	@Override
	public int getMaxStackSize() {
		return 64;
	}

	@Override
	public void setChanged() {
	}

	@Override
	public boolean stillValid(Player player) {
		return false;
	}

	@Override
	public void startOpen(ContainerUser user) {
	}

	@Override
	public void stopOpen(ContainerUser user) {
	}
}
