package com.simibubi.create;

import com.simibubi.create.compat.pojav.PojavChecker;
import com.simibubi.create.content.contraptions.glue.SuperGlueSelectionHandler;
import com.simibubi.create.content.contraptions.render.ContraptionEntityRenderer;
import com.simibubi.create.content.decoration.encasing.CasingConnectivity;
import com.simibubi.create.content.equipment.bell.SoulPulseEffectHandler;
import com.simibubi.create.content.equipment.extendoGrip.ExtendoGripItemRenderer;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonItemRenderer;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonRenderHandler;
import com.simibubi.create.content.equipment.sandPaper.SandPaperItemRenderer;
import com.simibubi.create.content.equipment.symmetryWand.SymmetryWandItemRenderer;
import com.simibubi.create.content.equipment.tool.CardboardSwordItemRenderer;
import com.simibubi.create.content.equipment.wrench.WrenchItemRenderer;
import com.simibubi.create.content.equipment.zapper.ZapperRenderHandler;
import com.simibubi.create.content.equipment.zapper.terrainzapper.WorldshaperItemRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelRenderer;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerItemRenderer;
import com.simibubi.create.content.schematics.client.ClientSchematicLoader;
import com.simibubi.create.content.schematics.client.SchematicAndQuillHandler;
import com.simibubi.create.content.schematics.client.SchematicHandler;
import com.simibubi.create.content.trains.GlobalRailwayManager;
import com.simibubi.create.foundation.ClientResourceReloadListener;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsClient;
import com.simibubi.create.foundation.item.render.CustomRenderedItems;
import com.simibubi.create.foundation.model.ModelSwapper;
import com.simibubi.create.foundation.ponder.CreatePonderPlugin;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBufferCache;
import net.createmod.ponder.foundation.PonderIndex;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Create.ID, dist = Dist.CLIENT)
public class CreateClient {

	public static final ModelSwapper MODEL_SWAPPER = new ModelSwapper();
	public static final CasingConnectivity CASING_CONNECTIVITY = new CasingConnectivity();

	public static final ClientSchematicLoader SCHEMATIC_SENDER = new ClientSchematicLoader();
	public static final SchematicHandler SCHEMATIC_HANDLER = new SchematicHandler();
	public static final SchematicAndQuillHandler SCHEMATIC_AND_QUILL_HANDLER = new SchematicAndQuillHandler();
	public static final SuperGlueSelectionHandler GLUE_HANDLER = new SuperGlueSelectionHandler();

	public static final ZapperRenderHandler ZAPPER_RENDER_HANDLER = new ZapperRenderHandler();
	public static final PotatoCannonRenderHandler POTATO_CANNON_RENDER_HANDLER = new PotatoCannonRenderHandler();
	public static final SoulPulseEffectHandler SOUL_PULSE_EFFECT_HANDLER = new SoulPulseEffectHandler();
	public static final GlobalRailwayManager RAILWAYS = new GlobalRailwayManager();
	public static final ValueSettingsClient VALUE_SETTINGS_HANDLER = new ValueSettingsClient();

	public static final ClientResourceReloadListener RESOURCE_RELOAD_LISTENER = new ClientResourceReloadListener();

	private static final PartialModel WRENCH_BASE = PartialModel.of(Create.asResource("item/wrench/item"));
	private static final PartialModel EXTENDO_GRIP_BASE = PartialModel.of(Create.asResource("item/extendo_grip/item"));
	private static final PartialModel POTATO_CANNON_BASE = PartialModel.of(Create.asResource("item/potato_cannon/item"));
	private static final PartialModel SYMMETRY_WAND_BASE = PartialModel.of(Create.asResource("item/wand_of_symmetry/item"));
	private static final PartialModel WORLDSHAPER_BASE = PartialModel.of(Create.asResource("item/handheld_worldshaper/item"));
	private static final PartialModel SAND_PAPER_BASE = PartialModel.of(Create.asResource("item/sand_paper/item"));
	private static final PartialModel RED_SAND_PAPER_BASE = PartialModel.of(Create.asResource("item/red_sand_paper/item"));

	public CreateClient(IEventBus modEventBus) {
		onCtorClient(modEventBus);
	}

	public static void onCtorClient(IEventBus modEventBus) {
		IEventBus neoEventBus = NeoForge.EVENT_BUS;

		modEventBus.addListener(CreateClient::clientInit);
		modEventBus.addListener(AllParticleTypes::registerFactories);
		AllInstanceTypes.init();
		AllPartialModels.init();
		registerCustomRenderedItems();

		MODEL_SWAPPER.registerListeners(modEventBus);

		ZAPPER_RENDER_HANDLER.registerListeners(neoEventBus);
		POTATO_CANNON_RENDER_HANDLER.registerListeners(neoEventBus);

		// Optional compats (FTB, Sodium) gated for Milestone 1
		PojavChecker.init();
	}

	private static void registerCustomRenderedItems() {
		CustomRenderedItems.register(AllItems.WRENCH::get, new WrenchItemRenderer(), WRENCH_BASE);
		CustomRenderedItems.register(AllItems.EXTENDO_GRIP::get, new ExtendoGripItemRenderer(), EXTENDO_GRIP_BASE);
		CustomRenderedItems.register(AllItems.POTATO_CANNON::get, new PotatoCannonItemRenderer(), POTATO_CANNON_BASE);
		CustomRenderedItems.register(AllItems.WAND_OF_SYMMETRY::get, new SymmetryWandItemRenderer(), SYMMETRY_WAND_BASE);
		CustomRenderedItems.register(AllItems.WORLDSHAPER::get, new WorldshaperItemRenderer(), WORLDSHAPER_BASE);
		CustomRenderedItems.register(
			AllItems.LINKED_CONTROLLER::get,
			new LinkedControllerItemRenderer(),
			LinkedControllerItemRenderer.BASE
		);
		CustomRenderedItems.register(AllItems.CARDBOARD_SWORD::get, new CardboardSwordItemRenderer(), null, true);
		CustomRenderedItems.register(AllItems.SAND_PAPER::get, new SandPaperItemRenderer(), SAND_PAPER_BASE);
		CustomRenderedItems.register(AllItems.RED_SAND_PAPER::get, new SandPaperItemRenderer(), RED_SAND_PAPER_BASE);
	}

	public static void clientInit(final FMLClientSetupEvent event) {
		PonderIndex.addPlugin(new CreatePonderPlugin());

		SuperByteBufferCache.getInstance().registerCompartment(CachedBuffers.PARTIAL);
		SuperByteBufferCache.getInstance().registerCompartment(CachedBuffers.DIRECTIONAL_PARTIAL);
		SuperByteBufferCache.getInstance().registerCompartment(KineticBlockEntityRenderer.KINETIC_BLOCK);
		SuperByteBufferCache.getInstance().registerCompartment(WaterWheelRenderer.WATER_WHEEL);
		SuperByteBufferCache.getInstance().registerCompartment(ContraptionEntityRenderer.CONTRAPTION, 20);
	}

	public static void invalidateRenderers() {
		SCHEMATIC_HANDLER.updateRenderers();
	}

	public static void checkGraphicsFanciness() {
		// Fabulous graphics warning no longer applies on MC 26.4 Renderpearl pipeline
	}
}
