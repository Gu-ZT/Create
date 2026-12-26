package com.simibubi.create.content.contraptions.actors.psi;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.content.contraptions.Contraption;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Unit;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.EmptyResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class PortableFluidInterfaceBlockEntity extends PortableStorageInterfaceBlockEntity {

	protected ResourceHandler<FluidResource> capability;

	public PortableFluidInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		capability = createEmptyHandler();
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(
				Capabilities.Fluid.BLOCK,
				AllBlockEntityTypes.PORTABLE_FLUID_INTERFACE.get(),
				(be, context) -> be.capability
		);
	}

	@Override
	public void startTransferringTo(Contraption contraption, float distance) {
		capability = new InterfaceFluidHandler(contraption.getStorage().getFluids());
		invalidateCapability();
		super.startTransferringTo(contraption, distance);
	}

	@Override
	protected void invalidateCapability() {
		invalidateCapabilities();
	}

	@Override
	protected void stopTransferring() {
		capability = createEmptyHandler();
		invalidateCapability();
		super.stopTransferring();
	}

	private ResourceHandler<FluidResource> createEmptyHandler() {
		return new InterfaceFluidHandler(EmptyResourceHandler.instance());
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

	public class InterfaceFluidHandler extends DelegatingResourceHandler<FluidResource> {

		public InterfaceFluidHandler(ResourceHandler<FluidResource> wrapped) {
			super(() -> wrapped);
		}

		@Override
		public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
			if (!isConnected())
				return 0;
			int filled = super.insert(index, resource, amount, transaction);
			if (filled > 0)
				transferJournal.updateSnapshots(transaction);
			return filled;
		}

		@Override
		public int insert(FluidResource resource, int amount, TransactionContext transaction) {
			if (!isConnected())
				return 0;
			int filled = super.insert(resource, amount, transaction);
			if (filled > 0)
				transferJournal.updateSnapshots(transaction);
			return filled;
		}

		@Override
		public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
			if (!canTransfer())
				return 0;
			int drained = super.extract(index, resource, amount, transaction);
			if (drained > 0)
				transferJournal.updateSnapshots(transaction);
			return drained;
		}

		@Override
		public int extract(FluidResource resource, int amount, TransactionContext transaction) {
			if (!canTransfer())
				return 0;
			int drained = super.extract(resource, amount, transaction);
			if (drained > 0)
				transferJournal.updateSnapshots(transaction);
			return drained;
		}

		public void keepAlive() {
			onContentTransferred();
		}

	}

}
