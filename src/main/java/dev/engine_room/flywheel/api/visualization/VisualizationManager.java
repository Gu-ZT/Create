package dev.engine_room.flywheel.api.visualization;

import java.util.SortedSet;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.api.backend.RenderContext;
import dev.engine_room.flywheel.api.visual.Effect;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Strategy F1 compatibility stub: Flywheel GPU visualization is disabled on MC 26.4.1,
 * so {@link #supportsVisualization(LevelAccessor)} always returns {@code false} and
 * {@link #get(LevelAccessor)} always returns {@code null}.
 */
@ApiStatus.NonExtendable
public interface VisualizationManager {
	static boolean supportsVisualization(@Nullable LevelAccessor level) {
		return false;
	}

	@Nullable
	static VisualizationManager get(@Nullable LevelAccessor level) {
		return null;
	}

	static VisualizationManager getOrThrow(@Nullable LevelAccessor level) {
		throw new IllegalStateException("Flywheel visualization is not supported in this environment.");
	}

	Vec3i renderOrigin();

	VisualManager<BlockEntity> blockEntities();

	VisualManager<Entity> entities();

	VisualManager<Effect> effects();

	RenderDispatcher renderDispatcher();

	@ApiStatus.NonExtendable
	interface RenderDispatcher {
		void onStartLevelRender(RenderContext ctx);

		void afterSubmitEntities(RenderContext ctx);

		void beforeSubmitCrumbling(RenderContext ctx, Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress);
	}
}
