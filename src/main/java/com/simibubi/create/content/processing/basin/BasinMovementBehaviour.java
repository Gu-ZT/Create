package com.simibubi.create.content.processing.basin;

import java.util.HashMap;
import java.util.Map;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.core.Direction;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class BasinMovementBehaviour implements MovementBehaviour {
	public Map<String, ItemStacksResourceHandler> getOrReadInventory(MovementContext context) {
		Map<String, ItemStacksResourceHandler> map = new HashMap<>();
		map.put("InputItems", new ItemStacksResourceHandler(9));
		map.put("OutputItems", new ItemStacksResourceHandler(8));
		map.forEach((s, h) -> h.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, context.world.registryAccess(), context.blockEntityData.getCompoundOrEmpty(s))));
		return map;
	}

	@Override
	public void tick(MovementContext context) {
		MovementBehaviour.super.tick(context);
		if (context.temporaryData == null || (boolean) context.temporaryData) {
			Vec3 facingVec = context.rotation.apply(Vec3.atLowerCornerOf(Direction.UP.getUnitVec3i()));
			facingVec.normalize();
			if (Direction.getApproximateNearest(facingVec.x, facingVec.y, facingVec.z) == Direction.DOWN)
				dump(context, facingVec);
		}
	}

	private void dump(MovementContext context, Vec3 facingVec) {
		getOrReadInventory(context).forEach((key, itemStackHandler) -> {
			for (int i = 0; i < itemStackHandler.size(); i++) {
				ItemResource res = itemStackHandler.getResource(i);
				int amount = itemStackHandler.getAmountAsInt(i);
				if (res.isEmpty() || amount <= 0)
					continue;
				ItemEntity itemEntity = new ItemEntity(context.world, context.position.x, context.position.y,
					context.position.z, res.toStack(amount));
				itemEntity.setDeltaMovement(facingVec.scale(.05));
				context.world.addFreshEntity(itemEntity);
				itemStackHandler.set(i, ItemResource.EMPTY, 0);
			}
			TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, context.world.registryAccess());
			itemStackHandler.serialize(output);
			context.blockEntityData.put(key, output.buildResult());
		});
		// FIXME: Why are we setting client-side data here?
		if (context.contraption.entity.level().isClientSide()) {
			BlockEntity blockEntity = context.contraption.getBlockEntityClientSide(context.localPos);
			if (blockEntity instanceof BasinBlockEntity)
				((BasinBlockEntity) blockEntity).readOnlyItems(context.blockEntityData, context.world.registryAccess());
		}
		context.temporaryData = false; // did already dump, so can't anymore
	}
}
