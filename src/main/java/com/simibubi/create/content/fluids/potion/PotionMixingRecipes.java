package com.simibubi.create.content.fluids.potion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.simibubi.create.Create;
import com.simibubi.create.content.fluids.potion.PotionFluid.BottleType;
import com.simibubi.create.content.kinetics.mixer.MixingRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Builder;

import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.predicates.PotionsPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PotionIngredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public class PotionMixingRecipes {

	public static final List<Item> SUPPORTED_CONTAINERS = List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION);

	private static List<RecipeHolder<MixingRecipe>> RECIPES;
	private static Map<Item, List<MixingRecipe>> SORTED;

	private static boolean alreadyGenerated = false;
	private static boolean alreadySorted = false;

	public static List<RecipeHolder<MixingRecipe>> createRecipes(Level level) {
		if (!alreadyGenerated) {
			RECIPES = createRecipesImpl(level);
			alreadyGenerated = true;
		}

		return RECIPES;
	}

	public static Map<Item, List<MixingRecipe>> sortRecipesByItem(Level level) {
		if (!alreadySorted) {
			SORTED = sortRecipesByItem(createRecipes(level));
			alreadySorted = true;
		}

		return SORTED;
	}

	private static List<RecipeHolder<MixingRecipe>> createRecipesImpl(Level level) {
		List<RecipeHolder<MixingRecipe>> mixingRecipes = new ArrayList<>();
		if (!(level instanceof ServerLevel serverLevel))
			return mixingRecipes;

		int recipeIndex = 0;
		List<Reference<Potion>> allPotions = level.registryAccess()
			.lookupOrThrow(Registries.POTION)
			.listElements()
			.toList();

		for (RecipeHolder<BrewingRecipe> holder : serverLevel.recipeAccess().recipeMap().byType(RecipeType.BREWING)) {
			BrewingRecipe brewingRecipe = holder.value();
			ItemStack outputStack = brewingRecipe.getOutput().create();
			Item outputItem = outputStack.getItem();
			if (!SUPPORTED_CONTAINERS.contains(outputItem))
				continue;

			PotionIngredient input = brewingRecipe.getInput();
			Ingredient reagent = brewingRecipe.getReagent().ingredient();
			PotionContents outputContents = outputStack.get(DataComponents.POTION_CONTENTS);
			BottleType outputBottleType = PotionFluidHandler.bottleTypeFromItem(outputItem);

			List<Item> matchingInputItems = input.ingredient().items()
				.map(Holder::value)
				.filter(SUPPORTED_CONTAINERS::contains)
				.toList();

			for (Item inputItem : matchingInputItems) {
				BottleType inputBottleType = PotionFluidHandler.bottleTypeFromItem(inputItem);
				PotionsPredicate predicate = input.potions().orElse(null);
				if (predicate != null && predicate.potions().isPresent()) {
					HolderSet<Potion> inputPotions = predicate.potions().get();
					for (Holder<Potion> fromPotion : inputPotions) {
						FluidStack fromFluid = PotionFluidHandler.getFluidFromPotion(new PotionContents(fromPotion), inputBottleType, 1000);
						FluidStack toFluid = outputContents != null
							? PotionFluidHandler.getFluidFromPotion(outputContents, outputBottleType, 1000)
							: PotionFluidHandler.getFluidFromPotion(new PotionContents(fromPotion), outputBottleType, 1000);
						mixingRecipes.add(createRecipe("potion_mixing_" + recipeIndex++, reagent, fromFluid, toFluid));
					}
				} else if (outputContents == null) {
					for (Reference<Potion> potion : allPotions) {
						FluidStack fromFluid = PotionFluidHandler.getFluidFromPotion(new PotionContents(potion), inputBottleType, 1000);
						FluidStack toFluid = PotionFluidHandler.getFluidFromPotion(new PotionContents(potion), outputBottleType, 1000);
						mixingRecipes.add(createRecipe("potion_mixing_" + recipeIndex++, reagent, fromFluid, toFluid));
					}
				}
			}
		}

		return mixingRecipes;
	}

	private static RecipeHolder<MixingRecipe> createRecipe(String id, Ingredient ingredient, FluidStack fromFluid, FluidStack toFluid) {
		Identifier recipeId = Create.asResource(id);
		MixingRecipe recipe = new Builder<>(MixingRecipe::new, recipeId)
				.require(ingredient)
			.require(new SizedFluidIngredient(DataComponentFluidIngredient.of(false, fromFluid), fromFluid.getAmount()))
				.output(toFluid)
				.requiresHeat(HeatCondition.HEATED)
				.build();

		return new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, recipeId), recipe);
	}

	private static Map<Item, List<MixingRecipe>> sortRecipesByItem(List<RecipeHolder<MixingRecipe>> all) {
		Map<Item, List<MixingRecipe>> byItem = new HashMap<>();
		Set<Item> processedItems = new HashSet<>();
		for (RecipeHolder<MixingRecipe> recipe : all) {
			for (Ingredient ingredient : recipe.value().getIngredients()) {
				ingredient.items().forEach(holder -> {
					Item item = holder.value();
					if (processedItems.add(item)) {
						byItem.computeIfAbsent(item, i -> new ArrayList<>())
							.add(recipe.value());
					}
				});
			}
			processedItems.clear();
		}
		return byItem;
	}

}
