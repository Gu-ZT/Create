package com.simibubi.create.foundation.blockEntity.behaviour.inventory;

import java.util.function.Predicate;

import com.google.common.base.Predicates;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class TankManipulationBehaviour
	extends CapManipulationBehaviourBase<ResourceHandler<FluidResource>, TankManipulationBehaviour> {

	public static final BehaviourType<TankManipulationBehaviour> OBSERVE = new BehaviourType<>();
	private BehaviourType<TankManipulationBehaviour> behaviourType;

	public TankManipulationBehaviour(SmartBlockEntity be, InterfaceProvider target) {
		this(OBSERVE, be, target);
	}

	private TankManipulationBehaviour(BehaviourType<TankManipulationBehaviour> type, SmartBlockEntity be,
		InterfaceProvider target) {
		super(be, target);
		behaviourType = type;
	}

	public FluidStack extractAny() {
		boolean shouldSimulate = simulateNext;
		simulateNext = false;
		if (!hasInventory())
			return FluidStack.EMPTY;
		ResourceHandler<FluidResource> inventory = getInventory();
		Predicate<FluidStack> filterTest = getFilterTest(Predicates.alwaysTrue());
		for (int i = 0; i < inventory.size(); i++) {
			FluidResource res = inventory.getResource(i);
			int amount = inventory.getAmountAsInt(i);
			if (res.isEmpty() || amount <= 0)
				continue;
			FluidStack fluidInTank = res.toStack(amount);
			if (!filterTest.test(fluidInTank))
				continue;
			try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
				int drained = inventory.extract(i, res, amount, tx);
				if (!shouldSimulate)
					tx.commit();
				if (drained > 0)
					return res.toStack(drained);
			}
		}

		return FluidStack.EMPTY;
	}

	protected Predicate<FluidStack> getFilterTest(Predicate<FluidStack> customFilter) {
		Predicate<FluidStack> test = customFilter;
		FilteringBehaviour filter = blockEntity.getBehaviour(FilteringBehaviour.TYPE);
		if (filter != null)
			test = customFilter.and(filter::test);
		return test;
	}

	@Override
	protected BlockCapability<ResourceHandler<FluidResource>, Direction> capability() {
		return Capabilities.Fluid.BLOCK;
	}

	@Override
	public BehaviourType<?> getType() {
		return behaviourType;
	}

}
