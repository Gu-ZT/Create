package dev.engine_room.flywheel.api.visualization;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Strategy F1 compatibility stub: visualizer registration is a no-op and lookups return {@code null}.
 */
public final class VisualizerRegistry {
	private VisualizerRegistry() {
	}

	@Nullable
	public static <T extends BlockEntity> BlockEntityVisualizer<? super T> getVisualizer(BlockEntityType<T> type) {
		return null;
	}

	@Nullable
	public static <T extends Entity> EntityVisualizer<? super T> getVisualizer(EntityType<T> type) {
		return null;
	}

	public static <T extends BlockEntity> void setVisualizer(BlockEntityType<T> type, @Nullable BlockEntityVisualizer<? super T> visualizer) {
		// No-op: Flywheel visualization is disabled (Strategy F1).
	}

	public static <T extends Entity> void setVisualizer(EntityType<T> type, @Nullable EntityVisualizer<? super T> visualizer) {
		// No-op: Flywheel visualization is disabled (Strategy F1).
	}
}
