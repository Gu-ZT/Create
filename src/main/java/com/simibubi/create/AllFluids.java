package com.simibubi.create;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector4f;

import com.simibubi.create.AllTags.AllFluidTags;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.decoration.palettes.AllPaletteStoneTypes;
import com.simibubi.create.content.fluids.VirtualFluid;
import com.simibubi.create.content.fluids.potion.PotionFluid;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.infrastructure.config.AllConfigs;

import dev.anvilcraft.lib.v2.registrum.util.entry.FluidEntry;

import net.createmod.catnip.theme.Color;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;

import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry.InteractionInformation;

public class AllFluids {
	private static final CreateRegistrate REGISTRATE = Create.registrate();

	static {
		REGISTRATE.setCreativeTab(AllCreativeModeTabs.BASE_CREATIVE_TAB);
	}

	public static final FluidEntry<PotionFluid> POTION =
		REGISTRATE.virtualFluid("potion", PotionFluid::create)
			.lang("Potion")
			.register();

	public static final FluidEntry<VirtualFluid> TEA = REGISTRATE.virtualFluid("tea")
		.lang("Builder's Tea")
		.tag(AllFluidTags.TEA.tag)
		.register();

	public static final FluidEntry<BaseFlowingFluid> HONEY =
		REGISTRATE.standardFluid("honey")
			.lang("Honey")
			.clientExtension(() -> () -> createSolidFogExtension(
				0xEAAE2F,
				() -> 1f / 8f * AllConfigs.client().honeyTransparencyMultiplier.getF()
			))
			.properties(p -> p.explosionResistance(100f))
			.tag(Tags.Fluids.HONEY)
			.block()
			.properties(p -> p.mapColor(MapColor.TERRACOTTA_YELLOW))
			.build()
			.bucket()
			.onRegister(AllFluids::registerFluidDispenseBehavior)
			.tag(Tags.Items.BUCKETS, AllItemTags.HONEY_BUCKETS.tag)
			.build()
			.register();

	public static final FluidEntry<BaseFlowingFluid> CHOCOLATE =
		REGISTRATE.standardFluid("chocolate")
			.lang("Chocolate")
			.clientExtension(() -> () -> createSolidFogExtension(
				0x622020,
				() -> 1f / 32f * AllConfigs.client().chocolateTransparencyMultiplier.getF()
			))
			.tag(AllFluidTags.CHOCOLATE.tag)
			.properties(p -> p.explosionResistance(100f))
			.block()
			.properties(p -> p.mapColor(MapColor.TERRACOTTA_BROWN))
			.build()
			.bucket()
			.onRegister(AllFluids::registerFluidDispenseBehavior)
			.tag(Tags.Items.BUCKETS, AllItemTags.CHOCOLATE_BUCKETS.tag)
			.build()
			.register();

	public static void register() {
	}

	public static void registerFluidInteractions() {
		FluidInteractionRegistry.addInteraction(Fluids.LAVA, new InteractionInformation(
			HONEY.get(),
			fluidState -> {
				if (fluidState.isSource()) {
					return Blocks.OBSIDIAN.defaultBlockState();
				} else {
					return AllPaletteStoneTypes.LIMESTONE.getBaseBlock()
						.get()
						.defaultBlockState();
				}
			}
		));

		FluidInteractionRegistry.addInteraction(Fluids.LAVA, new InteractionInformation(
			CHOCOLATE.get(),
			fluidState -> {
				if (fluidState.isSource()) {
					return Blocks.OBSIDIAN.defaultBlockState();
				} else {
					return AllPaletteStoneTypes.SCORIA.getBaseBlock()
						.get()
						.defaultBlockState();
				}
			}
		));
	}

	@Nullable
	public static BlockState getLavaInteraction(FluidState fluidState) {
		Fluid fluid = fluidState.getType();
		if (fluid == HONEY.get())
			return AllPaletteStoneTypes.LIMESTONE.getBaseBlock()
				.get()
				.defaultBlockState();
		if (fluid == CHOCOLATE.get())
			return AllPaletteStoneTypes.SCORIA.getBaseBlock()
				.get()
				.defaultBlockState();
		return null;
	}

	private static void registerFluidDispenseBehavior(BucketItem bucket) {
		// In MC 26.4.1 dispenser behaviors are data-driven via DispenseBehavior codecs
	}

	private static IClientFluidExtensions createSolidFogExtension(int fogRgb, Supplier<Float> fogDistanceSupplier) {
		Vector3f fogColor = new Color(fogRgb, false).asVectorF();
		return new IClientFluidExtensions() {
			@Override
			public void modifyFogColor(Camera camera, float partialTick, ClientLevel level,
				int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
				fluidFogColor.set(fogColor.x(), fogColor.y(), fogColor.z(), fluidFogColor.w());
			}

			@Override
			public void modifyFogRender(Camera camera, FogEnvironment environment, float renderDistance,
				float partialTick, FogData fogData) {
				float modifier = fogDistanceSupplier.get();
				float baseWaterFog = 96.0f;
				if (modifier != 1f) {
					fogData.environmentalStart = -8;
					fogData.environmentalEnd = baseWaterFog * modifier;
				}
			}
		};
	}
}
