package com.simibubi.create.content.fluids.transfer;

import com.simibubi.create.AllFluids;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.fluids.potion.PotionFluidHandler;
import com.simibubi.create.foundation.fluid.FluidHelper;

import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.BucketResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class GenericItemFilling {

	public static boolean isFluidHandlerValid(ItemStack stack, ResourceHandler<FluidResource> fluidHandler) {
		if (fluidHandler.getClass() == BucketResourceHandler.class) {
			Item item = stack.getItem();
			if (item.getClass() != BucketItem.class && item != Items.MILK_BUCKET) {
				return false;
			}
		}
		return true;
	}

	public static boolean canItemBeFilled(Level world, ItemStack stack) {
		if (stack.isEmpty())
			return false;
		if (stack.getItem() == Items.GLASS_BOTTLE)
			return true;
		if (stack.getItem() == Items.MILK_BUCKET)
			return false;

		ItemStack split = stack.copyWithCount(1);
		ItemStacksResourceHandler singleSlot = new ItemStacksResourceHandler(NonNullList.of(ItemStack.EMPTY, split));
		ItemAccess itemAccess = ItemAccess.forHandlerIndex(singleSlot, 0);
		ResourceHandler<FluidResource> capability = split.getCapability(Capabilities.Fluid.ITEM, itemAccess);
		if (capability == null)
			return false;
		if (!isFluidHandlerValid(stack, capability))
			return false;
		for (int i = 0; i < capability.size(); i++) {
			FluidResource res = capability.getResource(i);
			if (capability.getAmountAsInt(i) < capability.getCapacityAsInt(i, res))
				return true;
		}
		return false;
	}

	public static int getRequiredAmountForItem(Level world, ItemStack stack, FluidStack availableFluid) {
		if (stack.isEmpty())
			return -1;
		if (stack.getItem() == Items.GLASS_BOTTLE && canFillGlassBottleInternally(availableFluid))
			return PotionFluidHandler.getRequiredAmountForFilledBottle(stack, availableFluid);
		if (stack.getItem() == Items.BUCKET && canFillBucketInternally(availableFluid))
			return 1000;

		ItemStack split = stack.copyWithCount(1);
		ItemStacksResourceHandler singleSlot = new ItemStacksResourceHandler(NonNullList.of(ItemStack.EMPTY, split));
		ItemAccess itemAccess = ItemAccess.forHandlerIndex(singleSlot, 0);
		ResourceHandler<FluidResource> capability = split.getCapability(Capabilities.Fluid.ITEM, itemAccess);
		if (capability == null)
			return -1;
		if (capability instanceof BucketResourceHandler) {
			ResourceKey<Item> bucketKey = availableFluid.getFluid().getBucket();
			Item filledBucket = bucketKey == null ? Items.AIR : BuiltInRegistries.ITEM.getOptional(bucketKey).orElse(Items.AIR);
			if (filledBucket == Items.AIR)
				return -1;
			if (!capability.getResource(0).isEmpty() && capability.getAmountAsInt(0) > 0)
				return -1;
			return 1000;
		}

		if (availableFluid.isEmpty())
			return -1;
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			int filled = capability.insert(FluidResource.of(availableFluid), availableFluid.getAmount(), tx);
			return filled == 0 ? -1 : filled;
		}
	}

	private static boolean canFillGlassBottleInternally(FluidStack availableFluid) {
		Fluid fluid = availableFluid.getFluid();
		if (fluid == Fluids.WATER)
			return true;
		if (fluid == AllFluids.POTION.get())
			return true;
		if (fluid == AllFluids.TEA.get())
			return true;
		return false;
	}

	private static boolean canFillBucketInternally(FluidStack availableFluid) {
		return false;
	}

	public static ItemStack fillItem(Level world, int requiredAmount, ItemStack stack, FluidStack availableFluid) {
		if (stack.isEmpty())
			return ItemStack.EMPTY;
		FluidStack toFill = availableFluid.copy();
		toFill.setAmount(requiredAmount);
		availableFluid.shrink(requiredAmount);

		if (stack.getItem() == Items.GLASS_BOTTLE && canFillGlassBottleInternally(toFill)) {
			ItemStack fillBottle;
			Fluid fluid = toFill.getFluid();
			if (FluidHelper.isWater(fluid))
				fillBottle = PotionContents.createItemStack(Items.POTION, Potions.WATER);
			else if (fluid == AllFluids.TEA.get())
				fillBottle = AllItems.BUILDERS_TEA.asStack();
			else
				fillBottle = PotionFluidHandler.fillBottle(stack, toFill);
			stack.shrink(1);
			return fillBottle;
		}

		ItemStack split = stack.copy();
		split.setCount(1);
		ItemStacksResourceHandler singleSlot = new ItemStacksResourceHandler(NonNullList.of(ItemStack.EMPTY, split));
		ItemAccess itemAccess = ItemAccess.forHandlerIndex(singleSlot, 0);
		ResourceHandler<FluidResource> capability = split.getCapability(Capabilities.Fluid.ITEM, itemAccess);
		if (capability == null)
			return ItemStack.EMPTY;
		if (!toFill.isEmpty()) {
			try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
				capability.insert(FluidResource.of(toFill), toFill.getAmount(), tx);
				tx.commit();
			}
		}
		ItemStack container = itemAccess.getResource().isEmpty()
			? ItemStack.EMPTY
			: itemAccess.getResource().toStack(itemAccess.getAmount());
		stack.shrink(1);
		return container;
	}

}
