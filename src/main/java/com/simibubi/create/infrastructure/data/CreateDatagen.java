package com.simibubi.create.infrastructure.data;

import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.simibubi.create.AllKeys;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.data.CreateDatamapProvider;
import com.simibubi.create.foundation.data.DamageTypeTagGen;
import com.simibubi.create.foundation.data.recipe.CreateMechanicalCraftingRecipeGen;
import com.simibubi.create.foundation.data.recipe.CreateRecipeProvider;
import com.simibubi.create.foundation.data.recipe.CreateSequencedAssemblyRecipeGen;
import com.simibubi.create.foundation.data.recipe.CreateStandardRecipeGen;
import com.simibubi.create.foundation.utility.FilesHelper;
import dev.anvilcraft.lib.v2.registrum.providers.ProviderType;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;

import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class CreateDatagen {
	public static void gatherDataHighPriority(GatherDataEvent event) {
		if (event.getModContainer().getModId().equals(Create.ID))
			addExtraRegistrateData();
	}

	public static void gatherData(GatherDataEvent event) {
		if (!event.getModContainer().getModId().equals(Create.ID))
			return;

		DataGenerator generator = event.getGenerator();
		CompletableFuture<HolderLookup.Provider> lookupProvider = event.registries();

		if (event instanceof GatherDataEvent.Client) {
			event.addProvider(AllSoundEvents::provider);
			event.addProvider(CreateWikiBlockInfoProvider::new);
		}

		if (event instanceof GatherDataEvent.Server) {
			DatapackBuiltinEntriesProvider generatedEntriesProvider = event.addProvider(
				output -> GeneratedEntriesProvider.create(output, lookupProvider));
			CompletableFuture<HolderLookup.Provider> registries = generatedEntriesProvider.getRegistryProvider();

			event.addProvider(output -> new CreateRecipeSerializerTagsProvider(output, registries));
			event.addProvider(output -> new CreateContraptionTypeTagsProvider(output, registries));
			event.addProvider(output -> new CreateMountedItemStorageTypeTagsProvider(output, registries));
			event.addProvider(output -> new DamageTypeTagGen(output, registries));
			event.addProvider(output -> new AllAdvancements(output, registries));
			event.addProvider(output -> new CreateStandardRecipeGen(output, registries));
			event.addProvider(output -> new CreateMechanicalCraftingRecipeGen(output, registries));
			event.addProvider(output -> new CreateSequencedAssemblyRecipeGen(output, registries));
			event.addProvider(output -> new CreateDatamapProvider(output, registries));
			event.addProvider(output -> new VanillaHatOffsetGenerator(output, registries));
			event.addProvider(output -> new CreateEnchantmentTagsProvider(output, registries));

			PackOutput packOutput = generator.getPackOutput();
			CreateRecipeProvider.registerAllProcessing(generator, packOutput, registries);
		}
	}

	private static void addExtraRegistrateData() {
		CreateRegistrateTags.addGenerators();

		Create.registrate().addDataGenerator(ProviderType.LANG, provider -> {
			BiConsumer<String, String> langConsumer = provider::add;

			provideDefaultLang("interface", langConsumer);
			provideDefaultLang("tooltips", langConsumer);
			AllAdvancements.provideLang(langConsumer);
			AllSoundEvents.provideLang(langConsumer);
			AllKeys.provideLang(langConsumer);
			providePonderLang(langConsumer);
			new TagLangGenerator(langConsumer).generate();
		});
	}

	private static void provideDefaultLang(String fileName, BiConsumer<String, String> consumer) {
		String path = "assets/create/lang/default/" + fileName + ".json";
		JsonElement jsonElement = FilesHelper.loadJsonResource(path);
		if (jsonElement == null) {
			throw new IllegalStateException(String.format("Could not find default lang file: %s", path));
		}
		JsonObject jsonObject = jsonElement.getAsJsonObject();
		for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
			String key = entry.getKey();
			String value = entry.getValue().getAsString();
			consumer.accept(key, value);
		}
	}

	private static void providePonderLang(BiConsumer<String, String> consumer) {
		PonderIndex.getLangAccess().provideLang(Create.ID, consumer);
	}
}
