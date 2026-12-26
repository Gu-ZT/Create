package com.simibubi.create.content.kinetics.deployer;

import java.util.List;
import java.util.Set;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.IAssemblyRecipe;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

public class DeployerApplicationRecipe extends ItemApplicationRecipe implements IAssemblyRecipe {

	public DeployerApplicationRecipe(ItemApplicationRecipeParams params) {
		super(AllRecipeTypes.DEPLOYING, params);
	}

	@Override
	protected int getMaxOutputCount() {
		return 4;
	}

	public static RecipeHolder<DeployerApplicationRecipe> convert(RecipeHolder<?> sandpaperRecipe) {
		Identifier origId = sandpaperRecipe.id().identifier();
		Identifier id = Identifier.fromNamespaceAndPath(
				origId.getNamespace(),
				origId.getPath() + "_using_deployer"
		);
		ItemApplicationRecipe.Builder<DeployerApplicationRecipe> builder =
			new ItemApplicationRecipe.Builder<>(DeployerApplicationRecipe::new, id);
		if (sandpaperRecipe.value() instanceof ProcessingRecipe<?, ?> pr) {
			if (!pr.getIngredients().isEmpty())
				builder.require(pr.getIngredients().get(0));
			builder.require(AllItemTags.SANDPAPER.tag);
			if (!pr.getRollableResults().isEmpty())
				builder.output(pr.getRollableResults().get(0));
		}
		DeployerApplicationRecipe recipe = builder.build();
		return new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe);
	}

	@Override
	public void addAssemblyIngredients(List<Ingredient> list) {
		list.add(ingredients.get(1));
	}

	@Override
	public Component getDescriptionForAssembly() {
		var firstItem = ingredients.get(1)
			.items()
			.findFirst();
		if (firstItem.isEmpty()) {
            return Component.literal("Invalid");
        }
		return CreateLang.translateDirect("recipe.assembly.deploying_item",
			Component.translatable(firstItem.get().value().getDescriptionId()).getString());
	}

	@Override
	public void addRequiredMachines(Set<ItemLike> list) {
		list.add(AllBlocks.DEPLOYER.get());
	}

}
