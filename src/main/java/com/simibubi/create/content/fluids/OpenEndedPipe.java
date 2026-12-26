package com.simibubi.create.content.fluids;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllFluids;
import com.simibubi.create.api.effect.OpenPipeEffectHandler;
import com.simibubi.create.content.fluids.pipes.VanillaFluidTargets;
import com.simibubi.create.foundation.ICapabilityProvider;
import com.simibubi.create.foundation.advancement.AdvancementBehaviour;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.fluid.FluidHelper;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.foundation.mixin.accessor.FlowingFluidAccessor;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.createmod.catnip.codecs.CatnipCodecUtils;
import net.createmod.catnip.math.BlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class OpenEndedPipe extends FlowSource {

	private Level world;
	private BlockPos pos;
	private AABB aoe;

	private OpenEndFluidHandler fluidHandler;
	private BlockPos outputPos;
	private boolean wasPulling;

	private final ICapabilityProvider<ResourceHandler<FluidResource>> fluidHandlerProvider =
		ICapabilityProvider.of(() -> fluidHandler);

	public OpenEndedPipe(BlockFace face) {
		super(face);
		fluidHandler = new OpenEndFluidHandler();
		outputPos = face.getConnectedPos();
		pos = face.getPos();
		aoe = new AABB(outputPos).expandTowards(0, -1, 0);
		if (face.getFace() == Direction.DOWN)
			aoe = aoe.expandTowards(0, -1, 0);
	}

	public Level getWorld() {
		return world;
	}

	public BlockPos getPos() {
		return pos;
	}

	public BlockPos getOutputPos() {
		return outputPos;
	}

	public AABB getAOE() {
		return aoe;
	}

	@Override
	public void manageSource(Level world, BlockEntity networkBE) {
		this.world = world;
	}

	@Override
	@Nullable
	public ICapabilityProvider<ResourceHandler<FluidResource>> provideHandler() {
		return fluidHandlerProvider;
	}

	@Override
	public boolean isEndpoint() {
		return true;
	}

	public CompoundTag serializeNBT(HolderLookup.Provider registries) {
		CompoundTag compound = new CompoundTag();
		fluidHandler.writeToNBT(registries, compound);
		compound.putBoolean("Pulling", wasPulling);
		compound.put("Location", CatnipCodecUtils.encode(BlockFace.CODEC, location).orElseGet(CompoundTag::new));
		return compound;
	}

	public static OpenEndedPipe fromNBT(CompoundTag compound, HolderLookup.Provider registries, BlockPos blockEntityPos) {
		BlockFace fromNBT = CatnipCodecUtils.decode(BlockFace.CODEC, compound.getCompoundOrEmpty("Location"))
			.orElseGet(() -> new BlockFace(blockEntityPos, Direction.UP));
		OpenEndedPipe oep = new OpenEndedPipe(new BlockFace(blockEntityPos, fromNBT.getFace()));

		oep.fluidHandler.readFromNBT(registries, compound);
		oep.wasPulling = compound.getBooleanOr("Pulling", false);
		return oep;
	}

	private FluidStack removeFluidFromSpace(boolean simulate) {
		FluidStack empty = FluidStack.EMPTY;
		if (world == null)
			return empty;
		if (!world.isLoaded(outputPos))
			return empty;

		BlockState state = world.getBlockState(outputPos);
		FluidState fluidState = state.getFluidState();
		boolean waterlog = state.hasProperty(WATERLOGGED);

		FluidStack drainBlock = VanillaFluidTargets.drainBlock(world, outputPos, state, simulate);
		if (!drainBlock.isEmpty()) {
			if (!simulate && state.hasProperty(BlockStateProperties.LEVEL_HONEY)
				&& AllFluids.HONEY.is(drainBlock.getFluid()))
				AdvancementBehaviour.tryAward(world, pos, AllAdvancements.HONEY_DRAIN);
			return drainBlock;
		}

		if (!waterlog && !state.canBeReplaced())
			return empty;
		if (fluidState.isEmpty() || !fluidState.isSource())
			return empty;

		FluidStack stack = new FluidStack(fluidState.getType(), 1000);

		if (simulate)
			return stack;

		if (FluidHelper.isWater(stack.getFluid()))
			AdvancementBehaviour.tryAward(world, pos, AllAdvancements.WATER_SUPPLY);

		if (waterlog) {
			world.setBlock(outputPos, state.setValue(WATERLOGGED, false), Block.UPDATE_ALL);
			world.scheduleTick(outputPos, Fluids.WATER, 1);
		} else {
			var newState = fluidState.createLegacyBlock()
				.setValue(LiquidBlock.LEVEL, 14);

			var newFluidState = newState.getFluidState();

			if (world instanceof ServerLevel serverLevel && newFluidState.getType() instanceof FlowingFluidAccessor flowing) {
				var potentiallyFilled = flowing.create$getNewLiquid(serverLevel, outputPos, newState);

				// Check if we'd immediately become the same fluid again.
				if (potentiallyFilled.equals(fluidState)) {
					// If so, no need to update the block state.
					return stack;
				}
			}

			world.setBlock(outputPos, newState, Block.UPDATE_ALL);
		}

		return stack;
	}

	private boolean provideFluidToSpace(FluidStack fluid, boolean simulate) {
		if (world == null)
			return false;
		if (!world.isLoaded(outputPos))
			return false;

		BlockState state = world.getBlockState(outputPos);
		FluidState fluidState = state.getFluidState();
		boolean waterlog = state.hasProperty(WATERLOGGED);

		if (!waterlog && !state.canBeReplaced())
			return false;
		if (fluid.isEmpty())
			return false;
		if (!(fluid.getFluid() instanceof FlowingFluid))
			return false;
		if (!FluidHelper.hasBlockState(fluid.getFluid()))
			return true;

		if (!fluidState.isEmpty() && FluidHelper.convertToStill(fluidState.getType()) != fluid.getFluid()) {
			FluidReactions.handlePipeSpillCollision(world, outputPos, fluid.getFluid(), fluidState);
			return false;
		}

		if (fluidState.isSource())
			return false;
		if (waterlog && fluid.getFluid() != Fluids.WATER)
			return false;
		if (simulate)
			return true;

		if (!AllConfigs.server().fluids.pipesPlaceFluidSourceBlocks.get())
			return true;

		if (world.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, outputPos)
			&& FluidHelper.isTag(fluid, FluidTags.WATER)) {
			int i = outputPos.getX();
			int j = outputPos.getY();
			int k = outputPos.getZ();
			world.playSound(null, i, j, k, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F,
				2.6F + (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * 0.8F);
			return true;
		}

		if (waterlog) {
			world.setBlock(outputPos, state.setValue(WATERLOGGED, true), Block.UPDATE_ALL);
			world.scheduleTick(outputPos, Fluids.WATER, 1);
			return true;
		}

		world.setBlock(outputPos, fluid.getFluid()
			.defaultFluidState()
			.createLegacyBlock(), Block.UPDATE_ALL);
		return true;
	}

	private class OpenEndFluidHandler extends SmartFluidTank {

		public OpenEndFluidHandler() {
			super(1000, null);
		}

		private static void onCommit(TransactionContext transaction, Runnable action) {
			new SnapshotJournal<Boolean>() {
				@Override
				protected Boolean createSnapshot() {
					return Boolean.TRUE;
				}

				@Override
				protected void revertToSnapshot(Boolean snapshot) {
				}

				@Override
				protected void onRootCommit(Boolean originalState) {
					action.run();
				}
			}.updateSnapshots(transaction);
		}

		@Override
		public FluidResource getResource(int index) {
			FluidResource res = super.getResource(index);
			if (!res.isEmpty() || index != 0)
				return res;
			FluidStack worldFluid = removeFluidFromSpace(true);
			return worldFluid.isEmpty() ? FluidResource.EMPTY : FluidResource.of(worldFluid);
		}

		@Override
		public long getAmountAsLong(int index) {
			long amount = super.getAmountAsLong(index);
			if (amount > 0 || index != 0)
				return amount;
			FluidStack worldFluid = removeFluidFromSpace(true);
			return worldFluid.isEmpty() ? 0 : worldFluid.getAmount();
		}

		@Override
		public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
			// Never allow being filled when a source is attached
			if (index != 0 || world == null || !world.isLoaded(outputPos) || resource.isEmpty() || amount <= 0)
				return 0;
			FluidStack resourceStack = resource.toStack(amount);
			if (!provideFluidToSpace(resourceStack, true))
				return 0;

			FluidResource currentRes = super.getResource(0);
			int currentAmt = super.getAmountAsInt(0);
			boolean hasBlockState = FluidHelper.hasBlockState(currentRes.isEmpty() ? Fluids.EMPTY : currentRes.getFluid());

			if (!currentRes.isEmpty() && !currentRes.equals(resource))
				super.extract(0, currentRes, currentAmt, transaction);

			OpenPipeEffectHandler effectHandler = OpenPipeEffectHandler.REGISTRY.get(resource.getFluid());
			int insertAmount = (effectHandler != null && !hasBlockState) ? 1 : amount;

			int fill = super.insert(0, resource, insertAmount, transaction);
			if (fill > 0) {
				FluidStack exposed = resource.toStack(fill);
				onCommit(transaction, () -> {
					if (wasPulling)
						wasPulling = false;
					if (effectHandler != null && !exposed.isEmpty())
						effectHandler.apply(world, aoe, exposed.copy());
					FluidStack contained = getFluid();
					if (getFluidAmount() == 1000 || !FluidHelper.hasBlockState(contained.getFluid()))
						if (provideFluidToSpace(contained, false))
							setFluid(FluidStack.EMPTY);
				});
			}
			return fill;
		}

		@Override
		public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
			if (index != 0 || world == null || !world.isLoaded(outputPos) || resource.isEmpty() || amount <= 0)
				return 0;
			int cappedAmount = Math.min(amount, 1000);

			int drainedFromInternal = super.extract(0, resource, cappedAmount, transaction);
			if (drainedFromInternal > 0) {
				onCommit(transaction, () -> {
					if (!wasPulling)
						wasPulling = true;
				});
				return drainedFromInternal;
			}

			FluidStack drainedFromWorld = removeFluidFromSpace(true);
			if (drainedFromWorld.isEmpty() || !resource.matches(drainedFromWorld))
				return 0;

			int extracted = Math.min(cappedAmount, drainedFromWorld.getAmount());
			int remainder = drainedFromWorld.getAmount() - extracted;

			onCommit(transaction, () -> {
				if (!wasPulling)
					wasPulling = true;
				FluidStack actual = removeFluidFromSpace(false);
				if (!actual.isEmpty() && remainder > 0)
					setFluid(FluidHelper.copyStackWithAmount(actual, remainder));
			});
			return extracted;
		}

	}
}
