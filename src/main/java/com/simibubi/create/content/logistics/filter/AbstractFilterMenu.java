package com.simibubi.create.content.logistics.filter;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.foundation.gui.menu.HeldItemGhostItemMenu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public abstract class AbstractFilterMenu extends HeldItemGhostItemMenu {

	protected AbstractFilterMenu(MenuType<?> type, int id, Inventory inv, RegistryFriendlyByteBuf extraData) {
		super(type, id, inv, extraData);
	}

	protected AbstractFilterMenu(MenuType<?> type, int id, Inventory inv, ItemStack contentHolder) {
		super(type, id, inv, contentHolder);
	}

	@Override
	protected boolean allowRepeats() {
		return false;
	}

	protected abstract int getPlayerInventoryXOffset();

	protected abstract int getPlayerInventoryYOffset();

	protected abstract void addFilterSlots();

	@Override
	protected void addSlots() {
		addPlayerSlots(getPlayerInventoryXOffset(), getPlayerInventoryYOffset());
		addFilterSlots();
	}

	@Override
	protected void saveData(ItemStack contentHolder) {
		List<ItemStack> stacks = new ArrayList<>(ghostInventory.size());
		boolean anyNonEmpty = false;
		for (int i = 0; i < ghostInventory.size(); i++) {
			int amt = ghostInventory.getAmountAsInt(i);
			ItemStack s = amt > 0 ? ghostInventory.getResource(i).toStack(amt) : ItemStack.EMPTY;
			stacks.add(s);
			if (!s.isEmpty())
				anyNonEmpty = true;
		}
		if (anyNonEmpty) {
			contentHolder.set(AllDataComponents.FILTER_ITEMS, ItemContainerContents.fromItems(stacks));
			return;
		}
		contentHolder.remove(AllDataComponents.FILTER_ITEMS);
	}

}
