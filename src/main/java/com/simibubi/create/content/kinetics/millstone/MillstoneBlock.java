package com.simibubi.create.content.kinetics.millstone;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.minecraft.util.Prediction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class MillstoneBlock extends KineticBlock implements IBE<MillstoneBlockEntity>, ICogWheel {

	public MillstoneBlock(Properties properties) {
		super(properties);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
		return AllShapes.MILLSTONE;
	}

	@Override
	public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
		return face == Direction.DOWN;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (level.isClientSide())
			return InteractionResult.SUCCESS;

		withBlockEntityDo(level, pos, millstone -> {
			boolean emptyOutput = true;
			var inv = millstone.outputInv;
			for (int slot = 0; slot < inv.size(); slot++) {
				ItemStack stackInSlot = inv.getResource(slot).toStack(inv.getAmountAsInt(slot));
				if (!stackInSlot.isEmpty())
					emptyOutput = false;
				player.getInventory()
					.placeItemBackInInventory(stackInSlot, Prediction.SERVER_ONLY);
				inv.set(slot, ItemResource.EMPTY, 0);
			}

			if (emptyOutput) {
				inv = millstone.inputInv;
				for (int slot = 0; slot < inv.size(); slot++) {
					ItemStack stackInSlot = inv.getResource(slot).toStack(inv.getAmountAsInt(slot));
					player.getInventory()
						.placeItemBackInInventory(stackInSlot, Prediction.SERVER_ONLY);
					inv.set(slot, ItemResource.EMPTY, 0);
				}
			}

			millstone.setChanged();
			millstone.sendData();
		});

		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		if (stack.isEmpty())
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		return InteractionResult.PASS;
	}

	@Override
	public void fallOn(Level worldIn, BlockState state, BlockPos pos, Entity entityIn, double fallDistance) {
		super.fallOn(worldIn, state, pos, entityIn, fallDistance);
		handleEntityOnMillstone(worldIn, pos, entityIn);
	}

	@Override
	public void stepOn(Level worldIn, BlockPos pos, BlockState state, Entity entityIn) {
		super.stepOn(worldIn, pos, state, entityIn);
		handleEntityOnMillstone(worldIn, pos, entityIn);
	}

	private void handleEntityOnMillstone(Level worldIn, BlockPos pos, Entity entityIn) {
		if (entityIn.level().isClientSide())
			return;
		if (!(entityIn instanceof ItemEntity itemEntity))
			return;
		if (!entityIn.isAlive())
			return;

		MillstoneBlockEntity millstone = getBlockEntity(worldIn, pos);
		if (millstone == null) {
			for (BlockPos checkPos : Iterate.hereAndBelow(entityIn.blockPosition())) {
				millstone = getBlockEntity(worldIn, checkPos);
				if (millstone != null)
					break;
			}
		}

		if (millstone == null)
			return;

		ResourceHandler<ItemResource> capability = millstone.getLevel().getCapability(Capabilities.Item.BLOCK, millstone.getBlockPos(), null);
		if (capability == null)
			return;

		ItemStack stack = itemEntity.getItem();
		if (stack.isEmpty())
			return;
		int inserted;
		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			inserted = capability.insert(0, ItemResource.of(stack), stack.getCount(), tx);
			tx.commit();
		}
		if (inserted >= stack.getCount())
			itemEntity.discard();
		else if (inserted > 0)
			itemEntity.setItem(stack.copyWithCount(stack.getCount() - inserted));
	}

	@Override
	public Axis getRotationAxis(BlockState state) {
		return Axis.Y;
	}

	@Override
	public Class<MillstoneBlockEntity> getBlockEntityClass() {
		return MillstoneBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends MillstoneBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.MILLSTONE.get();
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
		return false;
	}

}
