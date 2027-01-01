package com.simibubi.create.foundation.fluid;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;
import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import com.simibubi.create.content.fluids.transfer.GenericItemFilling;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.createmod.catnip.data.Pair;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class FluidHelper {

	public enum FluidExchange {
		ITEM_TO_TANK, TANK_TO_ITEM;
	}

	public static boolean isWater(Fluid fluid) {
		return convertToStill(fluid) == Fluids.WATER;
	}

	public static boolean isLava(Fluid fluid) {
		return convertToStill(fluid) == Fluids.LAVA;
	}

	public static boolean isLighterThanAir(Fluid fluid) {
		// NeoForge 26.4 removed density/FluidType; Create treats standard fluids as heavier than air
		return false;
	}

	public static boolean isSame(FluidStack fluidStack, FluidStack fluidStack2) {
		return fluidStack.getFluid() == fluidStack2.getFluid();
	}

	public static boolean isSame(FluidStack fluidStack, Fluid fluid) {
		return fluidStack.getFluid() == fluid;
	}

	@SuppressWarnings("deprecation")
	public static boolean isTag(Fluid fluid, TagKey<Fluid> tag) {
		return fluid.builtInRegistryHolder().is(tag);
	}

	public static boolean isTag(FluidState fluid, TagKey<Fluid> tag) {
		return fluid.is(tag);
	}

	public static boolean isTag(FluidStack fluid, TagKey<Fluid> tag) {
		return isTag(fluid.getFluid(), tag);
	}

	public static SoundEvent getFillSound(FluidStack fluid) {
		return fluid.getFluid().getPickupSound()
			.orElseGet(() -> FluidHelper.isTag(fluid, FluidTags.LAVA) ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL);
	}

	public static SoundEvent getEmptySound(FluidStack fluid) {
		SoundEvent soundevent = fluid.getFluid().getExtendedProperties().getSound(SoundActions.BUCKET_EMPTY);
		if (soundevent == null)
			soundevent = FluidHelper.isTag(fluid, FluidTags.LAVA) ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
		return soundevent;
	}

	public static boolean hasBlockState(Fluid fluid) {
		BlockState blockState = fluid.defaultFluidState().createLegacyBlock();
		return blockState != null && blockState != Blocks.AIR.defaultBlockState();
	}

	public static FluidStack copyStackWithAmount(FluidStack fs, int amount) {
		if (amount <= 0 || fs.isEmpty())
			return FluidStack.EMPTY;
		FluidStack copy = fs.copy();
		copy.setAmount(amount);
		return copy;
	}

	public static Fluid convertToFlowing(Fluid fluid) {
		return fluid;
	}

	public static Fluid convertToStill(Fluid fluid) {
		return fluid;
	}

	public static boolean tryEmptyItemIntoBE(
		Level worldIn,
		Player player,
		InteractionHand handIn,
		ItemStack heldItem,
		SmartBlockEntity be
	) {
		if (!GenericItemEmptying.canItemBeEmptied(worldIn, heldItem))
			return false;

		Pair<FluidStack, ItemStack> emptyingResult = GenericItemEmptying.emptyItem(worldIn, heldItem, true);
		ResourceHandler<FluidResource> capability = worldIn.getCapability(Capabilities.Fluid.BLOCK, be.getBlockPos(), null);
		FluidStack fluidStack = emptyingResult.getFirst();

		if (capability == null || fluidStack.isEmpty())
			return false;
		FluidResource res = FluidResource.of(fluidStack);
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			if (fluidStack.getAmount() != capability.insert(res, fluidStack.getAmount(), tx))
				return false;
			if (worldIn.isClientSide())
				return true;
			tx.commit();
		}

		ItemStack copyOfHeld = heldItem.copy();
		emptyingResult = GenericItemEmptying.emptyItem(worldIn, copyOfHeld, false);

		if (!player.isCreative() && !(be instanceof CreativeFluidTankBlockEntity)) {
			if (copyOfHeld.isEmpty())
				player.setItemInHand(handIn, emptyingResult.getSecond());
			else {
				player.setItemInHand(handIn, copyOfHeld);
				player.getInventory().placeItemBackInInventory(emptyingResult.getSecond(), Prediction.SERVER_ONLY);
			}
		}
		return true;
	}

	public static boolean tryFillItemFromBE(
		Level world,
		Player player,
		InteractionHand handIn,
		ItemStack heldItem,
		SmartBlockEntity be
	) {
		if (!GenericItemFilling.canItemBeFilled(world, heldItem))
			return false;

		ResourceHandler<FluidResource> capability = world.getCapability(Capabilities.Fluid.BLOCK, be.getBlockPos(), null);
		if (capability == null)
			return false;

		for (int i = 0; i < capability.size(); i++) {
			FluidResource res = capability.getResource(i);
			int amount = capability.getAmountAsInt(i);
			if (res.isEmpty() || amount <= 0)
				continue;
			FluidStack fluid = res.toStack(amount);
			int requiredAmountForItem = GenericItemFilling.getRequiredAmountForItem(world, heldItem.copyWithCount(1), fluid.copy());
			if (requiredAmountForItem == -1 || requiredAmountForItem > amount)
				continue;

			if (world.isClientSide())
				return true;

			if (player.isCreative() || be instanceof CreativeFluidTankBlockEntity)
				heldItem = heldItem.copy();
			ItemStack out = GenericItemFilling.fillItem(world, requiredAmountForItem, heldItem, fluid.copy());

			try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
				capability.extract(res, requiredAmountForItem, tx);
				tx.commit();
			}

			if (!player.isCreative())
				player.getInventory().placeItemBackInInventory(out, Prediction.SERVER_ONLY);
			be.notifyUpdate();
			return true;
		}

		return false;
	}

	@Nullable
	public static FluidExchange exchange(
		ResourceHandler<FluidResource> fluidTank,
		ResourceHandler<FluidResource> fluidItem,
		FluidExchange preferred,
		int maxAmount
	) {
		return exchange(fluidTank, fluidItem, preferred, true, maxAmount);
	}

	@Nullable
	public static FluidExchange exchangeAll(
		ResourceHandler<FluidResource> fluidTank,
		ResourceHandler<FluidResource> fluidItem,
		FluidExchange preferred
	) {
		return exchange(fluidTank, fluidItem, preferred, false, Integer.MAX_VALUE);
	}

	@Nullable
	private static FluidExchange exchange(
		ResourceHandler<FluidResource> fluidTank,
		ResourceHandler<FluidResource> fluidItem,
		FluidExchange preferred,
		boolean singleOp,
		int maxTransferAmountPerTank
	) {
		FluidExchange lockedExchange = null;

		for (int tankSlot = 0; tankSlot < fluidTank.size(); tankSlot++) {
			for (int slot = 0; slot < fluidItem.size(); slot++) {
				FluidResource tankRes = fluidTank.getResource(tankSlot);
				int tankAmount = fluidTank.getAmountAsInt(tankSlot);
				int tankCap = fluidTank.getCapacityAsInt(tankSlot, tankRes.isEmpty() ? fluidItem.getResource(slot) : tankRes) - tankAmount;
				boolean tankEmpty = tankRes.isEmpty() || tankAmount <= 0;

				FluidResource itemRes = fluidItem.getResource(slot);
				int itemAmount = fluidItem.getAmountAsInt(slot);
				int itemCap = fluidItem.getCapacityAsInt(slot, itemRes.isEmpty() ? tankRes : itemRes) - itemAmount;
				boolean itemEmpty = itemRes.isEmpty() || itemAmount <= 0;

				boolean undecided = lockedExchange == null;
				boolean canMoveToTank = (undecided || lockedExchange == FluidExchange.ITEM_TO_TANK) && tankCap > 0 && !itemEmpty;
				boolean canMoveToItem = (undecided || lockedExchange == FluidExchange.TANK_TO_ITEM) && itemCap > 0 && !tankEmpty;

				if (!tankEmpty && !itemEmpty && !itemRes.equals(tankRes))
					continue;

				if (((tankEmpty || itemCap <= 0) && canMoveToTank) || (undecided && preferred == FluidExchange.ITEM_TO_TANK && canMoveToTank)) {
					int toMove = Math.min(Math.min(maxTransferAmountPerTank, tankCap), itemAmount);
					if (toMove > 0) {
						try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
							int extracted = fluidItem.extract(slot, itemRes, toMove, tx);
							int inserted = extracted > 0 ? fluidTank.insert(tankSlot, itemRes, extracted, tx) : 0;
							if (inserted > 0) {
								if (inserted < extracted) {
									fluidItem.insert(slot, itemRes, extracted - inserted, tx);
								}
								tx.commit();
								lockedExchange = FluidExchange.ITEM_TO_TANK;
								if (singleOp)
									return lockedExchange;
								continue;
							}
						}
					}
				}

				if (((itemEmpty || tankCap <= 0) && canMoveToItem) || (undecided && preferred == FluidExchange.TANK_TO_ITEM && canMoveToItem)) {
					int toMove = Math.min(Math.min(maxTransferAmountPerTank, itemCap), tankAmount);
					if (toMove > 0) {
						try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
							int extracted = fluidTank.extract(tankSlot, tankRes, toMove, tx);
							int inserted = extracted > 0 ? fluidItem.insert(slot, tankRes, extracted, tx) : 0;
							if (inserted > 0) {
								if (inserted < extracted) {
									fluidTank.insert(tankSlot, tankRes, extracted - inserted, tx);
								}
								tx.commit();
								lockedExchange = FluidExchange.TANK_TO_ITEM;
								if (singleOp)
									return lockedExchange;
								continue;
							}
						}
					}
				}
			}
		}

		return lockedExchange;
	}
}
