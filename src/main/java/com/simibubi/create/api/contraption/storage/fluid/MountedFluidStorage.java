package com.simibubi.create.api.contraption.storage.fluid;

import java.util.Objects;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public abstract class MountedFluidStorage implements ResourceHandler<FluidResource> {
	public static final Codec<MountedFluidStorage> CODEC = MountedFluidStorageType.CODEC.dispatch(
		storage -> storage.type, type -> type.codec
	);

	@SuppressWarnings("deprecation")
	public static final StreamCodec<RegistryFriendlyByteBuf, MountedFluidStorage> STREAM_CODEC = StreamCodec.of(
		(b, t) -> b.writeWithCodec(RegistryOps.create(NbtOps.INSTANCE, b.registries()), CODEC, t),
		b -> b.readWithCodecTrusted(RegistryOps.create(NbtOps.INSTANCE, b.registries()), CODEC)
	);

	public final MountedFluidStorageType<? extends MountedFluidStorage> type;

	protected MountedFluidStorage(MountedFluidStorageType<?> type) {
		this.type = Objects.requireNonNull(type);
	}

	/**
	 * Un-mount this storage back into the world. The expected storage type of the target
	 * block has already been checked to make sure it matches this storage's type.
	 */
	public abstract void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be);

	// --- Ergonomic Create helpers ---

	public int getTanks() {
		return size();
	}

	public FluidStack getFluidInTank(int tank) {
		FluidResource res = getResource(tank);
		int amount = getAmountAsInt(tank);
		return res.isEmpty() || amount <= 0 ? FluidStack.EMPTY : res.toStack(amount);
	}

	public int getTankCapacity(int tank) {
		return getCapacityAsInt(tank, getResource(tank));
	}

	public boolean isFluidValid(int tank, FluidStack stack) {
		return isValid(tank, stack.isEmpty() ? FluidResource.EMPTY : FluidResource.of(stack));
	}

	public int fill(FluidStack resource, boolean simulate) {
		if (resource.isEmpty())
			return 0;
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			int filled = insert(FluidResource.of(resource), resource.getAmount(), tx);
			if (!simulate)
				tx.commit();
			return filled;
		}
	}

	public FluidStack drain(FluidStack resource, boolean simulate) {
		if (resource.isEmpty())
			return FluidStack.EMPTY;
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			FluidResource res = FluidResource.of(resource);
			int drained = extract(res, resource.getAmount(), tx);
			if (!simulate)
				tx.commit();
			return drained <= 0 ? FluidStack.EMPTY : res.toStack(drained);
		}
	}

	public FluidStack drain(int maxDrain, boolean simulate) {
		if (maxDrain <= 0)
			return FluidStack.EMPTY;
		for (int i = 0; i < size(); i++) {
			FluidResource res = getResource(i);
			if (res.isEmpty())
				continue;
			try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
				int drained = extract(res, maxDrain, tx);
				if (!simulate)
					tx.commit();
				if (drained > 0)
					return res.toStack(drained);
			}
		}
		return FluidStack.EMPTY;
	}
}
