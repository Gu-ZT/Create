package com.simibubi.create.foundation.utility;

import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * Specialized combined inventory wrapper with faster slot -> inv lookup
 * for the case when all inventories are the same size.
 *
 * <p>For context, CombinedResourceHandler implements this lookup by doing a linear scan of base indices per-inventory.
 * We could optimize this by using a binary search, however for vaults we control all the inventories going into
 * this and know that they all have the same number of slots. Just dividing by the number of slots per inventory
 * is sufficient to get the inventory index.
 *
 * <p>Throw in some sanity checks and fallbacks so this isn't obscenely fragile.
 */
public class SameSizeCombinedInvWrapper extends CombinedResourceHandler<ItemResource> {

	private final int numSlotsPerInv;
	private final int numCombinedSlots;

	@SafeVarargs
	private SameSizeCombinedInvWrapper(int numSlotsPerInv, ResourceHandler<ItemResource>... itemHandlers) {
		super(itemHandlers);

		this.numSlotsPerInv = numSlotsPerInv;
		this.numCombinedSlots = numSlotsPerInv * itemHandlers.length;
	}

	/**
	 * Create a SameSizeCombinedInvWrapper if all item handlers actually have the same size.
	 * Otherwise, falls back to the parent class.
	 */
	@SafeVarargs
	public static CombinedResourceHandler<ItemResource> create(ResourceHandler<ItemResource>... itemHandlers) {
		if (itemHandlers.length == 0) {
			// No need to subclass here.
			// Early out because we need to validate that all slots have the same length.
			return new CombinedResourceHandler<>(itemHandlers);
		}

		// If any inventories have different slot counts or 0 slots, fall back to the default impl.
		int firstInvNumSlots = itemHandlers[0].size();
		if (firstInvNumSlots <= 0) {
			return new CombinedResourceHandler<>(itemHandlers);
		}
		for (int i = 1; i < itemHandlers.length; i++) {
			if (firstInvNumSlots != itemHandlers[i].size()) {
				return new CombinedResourceHandler<>(itemHandlers);
			}
		}

		return new SameSizeCombinedInvWrapper(firstInvNumSlots, itemHandlers);
	}

	@Override
	protected int getHandlerIndex(int slot) {
		if (slot < 0 || slot >= numCombinedSlots) {
			throw new IndexOutOfBoundsException("Index " + slot + " out of bounds for length " + numCombinedSlots);
		}

		// Floor div go brr.
		return slot / numSlotsPerInv;
	}
}
