package com.simibubi.create.foundation.item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import org.apache.commons.lang3.mutable.MutableInt;
import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.logistics.box.PackageEntity;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class ItemHelper {

	public static boolean sameItem(ItemStack stack, ItemStack otherStack) {
		return !otherStack.isEmpty() && stack.is(otherStack.getItem());
	}

	public static Predicate<ItemStack> sameItemPredicate(ItemStack stack) {
		return s -> sameItem(stack, s);
	}

	public static ItemStack getStack(ResourceHandler<ItemResource> inv, int slot) {
		ItemResource res = inv.getResource(slot);
		int amount = inv.getAmountAsInt(slot);
		return res.isEmpty() || amount <= 0 ? ItemStack.EMPTY : res.toStack(amount);
	}

	public static ItemStack insertItem(ResourceHandler<ItemResource> inv, ItemStack stack, boolean simulate) {
		if (inv == null || stack.isEmpty())
			return stack;
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			int inserted = inv.insert(ItemResource.of(stack), stack.getCount(), tx);
			if (!simulate)
				tx.commit();
			return inserted >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - inserted);
		}
	}

	public static void dropContents(Level world, BlockPos pos, ResourceHandler<ItemResource> inv) {
		for (int slot = 0; slot < inv.size(); slot++) {
			ItemStack stack = getStack(inv, slot);
			if (!stack.isEmpty())
				Containers.dropItemStack(world, pos.getX(), pos.getY(), pos.getZ(), stack);
		}
	}

	public static List<ItemStack> multipliedOutput(ItemStack in, ItemStack out) {
		List<ItemStack> stacks = new ArrayList<>();
		ItemStack result = out.copy();
		result.setCount(in.getCount() * out.getCount());

		while (result.getCount() > result.getMaxStackSize()) {
			stacks.add(result.split(result.getMaxStackSize()));
		}

		stacks.add(result);
		return stacks;
	}

	public static void addToList(ItemStack stack, List<ItemStack> stacks) {
		for (ItemStack s : stacks) {
			if (!ItemStack.isSameItemSameComponents(stack, s))
				continue;
			int transferred = Math.min(s.getMaxStackSize() - s.getCount(), stack.getCount());
			s.grow(transferred);
			stack.shrink(transferred);
		}
		if (stack.getCount() > 0)
			stacks.add(stack);
	}

	public static boolean isSameInventory(ResourceHandler<ItemResource> h1, ResourceHandler<ItemResource> h2) {
		if (h1 == null || h2 == null)
			return false;
		if (h1 == h2)
			return true;
		if (h1.size() != h2.size())
			return false;
		for (int slot = 0; slot < h1.size(); slot++) {
			if (!h1.getResource(slot).equals(h2.getResource(slot)) || h1.getAmountAsInt(slot) != h2.getAmountAsInt(slot))
				return false;
		}
		return true;
	}

	public static <T extends IBE<? extends BlockEntity>> int calcRedstoneFromBlockEntity(T ibe, Level level, BlockPos pos) {
		return ibe.getBlockEntityOptional(level, pos)
			.map(be -> level.getCapability(Capabilities.Item.BLOCK, pos, null))
			.map(ItemHelper::calcRedstoneFromInventory)
			.orElse(0);
	}

	public static int calcRedstoneFromInventory(@Nullable ResourceHandler<ItemResource> inv) {
		if (inv == null)
			return 0;

		float f = 0.0F;
		int totalSlots = inv.size();

		for (int i = 0; i < inv.size(); i++) {
			ItemResource res = inv.getResource(i);
			int slotLimit = inv.getCapacityAsInt(i, res);
			if (slotLimit == 0) {
				totalSlots--;
				continue;
			}

			int count = inv.getAmountAsInt(i);
			if (!res.isEmpty() && count > 0) {
				int maxStackSize = Math.min(slotLimit, res.toStack(1).getMaxStackSize());
				f += Math.min(1f, (float) count / (float) maxStackSize);
			}
		}

		if (totalSlots == 0)
			return 0;

		f /= (float) totalSlots;
		return Mth.lerpDiscrete(f, 0, 15);
	}

	public static List<Pair<Ingredient, MutableInt>> condenseIngredients(NonNullList<Ingredient> recipeIngredients) {
		List<Pair<Ingredient, MutableInt>> actualIngredients = new ArrayList<>();
		Ingredients:
		for (Ingredient igd : recipeIngredients) {
			for (Pair<Ingredient, MutableInt> pair : actualIngredients) {
				if (matchIngredients(pair.getFirst(), igd)) {
					pair.getSecond().increment();
					continue Ingredients;
				}
			}
			actualIngredients.add(Pair.of(igd, new MutableInt(1)));
		}
		return actualIngredients;
	}

	public static boolean matchIngredients(Ingredient i1, Ingredient i2) {
		if (i1 == i2)
			return true;
		List<Holder<Item>> items1 = i1.items().toList();
		List<Holder<Item>> items2 = i2.items().toList();
		if (items1.size() != items2.size())
			return false;
		for (int i = 0; i < items1.size(); i++) {
			if (!items1.get(i).equals(items2.get(i)))
				return false;
		}
		return true;
	}

	public static boolean matchAllIngredients(NonNullList<Ingredient> ingredients) {
		if (ingredients.size() <= 1)
			return true;
		Ingredient firstIngredient = ingredients.get(0);
		for (int i = 1; i < ingredients.size(); i++)
			if (!matchIngredients(firstIngredient, ingredients.get(i)))
				return false;
		return true;
	}

	public enum ExtractionCountMode {
		EXACTLY, UPTO
	}

	public static ItemStack extract(ResourceHandler<ItemResource> inv, Predicate<ItemStack> test, boolean simulate) {
		return extract(inv, test, ExtractionCountMode.UPTO, Item.ABSOLUTE_MAX_STACK_SIZE, simulate);
	}

	public static ItemStack extract(ResourceHandler<ItemResource> inv, Predicate<ItemStack> test, int exactAmount, boolean simulate) {
		return extract(inv, test, ExtractionCountMode.EXACTLY, exactAmount, simulate);
	}

	public static ItemStack extract(
		ResourceHandler<ItemResource> inv,
		Predicate<ItemStack> test,
		ExtractionCountMode mode,
		int amount,
		boolean simulate
	) {
		if (inv == null || amount <= 0)
			return ItemStack.EMPTY;

		boolean amountRequired = mode == ExtractionCountMode.EXACTLY;
		Predicate<ItemStack> activeTest = test;

		while (true) {
			ItemStack extracting = ItemStack.EMPTY;
			boolean potentialOtherMatch = false;

			try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
				for (int slot = 0; slot < inv.size(); slot++) {
					ItemResource res = inv.getResource(slot);
					int avail = inv.getAmountAsInt(slot);
					if (res.isEmpty() || avail <= 0)
						continue;

					ItemStack sample = res.toStack(Math.min(avail, res.toStack(1).getMaxStackSize()));
					if (!activeTest.test(sample))
						continue;

					if (!extracting.isEmpty() && !ItemStack.isSameItemSameComponents(sample, extracting)) {
						potentialOtherMatch = true;
						continue;
					}

					int maxWant = Math.min(amount - extracting.getCount(), sample.getMaxStackSize() - extracting.getCount());
					if (maxWant <= 0)
						break;

					int taken = inv.extract(slot, res, maxWant, tx);
					if (taken <= 0)
						continue;

					if (extracting.isEmpty())
						extracting = res.toStack(taken);
					else
						extracting.grow(taken);

					if (extracting.getCount() >= amount)
						break;
				}

				if (amountRequired && extracting.getCount() < amount) {
					if (!extracting.isEmpty() && potentialOtherMatch) {
						ItemStack blacklisted = extracting.copy();
						activeTest = activeTest.and(i -> !ItemStack.isSameItemSameComponents(i, blacklisted));
						continue;
					}
					return ItemStack.EMPTY;
				}

				if (!simulate)
					tx.commit();
				return extracting;
			}
		}
	}

	public static ItemStack extract(
		ResourceHandler<ItemResource> inv,
		Predicate<ItemStack> test,
		Function<ItemStack, Integer> amountFunction,
		boolean simulate
	) {
		if (inv == null)
			return ItemStack.EMPTY;
		ItemStack extracting = ItemStack.EMPTY;
		int maxExtractionCount = Item.ABSOLUTE_MAX_STACK_SIZE;

		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			for (int slot = 0; slot < inv.size(); slot++) {
				ItemResource res = inv.getResource(slot);
				int avail = inv.getAmountAsInt(slot);
				if (res.isEmpty() || avail <= 0)
					continue;

				ItemStack slotStack = res.toStack(avail);
				if (extracting.isEmpty()) {
					if (!test.test(slotStack))
						continue;
					int maxForItem = amountFunction.apply(slotStack);
					if (maxForItem <= 0)
						continue;
					maxExtractionCount = Math.min(maxExtractionCount, maxForItem);
				} else if (!ItemStack.isSameItemSameComponents(slotStack, extracting) || !test.test(slotStack)) {
					continue;
				}

				int toTake = Math.min(maxExtractionCount - extracting.getCount(), slotStack.getMaxStackSize() - extracting.getCount());
				if (toTake <= 0)
					break;

				int taken = inv.extract(slot, res, toTake, tx);
				if (taken <= 0)
					continue;

				if (extracting.isEmpty())
					extracting = res.toStack(taken);
				else
					extracting.grow(taken);

				if (extracting.getCount() >= maxExtractionCount)
					break;
			}

			if (!simulate)
				tx.commit();
		}

		return extracting;
	}

	public static boolean canItemStackAmountsStack(ItemStack a, ItemStack b) {
		return ItemStack.isSameItemSameComponents(a, b) && a.getCount() + b.getCount() <= a.getMaxStackSize();
	}

	public static ItemStack findFirstMatch(ResourceHandler<ItemResource> inv, Predicate<ItemStack> test) {
		int slot = findFirstMatchingSlotIndex(inv, test);
		return slot == -1 ? ItemStack.EMPTY : getStack(inv, slot);
	}

	public static int findFirstMatchingSlotIndex(ResourceHandler<ItemResource> inv, Predicate<ItemStack> test) {
		for (int slot = 0; slot < inv.size(); slot++) {
			if (test.test(getStack(inv, slot)))
				return slot;
		}
		return -1;
	}

	public static ItemStack fromItemEntity(Entity entityIn) {
		if (!entityIn.isAlive())
			return ItemStack.EMPTY;
		if (entityIn instanceof PackageEntity packageEntity) {
			return packageEntity.getBox();
		}
		return entityIn instanceof ItemEntity itemEntity ? itemEntity.getItem() : ItemStack.EMPTY;
	}

	public static void fillItemStackHandler(ItemContainerContents contents, ItemStacksResourceHandler inv) {
		List<ItemStack> itemStacks = contents.itemCopies().toList();
		for (int i = 0; i < Math.min(itemStacks.size(), inv.size()); i++) {
			ItemStack stack = itemStacks.get(i);
			inv.set(i, stack.isEmpty() ? ItemResource.EMPTY : ItemResource.of(stack), stack.getCount());
		}
	}

	public static ItemContainerContents containerContentsFromHandler(ItemStacksResourceHandler handler) {
		return ItemContainerContents.fromItems(handler.copyToList());
	}

	public static ItemStack limitCountToMaxStackSize(ItemStack stack, boolean simulate) {
		int count = stack.getCount();
		int max = stack.getMaxStackSize();
		if (count <= max)
			return ItemStack.EMPTY;
		ItemStack remainder = stack.copyWithCount(count - max);
		if (!simulate)
			stack.setCount(max);
		return remainder;
	}

	public static void copyContents(ResourceHandler<ItemResource> from, ItemStacksResourceHandler to) {
		if (from.size() != to.size()) {
			throw new IllegalArgumentException("Slot count mismatch");
		}
		for (int i = 0; i < from.size(); i++) {
			to.set(i, from.getResource(i), from.getAmountAsInt(i));
		}
	}

	public static List<ItemStack> getNonEmptyStacks(ResourceHandler<ItemResource> handler) {
		List<ItemStack> stacks = new ArrayList<>();
		for (int i = 0; i < handler.size(); i++) {
			ItemStack stack = getStack(handler, i);
			if (!stack.isEmpty())
				stacks.add(stack);
		}
		return stacks;
	}
}
