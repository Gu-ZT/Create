package com.simibubi.create.content.processing.sequenced;

import java.util.List;
import java.util.Set;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public interface IAssemblyRecipe {
	default boolean supportsAssembly() {
		return true;
	}
	Component getDescriptionForAssembly();

	void addRequiredMachines(Set<ItemLike> list);

	void addAssemblyIngredients(List<Ingredient> list);

	default void addAssemblyFluidIngredients(List<SizedFluidIngredient> list) {
	}

	// JEI compat gated for Milestone 1
	// Supplier<Supplier<SequencedAssemblySubCategory>> getJEISubCategory();
}
