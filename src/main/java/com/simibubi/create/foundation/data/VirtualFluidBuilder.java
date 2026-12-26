package com.simibubi.create.foundation.data;

import dev.anvilcraft.lib.v2.registrum.AbstractRegistrum;
import dev.anvilcraft.lib.v2.registrum.builders.BuilderCallback;
import dev.anvilcraft.lib.v2.registrum.builders.FluidBuilder;
import dev.anvilcraft.lib.v2.util.nullness.NonNullSupplier;

import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

/**
 * For registering fluids with no buckets/blocks (NeoForge 26.4 single-fluid model).
 */
public class VirtualFluidBuilder<T extends BaseFlowingFluid, P> extends FluidBuilder<T, P> {

	public VirtualFluidBuilder(
		AbstractRegistrum<?> owner,
		P parent,
		String name,
		BuilderCallback callback,
		Identifier stillTexture,
		Identifier flowingTexture,
		FluidFactory<T> fluidFactory
	) {
		super(owner, parent, name, callback, fluidFactory);
		noBlock();
		noBucket();
		fluidModel(stillTexture, flowingTexture);
	}

	@Override
	public NonNullSupplier<T> asSupplier() {
		return this::getEntry;
	}
}
