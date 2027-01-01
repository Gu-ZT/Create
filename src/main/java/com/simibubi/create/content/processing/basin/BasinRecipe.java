package com.simibubi.create.content.processing.basin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import org.jetbrains.annotations.NotNull;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour.TankSegment;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.TransmuteRecipe;
import net.minecraft.world.level.Level;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class BasinRecipe extends StandardProcessingRecipe<RecipeInput> {

	public static List<Ingredient> getRecipeIngredients(Recipe<?> recipe) {
		if (recipe instanceof ProcessingRecipe<?, ?> pr)
			return pr.getIngredients();
		return recipe.placementInfo().ingredients();
	}

	public static int getIngredientCount(Recipe<?> recipe) {
		return getRecipeIngredients(recipe).size();
	}

	public static ItemStack getRecipeResult(Recipe<?> recipe) {
		if (recipe instanceof ProcessingRecipe<?, ?> pr)
			return pr.getResultItem();
		if (recipe instanceof ShapedRecipe shaped)
			return shaped.assemble(CraftingInput.EMPTY);
		if (recipe instanceof ShapelessRecipe shapeless)
			return shapeless.assemble(CraftingInput.EMPTY);
		if (recipe instanceof TransmuteRecipe || recipe instanceof CustomRecipe)
			return ItemStack.EMPTY;
		if (recipe instanceof CraftingRecipe cr) {
			try {
				return cr.assemble(CraftingInput.EMPTY);
			} catch (RuntimeException ignored) {
				return ItemStack.EMPTY;
			}
		}
		return ItemStack.EMPTY;
	}

	public static boolean match(BasinBlockEntity basin, Recipe<?> recipe) {
		FilteringBehaviour filter = basin.getFilter();
		if (filter == null)
			return false;

		ItemStack recipeResult = getRecipeResult(recipe);
		if (!(recipe instanceof BasinRecipe) && recipeResult.isEmpty())
			return false;

		boolean filterTest = filter.test(recipeResult);
		if (recipe instanceof BasinRecipe basinRecipe) {
			if (basinRecipe.getRollableResults()
				.isEmpty()
				&& !basinRecipe.getFluidResults()
				.isEmpty())
				filterTest = filter.test(basinRecipe.getFluidResults()
					.get(0));
		}

		if (!filterTest)
			return false;

		return apply(basin, recipe, true);
	}

	public static boolean apply(BasinBlockEntity basin, Recipe<?> recipe) {
		return apply(basin, recipe, false);
	}

	private static boolean apply(BasinBlockEntity basin, Recipe<?> recipe, boolean test) {
		boolean isBasinRecipe = recipe instanceof BasinRecipe;
		ResourceHandler<ItemResource> availableItems = basin.getLevel().getCapability(Capabilities.Item.BLOCK, basin.getBlockPos(), null);
		ResourceHandler<FluidResource> availableFluids = basin.getLevel().getCapability(Capabilities.Fluid.BLOCK, basin.getBlockPos(), null);

		if (availableItems == null || availableFluids == null)
			return false;

		HeatLevel heat = basin.getHeatLevel();
		if (isBasinRecipe && !((BasinRecipe) recipe).getRequiredHeat()
			.testBlazeBurner(heat))
			return false;

		List<ItemStack> recipeOutputItems = new ArrayList<>();
		List<FluidStack> recipeOutputFluids = new ArrayList<>();

		List<Ingredient> ingredients = new LinkedList<>(getRecipeIngredients(recipe));
		List<SizedFluidIngredient> fluidIngredients =
			isBasinRecipe ? ((BasinRecipe) recipe).getFluidIngredients() : Collections.emptyList();

		for (boolean simulate : Iterate.trueAndFalse) {

			if (!simulate && test)
				return true;

			int[] extractedItemsFromSlot = new int[availableItems.size()];
			boolean fluidsAffected = false;

			try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
				Ingredients:
				for (Ingredient ingredient : ingredients) {
					for (int slot = 0; slot < availableItems.size(); slot++) {
						ItemResource res = availableItems.getResource(slot);
						int amt = availableItems.getAmountAsInt(slot);
						if (res.isEmpty() || amt <= 0)
							continue;
						ItemStack candidate = res.toStack(1);
						if (!ingredient.test(candidate))
							continue;
						int extracted = availableItems.extract(slot, res, 1, tx);
						if (extracted <= 0)
							continue;
						extractedItemsFromSlot[slot]++;
						continue Ingredients;
					}

					// something wasn't found
					return false;
				}

				FluidIngredients:
				for (SizedFluidIngredient fluidIngredient : fluidIngredients) {
					int amountRequired = fluidIngredient.amount();

					for (int tank = 0; tank < availableFluids.size(); tank++) {
						FluidResource res = availableFluids.getResource(tank);
						int tankAmount = availableFluids.getAmountAsInt(tank);
						if (res.isEmpty() || tankAmount <= 0)
							continue;
						FluidStack fluidStack = res.toStack(tankAmount);
						if (!fluidIngredient.test(fluidStack))
							continue;
						int drainedAmount = availableFluids.extract(tank, res, Math.min(amountRequired, tankAmount), tx);
						if (drainedAmount <= 0)
							continue;
						fluidsAffected = true;
						amountRequired -= drainedAmount;
						if (amountRequired != 0)
							continue;
						continue FluidIngredients;
					}

					// something wasn't found
					return false;
				}

				if (simulate) {
					CraftingInput remainderInput = getCraftingInput(availableItems, extractedItemsFromSlot);

					if (recipe instanceof BasinRecipe basinRecipe) {
						recipeOutputItems.addAll(basinRecipe.rollResults(basin.getLevel().getRandom()));

						for (FluidStack fluidStack : basinRecipe.getFluidResults())
							if (!fluidStack.isEmpty())
								recipeOutputFluids.add(fluidStack);
						for (ItemStack stack : CraftingRecipe.defaultCraftingReminder(remainderInput))
							if (!stack.isEmpty())
								recipeOutputItems.add(stack);

					} else {
						ItemStack resultItem = getRecipeResult(recipe);
						if (!resultItem.isEmpty())
							recipeOutputItems.add(resultItem);

						if (recipe instanceof CraftingRecipe craftingRecipe) {
							for (ItemStack stack : craftingRecipe.getRemainingItems(remainderInput))
								if (!stack.isEmpty())
									recipeOutputItems.add(stack);
						}
					}
				}

				if (!basin.acceptOutputs(recipeOutputItems, recipeOutputFluids, simulate))
					return false;

				if (!simulate)
					tx.commit();
			}

			if (!simulate && fluidsAffected) {
				basin.getBehaviour(SmartFluidTankBehaviour.INPUT)
					.forEach(TankSegment::onFluidStackChanged);
				basin.getBehaviour(SmartFluidTankBehaviour.OUTPUT)
					.forEach(TankSegment::onFluidStackChanged);
			}
		}

		return true;
	}

	private static CraftingInput getCraftingInput(ResourceHandler<ItemResource> itemHandler, int[] extractedItemsFromSlot) {
		NonNullList<ItemStack> inv = NonNullList.create();

		for (int slot = 0; slot < itemHandler.size(); slot++) {
			if (extractedItemsFromSlot[slot] <= 0)
				continue;
			ItemResource res = itemHandler.getResource(slot);
			if (res.isEmpty())
				continue;

			for (int i = 0; i < extractedItemsFromSlot[slot]; i++) {
				inv.add(res.toStack(1));
			}
		}

		return new CraftingInput(0, 0, inv);
	}

	public static RecipeHolder<BasinRecipe> convertShapeless(RecipeHolder<?> recipe) {
		NonNullList<Ingredient> list = NonNullList.create();
		list.addAll(getRecipeIngredients(recipe.value()));
		BasinRecipe basinRecipe =
			new Builder<>(BasinRecipe::new, recipe.id().identifier()).withItemIngredients(list)
				.withSingleItemOutput(getRecipeResult(recipe.value()))
				.build();
		return new RecipeHolder<>(recipe.id(), basinRecipe);
	}

	protected BasinRecipe(IRecipeTypeInfo type, ProcessingRecipeParams params) {
		super(type, params);
	}

	public BasinRecipe(ProcessingRecipeParams params) {
		this(AllRecipeTypes.BASIN, params);
	}

	@Override
	protected int getMaxInputCount() {
		return 64;
	}

	@Override
	protected int getMaxOutputCount() {
		return 4;
	}

	@Override
	protected int getMaxFluidInputCount() {
		return 2;
	}

	@Override
	protected int getMaxFluidOutputCount() {
		return 2;
	}

	@Override
	protected boolean canRequireHeat() {
		return true;
	}

	@Override
	protected boolean canSpecifyDuration() {
		return true;
	}

	@Override
	public boolean matches(RecipeInput input, @NotNull Level worldIn) {
		return false;
	}

}
