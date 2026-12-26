package com.simibubi.create.content.kinetics.drill;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.foundation.fluid.FluidHelper;
import com.simibubi.create.foundation.mixin.accessor.FluidInteractionRegistryAccessor;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry.FluidInteraction;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry.HasFluidInteraction;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry.InteractionInformation;

public class CobbleGenOptimisation {

	static CobbleGenLevel cachedLevel;

	public record CobbleGenBlockConfiguration(List<BlockState> statesAroundDrill) {
	}

	@Nullable
	public static CobbleGenBlockConfiguration getConfig(LevelAccessor level, BlockPos drillPos,
		Direction drillDirection) {
		List<BlockState> list = new ArrayList<>();
		for (Direction side : Iterate.directions) {
			BlockPos relative = drillPos.relative(drillDirection)
				.relative(side);
			if (level instanceof Level l && !l.isLoaded(relative))
				return null;
			list.add(level.getBlockState(relative));
		}
		return new CobbleGenBlockConfiguration(list);
	}

	public static BlockState determineOutput(ServerLevel level, BlockPos pos, CobbleGenBlockConfiguration config) {
		Map<Fluid, List<InteractionInformation>> interactions = FluidInteractionRegistryAccessor.getInteractions();
		Map<Fluid, Pair<Direction, FluidState>> presentFluids = new HashMap<>();

		for (int i = 0; i < Iterate.directions.length; i++) {
			if (config.statesAroundDrill.size() <= i)
				break;
			FluidState fluidState = config.statesAroundDrill.get(i)
				.getFluidState();
			if (fluidState.isEmpty())
				continue;
			Fluid fluid = fluidState.getType();
			Fluid stillFluid = FluidHelper.convertToStill(fluid);
			if (interactions.get(fluid) != null)
				presentFluids.put(fluid, Pair.of(Iterate.directions[i], fluidState));
			else if (stillFluid != fluid && interactions.get(stillFluid) != null)
				presentFluids.put(stillFluid, Pair.of(Iterate.directions[i], fluidState));
		}

		FluidInteraction interaction = null;
		Pair<Direction, FluidState> affected = null;

		Search: for (Entry<Fluid, Pair<Direction, FluidState>> entry : presentFluids.entrySet()) {
			List<InteractionInformation> list = interactions.get(entry.getKey());
			FluidState state = FluidHelper.convertToFlowing(entry.getValue()
				.getSecond()
				.getType())
				.defaultFluidState();

			if (list == null)
				continue;
			for (Direction d : Iterate.horizontalDirections) {
				for (InteractionInformation information : list) {
					if (d == entry.getValue()
						.getFirst())
						continue;
					BlockPos relative = pos.relative(d);
					HasFluidInteraction predicate = information.predicate();
					if (!predicate.test(level, pos, relative, state))
						continue;
					interaction = information.interaction();
					affected = Pair.of(d, state);
					break Search;
				}
			}
		}

		ServerLevel owLevel = level.getServer().getLevel(Level.OVERWORLD);
		if (owLevel == null)
			owLevel = level;

		if (cachedLevel == null || cachedLevel.getLevel() != owLevel)
			cachedLevel = new CobbleGenLevel(level);

		BlockState result = Blocks.AIR.defaultBlockState();
		if (interaction == null)
			return result;

		interaction.interact(cachedLevel, pos, pos.relative(affected.getFirst()), affected.getSecond());
		BlockState output = cachedLevel.blocksAdded.getOrDefault(pos, result);
		cachedLevel.clear();

		return output;
	}

	public static void invalidateWorld(LevelAccessor world) {
		if (cachedLevel != null && cachedLevel.getLevel() == world)
			cachedLevel = null;
	}

}
