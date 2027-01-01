package com.simibubi.create.content.kinetics.millstone;

import java.util.List;
import java.util.Optional;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.sound.SoundScapes;
import com.simibubi.create.foundation.sound.SoundScapes.AmbienceGroup;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class MillstoneBlockEntity extends KineticBlockEntity implements Clearable {
	public ItemStacksResourceHandler inputInv;
	public ItemStacksResourceHandler outputInv;
	public ResourceHandler<ItemResource> capability;
	public int timer;
	private MillingRecipe lastRecipe;

	public MillstoneBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		inputInv = new ItemStacksResourceHandler(1);
		outputInv = new ItemStacksResourceHandler(9);
		capability = new MillstoneInventoryHandler();
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(
				Capabilities.Item.BLOCK,
				AllBlockEntityTypes.MILLSTONE.get(),
				(be, context) -> be.capability
		);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		behaviours.add(new DirectBeltInputBehaviour(this));
		super.addBehaviours(behaviours);
		registerAwardables(behaviours, AllAdvancements.MILLSTONE);
	}

	private ItemStack getInputStack() {
		ItemResource res = inputInv.getResource(0);
		int amt = inputInv.getAmountAsInt(0);
		return res.isEmpty() || amt <= 0 ? ItemStack.EMPTY : res.toStack(amt);
	}

	@Override
	public void tickAudio() {
		super.tickAudio();

		if (getSpeed() == 0)
			return;
		if (getInputStack().isEmpty())
			return;

		float pitch = Math.clamp((Math.abs(getSpeed()) / 256f) + .45f, .85f, 1f);
		SoundScapes.play(AmbienceGroup.MILLING, worldPosition, pitch);
	}

	@Override
	public void tick() {
		super.tick();

		if (getSpeed() == 0)
			return;
		for (int i = 0; i < outputInv.size(); i++) {
			ItemResource res = outputInv.getResource(i);
			if (!res.isEmpty() && outputInv.getAmountAsInt(i) >= outputInv.getCapacityAsInt(i, res))
				return;
		}

		if (timer > 0) {
			timer -= getProcessingSpeed();

			if (level.isClientSide()) {
				spawnParticles();
				return;
			}
			if (timer <= 0)
				process();
			return;
		}

		ItemStack inputStack = getInputStack();
		if (inputStack.isEmpty())
			return;

		SingleRecipeInput inventoryIn = new SingleRecipeInput(inputStack);
		if (lastRecipe == null || !lastRecipe.matches(inventoryIn, level)) {
			Optional<RecipeHolder<MillingRecipe>> recipe = AllRecipeTypes.MILLING.find(inventoryIn, level);
			if (recipe.isEmpty()) {
				timer = 100;
				sendData();
			} else {
				lastRecipe = recipe.get().value();
				timer = lastRecipe.getProcessingDuration();
				sendData();
			}
			return;
		}

		timer = lastRecipe.getProcessingDuration();
		sendData();
	}

	@Override
	public void invalidate() {
		super.invalidate();
		invalidateCapabilities();
	}

	@Override
	public void clearContent() {
		for (int i = 0; i < inputInv.size(); i++)
			inputInv.set(i, ItemResource.EMPTY, 0);
		for (int i = 0; i < outputInv.size(); i++)
			outputInv.set(i, ItemResource.EMPTY, 0);
	}

	@Override
	public void destroy() {
		super.destroy();
		ItemHelper.dropContents(level, worldPosition, inputInv);
		ItemHelper.dropContents(level, worldPosition, outputInv);
	}

	private void process() {
		ItemStack stackInSlot = getInputStack();
		SingleRecipeInput inventoryIn = new SingleRecipeInput(stackInSlot);

		if (lastRecipe == null || !lastRecipe.matches(inventoryIn, level)) {
			Optional<RecipeHolder<MillingRecipe>> recipe = AllRecipeTypes.MILLING.find(inventoryIn, level);
			if (recipe.isEmpty())
				return;
			lastRecipe = recipe.get().value();
		}

		ItemStackTemplate remainderTemplate = stackInSlot.getItem().getCraftingRemainder();
		ItemStack craftingRemainingItem = remainderTemplate != null ? remainderTemplate.create() : ItemStack.EMPTY;
		stackInSlot.shrink(1);
		if (stackInSlot.isEmpty())
			inputInv.set(0, ItemResource.EMPTY, 0);
		else
			inputInv.set(0, ItemResource.of(stackInSlot), stackInSlot.getCount());

		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			for (ItemStack stack : lastRecipe.rollResults(level.getRandom())) {
				if (!stack.isEmpty())
					ResourceHandlerUtil.insertStacking(outputInv, ItemResource.of(stack), stack.getCount(), tx);
			}
			if (!craftingRemainingItem.isEmpty()) {
				ResourceHandlerUtil.insertStacking(outputInv, ItemResource.of(craftingRemainingItem), craftingRemainingItem.getCount(), tx);
			}
			tx.commit();
		}
		award(AllAdvancements.MILLSTONE);

		sendData();
		setChanged();
	}

	public void spawnParticles() {
		ItemStack stackInSlot = getInputStack();
		if (stackInSlot.isEmpty())
			return;

		ItemParticleOption data = new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(stackInSlot));
		float angle = level.getRandom().nextFloat() * 360;
		Vec3 offset = new Vec3(0, 0, 0.5f);
		offset = VecHelper.rotate(offset, angle, Axis.Y);
		Vec3 target = VecHelper.rotate(offset, getSpeed() > 0 ? 25 : -25, Axis.Y);

		Vec3 center = offset.add(VecHelper.getCenterOf(worldPosition));
		target = VecHelper.offsetRandomly(target.subtract(offset), level.getRandom(), 1 / 128f);
		level.addParticle(data, center.x, center.y, center.z, target.x, target.y, target.z);
	}

	@Override
	public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
		compound.putInt("Timer", timer);
		TagValueOutput inOut = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
		inputInv.serialize(inOut);
		compound.put("InputInventory", inOut.buildResult());
		TagValueOutput outOut = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
		outputInv.serialize(outOut);
		compound.put("OutputInventory", outOut.buildResult());
		super.write(compound, registries, clientPacket);
	}

	@Override
	protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
		timer = compound.getIntOr("Timer", 0);
		inputInv.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, registries, compound.getCompoundOrEmpty("InputInventory")));
		outputInv.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, registries, compound.getCompoundOrEmpty("OutputInventory")));
		super.read(compound, registries, clientPacket);
	}

	public int getProcessingSpeed() {
		return Math.clamp((int) Math.abs(getSpeed() / 16f), 1, 512);
	}

	private boolean canProcess(ItemStack stack) {
		SingleRecipeInput inventoryIn = new SingleRecipeInput(stack);

		if (lastRecipe != null && lastRecipe.matches(inventoryIn, level))
			return true;
		return AllRecipeTypes.MILLING.find(inventoryIn, level)
			.isPresent();
	}

	private class MillstoneInventoryHandler extends CombinedResourceHandler<ItemResource> {

		public MillstoneInventoryHandler() {
			super(inputInv, outputInv);
		}

		@Override
		public boolean isValid(int slot, ItemResource resource) {
			if (outputInv == getHandlerFromIndex(getHandlerIndex(slot)))
				return false;
			if (resource.isEmpty())
				return false;
			return canProcess(resource.toStack()) && super.isValid(slot, resource);
		}

		@Override
		public int insert(int slot, ItemResource resource, int amount, TransactionContext transaction) {
			if (outputInv == getHandlerFromIndex(getHandlerIndex(slot)))
				return 0;
			if (!isValid(slot, resource))
				return 0;
			return super.insert(slot, resource, amount, transaction);
		}

		@Override
		public int extract(int slot, ItemResource resource, int amount, TransactionContext transaction) {
			if (inputInv == getHandlerFromIndex(getHandlerIndex(slot)))
				return 0;
			return super.extract(slot, resource, amount, transaction);
		}

	}
}
