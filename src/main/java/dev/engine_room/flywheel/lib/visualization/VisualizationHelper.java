package dev.engine_room.flywheel.lib.visualization;

import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.api.visual.Effect;
import dev.engine_room.flywheel.api.visualization.BlockEntityVisualizer;
import dev.engine_room.flywheel.api.visualization.EntityVisualizer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Strategy F1 compatibility stub: all visualization queue operations are no-ops.
 */
public final class VisualizationHelper {
	private VisualizationHelper() {
	}

	public static void queueAdd(BlockEntity blockEntity) {
	}

	public static void queueAdd(Entity entity) {
	}

	public static void queueAdd(Effect effect) {
	}

	public static void queueRemove(BlockEntity blockEntity) {
	}

	public static void queueRemove(Entity entity) {
	}

	public static void queueRemove(Effect effect) {
	}

	public static void queueUpdate(BlockEntity blockEntity) {
	}

	public static void queueUpdate(Entity entity) {
	}

	public static void queueUpdate(Effect effect) {
	}

	@Nullable
	public static <T extends BlockEntity> BlockEntityVisualizer<? super T> getVisualizer(T blockEntity) {
		return null;
	}

	@Nullable
	public static <T extends Entity> EntityVisualizer<? super T> getVisualizer(T entity) {
		return null;
	}

	public static <T extends BlockEntity> boolean canVisualize(T blockEntity) {
		return false;
	}

	public static <T extends Entity> boolean canVisualize(T entity) {
		return false;
	}

	public static <T extends BlockEntity> boolean skipVanillaRender(T blockEntity) {
		return false;
	}

	public static <T extends Entity> boolean skipVanillaRender(T entity) {
		return false;
	}

	public static <T extends BlockEntity> boolean tryAddBlockEntity(T blockEntity) {
		return false;
	}
}
