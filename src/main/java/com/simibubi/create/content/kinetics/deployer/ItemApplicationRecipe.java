package com.simibubi.create.content.kinetics.deployer;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class ItemApplicationRecipe extends ProcessingRecipe<RecipeInput, ItemApplicationRecipeParams> {

	private boolean keepHeldItem;

	public ItemApplicationRecipe(AllRecipeTypes type, ItemApplicationRecipeParams params) {
		super(type, params);
		keepHeldItem = params.keepHeldItem;
	}

	@Override
	public boolean matches(RecipeInput inv, Level level) {
		return inv.size() >= 2 && getProcessedItem().test(inv.getItem(0)) && getRequiredHeldItem().test(inv.getItem(1));
	}

	@Override
	protected int getMaxInputCount() {
		return 2;
	}

	@Override
	protected int getMaxOutputCount() {
		return 4;
	}

	public boolean shouldKeepHeldItem() {
		return keepHeldItem;
	}

	public Ingredient getRequiredHeldItem() {
		if (ingredients.size() < 2)
			throw new IllegalStateException("Item Application Recipe has no tool!");
		return ingredients.get(1);
	}

	public Ingredient getProcessedItem() {
		if (ingredients.isEmpty())
			throw new IllegalStateException("Item Application Recipe has no ingredient!");
		return ingredients.get(0);
	}

	@FunctionalInterface
	public interface Factory<R extends ItemApplicationRecipe> extends ProcessingRecipe.Factory<ItemApplicationRecipeParams, R> {
		R create(ItemApplicationRecipeParams params);
	}

	public static class Builder<R extends ItemApplicationRecipe> extends ProcessingRecipeBuilder<ItemApplicationRecipeParams, R, Builder<R>> {
		public Builder(Factory<R> factory, Identifier recipeId) {
			super(factory, recipeId);
		}

		@Override
		protected ItemApplicationRecipeParams createParams() {
			return new ItemApplicationRecipeParams();
		}

		@Override
		public Builder<R> self() {
			return this;
		}

		public Builder<R> toolNotConsumed() {
			params.keepHeldItem = true;
			return this;
		}
	}

	public static <R extends ItemApplicationRecipe> RecipeSerializer<R> createSerializer(
		ProcessingRecipe.Factory<ItemApplicationRecipeParams, R> factory) {
		MapCodec<R> codec = ProcessingRecipe.codec(factory, ItemApplicationRecipeParams.CODEC);
		StreamCodec<RegistryFriendlyByteBuf, R> streamCodec = ProcessingRecipe.streamCodec(factory, ItemApplicationRecipeParams.STREAM_CODEC);
		return new RecipeSerializer<>(codec, streamCodec);
	}
}
