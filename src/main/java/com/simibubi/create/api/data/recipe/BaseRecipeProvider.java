package com.simibubi.create.api.data.recipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.simibubi.create.Create;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.WithConditions;

/**
 * A class containing some basic setup for other recipe generators to use.
 * Addons should extend this if they add a custom recipe type that is not
 * a processing recipe type and want to use Create's helpers.
 * For processing recipes extend {@link StandardProcessingRecipeGen}.
 */
public abstract class BaseRecipeProvider implements DataProvider {
	protected final PackOutput output;
	protected final CompletableFuture<HolderLookup.Provider> registries;
	protected final String modid;
	protected final List<GeneratedRecipe> all = new ArrayList<>();

	public BaseRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, String defaultNamespace) {
		this.output = output;
		this.registries = registries;
		this.modid = defaultNamespace;
	}

	protected Identifier asResource(String path) {
		return Identifier.fromNamespaceAndPath(modid, path);
	}

	protected GeneratedRecipe register(GeneratedRecipe recipe) {
		all.add(recipe);
		return recipe;
	}

	public void buildRecipes(RecipeOutput recipeOutput) {
		all.forEach(c -> c.register(recipeOutput));
		Create.LOGGER.info("{} registered {} recipe{}", getName(), all.size(), all.size() == 1 ? "" : "s");
	}

	@Override
	public CompletableFuture<?> run(CachedOutput cachedOutput) {
		PackOutput.PathProvider recipePathProvider = output.createRegistryElementsPathProvider(Registries.RECIPE);
		PackOutput.PathProvider advancementPathProvider = output.createRegistryElementsPathProvider(Registries.ADVANCEMENT);
		Codec<Optional<WithConditions<Recipe<?>>>> conditionalRecipeCodec =
			ConditionalOps.createConditionalCodecWithConditions(Recipe.DIRECT_CODEC);

		return registries.thenCompose(provider -> {
			Set<Identifier> seen = new HashSet<>();
			List<CompletableFuture<?>> futures = new ArrayList<>();

			RecipeOutput recipeOutput = new RecipeOutput() {
				@Override
				public void accept(ResourceKey<Recipe<?>> key, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
					Identifier id = key.identifier();
					if (!seen.add(id)) {
						throw new IllegalStateException("Duplicate recipe " + id);
					}
					Optional<WithConditions<Recipe<?>>> wrapped = Optional.of(new WithConditions<>(Arrays.asList(conditions), recipe));
					futures.add(DataProvider.saveStable(cachedOutput, provider, conditionalRecipeCodec, wrapped, recipePathProvider.json(id)));
					if (advancement != null) {
						futures.add(DataProvider.saveStable(cachedOutput, provider, Advancement.CODEC, advancement.value(), advancementPathProvider.json(advancement.id())));
					}
				}

				@Override
				public Advancement.Builder advancement() {
					return Advancement.Builder.recipeAdvancement();
				}

				@Override
				public <S> HolderGetter<S> lookup(ResourceKey<? extends Registry<? extends S>> registryKey) {
					return provider.lookupOrThrow(registryKey);
				}

				@Override
				public <S> Stream<Holder.Reference<S>> listContextElements(ResourceKey<? extends Registry<? extends S>> registryKey) {
					return provider.lookup(registryKey)
						.map(HolderLookup::listElements)
						.orElseGet(Stream::empty);
				}
			};

			buildRecipes(recipeOutput);
			return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
		});
	}

	@Override
	public String getName() {
		return modid + "'s recipes";
	}

	@FunctionalInterface
	public interface GeneratedRecipe {
		void register(RecipeOutput recipeOutput);
	}
}
