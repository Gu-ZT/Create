package com.simibubi.create.content.contraptions.actors.psi;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.foundation.item.ItemHandlerWrapper;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Unit;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.EmptyResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class PortableItemInterfaceBlockEntity extends PortableStorageInterfaceBlockEntity {

	protected ResourceHandler<ItemResource> capability;

	public PortableItemInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		capability = createEmptyHandler();
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(
				Capabilities.Item.BLOCK,
				AllBlockEntityTypes.PORTABLE_STORAGE_INTERFACE.get(),
				(be, context) -> be.capability
		);
	}

	@Override
	public void startTransferringTo(Contraption contraption, float distance) {
		capability = new InterfaceItemHandler(contraption.getStorage().getAllItems());
		invalidateCapability();
        if (level != null && !level.isClientSide())
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
		super.startTransferringTo(contraption, distance);
	}

	@Override
	protected void stopTransferring() {
		capability = createEmptyHandler();
		invalidateCapability();
        if (level != null && !level.isClientSide())
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
		super.stopTransferring();
	}

	private ResourceHandler<ItemResource> createEmptyHandler() {
		return new InterfaceItemHandler(EmptyResourceHandler.instance());
	}

	@Override
	protected void invalidateCapability() {
		invalidateCapabilities();
	}

	private final SnapshotJournal<Unit> transferJournal = new SnapshotJournal<>() {
		@Override
		protected Unit createSnapshot() {
			return Unit.INSTANCE;
		}

		@Override
		protected void revertToSnapshot(Unit snapshot) {
		}

		@Override
		protected void onRootCommit(Unit originalState) {
			onContentTransferred();
		}
	};

	class InterfaceItemHandler extends ItemHandlerWrapper {

		public InterfaceItemHandler(ResourceHandler<ItemResource> wrapped) {
			super(wrapped);
		}

		@Override
		public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
			if (!canTransfer())
				return 0;
			int extracted = super.extract(index, resource, amount, transaction);
			if (extracted > 0)
				transferJournal.updateSnapshots(transaction);
			return extracted;
		}

		@Override
		public int extract(ItemResource resource, int amount, TransactionContext transaction) {
			if (!canTransfer())
				return 0;
			int extracted = super.extract(resource, amount, transaction);
			if (extracted > 0)
				transferJournal.updateSnapshots(transaction);
			return extracted;
		}

		@Override
		public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
			if (!canTransfer())
				return 0;
			int inserted = super.insert(index, resource, amount, transaction);
			if (inserted > 0)
				transferJournal.updateSnapshots(transaction);
			return inserted;
		}

		@Override
		public int insert(ItemResource resource, int amount, TransactionContext transaction) {
			if (!canTransfer())
				return 0;
			int inserted = super.insert(resource, amount, transaction);
			if (inserted > 0)
				transferJournal.updateSnapshots(transaction);
			return inserted;
		}

	}

}
