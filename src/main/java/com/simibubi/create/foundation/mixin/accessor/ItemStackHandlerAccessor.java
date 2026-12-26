package com.simibubi.create.foundation.mixin.accessor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.core.NonNullList;
import net.neoforged.neoforge.transfer.StacksResourceHandler;

@Mixin(StacksResourceHandler.class)
public interface ItemStackHandlerAccessor<S> {
	@Accessor("stacks")
	NonNullList<S> create$getStacks();
}
