package com.simibubi.create.api.contraption.dispenser;

import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.impl.contraption.dispenser.DispenserBehaviorConverter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * A parallel to {@link DispenseBehavior}, for use by mounted dispensers.
 * Create will attempt to wrap existing {@link DispenseBehavior}s, but this interface can be used to provide better or fixed behavior.
 * @see DefaultMountedDispenseBehavior
 * @see MountedProjectileDispenseBehavior
 * @see OptionalMountedDispenseBehavior
 */
@FunctionalInterface
public interface MountedDispenseBehavior {
	SimpleRegistry<Item, MountedDispenseBehavior> REGISTRY = Util.make(() -> {
		SimpleRegistry<Item, MountedDispenseBehavior> registry = SimpleRegistry.create();
		registry.registerProvider(DispenserBehaviorConverter.INSTANCE);
		return registry;
	});

	/**
	 * Dispense the given stack into the world.
	 * @param stack the stack to dispense. Safe to modify, behaviors are given a copy
	 * @param context the MovementContext of the dispenser
	 * @param pos the BlockPos being visited by the dispenser
	 * @return the remaining stack after dispensing one item
	 */
	ItemStack dispense(ItemStack stack, MovementContext context, BlockPos pos);

	// utilities for implementations

	static Vec3 getDispenserNormal(MovementContext ctx) {
		Direction facing = ctx.state.getValue(DispenserBlock.FACING);
		Vec3 normal = facing.getUnitVec3();
		return ctx.rotation.apply(normal).normalize();
	}

	static Direction getClosestFacingDirection(Vec3 facing) {
		return Direction.getApproximateNearest(facing);
	}

	/**
	 * Attempt to place an item back into the inventory. This is used in the case of item overflow, such as a stack
	 * of buckets becoming two separate stacks when one is filled with water.
	 * <p>
	 * First tries to insert directly into the dispenser inventory. If that fails, it then tries the contraption's
	 * whole inventory. If that still fails, the stack is dispensed into the world with the default behavior.
	 * @param stack the stack to store in the inventory
	 * @param context the MovementContext given to the behavior
	 * @param pos the position given to the behavior
	 */
	static void placeItemInInventory(ItemStack stack, MovementContext context, BlockPos pos) {
		if (stack.isEmpty())
			return;
		ItemStack toInsert = stack.copy();
		ItemResource resource = ItemResource.of(toInsert);
		int remaining = toInsert.getCount();
		// try inserting into own inventory first
		ResourceHandler<ItemResource> ownStorage = context.getItemStorage();
		if (ownStorage != null) {
			try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
				int inserted = ownStorage.insert(resource, remaining, tx);
				tx.commit();
				remaining -= inserted;
			}
		}
		if (remaining > 0) {
			// next, try the whole contraption inventory
			ResourceHandler<ItemResource> contraption = context.contraption.getStorage().getAllItems();
			if (contraption != null) {
				try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
					int inserted = contraption.insert(resource, remaining, tx);
					tx.commit();
					remaining -= inserted;
				}
			}
			if (remaining > 0) {
				// if there's *still* something left, dispense into world
				DefaultMountedDispenseBehavior.INSTANCE.dispense(toInsert.copyWithCount(remaining), context, pos);
			}
		}
	}
}
