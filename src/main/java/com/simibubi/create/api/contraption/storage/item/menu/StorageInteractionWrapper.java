package com.simibubi.create.api.contraption.storage.item.menu;

import java.util.function.Consumer;
import java.util.function.Predicate;

import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;

import net.minecraft.world.Container;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class StorageInteractionWrapper implements Container {
	private final ResourceHandler<ItemResource> inv;
	private final Predicate<Player> stillValid;
	private final Consumer<Player> onClose;

	public StorageInteractionWrapper(ResourceHandler<ItemResource> inv, Predicate<Player> stillValid, Consumer<Player> onClose) {
		this.inv = inv;
		this.stillValid = stillValid;
		this.onClose = onClose;
	}

	@Override
	public int getContainerSize() {
		return inv.size();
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
	public ItemStack getItem(int slot) {
		return ItemUtil.getStack(inv, slot);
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
	public ItemStack removeItemNoUpdate(int slot) {
		ItemStack s = getItem(slot);
		if (s.isEmpty())
			return ItemStack.EMPTY;
		setItem(slot, ItemStack.EMPTY);
		return s;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		if (inv instanceof ItemStacksResourceHandler isrh) {
			if (stack.isEmpty()) {
				isrh.set(slot, ItemResource.EMPTY, 0);
			} else {
				isrh.set(slot, ItemResource.of(stack), stack.getCount());
			}
			return;
		}
		if (inv instanceof MountedItemStorage mis) {
			mis.setStackInSlot(slot, stack);
			return;
		}
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			ItemResource existing = inv.getResource(slot);
			int existingAmount = inv.getAmountAsInt(slot);
			if (!existing.isEmpty() && existingAmount > 0) {
				inv.extract(slot, existing, existingAmount, tx);
			}
			if (!stack.isEmpty()) {
				inv.insert(slot, ItemResource.of(stack), stack.getCount(), tx);
			}
			tx.commit();
		}
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return inv.isValid(slot, stack.isEmpty() ? ItemResource.EMPTY : ItemResource.of(stack));
	}

	@Override
	public void clearContent() {
		for (int i = 0; i < inv.size(); i++)
			setItem(i, ItemStack.EMPTY);
	}

	@Override
	public void setChanged() {
	}

	@Override
	public boolean stillValid(Player player) {
		return this.stillValid.test(player);
	}

	@Override
	public int getMaxStackSize() {
		return Item.ABSOLUTE_MAX_STACK_SIZE;
	}

	@Override
	public void stopOpen(ContainerUser user) {
		if (user instanceof Player player) {
			this.onClose.accept(player);
		}
	}
}
