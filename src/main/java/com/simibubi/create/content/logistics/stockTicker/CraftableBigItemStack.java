package com.simibubi.create.content.logistics.stockTicker;

import java.util.List;

import com.simibubi.create.content.logistics.BigItemStack;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

public class CraftableBigItemStack extends BigItemStack {

	public Recipe<?> recipe;

	public CraftableBigItemStack(ItemStack stack, Recipe<?> recipe) {
		super(stack);
		this.recipe = recipe;
	}

	public List<Ingredient> getIngredients() {
		return recipe.placementInfo().ingredients();
	}

	public int getOutputCount(Level level) {
		if (recipe instanceof CraftingRecipe cr) {
			ItemStack assembled = cr.assemble(CraftingInput.EMPTY);
			if (!assembled.isEmpty())
				return assembled.getCount();
		}
		return Math.max(1, stack.getCount());
	}

}
