package com.simibubi.create.foundation.blockEntity.behaviour.inventory;

import java.util.concurrent.atomic.AtomicInteger;

import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class VersionedInventoryWrapper extends DelegatingResourceHandler<ItemResource> {

	public static final AtomicInteger idGenerator = new AtomicInteger();

	private int version;
	private final int id;
	private final SnapshotJournal<Integer> versionJournal = new SnapshotJournal<>() {
		@Override
		protected Integer createSnapshot() {
			return version;
		}

		@Override
		protected void revertToSnapshot(Integer snapshot) {
			version = snapshot;
		}
	};

	public VersionedInventoryWrapper(ResourceHandler<ItemResource> inventory) {
		super(inventory);
		this.id = idGenerator.getAndIncrement();
		this.version = 0;
	}

	public void incrementVersion() {
		version++;
	}

	public int getVersion() {
		return version;
	}

	public int getId() {
		return id;
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		int inserted = super.insert(index, resource, amount, transaction);
		if (inserted > 0) {
			versionJournal.updateSnapshots(transaction);
			incrementVersion();
		}
		return inserted;
	}

	@Override
	public int insert(ItemResource resource, int amount, TransactionContext transaction) {
		int inserted = super.insert(resource, amount, transaction);
		if (inserted > 0) {
			versionJournal.updateSnapshots(transaction);
			incrementVersion();
		}
		return inserted;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		int extracted = super.extract(index, resource, amount, transaction);
		if (extracted > 0) {
			versionJournal.updateSnapshots(transaction);
			incrementVersion();
		}
		return extracted;
	}

	@Override
	public int extract(ItemResource resource, int amount, TransactionContext transaction) {
		int extracted = super.extract(resource, amount, transaction);
		if (extracted > 0) {
			versionJournal.updateSnapshots(transaction);
			incrementVersion();
		}
		return extracted;
	}

}
