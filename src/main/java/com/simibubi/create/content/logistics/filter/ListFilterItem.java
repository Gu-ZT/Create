package com.simibubi.create.content.logistics.filter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.logistics.filter.FilterItemStack.ListFilterItemStack;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class ListFilterItem extends FilterItem {
	protected ListFilterItem(Properties properties) {
		super(properties);
	}

	@Override
	public List<Component> makeSummary(ItemStack filter) {
		List<Component> list = new ArrayList<>();

		ItemStacksResourceHandler filterItems = getFilterItemHandler(filter);
		boolean blacklist = filter.getOrDefault(AllDataComponents.FILTER_ITEMS_BLACKLIST, false);

		list.add((blacklist ? CreateLang.translateDirect("gui.filter.deny_list")
			: CreateLang.translateDirect("gui.filter.allow_list")).withStyle(ChatFormatting.GOLD));
		int count = 0;
		for (int i = 0; i < filterItems.size(); i++) {
			if (count > 3) {
				list.add(Component.literal("- ...")
					.withStyle(ChatFormatting.DARK_GRAY));
				break;
			}

			int amt = filterItems.getAmountAsInt(i);
			if (amt <= 0)
				continue;
			ItemStack filterStack = filterItems.getResource(i).toStack(amt);
			list.add(Component.literal("- ")
				.append(filterStack.getHoverName())
				.withStyle(ChatFormatting.GRAY));
			count++;
		}

		if (count == 0)
			return Collections.emptyList();

		return list;
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
		return FilterMenu.create(id, inv, player.getMainHandItem());
	}

	@Override
	public List<DataComponentType<?>> getComponentTypes() {
		return List.of(AllDataComponents.FILTER_ITEMS, AllDataComponents.FILTER_ITEMS_BLACKLIST, AllDataComponents.FILTER_ITEMS_RESPECT_NBT);
	}

	@Override
	public DataComponentType<?> getComponentType() {
		return AllDataComponents.FILTER_ITEMS;
	}

	@Override
	public FilterItemStack makeStackWrapper(ItemStack filter) {
		return new ListFilterItemStack(filter);
	}

	public ItemStacksResourceHandler getFilterItemHandler(ItemStack stack) {
		ItemStacksResourceHandler newInv = new ItemStacksResourceHandler(18);
		ItemContainerContents contents = stack.getOrDefault(AllDataComponents.FILTER_ITEMS, ItemContainerContents.EMPTY);
		NonNullList<ItemStack> temp = NonNullList.withSize(18, ItemStack.EMPTY);
		contents.copyInto(temp);
		for (int i = 0; i < temp.size(); i++) {
			ItemStack s = temp.get(i);
			if (!s.isEmpty())
				newInv.set(i, ItemResource.of(s), s.getCount());
		}
		return newInv;
	}

	@Override
	public ItemStack[] getFilterItems(ItemStack stack) {
		if (stack.getOrDefault(AllDataComponents.FILTER_ITEMS_BLACKLIST, false))
			return new ItemStack[0];
		ItemStacksResourceHandler handler = getFilterItemHandler(stack);
		List<ItemStack> list = new ArrayList<>();
		for (int i = 0; i < handler.size(); i++) {
			int amt = handler.getAmountAsInt(i);
			if (amt > 0)
				list.add(handler.getResource(i).toStack(amt));
		}
		return list.toArray(ItemStack[]::new);
	}
}
