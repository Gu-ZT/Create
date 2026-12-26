package com.simibubi.create.content.contraptions.minecart;

import java.util.concurrent.atomic.AtomicInteger;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageWrapper;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageWrapper;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.MountedStorageManager;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class TrainCargoManager extends MountedStorageManager {

	int ticksSinceLastExchange;
	AtomicInteger version;

	public TrainCargoManager() {
		version = new AtomicInteger();
		ticksSinceLastExchange = 0;
	}

	@Override
	public void initialize() {
		super.initialize();
		this.items = new CargoInvWrapper(this.items);
		this.allItems = this.items;
		if (this.fuelItems != null) {
			this.fuelItems = new CargoInvWrapper(this.fuelItems);
		}
		this.fluids = new CargoTankWrapper(this.fluids);
	}

	@Override
	public void write(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
		super.write(nbt, registries, clientPacket);
		nbt.putInt("TicksSinceLastExchange", ticksSinceLastExchange);
	}

	@Override
	public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket, @Nullable Contraption contraption) {
		super.read(nbt, registries, clientPacket, contraption);
		ticksSinceLastExchange = nbt.getIntOr("TicksSinceLastExchange", 0);
	}

	public void resetIdleCargoTracker() {
		ticksSinceLastExchange = 0;
	}

	public void tickIdleCargoTracker() {
		ticksSinceLastExchange++;
	}

	public int getTicksSinceLastExchange() {
		return ticksSinceLastExchange;
	}

	public int getVersion() {
		return version.get();
	}

	void changeDetected() {
		version.incrementAndGet();
		resetIdleCargoTracker();
	}

	private final SnapshotJournal<Unit> changeJournal = new SnapshotJournal<>() {
		@Override
		protected Unit createSnapshot() {
			return Unit.INSTANCE;
		}

		@Override
		protected void revertToSnapshot(Unit snapshot) {
		}

		@Override
		protected void onRootCommit(Unit originalState) {
			changeDetected();
		}
	};

	class CargoInvWrapper extends MountedItemStorageWrapper {
		CargoInvWrapper(MountedItemStorageWrapper wrapped) {
			super(wrapped.storages);
		}

		@Override
		public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
			int inserted = super.insert(index, resource, amount, transaction);
			if (inserted > 0)
				changeJournal.updateSnapshots(transaction);
			return inserted;
		}

		@Override
		public int insert(ItemResource resource, int amount, TransactionContext transaction) {
			int inserted = super.insert(resource, amount, transaction);
			if (inserted > 0)
				changeJournal.updateSnapshots(transaction);
			return inserted;
		}

		@Override
		public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
			int extracted = super.extract(index, resource, amount, transaction);
			if (extracted > 0)
				changeJournal.updateSnapshots(transaction);
			return extracted;
		}

		@Override
		public int extract(ItemResource resource, int amount, TransactionContext transaction) {
			int extracted = super.extract(resource, amount, transaction);
			if (extracted > 0)
				changeJournal.updateSnapshots(transaction);
			return extracted;
		}

		@Override
		public void setStackInSlot(int slot, ItemStack stack) {
			if (!ItemStack.matches(stack, getStackInSlot(slot)))
				changeDetected();
			super.setStackInSlot(slot, stack);
		}

	}

	class CargoTankWrapper extends MountedFluidStorageWrapper {
		CargoTankWrapper(MountedFluidStorageWrapper wrapped) {
			super(wrapped.storages);
		}

		@Override
		public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
			int filled = super.insert(index, resource, amount, transaction);
			if (filled > 0)
				changeJournal.updateSnapshots(transaction);
			return filled;
		}

		@Override
		public int insert(FluidResource resource, int amount, TransactionContext transaction) {
			int filled = super.insert(resource, amount, transaction);
			if (filled > 0)
				changeJournal.updateSnapshots(transaction);
			return filled;
		}

		@Override
		public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
			int drained = super.extract(index, resource, amount, transaction);
			if (drained > 0)
				changeJournal.updateSnapshots(transaction);
			return drained;
		}

		@Override
		public int extract(FluidResource resource, int amount, TransactionContext transaction) {
			int drained = super.extract(resource, amount, transaction);
			if (drained > 0)
				changeJournal.updateSnapshots(transaction);
			return drained;
		}

	}

}
