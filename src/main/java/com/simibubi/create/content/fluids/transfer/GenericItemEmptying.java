package com.simibubi.create.content.fluids.transfer;

import java.util.List;
import java.util.Optional;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.fluids.potion.PotionFluidHandler;

import net.createmod.catnip.data.Pair;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class GenericItemEmptying {

	public static boolean canItemBeEmptied(Level world, ItemStack stack) {
		if (stack.isEmpty())
			return false;
		if (PotionFluidHandler.isPotionItem(stack))
			return true;

		if (AllRecipeTypes.EMPTYING.find(new SingleRecipeInput(stack), world)
			.isPresent())
			return true;

		ResourceHandler<FluidResource> capability = stack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forStack(stack));
		if (capability == null)
			return false;
		for (int i = 0; i < capability.size(); i++) {
			if (capability.getAmountAsInt(i) > 0 && !capability.getResource(i).isEmpty())
				return true;
		}
		return false;
	}

	public static Pair<FluidStack, ItemStack> emptyItem(Level level, ItemStack stack, boolean simulate) {
		FluidStack resultingFluid = FluidStack.EMPTY;
		ItemStack resultingItem = ItemStack.EMPTY;

		if (stack.isEmpty())
			return Pair.of(resultingFluid, resultingItem);

		if (PotionFluidHandler.isPotionItem(stack))
			return PotionFluidHandler.emptyPotion(stack, simulate);

		Optional<RecipeHolder<Recipe<SingleRecipeInput>>> recipe = AllRecipeTypes.EMPTYING.find(new SingleRecipeInput(stack), level);
		if (recipe.isPresent()) {
			EmptyingRecipe emptyingRecipe = (EmptyingRecipe) recipe.get().value();
			List<ItemStack> results = emptyingRecipe.rollResults(level.getRandom());
			if (!simulate)
				stack.shrink(1);
			resultingItem = results.isEmpty() ? ItemStack.EMPTY : results.get(0);
			resultingFluid = emptyingRecipe.getResultingFluid();
			return Pair.of(resultingFluid, resultingItem);
		}

		ItemStack split = stack.copy();
		split.setCount(1);
		ItemStacksResourceHandler singleSlot = new ItemStacksResourceHandler(NonNullList.of(ItemStack.EMPTY, split));
		ItemAccess itemAccess = ItemAccess.forHandlerIndex(singleSlot, 0);
		ResourceHandler<FluidResource> capability = split.getCapability(Capabilities.Fluid.ITEM, itemAccess);
		if (capability == null)
			return Pair.of(resultingFluid, resultingItem);

		for (int i = 0; i < capability.size(); i++) {
			FluidResource resource = capability.getResource(i);
			if (resource.isEmpty() || capability.getAmountAsInt(i) <= 0)
				continue;
			try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
				int drained = capability.extract(i, resource, 1000, tx);
				if (drained > 0) {
					resultingFluid = resource.toStack(drained);
					tx.commit();
					break;
				}
			}
		}

		resultingItem = itemAccess.getResource().isEmpty()
			? ItemStack.EMPTY
			: itemAccess.getResource().toStack(itemAccess.getAmount());
		if (!simulate)
			stack.shrink(1);

		return Pair.of(resultingFluid, resultingItem);
	}

}
