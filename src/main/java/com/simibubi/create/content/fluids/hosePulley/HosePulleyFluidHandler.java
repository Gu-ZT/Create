package com.simibubi.create.content.fluids.hosePulley;

import java.util.function.Supplier;

import com.simibubi.create.content.fluids.transfer.FluidDrainingBehaviour;
import com.simibubi.create.content.fluids.transfer.FluidFillingBehaviour;
import com.simibubi.create.foundation.fluid.FluidHelper;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class HosePulleyFluidHandler implements ResourceHandler<FluidResource> {

	private static void onCommit(TransactionContext transaction, Runnable action) {
		new SnapshotJournal<Boolean>() {
			@Override
			protected Boolean createSnapshot() {
				return Boolean.TRUE;
			}

			@Override
			protected void revertToSnapshot(Boolean snapshot) {
			}

			@Override
			protected void onRootCommit(Boolean originalState) {
				action.run();
			}
		}.updateSnapshots(transaction);
	}

	// The dynamic interface

	@Override
	public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
		if (index != 0 || resource.isEmpty() || amount <= 0)
			return 0;
		if (!internalTank.isEmpty() && !internalTank.getResource(0).equals(resource))
			return 0;
		if (!FluidHelper.hasBlockState(resource.getFluid()))
			return 0;

		int diff = amount;
		int totalAmountAfterFill = diff + internalTank.getFluidAmount();
		boolean canDeposit = predicate.get() && totalAmountAfterFill >= 1000
			&& filler.tryDeposit(resource.getFluid(), rootPosGetter.get(), true);

		if (canDeposit) {
			diff -= 1000;
			if (diff <= 0) {
				int toDrain = -diff;
				if (toDrain > 0)
					internalTank.extract(0, resource, toDrain, transaction);
				onCommit(transaction, () -> {
					if (filler.tryDeposit(resource.getFluid(), rootPosGetter.get(), false))
						drainer.counterpartActed();
				});
				return amount;
			}
			int inserted = internalTank.insert(0, resource, diff, transaction);
			onCommit(transaction, () -> {
				if (filler.tryDeposit(resource.getFluid(), rootPosGetter.get(), false))
					drainer.counterpartActed();
			});
			return inserted + 1000;
		}

		return internalTank.insert(0, resource, amount, transaction);
	}

	@Override
	public FluidResource getResource(int index) {
		if (internalTank.isEmpty()) {
			FluidStack drainable = drainer.getDrainableFluid(rootPosGetter.get());
			return drainable.isEmpty() ? FluidResource.EMPTY : FluidResource.of(drainable);
		}
		return internalTank.getResource(index);
	}

	@Override
	public long getAmountAsLong(int index) {
		if (internalTank.isEmpty()) {
			FluidStack drainable = drainer.getDrainableFluid(rootPosGetter.get());
			return drainable.isEmpty() ? 0 : drainable.getAmount();
		}
		return internalTank.getAmountAsLong(index);
	}

	@Override
	public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
		if (index != 0 || resource.isEmpty() || amount <= 0)
			return 0;
		if (!internalTank.isEmpty() && !internalTank.getResource(0).equals(resource))
			return 0;
		if (internalTank.getFluidAmount() >= 1000)
			return internalTank.extract(0, resource, amount, transaction);

		BlockPos pos = rootPosGetter.get();
		FluidStack returned = drainer.getDrainableFluid(pos);
		if (!predicate.get() || !drainer.pullNext(pos, true))
			return internalTank.extract(0, resource, amount, transaction);

		if (returned.isEmpty() || !resource.matches(returned))
			return internalTank.extract(0, resource, amount, transaction);

		int existing = internalTank.getFluidAmount();
		int available = 1000 + existing;
		int drained = Math.min(amount, available);
		int leftover = available - drained;

		if (leftover > existing) {
			internalTank.insert(0, resource, leftover - existing, transaction);
		} else if (leftover < existing) {
			internalTank.extract(0, resource, existing - leftover, transaction);
		}

		onCommit(transaction, () -> {
			if (drainer.pullNext(pos, false))
				filler.counterpartActed();
		});
		return drained;
	}

	//

	private SmartFluidTank internalTank;
	private FluidFillingBehaviour filler;
	private FluidDrainingBehaviour drainer;
	private Supplier<BlockPos> rootPosGetter;
	private Supplier<Boolean> predicate;

	public HosePulleyFluidHandler(SmartFluidTank internalTank, FluidFillingBehaviour filler,
		FluidDrainingBehaviour drainer, Supplier<BlockPos> rootPosGetter, Supplier<Boolean> predicate) {
		this.internalTank = internalTank;
		this.filler = filler;
		this.drainer = drainer;
		this.rootPosGetter = rootPosGetter;
		this.predicate = predicate;
	}

	@Override
	public int size() {
		return internalTank.size();
	}

	@Override
	public long getCapacityAsLong(int index, FluidResource resource) {
		return internalTank.getCapacityAsLong(index, resource);
	}

	@Override
	public boolean isValid(int index, FluidResource resource) {
		return internalTank.isValid(index, resource);
	}

	public SmartFluidTank getInternalTank() {
		return internalTank;
	}

}
