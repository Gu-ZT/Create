package com.simibubi.create.compat.thresholdSwitch;

import com.simibubi.create.compat.Mods;

import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

public class SophisticatedStorage implements ThresholdSwitchCompat {

	@Override
	public boolean isFromThisMod(BlockEntity be) {
		if (be == null)
			return false;

		String namespace = RegisteredObjectsHelper.getKeyOrThrow(be.getType())
			.getNamespace();

		return
			Mods.SOPHISTICATEDSTORAGE.id().equals(namespace)
			|| Mods.SOPHISTICATEDBACKPACKS.id().equals(namespace);
	}

	@Override
	public long getSpaceInSlot(ResourceHandler<ItemResource> inv, int slot) {
		ItemResource res = inv.getResource(slot);
		long capacity = inv.getCapacityAsLong(slot, res);
		int maxStackSize = ItemUtil.getStack(inv, slot).getOrDefault(DataComponents.MAX_STACK_SIZE, Item.DEFAULT_MAX_STACK_SIZE);
		return (capacity * maxStackSize) / Item.DEFAULT_MAX_STACK_SIZE;
	}

}
