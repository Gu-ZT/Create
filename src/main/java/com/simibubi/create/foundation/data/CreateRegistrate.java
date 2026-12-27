package com.simibubi.create.foundation.data;

import static com.simibubi.create.foundation.data.TagGen.pickaxeOnly;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.CreateClient;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.registrate.CreateRegistrateRegistrationCallback;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.registry.registrate.SimpleBuilder;
import com.simibubi.create.content.decoration.encasing.CasingConnectivity;
import com.simibubi.create.content.fluids.VirtualFluid;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.simibubi.create.foundation.item.TooltipModifier;

import dev.anvilcraft.lib.v2.registrum.AbstractRegistrum;
import dev.anvilcraft.lib.v2.registrum.builders.AbstractBlockBuilder;
import dev.anvilcraft.lib.v2.registrum.builders.BlockBuilder;
import dev.anvilcraft.lib.v2.registrum.builders.BlockEntityBuilder.BlockEntityFactory;
import dev.anvilcraft.lib.v2.registrum.builders.Builder;
import dev.anvilcraft.lib.v2.registrum.builders.FluidBuilder;
import dev.anvilcraft.lib.v2.registrum.builders.ItemBuilder;
import dev.anvilcraft.lib.v2.registrum.util.entry.RegistryEntry;
import dev.anvilcraft.lib.v2.util.DistExecutor;
import dev.anvilcraft.lib.v2.util.nullness.NonNullConsumer;
import dev.anvilcraft.lib.v2.util.nullness.NonNullFunction;
import dev.anvilcraft.lib.v2.util.nullness.NonNullSupplier;

import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.RegisterEvent;

public class CreateRegistrate extends AbstractRegistrum<CreateRegistrate> {
	private static final Map<RegistryEntry<?, ?>, DeferredHolder<CreativeModeTab, CreativeModeTab>> TAB_LOOKUP =
		Collections.synchronizedMap(new IdentityHashMap<>());

	@Nullable
	protected Function<Item, TooltipModifier> currentTooltipModifierFactory;
	protected DeferredHolder<CreativeModeTab, CreativeModeTab> currentTab;

	protected CreateRegistrate(String modid) {
		super(modid);
	}

	public static CreateRegistrate create(String modid) {
		CreateRegistrate registrate = new CreateRegistrate(modid);
		CreateRegistrateRegistrationCallback.provideRegistrate(registrate);
		return registrate;
	}

	public static boolean isInCreativeTab(RegistryEntry<?, ?> entry, DeferredHolder<CreativeModeTab, CreativeModeTab> tab) {
		return TAB_LOOKUP.get(entry) == tab;
	}

	public CreateRegistrate setTooltipModifierFactory(@Nullable Function<Item, TooltipModifier> factory) {
		currentTooltipModifierFactory = factory;
		return self();
	}

	@Nullable
	public Function<Item, TooltipModifier> getTooltipModifierFactory() {
		return currentTooltipModifierFactory;
	}

	@Nullable
	public CreateRegistrate setCreativeTab(DeferredHolder<CreativeModeTab, CreativeModeTab> tab) {
		currentTab = tab;
		return self();
	}

	public DeferredHolder<CreativeModeTab, CreativeModeTab> getCreativeTab() {
		return currentTab;
	}

	@Override
	public CreateRegistrate registerEventListeners(IEventBus bus) {
		return super.registerEventListeners(bus);
	}

	@Override
	public synchronized <R, T extends R> CreateRegistrate addRegisterCallback(
		String name,
		ResourceKey<? extends Registry<R>> registryType,
		NonNullConsumer<? super T> callback
	) {
		return super.addRegisterCallback(name, registryType, callback);
	}

	@Override
	public synchronized <R> CreateRegistrate addRegisterCallback(
		ResourceKey<? extends Registry<R>> registryType,
		Runnable callback
	) {
		return super.addRegisterCallback(registryType, callback);
	}

	@Override
	protected synchronized void onRegister(RegisterEvent event) {
		super.onRegister(event);
	}

	@Override
	protected synchronized void onRegisterLate(RegisterEvent event) {
		super.onRegisterLate(event);
	}

	@Override
	public <T extends Item, P> ItemBuilder<T, P> item(P parent, String name, NonNullFunction<Item.Properties, T> factory) {
		ItemBuilder<T, P> builder = super.item(parent, name, factory);
		if (parent instanceof AbstractBlockBuilder<?, ?, ?>) {
			builder.properties(Item.Properties::useBlockDescriptionPrefix);
		}
		return builder;
	}

	@Override
	protected synchronized <R, T extends R> RegistryEntry<R, T> accept(
		String name,
		ResourceKey<? extends Registry<R>> type,
		Builder<R, T, ?, ?> builder,
		NonNullSupplier<? extends T> creator,
		NonNullFunction<DeferredHolder<R, T>, ? extends RegistryEntry<R, T>> entryFactory
	) {
		RegistryEntry<R, T> entry = super.accept(name, type, builder, creator, entryFactory);
		if (type.equals(Registries.ITEM) && currentTooltipModifierFactory != null) {
			Function<Item, TooltipModifier> factory = currentTooltipModifierFactory;
			this.addRegisterCallback(name, Registries.ITEM, item -> {
				TooltipModifier modifier = factory.apply(item);
				TooltipModifier.REGISTRY.register(item, modifier);
			});
		}
		if (currentTab != null)
			TAB_LOOKUP.put(entry, currentTab);

		return entry;
	}

	@Override
	public <T extends BlockEntity> CreateBlockEntityBuilder<T, CreateRegistrate> blockEntity(
		String name,
		BlockEntityFactory<T> factory
	) {
		return blockEntity(self(), name, factory);
	}

	@Override
	public <T extends BlockEntity, P> CreateBlockEntityBuilder<T, P> blockEntity(
		P parent,
		String name,
		BlockEntityFactory<T> factory
	) {
		return (CreateBlockEntityBuilder<T, P>) entry(
			name,
			callback -> CreateBlockEntityBuilder.createBuilder(this, parent, name, callback, factory)
		);
	}

	@Override
	public <T extends Entity> CreateEntityBuilder<T, CreateRegistrate> entity(
		String name,
		EntityType.EntityFactory<T> factory,
		MobCategory classification
	) {
		return this.entity(self(), name, factory, classification);
	}

	@Override
	public <T extends Entity, P> CreateEntityBuilder<T, P> entity(
		P parent,
		String name,
		EntityType.EntityFactory<T> factory,
		MobCategory classification
	) {
		return (CreateEntityBuilder<T, P>) this.entry(
			name,
			callback -> CreateEntityBuilder.create(this, parent, name, callback, factory, classification)
		);
	}

	// custom types

	public <T extends MountedItemStorageType<?>> SimpleBuilder<MountedItemStorageType<?>, T, CreateRegistrate> mountedItemStorage(
		String name, Supplier<T> supplier
	) {
		return this.entry(name, callback -> new SimpleBuilder<>(
			this, this, name, callback, CreateRegistries.MOUNTED_ITEM_STORAGE_TYPE, supplier
		).byBlock(MountedItemStorageType.REGISTRY));
	}

	public <T extends MountedFluidStorageType<?>> SimpleBuilder<MountedFluidStorageType<?>, T, CreateRegistrate> mountedFluidStorage(
		String name, Supplier<T> supplier
	) {
		return this.entry(name, callback -> new SimpleBuilder<>(
			this, this, name, callback, CreateRegistries.MOUNTED_FLUID_STORAGE_TYPE, supplier
		).byBlock(MountedFluidStorageType.REGISTRY));
	}

	public <T extends DisplaySource> SimpleBuilder<DisplaySource, T, CreateRegistrate> displaySource(
		String name, Supplier<T> supplier
	) {
		return this.entry(name, callback -> new SimpleBuilder<>(
			this, this, name, callback, CreateRegistries.DISPLAY_SOURCE, supplier
		).byBlock(DisplaySource.BY_BLOCK).byBlockEntity(DisplaySource.BY_BLOCK_ENTITY));
	}

	public <T extends DisplayTarget> SimpleBuilder<DisplayTarget, T, CreateRegistrate> displayTarget(
		String name, Supplier<T> supplier
	) {
		return this.entry(name, callback -> new SimpleBuilder<>(
			this, this, name, callback, CreateRegistries.DISPLAY_TARGET, supplier
		).byBlock(DisplayTarget.BY_BLOCK).byBlockEntity(DisplayTarget.BY_BLOCK_ENTITY));
	}

	/* Palettes */

	public <T extends Block> BlockBuilder<T, CreateRegistrate> paletteStoneBlock(
		String name,
		NonNullFunction<Properties, T> factory,
		NonNullSupplier<Block> propertiesFrom,
		boolean worldGenStone,
		boolean hasNaturalVariants
	) {
		return super.block(name, factory).initialProperties(propertiesFrom)
			.transform(pickaxeOnly())
			.tag(BlockTags.DRIPSTONE_REPLACEABLE)
			.tag(BlockTags.AZALEA_ROOT_REPLACEABLE)
			.tag(BlockTags.MOSS_REPLACEABLE)
			.tag(BlockTags.LUSH_GROUND_REPLACEABLE)
			.item()
			.build();
	}

	public BlockBuilder<Block, CreateRegistrate> paletteStoneBlock(
		String name,
		NonNullSupplier<Block> propertiesFrom,
		boolean worldGenStone,
		boolean hasNaturalVariants
	) {
		return paletteStoneBlock(name, Block::new, propertiesFrom, worldGenStone, hasNaturalVariants);
	}

	/* Fluids (NeoForge 26.4 FluidType-less single-fluid BaseFlowingFluid) */

	public <T extends BaseFlowingFluid> FluidBuilder<T, CreateRegistrate> virtualFluid(
		String name,
		FluidBuilder.FluidFactory<T> fluidFactory
	) {
		return virtualFluid(
			name,
			Identifier.fromNamespaceAndPath(getModid(), "fluid/" + name + "_still"),
			Identifier.fromNamespaceAndPath(getModid(), "fluid/" + name + "_flow"),
			fluidFactory
		);
	}

	public <T extends BaseFlowingFluid> FluidBuilder<T, CreateRegistrate> virtualFluid(
		String name,
		Identifier still,
		Identifier flow,
		FluidBuilder.FluidFactory<T> fluidFactory
	) {
		return entry(name, c -> new VirtualFluidBuilder<>(self(), self(), name, c, still, flow, fluidFactory));
	}

	public FluidBuilder<VirtualFluid, CreateRegistrate> virtualFluid(String name) {
		return virtualFluid(
			name,
			Identifier.fromNamespaceAndPath(getModid(), "fluid/" + name + "_still"),
			Identifier.fromNamespaceAndPath(getModid(), "fluid/" + name + "_flow")
		);
	}

	public FluidBuilder<VirtualFluid, CreateRegistrate> virtualFluid(String name, Identifier still, Identifier flow) {
		return entry(name, c -> new VirtualFluidBuilder<>(self(), self(), name, c, still, flow, VirtualFluid::create));
	}

	public FluidBuilder<BaseFlowingFluid, CreateRegistrate> standardFluid(String name) {
		return fluid(
			name,
			Identifier.fromNamespaceAndPath(getModid(), "fluid/" + name + "_still"),
			Identifier.fromNamespaceAndPath(getModid(), "fluid/" + name + "_flow")
		);
	}

	public <T extends BaseFlowingFluid> FluidBuilder<T, CreateRegistrate> standardFluid(
		String name,
		FluidBuilder.FluidFactory<T> fluidFactory
	) {
		return fluid(
			name,
			Identifier.fromNamespaceAndPath(getModid(), "fluid/" + name + "_still"),
			Identifier.fromNamespaceAndPath(getModid(), "fluid/" + name + "_flow"),
			fluidFactory
		);
	}

	/* Util */

	public static <T extends Block> NonNullConsumer<? super T> casingConnectivity(
		BiConsumer<T, CasingConnectivity> consumer
	) {
		return entry -> DistExecutor.run(Dist.CLIENT, () -> () -> registerCasingConnectivity(entry, consumer));
	}

	public static <T extends Block> NonNullConsumer<? super T> blockModel(
		Supplier<NonNullFunction<BlockStateModel, ? extends BlockStateModel>> func
	) {
		return entry -> DistExecutor.run(Dist.CLIENT, () -> () -> registerBlockModel(entry, func));
	}

	public static <T extends Item> NonNullConsumer<? super T> itemModel(
		Supplier<NonNullFunction<ItemModel, ? extends ItemModel>> func
	) {
		return entry -> DistExecutor.run(Dist.CLIENT, () -> () -> registerItemModel(entry, func));
	}

	public static NonNullConsumer<? super Block> connectedTextures(
		Supplier<ConnectedTextureBehaviour> behavior
	) {
		return entry -> DistExecutor.run(Dist.CLIENT, () -> () -> registerCTBehaviour(entry, behavior));
	}

	private static <T extends Block> void registerCasingConnectivity(T entry, BiConsumer<T, CasingConnectivity> consumer) {
		consumer.accept(entry, CreateClient.CASING_CONNECTIVITY);
	}

	private static void registerBlockModel(
		Block entry,
		Supplier<NonNullFunction<BlockStateModel, ? extends BlockStateModel>> func
	) {
		CreateClient.MODEL_SWAPPER.getCustomBlockModels()
			.register(RegisteredObjectsHelper.getKeyOrThrow(entry), func.get());
	}

	private static void registerItemModel(
		Item entry,
		Supplier<NonNullFunction<ItemModel, ? extends ItemModel>> func
	) {
		CreateClient.MODEL_SWAPPER.getCustomItemModels()
			.register(RegisteredObjectsHelper.getKeyOrThrow(entry), func.get());
	}

	private static void registerCTBehaviour(Block entry, Supplier<ConnectedTextureBehaviour> behaviorSupplier) {
		ConnectedTextureBehaviour behavior = behaviorSupplier.get();
		CreateClient.MODEL_SWAPPER.getCustomBlockModels()
			.register(RegisteredObjectsHelper.getKeyOrThrow(entry), model -> new CTModel(model, behavior));
	}
}
