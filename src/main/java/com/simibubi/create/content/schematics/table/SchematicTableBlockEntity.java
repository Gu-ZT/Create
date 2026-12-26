package com.simibubi.create.content.schematics.table;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Clearable;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class SchematicTableBlockEntity extends SmartBlockEntity implements MenuProvider, Clearable {
	public SchematicTableInventory inventory;
	public boolean isUploading;
	public String uploadingSchematic;
	public float uploadingProgress;
	public boolean sendUpdate;

	public class SchematicTableInventory extends ItemStacksResourceHandler {
		public SchematicTableInventory() {
			super(2);
		}

		@Override
		protected void onContentsChanged(int slot, ItemStack previousContents) {
			super.onContentsChanged(slot, previousContents);
			setChanged();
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

	public SchematicTableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		inventory = new SchematicTableInventory();
		uploadingSchematic = null;
		uploadingProgress = 0;
	}

	@Override
	protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
		inventory.deserializeNBT(registries, compound.getCompoundOrEmpty("Inventory"));
		super.read(compound, registries, clientPacket);
		if (!clientPacket)
			return;
		if (compound.contains("Uploading")) {
			isUploading = true;
			uploadingSchematic = compound.getStringOr("Schematic", "");
			uploadingProgress = compound.getFloatOr("Progress", 0f);
		} else {
			isUploading = false;
			uploadingSchematic = null;
			uploadingProgress = 0;
		}
	}

	@Override
	protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
		compound.put("Inventory", inventory.serializeNBT(registries));
		super.write(compound, registries, clientPacket);
		if (clientPacket && isUploading) {
			compound.putBoolean("Uploading", true);
			compound.putString("Schematic", uploadingSchematic);
			compound.putFloat("Progress", uploadingProgress);
		}
	}

	@Override
	public void clearContent() {
		inventory.clear();
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null) {
			for (int i = 0; i < inventory.size(); i++) {
				ItemStack stack = inventory.getStackInSlot(i);
				if (!stack.isEmpty())
					Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
			}
		}
	}

	@Override
	public void tick() {
		// Update Client block entity
		if (sendUpdate) {
			sendUpdate = false;
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 6);
		}
	}

	public void startUpload(String schematic) {
		isUploading = true;
		uploadingProgress = 0;
		uploadingSchematic = schematic;
		sendUpdate = true;
		inventory.setStackInSlot(0, ItemStack.EMPTY);
	}

	public void finishUpload() {
		isUploading = false;
		uploadingProgress = 0;
		uploadingSchematic = null;
		sendUpdate = true;
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
		return SchematicTableMenu.create(id, inv, this);
	}

	@Override
	public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
		sendToMenu(buffer);
	}

	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("gui.schematicTable.title");
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}
}
