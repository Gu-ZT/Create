package com.simibubi.create.content.trains.station;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.item.SmartInventory;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;

public class GlobalPackagePort {
	public String address = "";
	public ItemStacksResourceHandler offlineBuffer = new ItemStacksResourceHandler(18);
	public boolean primed = false;
	private boolean restoring = false;

	public void restoreOfflineBuffer(SmartInventory inventory) {
		if (!primed) return;

		restoring = true;

		for (int slot = 0; slot < offlineBuffer.size(); slot++) {
			inventory.setStackInSlot(slot, ItemUtil.getStack(offlineBuffer, slot));
		}

		restoring = false;
		primed = false;
	}

	public void saveOfflineBuffer(SmartInventory inventory) {
		/*
		 * Each time restoreOfflineBuffer changes a slot, the inventory
		 * calls this method. We must filter out those calls to prevent
		 * overwriting later slots which haven't been restored yet and
		 * to avoid unnecessary work.
		 */
		if (restoring) return;

		for (int slot = 0; slot < inventory.getSlots(); slot++) {
			ItemStack stack = inventory.getStackInSlot(slot);
			offlineBuffer.set(slot, ItemResource.of(stack), stack.getCount());
		}

		Create.RAILWAYS.markTracksDirty();
	}

	public CompoundTag serializeOfflineBuffer(HolderLookup.Provider registries) {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
		offlineBuffer.serialize(output);
		return output.buildResult();
	}

	public void deserializeOfflineBuffer(HolderLookup.Provider registries, CompoundTag tag) {
		offlineBuffer.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, registries, tag));
	}
}
