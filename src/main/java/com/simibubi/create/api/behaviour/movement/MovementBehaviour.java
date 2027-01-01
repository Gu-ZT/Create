package com.simibubi.create.api.behaviour.movement;

import org.jetbrains.annotations.ApiStatus.ScheduledForRemoval;
import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import com.simibubi.create.infrastructure.config.AllConfigs;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;

import dev.anvilcraft.lib.v2.util.nullness.NonNullConsumer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * MovementBehaviors, also known as Actors, provide behavior to blocks mounted on contraptions.
 * Blocks may be associated with a behavior through {@link #REGISTRY}.
 */
public interface MovementBehaviour {
	SimpleRegistry<Block, MovementBehaviour> REGISTRY = SimpleRegistry.create();

	static <B extends Block> NonNullConsumer<? super B> movementBehaviour(MovementBehaviour behaviour) {
		return b -> REGISTRY.register(b, behaviour);
	}

	default boolean isActive(MovementContext context) {
		return !context.disabled;
	}

	default void tick(MovementContext context) {}

	default void startMoving(MovementContext context) {}

	default void visitNewPosition(MovementContext context, BlockPos pos) {}

	default Vec3 getActiveAreaOffset(MovementContext context) {
		return Vec3.ZERO;
	}

	@Nullable
	default ItemStack canBeDisabledVia(MovementContext context) {
		Block block = context.state.getBlock();
		if (block == null)
			return null;
		return new ItemStack(block);
	}

	default void onDisabledByControls(MovementContext context) {
		cancelStall(context);
	}

	default boolean mustTickWhileDisabled() {
		return false;
	}

	@ScheduledForRemoval(inVersion = "1.21.1+ Port")
	@Deprecated(since = "6.0.9", forRemoval = true)
	default void dropItem(MovementContext context, ItemStack stack) {
		collectOrDropItem(context, stack);
	}

	default void collectOrDropItem(MovementContext context, ItemStack stack) {
		ItemStack remainder = stack;
		if (AllConfigs.server().kinetics.moveItemsToStorage.get() && !stack.isEmpty()) {
			ResourceHandler<ItemResource> allItems = context.contraption.getStorage().getAllItems();
			if (allItems != null) {
				try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
					int inserted = allItems.insert(ItemResource.of(stack), stack.getCount(), tx);
					tx.commit();
					remainder = inserted >= stack.getCount()
						? ItemStack.EMPTY
						: stack.copyWithCount(stack.getCount() - inserted);
				}
			}
		}
		if (remainder.isEmpty())
			return;

		Vec3 vec = context.position;
		if (vec == null)
			return;

		ItemEntity itemEntity = new ItemEntity(context.world, vec.x, vec.y, vec.z, remainder);
		itemEntity.setDeltaMovement(context.motion.add(0, 0.5f, 0)
			.scale(context.world.getRandom().nextFloat() * .3f));
		context.world.addFreshEntity(itemEntity);
	}

	default void onSpeedChanged(MovementContext context, Vec3 oldMotion, Vec3 motion) {}

	default void stopMoving(MovementContext context) {}

	default void cancelStall(MovementContext context) {
		context.stall = false;
	}

	default void writeExtraData(MovementContext context) {}

	default boolean disableBlockEntityRendering() {
		return false;
	}

	default void renderInContraption(
		MovementContext context,
		VirtualRenderWorld renderWorld,
		ContraptionMatrices matrices,
		SubmitNodeCollector collector
	) {}

	@Nullable
	default ActorVisual createVisual(
		VisualizationContext visualizationContext,
		VirtualRenderWorld simulationWorld,
		MovementContext movementContext
	) {
		return null;
	}
}
