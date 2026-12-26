package com.simibubi.create.content.contraptions.wrench;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlock;
import com.simibubi.create.content.redstone.DirectedDirectionalBlock;

import dev.anvilcraft.lib.v2.wheel.api.WheelMenuBuilder;
import dev.anvilcraft.lib.v2.wheel.api.WheelMenuModel;
import dev.anvilcraft.lib.v2.wheel.api.WheelOpenMode;
import dev.anvilcraft.lib.v2.wheel.client.gui.screen.WheelScreen;

import net.createmod.catnip.platform.CatnipServices;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Create's block-rotation radial menu rebuilt on AnvilLib's 26.4.1 Vulkan+OpenGL-safe {@link WheelScreen}.
 */
public class RadialWrenchMenu extends WheelScreen {

	public static final Map<Property<?>, String> VALID_PROPERTIES = new HashMap<>();

	static {
		registerRotationProperty(RotatedPillarKineticBlock.AXIS, "Axis");
		registerRotationProperty(DirectionalKineticBlock.FACING, "Facing");
		registerRotationProperty(HorizontalAxisKineticBlock.HORIZONTAL_AXIS, "Axis");
		registerRotationProperty(HorizontalKineticBlock.HORIZONTAL_FACING, "Facing");
		registerRotationProperty(HopperBlock.FACING, "Facing");
		registerRotationProperty(DirectedDirectionalBlock.TARGET, "Target");
		registerRotationProperty(SequencedGearshiftBlock.VERTICAL, "Vertical");
	}

	public static final Set<Identifier> BLOCK_BLACKLIST = new HashSet<>();

	static {
		registerBlacklistedBlock(AllBlocks.LARGE_WATER_WHEEL.getId());
		registerBlacklistedBlock(AllBlocks.WATER_WHEEL_STRUCTURAL.getId());
	}

	public static void registerRotationProperty(Property<?> property, String label) {
		VALID_PROPERTIES.putIfAbsent(property, label);
	}

	public static void registerBlacklistedBlock(Identifier location) {
		BLOCK_BLACKLIST.add(location);
	}

	public static void registerBlacklistedBlock(Block block) {
		BLOCK_BLACKLIST.add(RegisteredObjectsHelper.getKeyOrThrow(block));
	}

	public static Optional<RadialWrenchMenu> tryCreateFor(BlockState state, BlockPos pos, Level level) {
		if (BLOCK_BLACKLIST.contains(RegisteredObjectsHelper.getKeyOrThrow(state.getBlock())))
			return Optional.empty();

		var propertiesForState = VALID_PROPERTIES.entrySet().stream()
			.filter(entry -> state.hasProperty(entry.getKey()))
			.toList();

		if (propertiesForState.isEmpty())
			return Optional.empty();

		return Optional.of(new RadialWrenchMenu(state, pos, propertiesForState));
	}

	private RadialWrenchMenu(BlockState state, BlockPos pos, List<Map.Entry<Property<?>, String>> propertiesForState) {
		super(buildModel(state, pos, propertiesForState), WheelOpenMode.TAP);
	}

	private static WheelMenuModel buildModel(
		BlockState state,
		BlockPos pos,
		List<Map.Entry<Property<?>, String>> propertiesForState
	) {
		WheelMenuBuilder builder = WheelMenuBuilder.create().focusTarget(pos);

		if (propertiesForState.size() == 1) {
			Property<?> property = propertiesForState.get(0).getKey();
			addPropertyEntries(builder, state, pos, property);
		} else {
			for (Map.Entry<Property<?>, String> entry : propertiesForState) {
				Property<?> property = entry.getKey();
				String label = entry.getValue();
				builder.submenu(property.getName(), Component.literal(label), sub -> {
					for (BlockState candidate : possibleStates(state, property)) {
						String valueName = valueName(candidate, property);
						sub.action(
							property.getName() + "_" + valueName,
							Component.literal(label + ": " + valueName),
							ctx -> submitChange(pos, candidate)
						);
					}
				});
			}
		}

		return builder.build();
	}

	private static void addPropertyEntries(WheelMenuBuilder builder, BlockState state, BlockPos pos, Property<?> property) {
		for (BlockState candidate : possibleStates(state, property)) {
			String valueName = valueName(candidate, property);
			builder.action(
				property.getName() + "_" + valueName,
				Component.literal(valueName),
				ctx -> submitChange(pos, candidate)
			);
		}
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static List<BlockState> possibleStates(BlockState base, Property property) {
		return ((java.util.Collection<Comparable>) property.getPossibleValues()).stream()
			.map(v -> base.setValue(property, v))
			.toList();
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static String valueName(BlockState state, Property property) {
		return property.getName(state.getValue(property));
	}

	private static void submitChange(BlockPos pos, BlockState newState) {
		CatnipServices.NETWORK.sendToServer(new RadialWrenchMenuSubmitPacket(pos, newState));
		RadialWrenchHandler.COOLDOWN = 2;
	}
}
