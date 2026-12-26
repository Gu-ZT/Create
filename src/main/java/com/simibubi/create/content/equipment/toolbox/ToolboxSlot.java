package com.simibubi.create.content.equipment.toolbox;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

public class ToolboxSlot extends ResourceHandlerSlot {

	private final ToolboxMenu toolboxMenu;
	private final ToolboxInventory toolboxInventory;
	private final boolean isVisible;

	public ToolboxSlot(ToolboxMenu menu, ToolboxInventory itemHandler, int index, int xPosition, int yPosition, boolean isVisible) {
		super(itemHandler, itemHandler::set, index, xPosition, yPosition, Slot.Section.CONTAINER);
		this.toolboxMenu = menu;
		this.toolboxInventory = itemHandler;
		this.isVisible = isVisible;
	}

	@Override
	public boolean isActive() {
		return !toolboxMenu.renderPass && super.isActive() && isVisible;
	}

	@Override
	public int getMaxStackSize(ItemStack stack) {
		ItemStack maxAdd = stack.copy();
		int maxInput = stack.getMaxStackSize();
		maxAdd.setCount(maxInput);

		ItemStack currentStack = toolboxInventory.getStackInSlot(getSlotIndex());
		ItemStack remainder = toolboxInventory.insertItem(getSlotIndex(), maxAdd, true);
		int current = currentStack.getCount();
		int added = maxInput - remainder.getCount();
		return current + added;
	}

}
