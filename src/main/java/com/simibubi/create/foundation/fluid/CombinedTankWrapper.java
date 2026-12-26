package com.simibubi.create.foundation.fluid;

import net.createmod.catnip.data.Iterate;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Combines multiple {@link ResourceHandler}{@code <FluidResource>} instances into one handler.
 */
public class CombinedTankWrapper extends CombinedResourceHandler<FluidResource> {

	protected final ResourceHandler<FluidResource>[] handlers;
	protected boolean enforceVariety;

	@SafeVarargs
	public CombinedTankWrapper(ResourceHandler<FluidResource>... fluidHandlers) {
		super(fluidHandlers);
		this.handlers = fluidHandlers;
	}

	public CombinedTankWrapper enforceVariety() {
		enforceVariety = true;
		return this;
	}

	public int getTanks() {
		return size();
	}

	public FluidStack getFluidInTank(int tank) {
		FluidResource res = getResource(tank);
		int amount = getAmountAsInt(tank);
		return res.isEmpty() || amount <= 0 ? FluidStack.EMPTY : res.toStack(amount);
	}

	public int getTankCapacity(int tank) {
		return getCapacityAsInt(tank, getResource(tank));
	}

	@Override
	public int insert(FluidResource resource, int amount, TransactionContext transaction) {
		if (resource.isEmpty() || amount <= 0)
			return 0;

		int remaining = amount;
		int filled = 0;
		boolean fittingHandlerFound = false;

		Outer: for (boolean searchPass : Iterate.trueAndFalse) {
			for (ResourceHandler<FluidResource> handler : handlers) {
				for (int i = 0; i < handler.size(); i++) {
					if (searchPass && handler.getResource(i).equals(resource) && handler.getAmountAsInt(i) > 0)
						fittingHandlerFound = true;
				}
				if (searchPass && !fittingHandlerFound)
					continue;

				int inserted = handler.insert(resource, remaining, transaction);
				remaining -= inserted;
				filled += inserted;

				if (remaining <= 0)
					break Outer;
				if (fittingHandlerFound && (enforceVariety || inserted != 0))
					break Outer;
			}
		}

		return filled;
	}
}
