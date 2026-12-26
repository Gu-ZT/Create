package com.simibubi.create.foundation.item;

import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class ItemHandlerWrapper extends DelegatingResourceHandler<ItemResource> {

	public ItemHandlerWrapper(ResourceHandler<ItemResource> wrapped) {
		super(() -> wrapped);
	}
}
